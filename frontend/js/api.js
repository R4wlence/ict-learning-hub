function saveSession(authResponse) {
  localStorage.setItem("accessToken", authResponse.accessToken);
  localStorage.setItem("currentUser", JSON.stringify({
    userId: authResponse.userId,
    fullName: authResponse.fullName,
    studentId: authResponse.studentId,
    email: authResponse.email,
    yearLevel: authResponse.yearLevel,
    role: authResponse.role,
    profilePictureUrl: authResponse.profilePictureUrl
  }));
}

function getToken() {
  return localStorage.getItem("accessToken");
}

function getCurrentUser() {
  const raw = localStorage.getItem("currentUser");
  return raw ? JSON.parse(raw) : null;
}

function clearSession() {
  localStorage.removeItem("accessToken");
  localStorage.removeItem("currentUser");
}

// Protect private pages (redirects to landing page if not logged in)
function requireAuth() {
  if (!getToken()) {
    window.location.href = "/index.html";
  }
}

// Redirect already-logged-in users away from public auth pages
function redirectIfLoggedIn() {
  if (getToken()) {
    window.location.href = "/pages/profile.html";
  }
}

function formatYearLevel(yearLevel) {
  if (yearLevel === "FIRST_YEAR") return "1st Year Undergraduate";
  if (yearLevel === "SECOND_YEAR") return "2nd Year Undergraduate";
  if (yearLevel === "THIRD_YEAR") return "3rd Year Undergraduate";
  return yearLevel || "N/A";
}

function escapeHtml(value) {
  const entities = {
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;"
  };

  return String(value == null ? "" : value).replace(/[&<>"']/g, character => entities[character]);
}

function showMessage(elementId, message, type) {
  const box = document.getElementById(elementId);
  if (!box) return;
  box.className = "alert " + type;
  box.textContent = message;
}

async function apiRequest(endpoint, options = {}) {
  const isFormData = typeof FormData !== "undefined" && options.body instanceof FormData;
  const headers = {
    ...(isFormData ? {} : { "Content-Type": "application/json" }),
    ...(options.headers || {})
  };

  const token = getToken();
  if (token) {
    headers["Authorization"] = "Bearer " + token;
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers: headers
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    let errorMessage = "Request failed (" + response.status + ")";
    if (data && data.message) {
      errorMessage = Array.isArray(data.message)
        ? data.message.join(" | ")
        : data.message;
    }

    if (response.status === 401 && errorMessage !== "Invalid Year Level" && !endpoint.includes("/login")) {
      clearSession();
      window.location.href = "/index.html";
    }

    throw new Error(errorMessage);
  }

  return data;
}

// Shared login function used by both index.js and login.js
async function loginUser(email, password, alertBoxId, endpoint = "/api/auth/login") {
  try {
    const authResponse = await apiRequest(endpoint, {
      method: "POST",
      body: JSON.stringify({ email: email, password: password })
    });

    saveSession(authResponse);
    window.location.href = authResponse.role === "TEACHER"
      ? "/pages/dashboard.html"
      : "/pages/profile.html";
  } catch (error) {
    const message = endpoint === "/api/auth/teacher/login" && error.message === "Account is not verified"
      ? "Your teacher account is awaiting administrator approval."
      : error.message;
    showMessage(alertBoxId, message, "error");
  }
}

async function logoutUser() {
  try {
    await apiRequest("/api/auth/logout", { method: "POST" });
  } catch (err) {
    // Ignore errors if token already expired
  } finally {
    clearSession();
    window.location.href = "/index.html";
  }
}

// Automatically attach logout handler on any page with #logoutBtn
const logoutBtn = document.getElementById("logoutBtn");
if (logoutBtn) {
  logoutBtn.addEventListener("click", logoutUser);
}