requireAuth();

const DASHBOARD_API = "/api/dashboard";
const ANNOUNCEMENT_API = "/api/announcement";
const SEARCH_API = "/api/search";
const SEARCH_PARAM = "q"; // Change to "query" if your SearchController uses @RequestParam String query
const PROGRESS_API = "/api/progress";
const ADMIN_STUDENTS_API = "/api/admin/students";

const currentUser = getCurrentUser();
const isAdmin = currentUser && currentUser.role === "ADMIN";

let adminAnnouncements = [];

if (isAdmin) {
  document.getElementById("adminAnnouncementPanel").style.display = "grid";
  document.getElementById("adminStudentVerificationPanel").style.display = "grid";
}

function formatDateTime(value) {
  if (!value) return "N/A";
  const date = new Date(value);
  return isNaN(date.getTime()) ? value : date.toLocaleString();
}

// ==========================================
// 1. INITIALIZATION
// ==========================================
async function initDashboardPage() {
  if (currentUser) {
    document.getElementById("welcomeHeading").textContent =
      "Welcome back, " + (currentUser.fullName || "Learner") + "!";
    document.getElementById("welcomeYearBadge").textContent =
      isAdmin ? "Administrator" : formatYearLevel(currentUser.yearLevel);
  }

  await loadDashboardData();
  await loadRecentActivity();

  if (isAdmin) {
    await loadAdminAnnouncements();
    await loadPendingStudents();
  }
}

// ==========================================
// 2. LOAD STUDENT DASHBOARD STATS & ANNOUNCEMENTS
// ==========================================
async function loadDashboardData() {
  try {
    const data = await apiRequest(DASHBOARD_API, { method: "GET" });

    if (data.fullName) {
      document.getElementById("welcomeHeading").textContent =
        "Welcome back, " + data.fullName + "!";
    }
    if (data.yearLevel && !isAdmin) {
      document.getElementById("welcomeYearBadge").textContent = formatYearLevel(data.yearLevel);
    }

    const totalSubjects = Number(data.accessibleSubjectCount || 0);
    const totalMaterials = Number(data.accessibleMaterialCount || 0);
    const completedMaterials = Number(data.completedMaterialCount || 0);
    const quizAttempts = Number(data.quizAttemptCount || 0);

    document.getElementById("statSubjects").textContent = totalSubjects;
    document.getElementById("statMaterials").textContent = totalMaterials;
    document.getElementById("statCompleted").textContent = completedMaterials;
    document.getElementById("statQuizzes").textContent = quizAttempts;

    const percent = totalMaterials > 0
      ? Math.round((completedMaterials / totalMaterials) * 100)
      : 0;
    document.getElementById("completionPercentText").textContent =
      `${completedMaterials} of ${totalMaterials} materials completed (${percent}%)`;
    document.getElementById("completionProgressBar").style.width = percent + "%";

    renderAnnouncementsFeed(data.announcements || []);
  } catch (error) {
    // Fallback if dashboard endpoint is student-only and current user is ADMIN
    try {
      const fallbackAnnouncements = await apiRequest(ANNOUNCEMENT_API, { method: "GET" });
      renderAnnouncementsFeed(fallbackAnnouncements || []);
    } catch (innerError) {
      showMessage("alertBox", error.message, "error");
    }
  }
}

