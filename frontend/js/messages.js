requireAuth();

const MESSAGE_API = "/api/message";
const NOTIFICATION_API = "/api/notification";

const currentUser = getCurrentUser();
const isAdmin = currentUser && currentUser.role === "ADMIN";
const isStudent = currentUser && currentUser.role === "STUDENT";
const ADMIN_STUDENTS_API = "/api/admin/students";

let recipientStudentMatches = [];
let historyStudentMatches = [];
let recipientSearchTimer;
let historySearchTimer;

function formatDateTime(value) {
  if (!value) return "N/A";
  const date = new Date(value);
  return isNaN(date.getTime()) ? value : date.toLocaleString();
}

function formatNotificationType(type) {
  if (type === "NEW_MESSAGE") return "New Message";
  if (type === "NEW_ANNOUNCEMENT") return "Announcement";
  if (type === "NEW_MATERIAL") return "New Material";
  return type || "Notification";
}

// ==========================================
// 1. INITIALIZATION (ROLE-BASED VIEWS)
// ==========================================
async function initMessagesPage() {
  if (isAdmin) {
    document.getElementById("adminMessagePanel").style.display = "block";
  }

  if (isStudent) {
    document.getElementById("studentInboxPanel").style.display = "block";
    await Promise.all([loadStudentInbox(), loadInboxUnreadCount()]);
  }

  await Promise.all([loadNotifications(), loadNotificationUnreadCount()]);
}

// ==========================================
// 2. ADMIN: SEND MESSAGE & VIEW SENT HISTORY
// ==========================================
function studentSearchLabel(student) {
  return `${student.fullName} (${student.studentId || "No student ID"})`;
}

async function searchStudents(query) {
  if (!query || query.trim().length < 2) return [];
  return apiRequest(`${ADMIN_STUDENTS_API}/search?query=${encodeURIComponent(query.trim())}`, {
    method: "GET"
  });
}

function populateStudentSuggestions(query, datalistId, hiddenInputId, statusId, matchStoreName) {
  const datalist = document.getElementById(datalistId);
  const hiddenInput = document.getElementById(hiddenInputId);
  hiddenInput.value = "";

  if (statusId) document.getElementById(statusId).textContent = "";

  if (!query || query.trim().length < 2) {
    datalist.innerHTML = "";
    if (matchStoreName === "recipient") recipientStudentMatches = [];
    if (matchStoreName === "history") historyStudentMatches = [];
    return;
  }

  searchStudents(query).then(students => {
    const matches = students || [];
    if (matchStoreName === "recipient") recipientStudentMatches = matches;
    if (matchStoreName === "history") historyStudentMatches = matches;

    datalist.innerHTML = matches.map(student =>
      `<option value="${escapeHtml(studentSearchLabel(student))}"></option>`
    ).join("");

    if (statusId) {
      document.getElementById(statusId).textContent =
        matches.length === 0 ? "No verified students found." : `${matches.length} match(es)`;
    }
  }).catch(error => showMessage("alertBox", error.message, "error"));
}

async function resolveSelectedStudent(searchInputId, hiddenInputId, matches) {
  const searchInput = document.getElementById(searchInputId);
  const hiddenInput = document.getElementById(hiddenInputId);
  const query = searchInput.value.trim();
  if (!query) return null;

  let selected = matches.find(student => studentSearchLabel(student) === query);
  if (!selected) {
    selected = matches.find(student =>
      (student.fullName || "").toLowerCase() === query.toLowerCase()
      || (student.studentId || "").toLowerCase() === query.toLowerCase()
    );
  }

  if (!selected) {
    const found = await searchStudents(query);
    if (found && found.length === 1) selected = found[0];
  }

  if (!selected) return null;
  hiddenInput.value = String(selected.userId);
  searchInput.value = studentSearchLabel(selected);
  return selected;
}

