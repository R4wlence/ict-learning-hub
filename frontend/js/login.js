redirectIfLoggedIn();

document.getElementById("loginForm").addEventListener("submit", function (event) {
  event.preventDefault();
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;
  const endpoint = document.getElementById("loginForm").dataset.endpoint || "/api/auth/login";
  loginUser(email, password, "alertBox", endpoint);
});