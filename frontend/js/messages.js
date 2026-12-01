requireAuth();

const MESSAGE_API = "/api/message";
const NOTIFICATION_API = "/api/notification";

const currentUser = getCurrentUser();
const isAdmin = currentUser && currentUser.role === "ADMIN";
const isStudent = currentUser && currentUser.role === "STUDENT";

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
const sendMessageForm = document.getElementById("sendMessageForm");
if (sendMessageForm) {
  sendMessageForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const studentId = Number(document.getElementById("recipientStudentId").value);
    const content = document.getElementById("messageContentInput").value.trim();

    if (!studentId || !content) return;

    try {
      await apiRequest(MESSAGE_API, {
        method: "POST",
        body: JSON.stringify({ studentId: studentId, content: content })
      });

      showMessage("alertBox", "Message sent to student #" + studentId + "!", "success");
      document.getElementById("messageContentInput").value = "";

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
    const studentId = Number(document.getElementById("historyStudentId").value);
    if (studentId) {
      await loadSentMessagesForStudent(studentId);
    }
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