document.getElementById("recipientStudentSearch").addEventListener("input", function () {
  clearTimeout(recipientSearchTimer);
  const query = this.value;
  recipientSearchTimer = setTimeout(() => populateStudentSuggestions(
    query, "recipientStudentOptions", "recipientStudentId",
    "recipientStudentStatus", "recipient"
  ), 250);
});

document.getElementById("historyStudentSearch").addEventListener("input", function () {
  clearTimeout(historySearchTimer);
  const query = this.value;
  historySearchTimer = setTimeout(() => populateStudentSuggestions(
    query, "historyStudentOptions", "historyStudentId", null, "history"
  ), 250);
});

const sendMessageForm = document.getElementById("sendMessageForm");
if (sendMessageForm) {
  sendMessageForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const selectedStudent = await resolveSelectedStudent(
      "recipientStudentSearch",
      "recipientStudentId",
      recipientStudentMatches
    );
    if (!selectedStudent) {
      showMessage("alertBox", "Select a verified student from the search results.", "error");
      return;
    }

    const studentId = selectedStudent.userId;
    const content = document.getElementById("messageContentInput").value.trim();

    if (!content) return;

    try {
      await apiRequest(MESSAGE_API, {
        method: "POST",
        body: JSON.stringify({ studentId: studentId, content: content })
      });

      showMessage("alertBox", "Message sent to " + selectedStudent.fullName + ".", "success");
      document.getElementById("messageContentInput").value = "";
      document.getElementById("recipientStudentSearch").value = "";
      document.getElementById("recipientStudentId").value = "";
      recipientStudentMatches = [];
      document.getElementById("recipientStudentOptions").innerHTML = "";

      // Automatically refresh sent history if viewing that same student
      const historyInput = document.getElementById("historyStudentId");
      if (historyInput && Number(historyInput.value) === studentId) {
        await loadSentMessagesForStudent(studentId);
      }
    } catch (error) {
      showMessage("alertBox", error.message, "error");
    }
  });
}

const sentHistoryForm = document.getElementById("sentHistoryForm");
if (sentHistoryForm) {
  sentHistoryForm.addEventListener("submit", async function (event) {
    event.preventDefault();
    const selectedStudent = await resolveSelectedStudent(
      "historyStudentSearch",
      "historyStudentId",
      historyStudentMatches
    );
    if (!selectedStudent) {
      showMessage("alertBox", "Select a verified student from the search results.", "error");
      return;
    }
    await loadSentMessagesForStudent(selectedStudent.userId);
  });
}

async function loadSentMessagesForStudent(studentId) {
  const container = document.getElementById("sentHistoryList");
  container.innerHTML = "<p class='muted-text'>Loading sent messages...</p>";

  try {
    const messages = await apiRequest(`${MESSAGE_API}/student/${studentId}`, { method: "GET" });

    if (!messages || messages.length === 0) {
      container.innerHTML = `<p class='muted-text'>No messages sent to student #${studentId} yet.</p>`;
      return;
    }

    container.innerHTML = messages.map(msg => `
      <div class="message-card">
        <div class="toolbar" style="margin-bottom: 6px;">
          <div>
            <strong>To: ${escapeHtml(msg.recipientName || "Student #" + msg.recipientId)}</strong>
            <span class="badge ${msg.read ? "badge-done" : ""}" style="margin-left: 8px;">
              ${msg.read ? "Read by Student" : "Unread"}
            </span>
          </div>
          <span class="meta-text" style="margin-bottom: 0;">${formatDateTime(msg.sentAt)}</span>
        </div>

        <p class="message-body">${escapeHtml(msg.content)}</p>
      </div>
    `).join("");
  } catch (error) {
    container.innerHTML = "";
    showMessage("alertBox", error.message, "error");
  }
}

// ==========================================
// 3. STUDENT: INBOX & MARK MESSAGE AS READ
// ==========================================
async function loadInboxUnreadCount() {
  try {
    const count = await apiRequest(`${MESSAGE_API}/unread-count`, { method: "GET" });
    document.getElementById("inboxUnreadBadge").textContent = `${count || 0} Unread`;
  } catch (error) {
    // Ignore badge count errors
  }
}

