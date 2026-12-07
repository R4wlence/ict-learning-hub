requireAuth();

const CLOUDINARY_CLOUD_NAME = "kvbbvyzp";
const CLOUDINARY_UPLOAD_PRESET = "ict-learning-hub-avatars";
const fileInput = document.getElementById("profilePictureInput");
const uploadBtn = document.getElementById("uploadPictureBtn");
const avatarImg = document.getElementById("profileAvatarImg");

uploadBtn.addEventListener("click", async () => {
  const file = fileInput.files[0];
  if (!file) {
    showMessage("alertBox", "Please choose a JPEG, JPG, or PNG image first.", "error");
    return;
  }

  const fileExtension = file.name.split(".").pop().toLowerCase();
  if (!["jpg", "jpeg", "png"].includes(fileExtension)) {
    showMessage("alertBox", "Choose a JPEG, JPG, or PNG image.", "error");
    return;
  }

  if (file.size > 5 * 1024 * 1024) {
    showMessage("alertBox", "Image must be no larger than 5 MB.", "error");
    return;
  }

  uploadBtn.disabled = true;
  uploadBtn.textContent = "Uploading...";

  try {
    // 1. Upload image directly to Cloudinary
    const cloudData = new FormData();
    cloudData.append("file", file);
    cloudData.append("upload_preset", CLOUDINARY_UPLOAD_PRESET);

    const cloudRes = await fetch(
      `https://api.cloudinary.com/v1_1/${CLOUDINARY_CLOUD_NAME}/image/upload`,
      { method: "POST", body: cloudData }
    );
    const cloudJson = await cloudRes.json();
    if (!cloudRes.ok || !cloudJson.secure_url) {
      throw new Error(cloudJson.error?.message || "Cloudinary upload failed.");
    }

    // 2. Save the permanent https:// URL in your Spring Boot backend
    const updatedUser = await apiRequest("/api/auth/profile-picture", {
      method: "PATCH",
      body: JSON.stringify({ profilePictureUrl: cloudJson.secure_url })
    });

    const profilePictureUrl = updatedUser.profilePictureUrl || cloudJson.secure_url;
    const currentUser = getCurrentUser();
    if (currentUser) {
      currentUser.profilePictureUrl = profilePictureUrl;
      localStorage.setItem("currentUser", JSON.stringify(currentUser));
    }
    renderProfilePicture(profilePictureUrl, updatedUser.fullName);
    showMessage("alertBox", "Profile picture updated!", "success");
  } catch (err) {
    showMessage("alertBox", err.message, "error");
  } finally {
    uploadBtn.disabled = false;
    uploadBtn.textContent = "Upload picture";
  }
});

function renderProfilePicture(profilePictureUrl, fullName) {
  const profilePicture = avatarImg;
  const fallback = document.getElementById("profileAvatarFallback");
  const initials = (fullName || "")
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map(name => name.charAt(0))
    .join("")
    .toUpperCase();

  fallback.textContent = initials || "?";
  fallback.style.display = "flex";
  profilePicture.style.display = "none";
  profilePicture.onload = function () {
    profilePicture.style.display = "block";
    fallback.style.display = "none";
  };
  profilePicture.onerror = function () {
    profilePicture.style.display = "none";
    fallback.style.display = "flex";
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
    if (user.role === "TEACHER") {
      document.getElementById("profilePictureForm").style.display = "none";
      document.getElementById("profilePictureLabel").style.display = "none";
      document.getElementById("studentIdRow").style.display = "none";
      document.getElementById("yearLevelRow").style.display = "none";
      document.querySelectorAll("[data-student-only]").forEach(link => {
        link.style.display = "none";
      });
    }
    renderProfilePicture(user.profilePictureUrl, user.fullName);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

loadProfile();