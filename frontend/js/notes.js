requireAuth();

const PERSONAL_NOTE_API = "/api/personalnote";
const SHARED_NOTE_API = "/api/sharednote";
const SUBJECTS_API = "/api/subject";

// Update these arrays if your ReactionType or ReportStatus enums use different constant names
const REACTION_TYPES = ["LIKE", "HELPFUL", "INSIGHTFUL"];
const REPORT_STATUSES = ["PENDING", "RESOLVED", "DISMISSED"];

const currentUser = getCurrentUser();
const isAdmin = currentUser && currentUser.role === "ADMIN";
const currentUserId = currentUser ? Number(currentUser.userId) : null;

let allSubjects = [];
let myPersonalNotes = [];
let sharedNotesFeed = [];
let activeSharedNoteId = null;

if (isAdmin) {
  document.getElementById("adminModerationTabBtn").style.display = "inline-block";
}

function formatDateTime(value) {
  if (!value) return "N/A";
  const date = new Date(value);
  return isNaN(date.getTime()) ? value : date.toLocaleString();
}

// ==========================================
// 1. INITIALIZATION & TAB SWITCHING
// ==========================================
async function initNotesPage() {
  populateReportStatusFilter();
  await loadSubjectsForDropdowns();
  await Promise.all([loadPersonalNotes(), loadSharedFeed()]);
}

function switchTab(tabName) {
  document.getElementById("personalTabSection").style.display = tabName === "personal" ? "block" : "none";
  document.getElementById("sharedTabSection").style.display = tabName === "shared" ? "block" : "none";
  document.getElementById("adminTabSection").style.display = tabName === "admin" ? "block" : "none";

  document.querySelectorAll(".tab-btn").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.tab === tabName);
  });

  if (tabName === "admin" && isAdmin) {
    loadAdminReports();
    loadAdminAllSharedNotes();
  }
}

document.querySelectorAll(".tab-btn").forEach(btn => {
  btn.addEventListener("click", function () {
    switchTab(this.dataset.tab);
  });
});

