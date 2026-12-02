requireAuth();

async function loadProfile() {
  try {
    const user = await apiRequest("/api/auth/me", { method: "GET" });
    document.getElementById("profileName").textContent = user.fullName;
    document.getElementById("fullName").textContent = user.fullName;
    document.getElementById("studentId").textContent = user.studentId || "N/A";
    document.getElementById("email").textContent = user.email;
    document.getElementById("yearLevel").textContent = formatYearLevel(user.yearLevel);
    document.getElementById("role").textContent = user.role;

    const profilePicture = document.getElementById("profilePicture");
    const fallback = document.getElementById("profilePictureFallback");
    const initials = (user.fullName || "")
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map(name => name.charAt(0))
      .join("")
      .toUpperCase();
    fallback.textContent = initials || "?";

    profilePicture.alt = "Profile picture for " + (user.fullName || "user");
    profilePicture.addEventListener("load", function () {
      profilePicture.hidden = false;
      fallback.hidden = true;
    }, { once: true });
    profilePicture.addEventListener("error", function () {
      profilePicture.hidden = true;
      fallback.hidden = false;
    }, { once: true });

    if (user.profilePictureUrl) {
      const pictureUrl = new URL(user.profilePictureUrl, window.location.href);
      if (pictureUrl.protocol === "http:" || pictureUrl.protocol === "https:") {
        profilePicture.src = pictureUrl.href;
      }
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

loadProfile();