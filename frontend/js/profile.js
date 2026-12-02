requireAuth();

function renderProfilePicture(profilePictureUrl, fullName) {
  const profilePicture = document.getElementById("profilePicture");
  const fallback = document.getElementById("profilePictureFallback");
  const initials = (fullName || "")
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map(name => name.charAt(0))
    .join("")
    .toUpperCase();

  fallback.textContent = initials || "?";
  fallback.hidden = false;
  profilePicture.hidden = true;
  profilePicture.onload = function () {
    profilePicture.hidden = false;
    fallback.hidden = true;
  };
  profilePicture.onerror = function () {
    profilePicture.hidden = true;
    fallback.hidden = false;
  };
  profilePicture.alt = "Profile picture for " + (fullName || "user");

  if (!profilePictureUrl) {
    profilePicture.removeAttribute("src");
    return;
  }

  try {
    const pictureUrl = new URL(profilePictureUrl, window.location.href);
    if (pictureUrl.protocol === "http:" || pictureUrl.protocol === "https:") {
      profilePicture.src = pictureUrl.href;
      return;
    }
  } catch (error) {
    // Keep the initials fallback when the saved URL cannot be used as an image.
  }

  profilePicture.removeAttribute("src");
}

async function loadProfile() {
  try {
    const user = await apiRequest("/api/auth/me", { method: "GET" });
    document.getElementById("profileName").textContent = user.fullName;
    document.getElementById("fullName").textContent = user.fullName;
    document.getElementById("studentId").textContent = user.studentId || "N/A";
    document.getElementById("email").textContent = user.email;
    document.getElementById("yearLevel").textContent = formatYearLevel(user.yearLevel);
    document.getElementById("role").textContent = user.role;
    renderProfilePicture(user.profilePictureUrl, user.fullName);

  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

document.getElementById("profilePictureForm").addEventListener("submit", async function (event) {
  event.preventDefault();

  const pictureFileInput = document.getElementById("profilePictureFile");
  const saveButton = document.getElementById("saveProfilePictureBtn");
  const pictureFile = pictureFileInput.files[0];
  if (!pictureFile) {
    showMessage("alertBox", "Choose a JPEG or JPG image to upload.", "error");
    return;
  }

  const fileExtension = pictureFile.name.split(".").pop().toLowerCase();
  if (fileExtension !== "jpg" && fileExtension !== "jpeg") {
    showMessage("alertBox", "Choose a JPEG or JPG image.", "error");
    return;
  }
  if (pictureFile.size > 5 * 1024 * 1024) {
    showMessage("alertBox", "The image must be no larger than 5 MB.", "error");
    return;
  }

  saveButton.disabled = true;
  saveButton.textContent = "Uploading...";

  try {
    const formData = new FormData();
    formData.append("file", pictureFile);
    const updatedUser = await apiRequest("/api/auth/profile-picture", {
      method: "PATCH",
      body: formData
    });

    renderProfilePicture(updatedUser.profilePictureUrl, updatedUser.fullName);
    const currentUser = getCurrentUser();
    if (currentUser) {
      currentUser.profilePictureUrl = updatedUser.profilePictureUrl;
      localStorage.setItem("currentUser", JSON.stringify(currentUser));
    }
    showMessage("alertBox", "Profile picture uploaded successfully.", "success");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  } finally {
    saveButton.disabled = false;
    saveButton.textContent = "Upload picture";
  }
});

loadProfile();