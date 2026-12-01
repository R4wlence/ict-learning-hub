redirectIfLoggedIn();

document.getElementById("landingLoginForm").addEventListener("submit", function (event) {
  event.preventDefault();
  const email = document.getElementById("landingEmail").value.trim();
  const password = document.getElementById("landingPassword").value;
  loginUser(email, password, "landingAlertBox");
});