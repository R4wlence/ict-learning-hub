redirectIfLoggedIn();

document.getElementById("teacherRegisterForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  const payload = {
    fullName: document.getElementById("fullName").value.trim(),
    email: document.getElementById("email").value.trim(),
    password: document.getElementById("password").value
  };

  try {
    const response = await apiRequest("/api/auth/teacher/register", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    showMessage(
      "alertBox",
      response.message || "Registration submitted. An administrator will review and activate your teacher account.",
      "success"
    );
    document.getElementById("teacherRegisterForm").reset();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});
