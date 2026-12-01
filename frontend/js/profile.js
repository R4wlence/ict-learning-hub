requireAuth();

async function loadProfile() {
  try {
    const user = await apiRequest("/api/auth/me", { method: "GET" });
    document.getElementById("fullName").textContent = user.fullName;
    document.getElementById("studentId").textContent = user.studentId || "N/A";
    document.getElementById("email").textContent = user.email;
    document.getElementById("yearLevel").textContent = formatYearLevel(user.yearLevel);
    document.getElementById("role").textContent = user.role;
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

loadProfile();