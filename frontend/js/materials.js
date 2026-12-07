requireAuth();

const SUBJECTS_API = "/api/subject";
const MATERIALS_API = "/api/material";
const BOOKMARKS_API = "/api/bookmark";
const PROGRESS_API = "/api/progress";

const currentUser = getCurrentUser();
const isAdmin = currentUser && currentUser.role === "ADMIN";
const isTeacher = currentUser && currentUser.role === "TEACHER";

let allSubjects = [];
let currentSubjectMaterials = [];
let bookmarkedMaterialIds = new Set();
let completedMaterialIds = new Set();
let activeSubject = null;

if (isAdmin) {
  document.getElementById("adminPanel").style.display = "block";
}
if (isTeacher) {
  document.querySelectorAll("[data-student-only]").forEach(link => {
    link.style.display = "none";
  });
}

async function initMaterialsPage() {
  if (isTeacher) {
    document.getElementById("teacherMaterialsPanel").style.display = "block";
    document.getElementById("bookmarksCard").style.display = "none";
    document.getElementById("subjectsCard").style.display = "none";
    await loadSubjects();
    await loadTeacherSubmissions();
    return;
  }

  await Promise.all([loadBookmarks(), loadRecentProgress()]);
  await loadSubjects();
}

// 1. Load Bookmarks (GET /api/bookmark)
async function loadBookmarks() {
  try {
    const bookmarks = await apiRequest(BOOKMARKS_API, { method: "GET" });
    bookmarkedMaterialIds = new Set(bookmarks.map(b => b.materialId));

    const container = document.getElementById("bookmarksList");
    if (bookmarks.length === 0) {
      container.innerHTML = "<p class='muted-text'>No bookmarked lessons yet.</p>";
      return;
    }

    container.innerHTML = bookmarks.map(b => `
      <div class="material-item">
        <div>
          <strong>${escapeHtml(b.materialTitle)}</strong>
          <span class="badge" style="margin-left: 8px;">${escapeHtml(b.subjectTitle)}</span>
        </div>
        <div class="btn-group" style="margin-top: 0;">
          <a href="reader.html?id=${b.materialId}" class="btn-primary btn-small">Open</a>
          <button type="button" class="btn-small btn-danger" onclick="toggleBookmark(${b.materialId})">Remove</button>
        </div>
      </div>
    `).join("");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// 2. Load Recent Progress (GET /api/progress/recent)
async function loadRecentProgress() {
  try {
    const progressList = await apiRequest(PROGRESS_API + "/recent", { method: "GET" });
    completedMaterialIds = new Set(
      progressList.filter(p => p.completed).map(p => p.materialId)
    );
  } catch (error) {
    // Ignore if the student has not opened any lessons yet
  }
}

// 3. Load Accessible Subjects (GET /api/subject)
async function loadSubjects() {
  try {
    allSubjects = await apiRequest(SUBJECTS_API, { method: "GET" });
    renderSubjects();
    populateSubjectDropdown();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

function renderSubjects() {
  const filter = document.getElementById("yearFilter").value;
  const filtered = filter === "ALL"
    ? allSubjects
    : allSubjects.filter(s => s.yearLevel === filter);

  const grid = document.getElementById("subjectsGrid");
  if (filtered.length === 0) {
    grid.innerHTML = "<p class='muted-text'>No subjects found for this filter.</p>";
    return;
  }

  grid.innerHTML = filtered.map(subject => `
    <div class="subject-card">
      <div>
        <span class="badge">${escapeHtml(subject.code)}</span>
        <span class="badge" style="margin-left: 4px;">${formatYearLevel(subject.yearLevel)}</span>
        <h3>${escapeHtml(subject.title)}</h3>
        <p>${escapeHtml(subject.description || "No description provided.")}</p>
      </div>
      <div>
        <p class="meta-text"><strong>Materials:</strong> ${subject.materialCount}</p>
        <div class="btn-group">
          <button type="button" class="btn-small" onclick="openSubjectMaterials(${subject.id})">View Materials</button>
          ${isAdmin ? `
            <button type="button" class="btn-small btn-outline" onclick="startEditSubject(${subject.id})">Edit</button>
            <button type="button" class="btn-small btn-danger" onclick="deleteSubject(${subject.id})">Delete</button>
          ` : ""}
        </div>
      </div>
    </div>
  `).join("");
}

document.getElementById("yearFilter").addEventListener("change", renderSubjects);

function populateSubjectDropdown() {
  const options = allSubjects.map(s =>
    `<option value="${s.id}">${escapeHtml(s.code)} - ${escapeHtml(s.title)}</option>`
  ).join("");
  const adminSelect = document.getElementById("materialSubjectId");
  const teacherSelect = document.getElementById("teacherMaterialSubjectId");
  if (adminSelect) adminSelect.innerHTML = options;
  if (teacherSelect) {
    teacherSelect.innerHTML = options || "<option value=''>No subjects available</option>";
    teacherSelect.disabled = allSubjects.length === 0;
    document.querySelector("#teacherMaterialForm button[type='submit']").disabled = allSubjects.length === 0;
  }
}

async function loadTeacherSubmissions() {
  const container = document.getElementById("teacherMaterialSubmissions");
  container.textContent = "Loading submissions...";
  try {
    const submissions = await apiRequest("/api/teacher/materials", { method: "GET" });
    if (!submissions || submissions.length === 0) {
      container.innerHTML = "<p class='muted-text'>You have not submitted any materials yet.</p>";
      return;
    }

    container.innerHTML = submissions.map(material => {
      const subject = allSubjects.find(item => item.id === material.subjectId);
      return `
        <div class="material-item">
          <div>
            <strong>${escapeHtml(material.title)}</strong>
            <span class="badge ${material.approved ? "badge-done" : ""}" style="margin-left: 8px;">
              ${material.approved ? "Approved" : "Pending admin approval"}
            </span>
            <div class="meta-text" style="margin: 4px 0 0;">
              ${subject ? escapeHtml(subject.code + " - " + subject.title) : `Subject #${material.subjectId}`}
              ${material.createdAt ? ` &bull; Submitted ${new Date(material.createdAt).toLocaleDateString()}` : ""}
            </div>
          </div>
        </div>
      `;
    }).join("");
  } catch (error) {
    container.innerHTML = "";
    showMessage("alertBox", error.message, "error");
  }
}

// 4. Load Materials for a Selected Subject (GET /api/material/subject/{subjectId})
async function openSubjectMaterials(subjectId) {
  activeSubject = allSubjects.find(s => s.id === subjectId);
  if (!activeSubject) return;

  try {
    currentSubjectMaterials = await apiRequest(MATERIALS_API + "/subject/" + subjectId, { method: "GET" });
    document.getElementById("selectedSubjectHeading").textContent =
      activeSubject.code + ": " + activeSubject.title;
    document.getElementById("selectedSubjectDesc").textContent =
      activeSubject.description || "";
    document.getElementById("materialsSection").style.display = "block";

    const list = document.getElementById("materialsList");
    if (currentSubjectMaterials.length === 0) {
      list.innerHTML = "<p class='muted-text'>No learning materials uploaded for this subject yet.</p>";
    } else {
      list.innerHTML = currentSubjectMaterials.map(m => {
        const isCompleted = completedMaterialIds.has(m.id);
        const isBookmarked = bookmarkedMaterialIds.has(m.id);

        return `
          <div class="material-item">
            <div>
              <strong>#${m.orderIndex} - ${escapeHtml(m.title)}</strong>
              ${isCompleted ? `<span class="badge badge-done" style="margin-left: 8px;">&#10003; Completed</span>` : ""}
              <div class="meta-text" style="margin-top: 4px;">
                ${m.allowDownload ? "Downloadable Resource" : "View Only"}
              </div>
            </div>

            <div class="btn-group" style="margin-top: 0;">
              <a href="reader.html?id=${m.id}" class="btn-primary btn-small">Read / Open</a>
              <button type="button" class="btn-small btn-outline" onclick="toggleBookmark(${m.id})">
                ${isBookmarked ? "Bookmarked" : "+ Bookmark"}
              </button>
              ${isAdmin ? `
                <button type="button" class="btn-small btn-outline" onclick="startEditMaterial(${m.id})">Edit</button>
                <button type="button" class="btn-small btn-danger" onclick="deleteMaterial(${m.id})">Delete</button>
              ` : ""}
            </div>
          </div>
        `;
      }).join("");
    }

    document.getElementById("materialsSection").scrollIntoView({ behavior: "smooth" });
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

document.getElementById("closeMaterialsBtn").addEventListener("click", function () {
  document.getElementById("materialsSection").style.display = "none";
  activeSubject = null;
});

// 5. Toggle Bookmark (POST or DELETE /api/bookmark/material/{materialId})
async function toggleBookmark(materialId) {
  try {
    if (bookmarkedMaterialIds.has(materialId)) {
      await apiRequest(BOOKMARKS_API + "/material/" + materialId, { method: "DELETE" });
      showMessage("alertBox", "Bookmark removed.", "success");
    } else {
      await apiRequest(BOOKMARKS_API + "/material/" + materialId, { method: "POST" });
      showMessage("alertBox", "Lesson bookmarked!", "success");
    }
    await loadBookmarks();
    if (activeSubject) {
      await openSubjectMaterials(activeSubject.id);
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// 6. ADMIN: Create / Update / Delete Subject
document.getElementById("subjectForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const editId = document.getElementById("editSubjectId").value;
  const payload = {
    code: document.getElementById("subjectCode").value.trim(),
    title: document.getElementById("subjectTitle").value.trim(),
    description: document.getElementById("subjectDesc").value.trim(),
    yearLevel: document.getElementById("subjectYear").value
  };

  try {
    if (editId) {
      await apiRequest(SUBJECTS_API + "/" + editId, {
        method: "PUT",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Subject updated!", "success");
    } else {
      await apiRequest(SUBJECTS_API, {
        method: "POST",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Subject created!", "success");
    }
    resetSubjectForm();
    await loadSubjects();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

function startEditSubject(subjectId) {
  const s = allSubjects.find(item => item.id === subjectId);
  if (!s) return;
  document.getElementById("editSubjectId").value = s.id;
  document.getElementById("subjectCode").value = s.code;
  document.getElementById("subjectTitle").value = s.title;
  document.getElementById("subjectDesc").value = s.description || "";
  document.getElementById("subjectYear").value = s.yearLevel;
  document.getElementById("subjectFormTitle").textContent = "Admin: Edit Subject (" + s.code + ")";
  document.getElementById("cancelSubjectEdit").style.display = "inline-block";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetSubjectForm() {
  document.getElementById("subjectForm").reset();
  document.getElementById("editSubjectId").value = "";
  document.getElementById("subjectFormTitle").textContent = "Admin: Add New Subject";
  document.getElementById("cancelSubjectEdit").style.display = "none";
}

document.getElementById("cancelSubjectEdit").addEventListener("click", resetSubjectForm);

async function deleteSubject(subjectId) {
  if (!confirm("Delete this subject and its materials?")) return;
  try {
    await apiRequest(SUBJECTS_API + "/" + subjectId, { method: "DELETE" });
    showMessage("alertBox", "Subject deleted.", "success");
    if (activeSubject && activeSubject.id === subjectId) {
      document.getElementById("materialsSection").style.display = "none";
    }
    await loadSubjects();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// 7. ADMIN: Create / Update / Delete Learning Material
document.getElementById("materialForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const editId = document.getElementById("editMaterialId").value;
  const payload = {
    subjectId: Number(document.getElementById("materialSubjectId").value),
    title: document.getElementById("materialTitle").value.trim(),
    orderIndex: Number(document.getElementById("materialOrder").value),
    fileUrl: document.getElementById("materialFileUrl").value.trim(),
    contentBody: document.getElementById("materialContent").value,
    allowDownload: document.getElementById("materialAllowDownload").checked
  };

  try {
    if (editId) {
      await apiRequest(MATERIALS_API + "/" + editId, {
        method: "PUT",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Material updated!", "success");
    } else {
      await apiRequest(MATERIALS_API, {
        method: "POST",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Material added!", "success");
    }
    resetMaterialForm();
    await loadSubjects();
    if (activeSubject) {
      await openSubjectMaterials(activeSubject.id);
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

function startEditMaterial(materialId) {
  const material = currentSubjectMaterials.find(m => m.id === materialId);
  if (!material) return;
  document.getElementById("editMaterialId").value = material.id;
  document.getElementById("materialSubjectId").value = material.subjectId;
  document.getElementById("materialTitle").value = material.title || "";
  document.getElementById("materialOrder").value = material.orderIndex;
  document.getElementById("materialFileUrl").value = material.fileUrl || "";
  document.getElementById("materialContent").value = material.contentBody || "";
  document.getElementById("materialAllowDownload").checked = Boolean(material.allowDownload);
  document.getElementById("materialFormTitle").textContent = "Admin: Edit Material";
  document.getElementById("cancelMaterialEdit").style.display = "inline-block";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetMaterialForm() {
  document.getElementById("materialForm").reset();
  document.getElementById("editMaterialId").value = "";
  document.getElementById("materialFormTitle").textContent = "Admin: Add Learning Material";
  document.getElementById("cancelMaterialEdit").style.display = "none";
}

document.getElementById("cancelMaterialEdit").addEventListener("click", resetMaterialForm);

document.getElementById("teacherMaterialForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const payload = {
    subjectId: Number(document.getElementById("teacherMaterialSubjectId").value),
    title: document.getElementById("teacherMaterialTitle").value.trim(),
    orderIndex: Number(document.getElementById("teacherMaterialOrder").value),
    fileUrl: document.getElementById("teacherMaterialFileUrl").value.trim(),
    contentBody: document.getElementById("teacherMaterialContent").value.trim(),
    allowDownload: document.getElementById("teacherMaterialAllowDownload").checked
  };
  try {
    await apiRequest("/api/teacher/materials", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    this.reset();
    document.getElementById("teacherMaterialOrder").value = "1";
    showMessage("alertBox", "Material submitted. It will be available to students after admin approval.", "success");
    await loadTeacherSubmissions();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

async function deleteMaterial(materialId) {
  if (!confirm("Delete this learning material?")) return;
  try {
    await apiRequest(MATERIALS_API + "/" + materialId, { method: "DELETE" });
    showMessage("alertBox", "Material deleted.", "success");
    await loadSubjects();
    if (activeSubject) {
      await openSubjectMaterials(activeSubject.id);
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

initMaterialsPage();