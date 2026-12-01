requireAuth();

const MATERIALS_API = "/api/material";
const BOOKMARKS_API = "/api/bookmark";
const PROGRESS_API = "/api/progress";

const materialId = new URLSearchParams(window.location.search).get("id");
if (!materialId) {
  window.location.href = "materials.html";
}

let isBookmarked = false;
let isCompleted = false;

function getYouTubeEmbedUrl(url) {
  if (!url) return null;
  const match = url.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/)([a-zA-Z0-9_-]{11})/);
  return match ? "https://www.youtube.com/embed/" + match[1] : null;
}

async function loadReader() {
  try {
    const material = await apiRequest(MATERIALS_API + "/" + materialId, { method: "GET" });

    document.getElementById("orderBadge").textContent = "Lesson #" + material.orderIndex;
    document.getElementById("materialTitle").textContent = material.title;
    document.getElementById("contentBody").textContent = material.contentBody || "No text content provided for this lesson.";
    document.getElementById("takeQuizLink").href = "quizzes.html?materialId=" + material.id + "&subjectId=" + material.subjectId;

    if (material.allowDownload) {
      document.getElementById("downloadBtn").style.display = "inline-block";
    }

    const mediaContainer = document.getElementById("mediaContainer");
    const youtubeEmbed = getYouTubeEmbedUrl(material.fileUrl);

    if (youtubeEmbed) {
      mediaContainer.innerHTML = `<iframe class="media-frame" src="${youtubeEmbed}" allowfullscreen></iframe>`;
    } else if (material.fileUrl && material.fileUrl.toLowerCase().endsWith(".pdf")) {
      mediaContainer.innerHTML = `<iframe class="media-frame" src="${escapeHtml(material.fileUrl)}"></iframe>`;
    } else if (material.fileUrl) {
      mediaContainer.innerHTML = `
        <p style="margin: 12px 0;">
          <strong>Attached Resource Link:</strong>
          <a href="${escapeHtml(material.fileUrl)}" target="_blank" rel="noopener noreferrer" class="back-link">
            ${escapeHtml(material.fileUrl)}
          </a>
        </p>`;
    }

    await Promise.all([loadProgress(), checkBookmarkStatus()]);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function loadProgress() {
  try {
    const progress = await apiRequest(PROGRESS_API + "/material/" + materialId, { method: "GET" });
    isCompleted = Boolean(progress.completed);
    updateStatusBadge();

    if (progress.lastPosition && progress.lastPosition > 0) {
      document.getElementById("progressMeta").textContent =
        "Resumed at saved scroll position: " + progress.lastPosition + "px";
      window.scrollTo({ top: progress.lastPosition, behavior: "smooth" });
    } else {
      document.getElementById("progressMeta").textContent = "Self-paced reading mode";
    }
  } catch (error) {
    // First time opening this material
  }
}

function updateStatusBadge() {
  const badge = document.getElementById("statusBadge");
  const completeBtn = document.getElementById("completeBtn");

  if (isCompleted) {
    badge.textContent = "\u2713 Completed";
    badge.className = "badge badge-done";
    completeBtn.textContent = "Completed";
    completeBtn.disabled = true;
  } else {
    badge.textContent = "In Progress";
    badge.className = "badge";
  }
}

async function checkBookmarkStatus() {
  try {
    const bookmarks = await apiRequest(BOOKMARKS_API, { method: "GET" });
    isBookmarked = bookmarks.some(b => String(b.materialId) === String(materialId));
    document.getElementById("bookmarkBtn").textContent = isBookmarked ? "Bookmarked" : "+ Bookmark";
  } catch (error) {
    // Ignore
  }
}

document.getElementById("bookmarkBtn").addEventListener("click", async function () {
  try {
    if (isBookmarked) {
      await apiRequest(BOOKMARKS_API + "/material/" + materialId, { method: "DELETE" });
      isBookmarked = false;
      document.getElementById("bookmarkBtn").textContent = "+ Bookmark";
      showMessage("alertBox", "Bookmark removed.", "success");
    } else {
      await apiRequest(BOOKMARKS_API + "/material/" + materialId, { method: "POST" });
      isBookmarked = true;
      document.getElementById("bookmarkBtn").textContent = "Bookmarked";
      showMessage("alertBox", "Added to your bookmarks!", "success");
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

document.getElementById("savePositionBtn").addEventListener("click", async function () {
  const currentScroll = Math.round(window.scrollY);
  try {
    await apiRequest(PROGRESS_API + "/material/" + materialId + "/position", {
      method: "PATCH",
      body: JSON.stringify({ lastPosition: currentScroll })
    });
    document.getElementById("progressMeta").textContent =
      "Reading position saved at " + currentScroll + "px";
    showMessage("alertBox", "Reading position saved! You can continue from here anytime.", "success");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

document.getElementById("completeBtn").addEventListener("click", async function () {
  try {
    await apiRequest(PROGRESS_API + "/material/" + materialId + "/complete", {
      method: "POST"
    });
    isCompleted = true;
    updateStatusBadge();
    showMessage("alertBox", "Lesson marked as completed! Ready for the practice quiz?", "success");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

document.getElementById("downloadBtn").addEventListener("click", async function () {
  try {
    const response = await fetch(API_BASE_URL + MATERIALS_API + "/" + materialId + "/download", {
      method: "GET",
      headers: { "Authorization": "Bearer " + getToken() }
    });

    if (!response.ok) {
      throw new Error("Download failed (" + response.status + ")");
    }

    const blob = await response.blob();
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = document.getElementById("materialTitle").textContent || "material";
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

loadReader();