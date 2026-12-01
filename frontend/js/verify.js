async function verifyToken(token) {
  try {
    const res = await apiRequest("/api/auth/verify?token=" + encodeURIComponent(token), {
      method: "GET"
    });
    showMessage("alertBox", res.message || "Account verified! You may now log in.", "success");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

const urlToken = new URLSearchParams(window.location.search).get("token");
if (urlToken) {
  document.getElementById("tokenInput").value = urlToken;
  verifyToken(urlToken);
}

document.getElementById("verifyForm").addEventListener("submit", function (event) {
  event.preventDefault();
  const token = document.getElementById("tokenInput").value.trim();
  if (token) {
    verifyToken(token);
  }
});