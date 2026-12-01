const urlResetToken = new URLSearchParams(window.location.search).get("token");
if (urlResetToken) {
  document.getElementById("resetToken").value = urlResetToken;
}

document.getElementById("forgotForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  try {
    const res = await apiRequest("/api/auth/forgot-password", {
      method: "POST",
      body: JSON.stringify({ email: document.getElementById("email").value.trim() })
    });
    showMessage("alertBox", res.message || "Reset instructions sent.", "success");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

document.getElementById("resetForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  try {
    const res = await apiRequest("/api/auth/reset-password", {
      method: "POST",
      body: JSON.stringify({
        resetToken: document.getElementById("resetToken").value.trim(),
        newPassword: document.getElementById("newPassword").value
      })
    });
    showMessage("alertBox", res.message || "Password reset successful! You can now log in.", "success");
    document.getElementById("resetForm").reset();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});