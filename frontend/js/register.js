redirectIfLoggedIn();

document.getElementById("registerForm").addEventListener("submit", async function (event) {
  event.preventDefault();

  const payload = {
    fullName: document.getElementById("fullName").value.trim(),
    studentId: document.getElementById("studentId").value.trim(),
    email: document.getElementById("email").value.trim(),
    yearLevel: Number(document.getElementById("yearLevel").value),
    password: document.getElementById("password").value
  };

  try {
    const res = await apiRequest("/api/auth/register", {
      method: "POST",
      body: JSON.stringify(payload)
    });

    showMessage(
      "alertBox",
      res.message || "Registration successful! Please verify your account before logging in.",
      "success"
    );
    document.getElementById("registerForm").reset();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});