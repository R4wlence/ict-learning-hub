requireAuth();

const QUIZ_API = "/api/quiz";
const SUBJECTS_API = "/api/subject";
const MATERIALS_API = "/api/material";

const currentUser = getCurrentUser();
const isAdmin = currentUser && currentUser.role === "ADMIN";

let allSubjects = [];
let activeQuiz = null;
let questionBuilderCounter = 0;

if (isAdmin) {
  document.getElementById("adminQuizPanel").style.display = "block";
}

function formatDateTime(value) {
  if (!value) return "N/A";
  const date = new Date(value);
  return isNaN(date.getTime()) ? value : date.toLocaleString();
}

// ==========================================
// 1. INITIALIZATION & FILTER DROPDOWNS
// ==========================================
async function initQuizzesPage() {
  if (isAdmin) {
    resetQuizBuilder();
  }

  try {
    allSubjects = await apiRequest(SUBJECTS_API, { method: "GET" });
    populateSubjectSelects();

    const params = new URLSearchParams(window.location.search);
    const urlSubjectId = params.get("subjectId");
    const urlMaterialId = params.get("materialId");

    if (urlSubjectId) {
      document.getElementById("filterSubjectSelect").value = urlSubjectId;
      await loadMaterialsForFilter(urlSubjectId, urlMaterialId);
      await loadQuizzes();
    } else if (allSubjects.length > 0) {
      document.getElementById("filterSubjectSelect").value = allSubjects[0].id;
      await loadMaterialsForFilter(allSubjects[0].id, null);
      await loadQuizzes();
    } else {
      document.getElementById("quizListContainer").innerHTML =
        "<p class='muted-text'>No subjects available for your year level yet.</p>";
    }
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

function populateSubjectSelects() {
  const filterSelect = document.getElementById("filterSubjectSelect");
  filterSelect.innerHTML = allSubjects.map(s =>
    `<option value="${s.id}">${escapeHtml(s.code)} - ${escapeHtml(s.title)}</option>`
  ).join("");

  const adminSubjectSelect = document.getElementById("quizSubjectId");
  if (adminSubjectSelect) {
    adminSubjectSelect.innerHTML = allSubjects.map(s =>
      `<option value="${s.id}">${escapeHtml(s.code)} - ${escapeHtml(s.title)}</option>`
    ).join("");

    if (allSubjects.length > 0) {
      loadMaterialsForAdminForm(allSubjects[0].id, null);
    }
  }
}

async function loadMaterialsForFilter(subjectId, preselectMaterialId) {
  const materialSelect = document.getElementById("filterMaterialSelect");
  materialSelect.innerHTML = `<option value="ALL">All Quizzes in Subject</option>`;

  if (!subjectId) return;

  try {
    const materials = await apiRequest(MATERIALS_API + "/subject/" + subjectId, { method: "GET" });
    materials.forEach(m => {
      const opt = document.createElement("option");
      opt.value = m.id;
      opt.textContent = `#${m.orderIndex} - ${m.title}`;
      materialSelect.appendChild(opt);
    });

    if (preselectMaterialId) {
      materialSelect.value = preselectMaterialId;
    }
  } catch (error) {
    // Ignore if subject has no materials
  }
}

document.getElementById("filterSubjectSelect").addEventListener("change", async function () {
  const subjectId = this.value;
  await loadMaterialsForFilter(subjectId, null);
  await loadQuizzes();
});

document.getElementById("filterMaterialSelect").addEventListener("change", loadQuizzes);

// ==========================================
// 2. LOAD & DISPLAY QUIZZES
// ==========================================
async function loadQuizzes() {
  const subjectId = document.getElementById("filterSubjectSelect").value;
  const materialId = document.getElementById("filterMaterialSelect").value;
  const container = document.getElementById("quizListContainer");

  if (!subjectId) {
    container.innerHTML = "<p class='muted-text'>Select a subject to view quizzes.</p>";
    return;
  }

  container.innerHTML = "<p class='muted-text'>Loading quizzes...</p>";

  try {
    const endpoint = materialId && materialId !== "ALL"
      ? `${QUIZ_API}/material/${materialId}`
      : `${QUIZ_API}/subject/${subjectId}`;

    const quizzes = await apiRequest(endpoint, { method: "GET" });

    if (quizzes.length === 0) {
      container.innerHTML = "<p class='muted-text'>No practice quizzes found for this selection.</p>";
      return;
    }

    container.innerHTML = quizzes.map(q => `
      <div class="material-item">
        <div style="flex: 1; min-width: 240px;">
          <div>
            <strong>${escapeHtml(q.title)}</strong>
            <span class="badge" style="margin-left: 8px;">${escapeHtml(q.subjectTitle || "Subject")}</span>
            ${q.learningMaterialId ? `<span class="badge" style="margin-left: 4px;">Lesson Quiz</span>` : ""}
          </div>
          <p class="meta-text" style="margin: 6px 0;">
            ${escapeHtml(q.description || "Test your understanding of this topic.")}
          </p>
          <div class="meta-text" style="margin-bottom: 0;">
            <strong>Questions:</strong> ${q.questionCount} &nbsp;|&nbsp;
            <strong>Passing Score:</strong> ${q.passingPercentage}%
          </div>
        </div>

        <div class="btn-group" style="margin-top: 0;">
          <button type="button" class="btn-small" onclick="startQuiz(${q.id})">Take Quiz</button>
          <button type="button" class="btn-small btn-outline" onclick="viewAttemptHistory(${q.id}, '${escapeHtml(q.title).replace(/'/g, "\\'")}')">
            My Attempts
          </button>
          ${isAdmin ? `
            <button type="button" class="btn-small btn-outline" onclick="startEditQuiz(${q.id})">Edit</button>
            <button type="button" class="btn-small btn-danger" onclick="deleteQuiz(${q.id})">Delete</button>
          ` : ""}
        </div>
      </div>
    `).join("");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// ==========================================
// 3. STUDENT: TAKE QUIZ & SUBMIT ATTEMPT
// ==========================================
function showSection(sectionId) {
  document.getElementById("quizBrowserSection").style.display = "none";
  document.getElementById("quizTakeSection").style.display = "none";
  document.getElementById("quizResultSection").style.display = "none";
  document.getElementById("attemptHistorySection").style.display = "none";

  document.getElementById(sectionId).style.display = "block";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function backToQuizList() {
  activeQuiz = null;
  showSection("quizBrowserSection");
}

document.getElementById("cancelQuizBtn").addEventListener("click", backToQuizList);
document.getElementById("backFromResultBtn").addEventListener("click", backToQuizList);
document.getElementById("backFromHistoryBtn").addEventListener("click", backToQuizList);

async function startQuiz(quizId) {
  try {
    const quiz = await apiRequest(`${QUIZ_API}/${quizId}`, { method: "GET" });
    activeQuiz = quiz;

    document.getElementById("takeQuizTitle").textContent = quiz.title;
    document.getElementById("takeQuizDesc").textContent = quiz.description || "Answer all questions below.";
    document.getElementById("takeQuizMeta").textContent =
      `Passing Score: ${quiz.passingPercentage}% | Total Questions: ${quiz.questions.length}`;

    const sortedQuestions = [...quiz.questions].sort((a, b) => (a.orderIndex || 0) - (b.orderIndex || 0));
    activeQuiz.questions = sortedQuestions;

    const questionsContainer = document.getElementById("takeQuizQuestions");
    questionsContainer.innerHTML = sortedQuestions.map((q, idx) => `
      <div class="quiz-question-box">
        <div class="toolbar" style="margin-bottom: 8px;">
          <strong>Question ${idx + 1}: ${escapeHtml(q.questionText)}</strong>
          <span class="badge">${q.points} pt${q.points === 1 ? "" : "s"}</span>
        </div>

        <div>
          ${q.options.map(opt => `
            <label class="option-choice">
              <input type="radio" name="question_${q.id}" value="${opt.id}">
              <span>${escapeHtml(opt.optionText)}</span>
            </label>
          `).join("")}
        </div>
      </div>
    `).join("");

    showSection("quizTakeSection");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

document.getElementById("quizAttemptForm").addEventListener("submit", async function (event) {
  event.preventDefault();
  if (!activeQuiz) return;

  const answers = [];
  for (let i = 0; i < activeQuiz.questions.length; i++) {
    const q = activeQuiz.questions[i];
    const selected = document.querySelector(`input[name="question_${q.id}"]:checked`);
    if (!selected) {
      showMessage("alertBox", `Please select an answer for Question ${i + 1} before submitting.`, "error");
      return;
    }
    answers.push({
      questionId: q.id,
      selectedOptionId: Number(selected.value)
    });
  }

  try {
    const result = await apiRequest(`${QUIZ_API}/${activeQuiz.id}/attempts`, {
      method: "POST",
      body: JSON.stringify({ answers: answers })
    });
    renderQuizResult(result);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
});

// ==========================================
// 4. RENDER GRADED RESULT & ATTEMPT HISTORY
// ==========================================
function renderQuizResult(result) {
  const pct = typeof result.percentage === "number" ? result.percentage.toFixed(1) : result.percentage;

  document.getElementById("resultQuizTitle").textContent = result.quizTitle || "Quiz Results";
  document.getElementById("resultMeta").textContent =
    `Attempt #${result.attemptNumber} • Submitted on ${formatDateTime(result.submittedAt)}`;

  const statusBadge = document.getElementById("resultStatusBadge");
  statusBadge.textContent = result.passed ? "PASSED" : "FAILED";
  statusBadge.className = result.passed ? "badge badge-done" : "badge badge-fail";

  document.getElementById("resultScoreText").textContent =
    `Score: ${result.score} / ${result.totalPoints} (${pct}%)`;

  const retakeBtn = document.getElementById("retakeQuizBtn");
  retakeBtn.onclick = function () {
    startQuiz(result.quizId);
  };

  const breakdown = document.getElementById("resultAnswersList");
  breakdown.innerHTML = (result.answers || []).map((ans, idx) => `
    <div class="quiz-question-box ${ans.correct ? "answer-correct" : "answer-wrong"}">
      <div class="toolbar" style="margin-bottom: 6px;">
        <strong>Question ${idx + 1}: ${escapeHtml(ans.questionText)}</strong>
        <span class="badge ${ans.correct ? "badge-done" : "badge-fail"}">
          ${ans.correct ? "Correct" : "Incorrect"} (${ans.pointsEarned} pts)
        </span>
      </div>

      <p class="meta-text"><strong>Your Answer:</strong> ${escapeHtml(ans.selectedOptionText || "No answer")}</p>
      <p class="meta-text"><strong>Correct Answer:</strong> ${escapeHtml(ans.correctOptionText)}</p>
      ${ans.explanation ? `<p class="explanation-box"><strong>Explanation:</strong> ${escapeHtml(ans.explanation)}</p>` : ""}
    </div>
  `).join("");

  showSection("quizResultSection");
}

async function viewAttemptHistory(quizId, quizTitle) {
  try {
    const attempts = await apiRequest(`${QUIZ_API}/${quizId}/attempts`, { method: "GET" });
    document.getElementById("historyQuizTitle").textContent = `Attempt History: ${quizTitle}`;

    const container = document.getElementById("attemptHistoryList");
    if (attempts.length === 0) {
      container.innerHTML = "<p class='muted-text'>You have not attempted this quiz yet.</p>";
    } else {
      container.innerHTML = attempts.map(a => {
        const pct = typeof a.percentage === "number" ? a.percentage.toFixed(1) : a.percentage;
        return `
          <div class="material-item">
            <div>
              <strong>Attempt #${a.attemptNumber}</strong>
              <span class="badge ${a.passed ? "badge-done" : "badge-fail"}" style="margin-left: 8px;">
                ${a.passed ? "PASSED" : "FAILED"}
              </span>
              <div class="meta-text" style="margin-top: 4px; margin-bottom: 0;">
                Score: ${a.score} / ${a.totalPoints} (${pct}%) &bull; ${formatDateTime(a.submittedAt)}
              </div>
            </div>

            <button type="button" class="btn-small btn-outline" onclick="reviewPastAttempt(${a.attemptId})">
              Review Answers
            </button>
          </div>
        `;
      }).join("");
    }

    showSection("attemptHistorySection");
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function reviewPastAttempt(attemptId) {
  try {
    const result = await apiRequest(`${QUIZ_API}/attempts/${attemptId}`, { method: "GET" });
    renderQuizResult(result);
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

// ==========================================
// 5. ADMIN: CREATE / EDIT / DELETE QUIZ
// ==========================================
async function loadMaterialsForAdminForm(subjectId, preselectMaterialId) {
  const select = document.getElementById("quizMaterialId");
  if (!select) return;

  select.innerHTML = `<option value="">-- None (Subject-wide Quiz) --</option>`;
  if (!subjectId) return;

  try {
    const materials = await apiRequest(MATERIALS_API + "/subject/" + subjectId, { method: "GET" });
    materials.forEach(m => {
      const opt = document.createElement("option");
      opt.value = m.id;
      opt.textContent = `#${m.orderIndex} - ${m.title}`;
      select.appendChild(opt);
    });

    if (preselectMaterialId) {
      select.value = preselectMaterialId;
    }
  } catch (error) {
    // Ignore if no materials exist yet
  }
}

const quizSubjectSelect = document.getElementById("quizSubjectId");
if (quizSubjectSelect) {
  quizSubjectSelect.addEventListener("change", function () {
    loadMaterialsForAdminForm(this.value, null);
  });
}

function addQuestionBlock(questionData = null) {
  questionBuilderCounter++;
  const qIndex = questionBuilderCounter;
  const container = document.getElementById("questionsBuilderContainer");
  const currentCount = container.children.length + 1;

  const options = questionData && questionData.options && questionData.options.length > 0
    ? questionData.options
    : [
        { optionText: "", correct: true },
        { optionText: "", correct: false },
        { optionText: "", correct: false },
        { optionText: "", correct: false }
      ];

  const div = document.createElement("div");
  div.className = "quiz-question-box builder-question";
  div.dataset.qIndex = qIndex;

  div.innerHTML = `
    <div class="toolbar" style="margin-bottom: 10px;">
      <strong>Question Block</strong>
      <button type="button" class="btn-small btn-danger remove-q-btn">Remove Question</button>
    </div>

    <div class="form-group">
      <label>Question Text</label>
      <input type="text" class="q-text" required placeholder="Enter the multiple-choice question..."
        value="${questionData ? escapeHtml(questionData.questionText) : ""}">
    </div>

    <div class="toolbar" style="margin-bottom: 10px;">
      <div class="form-group" style="flex: 1; min-width: 110px;">
        <label>Order #</label>
        <input type="number" class="q-order" min="1" required value="${questionData ? questionData.orderIndex : currentCount}">
      </div>

      <div class="form-group" style="flex: 1; min-width: 110px;">
        <label>Points</label>
        <input type="number" class="q-points" min="1" required value="${questionData ? questionData.points : 1}">
      </div>

      <div class="form-group" style="flex: 3; min-width: 220px;">
        <label>Answer Explanation (shown after submission)</label>
        <input type="text" class="q-explanation" placeholder="Why is the correct answer right?"
          value="${questionData && questionData.explanation ? escapeHtml(questionData.explanation) : ""}">
      </div>
    </div>

    <label>Answer Choices (select the radio button for the correct answer)</label>
    <div class="builder-options">
      ${options.map((opt, idx) => `
        <div class="option-builder-row">
          <input type="radio" name="correct_opt_${qIndex}" ${opt.correct ? "checked" : ""}>
          <input type="text" class="opt-text" required placeholder="Option ${idx + 1}"
            value="${escapeHtml(opt.optionText)}">
        </div>
      `).join("")}
    </div>
  `;

  div.querySelector(".remove-q-btn").addEventListener("click", function () {
    if (container.children.length <= 1) {
      showMessage("alertBox", "A quiz must have at least one question.", "error");
      return;
    }
    div.remove();
  });

  container.appendChild(div);
}

const addQuestionBtn = document.getElementById("addQuestionBtn");
if (addQuestionBtn) {
  addQuestionBtn.addEventListener("click", function () {
    addQuestionBlock(null);
  });
}

function resetQuizBuilder() {
  const form = document.getElementById("quizBuilderForm");
  if (!form) return;
  form.reset();
  document.getElementById("editQuizId").value = "";
  document.getElementById("quizBuilderTitle").textContent = "Admin: Create Practice Quiz";
  document.getElementById("cancelQuizEdit").style.display = "none";
  document.getElementById("quizPublished").checked = true;
  document.getElementById("questionsBuilderContainer").innerHTML = "";
  addQuestionBlock(null);
}

const cancelQuizEditBtn = document.getElementById("cancelQuizEdit");
if (cancelQuizEditBtn) {
  cancelQuizEditBtn.addEventListener("click", resetQuizBuilder);
}

const quizBuilderForm = document.getElementById("quizBuilderForm");
if (quizBuilderForm) {
  quizBuilderForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const editId = document.getElementById("editQuizId").value;
    const materialVal = document.getElementById("quizMaterialId").value;

    const questionBoxes = document.querySelectorAll(".builder-question");
    const questions = [];

    for (const box of questionBoxes) {
      const optionRows = box.querySelectorAll(".option-builder-row");
      const options = [];
      let hasCorrect = false;

      optionRows.forEach(row => {
        const isCorrect = row.querySelector("input[type='radio']").checked;
        if (isCorrect) hasCorrect = true;
        options.push({
          optionText: row.querySelector(".opt-text").value.trim(),
          correct: isCorrect,
          active: true
        });
      });

      if (!hasCorrect) {
        showMessage("alertBox", "Please mark a correct answer for every question.", "error");
        return;
      }

      questions.push({
        questionText: box.querySelector(".q-text").value.trim(),
        explanation: box.querySelector(".q-explanation").value.trim(),
        orderIndex: Number(box.querySelector(".q-order").value),
        points: Number(box.querySelector(".q-points").value),
        active: true,
        options: options
      });
    }

    const payload = {
      subjectId: Number(document.getElementById("quizSubjectId").value),
      learningMaterialId: materialVal ? Number(materialVal) : null,
      title: document.getElementById("quizTitleInput").value.trim(),
      description: document.getElementById("quizDescInput").value.trim(),
      passingPercentage: Number(document.getElementById("quizPassingInput").value),
      published: document.getElementById("quizPublished").checked,
      questions: questions
    };

    try {
      if (editId) {
        await apiRequest(`${QUIZ_API}/${editId}`, {
          method: "PUT",
          body: JSON.stringify(payload)
        });
        showMessage("alertBox", "Quiz updated successfully!", "success");
      } else {
        await apiRequest(QUIZ_API, {
          method: "POST",
          body: JSON.stringify(payload)
        });
        showMessage("alertBox", "Practice quiz created!", "success");
      }

      resetQuizBuilder();
      await loadQuizzes();
    } catch (error) {
      showMessage("alertBox", error.message, "error");
    }
  });
}

async function startEditQuiz(quizId) {
  try {
    const quiz = await apiRequest(`${QUIZ_API}/admin/${quizId}`, { method: "GET" });

    document.getElementById("editQuizId").value = quiz.id;
    document.getElementById("quizSubjectId").value = quiz.subjectId;
    await loadMaterialsForAdminForm(quiz.subjectId, quiz.learningMaterialId);

    document.getElementById("quizTitleInput").value = quiz.title || "";
    document.getElementById("quizDescInput").value = quiz.description || "";
    document.getElementById("quizPassingInput").value = quiz.passingPercentage || 75;
    document.getElementById("quizPublished").checked = Boolean(quiz.published);
    document.getElementById("quizBuilderTitle").textContent = `Admin: Edit Quiz (${quiz.title})`;
    document.getElementById("cancelQuizEdit").style.display = "inline-block";

    const container = document.getElementById("questionsBuilderContainer");
    container.innerHTML = "";

    const sorted = [...(quiz.questions || [])].sort((a, b) => (a.orderIndex || 0) - (b.orderIndex || 0));
    if (sorted.length === 0) {
      addQuestionBlock(null);
    } else {
      sorted.forEach(q => addQuestionBlock(q));
    }

    window.scrollTo({ top: 0, behavior: "smooth" });
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

async function deleteQuiz(quizId) {
  if (!confirm("Delete this practice quiz?")) return;
  try {
    await apiRequest(`${QUIZ_API}/${quizId}`, { method: "DELETE" });
    showMessage("alertBox", "Quiz deleted.", "success");
    await loadQuizzes();
  } catch (error) {
    showMessage("alertBox", error.message, "error");
  }
}

initQuizzesPage();