function renderAnnouncementsFeed(announcements) {
  const container = document.getElementById("announcementsList");

  if (!announcements || announcements.length === 0) {
    container.innerHTML = "<p class='muted-text'>No announcements posted right now.</p>";
    return;
  }

  // Sort pinned announcements first
  const sorted = [...announcements].sort((a, b) => Number(Boolean(b.pinned)) - Number(Boolean(a.pinned)));

  container.innerHTML = sorted.map(ann => `
    <div class="announcement-card ${ann.pinned ? "announcement-pinned" : ""}">
      <div class="toolbar" style="margin-bottom: 6px;">
        <div>
          ${ann.pinned ? `<span class="badge" style="margin-right: 6px;">Pinned</span>` : ""}
          <strong>${escapeHtml(ann.title)}</strong>
          <span class="badge" style="margin-left: 8px;">
            ${ann.targetYearLevel ? formatYearLevel(ann.targetYearLevel) : "All Year Levels"}
          </span>
        </div>
        <span class="meta-text" style="margin-bottom: 0;">
          Posted by ${escapeHtml(ann.createdByName || "Admin")} &bull; ${formatDateTime(ann.createdAt)}
        </span>
      </div>

      <p style="font-size: 14px; white-space: pre-wrap; margin-top: 6px;">${escapeHtml(ann.content)}</p>
    </div>
  `).join("");
}