async function loadStudentInbox() {
  const container = document.getElementById("inboxList");
  try {
    const messages = await apiRequest(`${MESSAGE_API}/inbox`, { method: "GET" });

    if (!messages || messages.length === 0) {
      container.innerHTML = "<p class='muted-text'>Your inbox is empty. Messages from your instructors or admins will appear here.</p>";
      return;
    }

    container.innerHTML = messages.map(msg => `
      <div class="message-card ${msg.read ? "" : "item-unread"}">
        <div class="toolbar" style="margin-bottom: 6px;">
          <div>
            <strong>From: ${escapeHtml(msg.senderName || "Administrator")}</strong>
            <span class="badge ${msg.read ? "badge-done" : "badge-unread"}" style="margin-left: 8px;">
              ${msg.read ? "Read" : "New / Unread"}
            </span>
          </div>
          <span class="meta-text" style="margin-bottom: 0;">${formatDateTime(msg.sentAt)}</span>
        </div>

        <p class="message-body">${escapeHtml(msg.content)}</p>

        ${!msg.read ? `
          <div class="btn-group">
            <button type="button" class="btn-small btn-outline" onclick="markMessageRead(${msg.id})">
              Mark as Read
            </button>
          </div>
        ` : ""}
      </div>
    `).join("");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function markMessageRead(messageId) {
  try {
    await apiRequest(`${MESSAGE_API}/${messageId}/read`, { method: "PUT" });
    await Promise.all([loadStudentInbox(), loadInboxUnreadCount()]);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// ==========================================
// 4. NOTIFICATIONS (ALL AUTHENTICATED USERS)
// ==========================================
async function loadNotificationUnreadCount() {
  try {
    const count = await apiRequest(`${NOTIFICATION_API}/unread-count`, { method: "GET" });
    document.getElementById("notifUnreadBadge").textContent = `${count || 0} Unread`;
  } catch (error) {
    // Ignore badge count errors
  }
}

async function loadNotifications() {
  const container = document.getElementById("notificationsList");
  try {
    const notifications = await apiRequest(NOTIFICATION_API, { method: "GET" });

    if (!notifications || notifications.length === 0) {
      container.innerHTML = "<p class='muted-text'>No notifications yet.</p>";
      return;
    }

    container.innerHTML = notifications.map(notif => `
      <div class="message-card ${notif.read ? "" : "item-unread"}">
        <div class="toolbar" style="margin-bottom: 6px;">
          <div>
            <span class="badge">${formatNotificationType(notif.type)}</span>
            <strong style="margin-left: 6px;">${escapeHtml(notif.title)}</strong>
            ${!notif.read ? `<span class="badge badge-unread" style="margin-left: 6px;">Unread</span>` : ""}
          </div>
          <span class="meta-text" style="margin-bottom: 0;">${formatDateTime(notif.createdAt)}</span>
        </div>

        <p style="font-size: 14px; margin-top: 4px;">${escapeHtml(notif.message)}</p>

        ${!notif.read ? `
          <div class="btn-group">
            <button type="button" class="btn-small btn-outline" onclick="markNotificationRead(${notif.id})">
              Mark as Read
            </button>
          </div>
        ` : ""}
      </div>
    `).join("");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function markNotificationRead(notificationId) {
  try {
    await apiRequest(`${NOTIFICATION_API}/${notificationId}/read`, { method: "PUT" });
    await Promise.all([loadNotifications(), loadNotificationUnreadCount()]);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

document.getElementById("markAllNotifReadBtn").addEventListener("click", async function () {
  try {
    await apiRequest(`${NOTIFICATION_API}/read-all`, { method: "PUT" });
    showMessage("alertBox", "All notifications marked as read.", "success");
    await Promise.all([loadNotifications(), loadNotificationUnreadCount()]);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

initMessagesPage();