async function loadSubjectsForDropdowns() {
  try {
    allSubjects = await apiRequest(SUBJECTS_API, { method: "GET" });

    const subjectOptions = allSubjects.map(s =>
      `<option value="${s.id}">${escapeHtml(s.code)} - ${escapeHtml(s.title)}</option>`
    ).join("");

    document.getElementById("personalNoteSubject").innerHTML =
      `<option value="">-- General / No Specific Subject --</option>` + subjectOptions;
    document.getElementById("personalFilterSubject").innerHTML =
      `<option value="">All Subjects</option>` + subjectOptions;

    document.getElementById("sharedNoteSubject").innerHTML =
      `<option value="">-- General / No Specific Subject --</option>` + subjectOptions;
    document.getElementById("sharedFilterSubject").innerHTML =
      `<option value="">All Subjects</option>` + subjectOptions;
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// ==========================================
// 2. PERSONAL NOTES (PRIVATE STUDY REVIEWERS)
// ==========================================
async function loadPersonalNotes() {
  const subjectId = document.getElementById("personalFilterSubject").value;
  const yearLevel = document.getElementById("personalFilterYear").value;

  const params = new URLSearchParams();
  if (subjectId) params.append("subjectId", subjectId);
  if (yearLevel) params.append("yearLevel", yearLevel);

  const query = params.toString() ? "?" + params.toString() : "";

  try {
    myPersonalNotes = await apiRequest(PERSONAL_NOTE_API + query, { method: "GET" });
    renderPersonalNotes();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

function renderPersonalNotes() {
  const container = document.getElementById("personalNotesList");
  if (myPersonalNotes.length === 0) {
    container.innerHTML = "<p class='muted-text'>No personal notes found. Create your first private reviewer above.</p>";
    return;
  }

  container.innerHTML = myPersonalNotes.map(note => `
    <div class="note-card">
      <div class="toolbar" style="margin-bottom: 8px;">
        <div>
          <strong>${escapeHtml(note.title)}</strong>
          ${note.subjectTitle ? `<span class="badge" style="margin-left: 8px;">${escapeHtml(note.subjectTitle)}</span>` : ""}
        </div>
        <span class="meta-text" style="margin-bottom: 0;">Updated: ${formatDateTime(note.updatedAt || note.createdAt)}</span>
      </div>

      <div class="note-body">${escapeHtml(note.content)}</div>

      <div class="btn-group">
        <button type="button" class="btn-small btn-success" onclick="promoteNoteToShared(${note.id})">
          Publish to Shared Feed
        </button>
        <button type="button" class="btn-small btn-outline" onclick="startEditPersonalNote(${note.id})">Edit</button>
        <button type="button" class="btn-small btn-danger" onclick="deletePersonalNote(${note.id})">Delete</button>
      </div>
    </div>
  `).join("");
}

document.getElementById("personalFilterSubject").addEventListener("change", loadPersonalNotes);
document.getElementById("personalFilterYear").addEventListener("change", loadPersonalNotes);

document.getElementById("personalNoteForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const editId = document.getElementById("editPersonalNoteId").value;
  const subjectVal = document.getElementById("personalNoteSubject").value;

  const payload = {
    subjectId: subjectVal ? Number(subjectVal) : null,
    title: document.getElementById("personalNoteTitle").value.trim(),
    content: document.getElementById("personalNoteContent").value.trim()
  };

  try {
    if (editId) {
      await apiRequest(`${PERSONAL_NOTE_API}/${editId}`, {
        method: "PUT",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Personal note updated!", "success");
    } else {
      await apiRequest(PERSONAL_NOTE_API, {
        method: "POST",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Personal note saved!", "success");
    }

    resetPersonalNoteForm();
    await loadPersonalNotes();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

function startEditPersonalNote(noteId) {
  const note = myPersonalNotes.find(n => n.id === noteId);
  if (!note) return;

  document.getElementById("editPersonalNoteId").value = note.id;
  document.getElementById("personalNoteSubject").value = note.subjectId || "";
  document.getElementById("personalNoteTitle").value = note.title || "";
  document.getElementById("personalNoteContent").value = note.content || "";
  document.getElementById("personalFormTitle").textContent = "Edit Personal Note";
  document.getElementById("cancelPersonalEdit").style.display = "inline-block";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetPersonalNoteForm() {
  document.getElementById("personalNoteForm").reset();
  document.getElementById("editPersonalNoteId").value = "";
  document.getElementById("personalFormTitle").textContent = "Create Personal Note";
  document.getElementById("cancelPersonalEdit").style.display = "none";
}

document.getElementById("cancelPersonalEdit").addEventListener("click", resetPersonalNoteForm);

async function deletePersonalNote(noteId) {
  if (!confirm("Delete this personal note?")) return;
  try {
    await apiRequest(`${PERSONAL_NOTE_API}/${noteId}`, { method: "DELETE" });
    showMessage("alertBox", "Personal note deleted.", "success");
    await loadPersonalNotes();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function promoteNoteToShared(personalNoteId) {
  if (!confirm("Publish a copy of this personal note to the Shared Notes feed for other students?")) return;
  try {
    await apiRequest(`${SHARED_NOTE_API}/promote/${personalNoteId}`, { method: "POST" });
    showMessage("alertBox", "Published to the Shared Notes feed!", "success");
    await loadSharedFeed();
    switchTab("shared");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// ==========================================
// 3. SHARED NOTES FEED (PUBLISH, EDIT, DELETE)
// ==========================================
async function loadSharedFeed() {
  const subjectId = document.getElementById("sharedFilterSubject").value;
  const yearLevel = document.getElementById("sharedFilterYear").value;

  const params = new URLSearchParams();
  if (subjectId) params.append("subjectId", subjectId);
  if (yearLevel) params.append("yearLevel", yearLevel);

  const query = params.toString() ? "?" + params.toString() : "";

  try {
    sharedNotesFeed = await apiRequest(SHARED_NOTE_API + query, { method: "GET" });
    renderSharedFeed();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

function buildReactionButtonsHtml(noteId, reactionsMap, activeReaction) {
  const counts = reactionsMap || {};
  return REACTION_TYPES.map(type => {
    const count = counts[type] || 0;
    const isActive = activeReaction === type;
    return `
      <button type="button"
        class="reaction-pill ${isActive ? "active" : ""}"
        onclick="reactToSharedNote(${noteId}, '${type}')">
        ${type} (${count})
      </button>
    `;
  }).join("");
}

function renderSharedFeed() {
  const container = document.getElementById("sharedNotesList");
  if (sharedNotesFeed.length === 0) {
    container.innerHTML = "<p class='muted-text'>No shared study notes found for this filter.</p>";
    return;
  }

  container.innerHTML = sharedNotesFeed.map(note => {
    const isOwner = currentUserId && Number(note.authorId) === currentUserId;

    return `
      <div class="note-card">
        <div class="toolbar" style="margin-bottom: 6px;">
          <div>
            <strong>${escapeHtml(note.title)}</strong>
            ${note.subjectTitle ? `<span class="badge" style="margin-left: 8px;">${escapeHtml(note.subjectTitle)}</span>` : ""}
          </div>
          <span class="meta-text" style="margin-bottom: 0;">
            By <strong>${escapeHtml(note.authorName || "Student")}</strong> &bull; ${formatDateTime(note.createdAt)}
          </span>
        </div>

        <div class="note-body">${escapeHtml(note.content)}</div>

        <div class="toolbar" style="margin-top: 12px; margin-bottom: 0;">
          <div class="btn-group" style="margin-top: 0;">
            ${buildReactionButtonsHtml(note.id, note.reactions, null)}
          </div>

          <div class="btn-group" style="margin-top: 0;">
            <button type="button" class="btn-small" onclick="openSharedNoteDetail(${note.id})">
              Discussion (${note.commentCount || 0})
            </button>
            ${isOwner ? `
              <button type="button" class="btn-small btn-outline" onclick="startEditSharedNote(${note.id})">Edit</button>
              <button type="button" class="btn-small btn-danger" onclick="deleteSharedNote(${note.id})">Delete</button>
            ` : ""}
          </div>
        </div>
      </div>
    `;
  }).join("");
}

document.getElementById("sharedFilterSubject").addEventListener("change", loadSharedFeed);
document.getElementById("sharedFilterYear").addEventListener("change", loadSharedFeed);

document.getElementById("sharedNoteForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const editId = document.getElementById("editSharedNoteId").value;
  const subjectVal = document.getElementById("sharedNoteSubject").value;

  const payload = {
    subjectId: subjectVal ? Number(subjectVal) : null,
    title: document.getElementById("sharedNoteTitle").value.trim(),
    content: document.getElementById("sharedNoteContent").value.trim()
  };

  try {
    if (editId) {
      await apiRequest(`${SHARED_NOTE_API}/${editId}`, {
        method: "PUT",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Shared note updated!", "success");
    } else {
      await apiRequest(SHARED_NOTE_API, {
        method: "POST",
        body: JSON.stringify(payload)
      });
      showMessage("alertBox", "Note published to the community feed!", "success");
    }

    resetSharedNoteForm();
    await loadSharedFeed();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

function startEditSharedNote(noteId) {
  const note = sharedNotesFeed.find(n => n.id === noteId);
  if (!note) return;

  document.getElementById("editSharedNoteId").value = note.id;
  document.getElementById("sharedNoteSubject").value = note.subjectId || "";
  document.getElementById("sharedNoteTitle").value = note.title || "";
  document.getElementById("sharedNoteContent").value = note.content || "";
  document.getElementById("sharedFormTitle").textContent = "Edit Shared Note";
  document.getElementById("cancelSharedEdit").style.display = "inline-block";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetSharedNoteForm() {
  document.getElementById("sharedNoteForm").reset();
  document.getElementById("editSharedNoteId").value = "";
  document.getElementById("sharedFormTitle").textContent = "Publish a Shared Study Note";
  document.getElementById("cancelSharedEdit").style.display = "none";
}

document.getElementById("cancelSharedEdit").addEventListener("click", resetSharedNoteForm);

async function deleteSharedNote(sharedNoteId) {
  if (!confirm("Delete this shared note?")) return;
  try {
    await apiRequest(`${SHARED_NOTE_API}/${sharedNoteId}`, { method: "DELETE" });
    showMessage("alertBox", "Shared note deleted.", "success");
    if (activeSharedNoteId === sharedNoteId) {
      closeSharedNoteDetail();
    }
    await loadSharedFeed();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// ==========================================
// 4. SHARED NOTE DETAIL, REACTIONS, COMMENTS & REPORTS
// ==========================================
async function openSharedNoteDetail(sharedNoteId) {
  try {
    const detail = await apiRequest(`${SHARED_NOTE_API}/${sharedNoteId}`, { method: "GET" });
    activeSharedNoteId = sharedNoteId;

    const note = detail.note;
    document.getElementById("detailNoteTitle").textContent = note.title;
    document.getElementById("detailNoteMeta").textContent =
      `Shared by ${note.authorName || "Student"}${note.subjectTitle ? " • " + note.subjectTitle : ""} • ${formatDateTime(note.createdAt)}`;
    document.getElementById("detailNoteContent").textContent = note.content;

    document.getElementById("detailReactionsBar").innerHTML =
      buildReactionButtonsHtml(note.id, note.reactions, detail.currentUserReaction);

    renderCommentsList(detail.comments || []);

    document.getElementById("sharedFeedContainer").style.display = "none";
    document.getElementById("sharedNoteDetailSection").style.display = "block";
    window.scrollTo({ top: 0, behavior: "smooth" });
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

function closeSharedNoteDetail() {
  activeSharedNoteId = null;
  document.getElementById("sharedNoteDetailSection").style.display = "none";
  document.getElementById("sharedFeedContainer").style.display = "block";
  document.getElementById("commentForm").reset();
  document.getElementById("reportForm").reset();
}

document.getElementById("closeDetailBtn").addEventListener("click", closeSharedNoteDetail);

async function reactToSharedNote(sharedNoteId, reactionType) {
  try {
    const summary = await apiRequest(
      `${SHARED_NOTE_API}/${sharedNoteId}/reactions?type=${encodeURIComponent(reactionType)}`,
      { method: "POST" }
    );

    if (activeSharedNoteId === sharedNoteId) {
      document.getElementById("detailReactionsBar").innerHTML =
        buildReactionButtonsHtml(sharedNoteId, summary.reactions, summary.currentUserReaction);
    }

    await loadSharedFeed();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

function renderCommentsList(comments) {
  const container = document.getElementById("commentsList");
  if (comments.length === 0) {
    container.innerHTML = "<p class='muted-text'>No comments yet. Start the discussion below!</p>";
    return;
  }

  container.innerHTML = comments.map(c => {
    const isCommentOwner = currentUserId && Number(c.authorId) === currentUserId;
    return `
      <div class="comment-box" id="comment_box_${c.id}">
        <div class="toolbar" style="margin-bottom: 4px;">
          <strong>${escapeHtml(c.authorName || "Student")}</strong>
          <span class="meta-text" style="margin-bottom: 0;">${formatDateTime(c.createdAt)}</span>
        </div>

        <p id="comment_text_${c.id}" style="font-size: 14px; white-space: pre-wrap;">${escapeHtml(c.content)}</p>

        ${isCommentOwner ? `
          <div class="btn-group" style="margin-top: 6px;">
            <button type="button" class="btn-small btn-outline" onclick="editCommentPrompt(${c.id})">Edit</button>
            <button type="button" class="btn-small btn-danger" onclick="deleteComment(${c.id})">Delete</button>
          </div>
        ` : ""}
      </div>
    `;
  }).join("");
}

document.getElementById("commentForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  if (!activeSharedNoteId) return;

  const content = document.getElementById("commentContent").value.trim();
  if (!content) return;

  try {
    await apiRequest(`${SHARED_NOTE_API}/${activeSharedNoteId}/comments`, {
      method: "POST",
      body: JSON.stringify({ content: content })
    });
    document.getElementById("commentForm").reset();
    showMessage("alertBox", "Comment posted!", "success");
    await openSharedNoteDetail(activeSharedNoteId);
    await loadSharedFeed();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

async function editCommentPrompt(commentId) {
  const currentEl = document.getElementById(`comment_text_${commentId}`);
  const currentText = currentEl ? currentEl.textContent : "";
  const updated = prompt("Edit your comment:", currentText);

  if (updated === null || updated.trim() === "") return;

  try {
    await apiRequest(`${SHARED_NOTE_API}/comments/${commentId}`, {
      method: "PUT",
      body: JSON.stringify({ content: updated.trim() })
    });
    showMessage("alertBox", "Comment updated!", "success");
    if (activeSharedNoteId) {
      await openSharedNoteDetail(activeSharedNoteId);
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function deleteComment(commentId) {
  if (!confirm("Delete this comment?")) return;
  try {
    await apiRequest(`${SHARED_NOTE_API}/comments/${commentId}`, { method: "DELETE" });
    showMessage("alertBox", "Comment deleted.", "success");
    if (activeSharedNoteId) {
      await openSharedNoteDetail(activeSharedNoteId);
      await loadSharedFeed();
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

document.getElementById("reportForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  if (!activeSharedNoteId) return;

  const reason = document.getElementById("reportReason").value.trim();
  if (!reason) return;

  try {
    await apiRequest(`${SHARED_NOTE_API}/${activeSharedNoteId}/reports`, {
      method: "POST",
      body: JSON.stringify({ reason: reason })
    });
    document.getElementById("reportForm").reset();
    showMessage("alertBox", "Report submitted to administrators for review.", "success");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

// ==========================================
// 5. ADMIN MODERATION (REPORTS & VISIBILITY)
// ==========================================
function populateReportStatusFilter() {
  const select = document.getElementById("adminReportStatusFilter");
  if (!select) return;
  select.innerHTML = `<option value="">All Report Statuses</option>` +
    REPORT_STATUSES.map(st => `<option value="${st}">${st}</option>`).join("");
}

const adminReportStatusFilter = document.getElementById("adminReportStatusFilter");
if (adminReportStatusFilter) {
  adminReportStatusFilter.addEventListener("change", loadAdminReports);
}

async function loadAdminReports() {
  if (!isAdmin) return;
  const status = document.getElementById("adminReportStatusFilter").value;
  const query = status ? `?status=${encodeURIComponent(status)}` : "";

  try {
    const reports = await apiRequest(`${SHARED_NOTE_API}/admin/reports${query}`, { method: "GET" });
    const container = document.getElementById("adminReportsList");

    if (reports.length === 0) {
      container.innerHTML = "<p class='muted-text'>No reports found for this filter.</p>";
      return;
    }

    container.innerHTML = reports.map(r => `
      <div class="note-card">
        <div class="toolbar" style="margin-bottom: 6px;">
          <div>
            <strong>Note: ${escapeHtml(r.sharedNoteTitle || "Shared Note #" + r.sharedNoteId)}</strong>
            <span class="badge" style="margin-left: 8px;">${escapeHtml(r.status)}</span>
          </div>
          <span class="meta-text" style="margin-bottom: 0;">
            Reported by ${escapeHtml(r.reporterName || "Student")} &bull; ${formatDateTime(r.createdAt)}
          </span>
        </div>

        <p class="meta-text"><strong>Reason:</strong> ${escapeHtml(r.reason)}</p>
        ${r.moderatorNotes ? `<p class="meta-text"><strong>Previous Moderator Notes:</strong> ${escapeHtml(r.moderatorNotes)}</p>` : ""}

        <div class="toolbar" style="margin-top: 10px; margin-bottom: 0;">
          <select id="mod_status_${r.id}" style="min-width: 150px;">
            ${REPORT_STATUSES.map(st =>
              `<option value="${st}" ${r.status === st ? "selected" : ""}>${st}</option>`
            ).join("")}
          </select>

          <input type="text" id="mod_notes_${r.id}" style="flex: 1;"
            placeholder="Moderator decision notes..."
            value="${escapeHtml(r.moderatorNotes || "")}">

          <button type="button" class="btn-small" onclick="submitReportModeration(${r.id})">Save Decision</button>
          <button type="button" class="btn-small btn-danger" onclick="setNoteVisibility(${r.sharedNoteId}, true)">Hide Note</button>
        </div>
      </div>
    `).join("");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function submitReportModeration(reportId) {
  const status = document.getElementById(`mod_status_${reportId}`).value;
  const moderatorNotes = document.getElementById(`mod_notes_${reportId}`).value.trim();

  try {
    await apiRequest(`${SHARED_NOTE_API}/admin/reports/${reportId}`, {
      method: "PUT",
      body: JSON.stringify({ status: status, moderatorNotes: moderatorNotes })
    });
    showMessage("alertBox", "Report moderation saved!", "success");
    await loadAdminReports();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function loadAdminAllSharedNotes() {
  if (!isAdmin) return;
  try {
    const notes = await apiRequest(`${SHARED_NOTE_API}/admin`, { method: "GET" });
    const container = document.getElementById("adminAllNotesList");

    if (notes.length === 0) {
      container.innerHTML = "<p class='muted-text'>No shared notes exist yet.</p>";
      return;
    }

    container.innerHTML = notes.map(n => `
      <div class="material-item">
        <div>
          <strong>${escapeHtml(n.title)}</strong>
          <span class="badge" style="margin-left: 8px;">By ${escapeHtml(n.authorName || "Student")}</span>
          <div class="meta-text" style="margin-top: 4px; margin-bottom: 0;">
            ${n.subjectTitle ? escapeHtml(n.subjectTitle) + " • " : ""}${formatDateTime(n.createdAt)}
          </div>
        </div>

        <div class="btn-group" style="margin-top: 0;">
          <button type="button" class="btn-small btn-outline" onclick="setNoteVisibility(${n.id}, false)">Unhide</button>
          <button type="button" class="btn-small btn-danger" onclick="setNoteVisibility(${n.id}, true)">Hide Note</button>
        </div>
      </div>
    `).join("");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function setNoteVisibility(sharedNoteId, hidden) {
  try {
    await apiRequest(`${SHARED_NOTE_API}/admin/${sharedNoteId}/visibility?hidden=${hidden}`, {
      method: "PATCH"
    });
    showMessage("alertBox", hidden ? "Shared note hidden from feed." : "Shared note restored to feed.", "success");
    await Promise.all([loadSharedFeed(), loadAdminAllSharedNotes()]);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

initNotesPage();