// ==========================================
// 3. RECENTLY ACCESSED LESSONS (MODULE 3)
// ==========================================
async function loadRecentActivity() {
  const container = document.getElementById("recentActivityList");
  try {
    const recent = await apiRequest(PROGRESS_API + "/recent", { method: "GET" });

    if (!recent || recent.length === 0) {
      container.innerHTML = "<p class='muted-text'>You haven't opened any lessons yet. Visit Learning Materials to begin!</p>";
      return;
    }

    container.innerHTML = recent.slice(0, 5).map(item => `
      <div class="material-item">
        <div>
          <strong>${escapeHtml(item.materialTitle || "Lesson #" + item.materialId)}</strong>
          ${item.completed
            ? `<span class="badge badge-done" style="margin-left: 8px;">&#10003; Completed</span>`
            : `<span class="badge" style="margin-left: 8px;">In Progress</span>`}
          <div class="meta-text" style="margin-top: 4px; margin-bottom: 0;">
            Last opened: ${formatDateTime(item.lastAccessedAt)}
          </div>
        </div>

        <a href="reader.html?id=${item.materialId}" class="btn-primary btn-small">Continue</a>
      </div>
    `).join("");
  } catch (error) {
    container.innerHTML = "<p class='muted-text'>No recent activity recorded yet.</p>";
  }
}

// ==========================================
// 4. GLOBAL SEARCH
// ==========================================
function getSearchResultLink(item) {
  const cat = (item.category || "").toUpperCase();
  if (cat.includes("MATERIAL") || cat.includes("LESSON")) {
    return `reader.html?id=${item.id}`;
  }
  if (cat.includes("QUIZ")) {
    return item.subjectId ? `quizzes.html?subjectId=${item.subjectId}` : "quizzes.html";
  }
  if (cat.includes("NOTE")) {
    return "notes.html";
  }
  return "materials.html";
}

document.getElementById("globalSearchForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const keyword = document.getElementById("globalSearchInput").value.trim();
  if (!keyword) return;

  const resultsBox = document.getElementById("searchResultsContainer");
  resultsBox.style.display = "block";
  resultsBox.innerHTML = "<p class='muted-text'>Searching...</p>";

  try {
    const url = `${SEARCH_API}?${encodeURIComponent(SEARCH_PARAM)}=${encodeURIComponent(keyword)}`;
    const response = await apiRequest(url, { method: "GET" });
    const results = response && response.results ? response.results : [];

    if (results.length === 0) {
      resultsBox.innerHTML = `
        <div class="toolbar" style="margin-top: 12px; margin-bottom: 0;">
          <p class="muted-text">No matches found for "<strong>${escapeHtml(keyword)}</strong>".</p>
          <button type="button" class="btn-small btn-outline" onclick="clearSearchResults()">Clear</button>
        </div>`;
      return;
    }

    resultsBox.innerHTML = `
      <div class="toolbar" style="margin-top: 14px;">
        <strong>Search Results for "${escapeHtml(response.query || keyword)}" (${results.length})</strong>
        <button type="button" class="btn-small btn-outline" onclick="clearSearchResults()">Clear Results</button>
      </div>
      ${results.map(item => `
        <div class="material-item">
          <div style="flex: 1; min-width: 220px;">
            <div>
              <span class="badge">${escapeHtml(item.category || "Result")}</span>
              <strong style="margin-left: 6px;">${escapeHtml(item.title)}</strong>
              ${item.completed ? `<span class="badge badge-done" style="margin-left: 6px;">&#10003; Completed</span>` : ""}
            </div>
            ${item.description ? `<p class="meta-text" style="margin: 6px 0 0 0;">${escapeHtml(item.description)}</p>` : ""}
            <div class="meta-text" style="margin-top: 4px; margin-bottom: 0;">
              ${item.subjectTitle ? "Subject: " + escapeHtml(item.subjectTitle) + " • " : ""}
              ${item.yearLevel ? formatYearLevel(item.yearLevel) : ""}
            </div>
          </div>

          <a href="${getSearchResultLink(item)}" class="btn-primary btn-small">Open</a>
        </div>
      `).join("")}
    `;
  } catch (error) {
    resultsBox.innerHTML = "";
    showMessage("alertBox", error.message, "error");
  }
});

function clearSearchResults() {
  document.getElementById("globalSearchInput").value = "";
  const resultsBox = document.getElementById("searchResultsContainer");
  resultsBox.style.display = "none";
  resultsBox.innerHTML = "";
}

// ==========================================
// 4. ADMIN: STUDENT ACCOUNT VERIFICATION
// ==========================================
async function loadPendingStudents() {
  if (!isAdmin) return;

  const container = document.getElementById("pendingStudentsList");
  container.innerHTML = "Loading pending students...";

  try {
    const students = await apiRequest(`${ADMIN_STUDENTS_API}/pending`, { method: "GET" });

    if (!students || students.length === 0) {
      container.innerHTML = "<p class='muted-text'>No students are waiting for verification.</p>";
      return;
    }

    container.innerHTML = students.map(student => `
      <div class="announcement-card" style="margin-bottom: 10px;">
        <div class="toolbar" style="margin-bottom: 6px;">
          <div>
            <strong>${escapeHtml(student.fullName)}</strong>
            <span class="badge" style="margin-left: 6px;">${escapeHtml(formatYearLevel(student.yearLevel))}</span>
          </div>
          <div class="btn-group" style="margin-top: 0;">
            <button type="button" class="btn-small" onclick="verifyPendingStudent(${student.userId})">
              Verify Student
            </button>
            <button type="button" class="btn-small btn-danger" onclick="removePendingStudent(${student.userId})">
              Remove
            </button>
          </div>
        </div>
        <p class="meta-text" style="margin-bottom: 2px;">
          Student ID: ${escapeHtml(student.studentId || "N/A")}
        </p>
        <p class="meta-text" style="margin-bottom: 0;">
          ${escapeHtml(student.email)}
        </p>
      </div>
    `).join("");
  } catch (error) {
    container.innerHTML = "";
    showMessage("alertBox", error.message, "error");
  }
}

async function verifyPendingStudent(userId) {
  if (!isAdmin) return;
  if (!confirm("Verify this student's account?")) return;

  try {
    await apiRequest(`${ADMIN_STUDENTS_API}/${userId}/verify`, { method: "PATCH" });
    showMessage("alertBox", "Student account verified.", "success");
    await loadPendingStudents();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function removePendingStudent(userId) {
  if (!isAdmin) return;
  if (!confirm("Permanently delete this unverified student account? This cannot be undone.")) return;

  try {
    await apiRequest(`${ADMIN_STUDENTS_API}/${userId}`, { method: "DELETE" });
    showMessage("alertBox", "Pending student account removed.", "success");
    await loadPendingStudents();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

document.getElementById("refreshPendingStudents").addEventListener("click", loadPendingStudents);

// ==========================================
// 5. ADMIN: ANNOUNCEMENT CRUD
// ==========================================
async function loadAdminAnnouncements() {
  if (!isAdmin) return;
  try {
    adminAnnouncements = await apiRequest(ANNOUNCEMENT_API + "/admin", { method: "GET" });
    const container = document.getElementById("adminAnnouncementsList");

    if (adminAnnouncements.length === 0) {
      container.innerHTML = "<p class='muted-text'>No announcements created yet.</p>";
      return;
    }

    container.innerHTML = adminAnnouncements.map(ann => `
      <div class="announcement-card ${!ann.active ? "announcement-inactive" : ""}">
        <div class="toolbar" style="margin-bottom: 6px;">
          <div>
            <strong>${escapeHtml(ann.title)}</strong>
            <span class="badge" style="margin-left: 6px;">
              ${ann.targetYearLevel ? formatYearLevel(ann.targetYearLevel) : "All Years"}
            </span>
            ${ann.pinned ? `<span class="badge" style="margin-left: 4px;">Pinned</span>` : ""}
            <span class="badge ${ann.active ? "badge-done" : "badge-fail"}" style="margin-left: 4px;">
              ${ann.active ? "Active" : "Inactive"}
            </span>
          </div>

          <div class="btn-group" style="margin-top: 0;">
            <button type="button" class="btn-small btn-outline" onclick="startEditAnnouncement(${ann.id})">Edit</button>
            <button type="button" class="btn-small btn-danger" onclick="deleteAnnouncement(${ann.id})">Delete</button>
          </div>
        </div>

        <p style="font-size: 14px; white-space: pre-wrap;">${escapeHtml(ann.content)}</p>
      </div>
    `).join("");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

document.getElementById("announcementForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const editId = document.getElementById("editAnnouncementId").value;
  const targetVal = document.getElementById("announcementTargetYear").value;

  const payload = {
    title: document.getElementById("announcementTitle").value.trim(),
    content: document.getElementById("announcementContent").value.trim(),
    targetYearLevel: targetVal ? targetVal : null,
    pinned: document.getElementById("announcementPinned").checked,
    active: document.getElementById("announcementActive").checked
  };

  try {
    if (editId) {
      await apiRequest(`${ANNOUNCEMENT_API}/${editId}`, {
        method: "PUT",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Announcement updated!", "success");
    } else {
      await apiRequest(ANNOUNCEMENT_API, {
        method: "POST",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Announcement published!", "success");
    }

    resetAnnouncementForm();
    await Promise.all([loadDashboardData(), loadAdminAnnouncements()]);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

function startEditAnnouncement(announcementId) {
  const ann = adminAnnouncements.find(a => a.id === announcementId);
  if (!ann) return;

  document.getElementById("editAnnouncementId").value = ann.id;
  document.getElementById("announcementTitle").value = ann.title || "";
  document.getElementById("announcementContent").value = ann.content || "";
  document.getElementById("announcementTargetYear").value = ann.targetYearLevel || "";
  document.getElementById("announcementPinned").checked = Boolean(ann.pinned);
  document.getElementById("announcementActive").checked = Boolean(ann.active);
  document.getElementById("announcementFormTitle").textContent = "Admin: Edit Announcement";
  document.getElementById("cancelAnnouncementEdit").style.display = "inline-block";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetAnnouncementForm() {
  document.getElementById("announcementForm").reset();
  document.getElementById("editAnnouncementId").value = "";
  document.getElementById("announcementActive").checked = true;
  document.getElementById("announcementFormTitle").textContent = "Admin: Post New Announcement";
  document.getElementById("cancelAnnouncementEdit").style.display = "none";
}

document.getElementById("cancelAnnouncementEdit").addEventListener("click", resetAnnouncementForm);

async function deleteAnnouncement(announcementId) {
  if (!confirm("Delete this announcement?")) return;
  try {
    await apiRequest(`${ANNOUNCEMENT_API}/${announcementId}`, { method: "DELETE" });
    showMessage("alertBox", "Announcement deleted.", "success");
    await Promise.all([loadDashboardData(), loadAdminAnnouncements()]);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

initDashboardPage();