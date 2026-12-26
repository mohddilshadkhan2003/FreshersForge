const roadmapList = document.querySelector("#roadmap-list");
const emptyState = document.querySelector("#empty-state");
const dialog = document.querySelector("#goal-dialog");
const form = document.querySelector("#goal-form");
const formError = document.querySelector("#form-error");
let goals = [];

async function request(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
  });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const body = await response.json();
      message = body.detail || body.message || body.error || message;
    } catch { /* Response may be empty. */ }
    throw new Error(message);
  }
  return response.status === 204 ? null : response.json();
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[char]);
}

function render() {
  document.querySelector("#goal-count").textContent = goals.length;
  document.querySelector("#roadmap-caption").textContent = goals.length
    ? `${goals.length} ${goals.length === 1 ? "roadmap" : "roadmaps"} · progress at your pace`
    : "Your journey, at your pace";
  emptyState.hidden = goals.length > 0;
  roadmapList.innerHTML = goals.map((goal) => {
    const done = goal.steps.filter((step) => step.status === "DONE").length;
    const percent = goal.steps.length ? Math.round((done / goal.steps.length) * 100) : 0;
    const nextStep = goal.nextAction?.step;
    return `<article class="roadmap-card">
      <div class="roadmap-card-head"><div><h3>${escapeHtml(goal.title)}</h3><span class="roadmap-focus">${escapeHtml(goal.focus)} · ${goal.hoursPerWeek} hrs / week</span></div><span class="progress-number">${percent}%</span></div>
      <div class="progress-track"><div class="progress-fill" style="width:${percent}%"></div></div>
      <div class="step-list">${goal.steps.map((step) => `<div class="step-row ${step.status === "DONE" ? "done" : ""}">
        <button class="step-check ${step.status === "DONE" ? "done" : ""}" data-goal="${goal.id}" data-step="${step.id}" ${step.status === "DONE" ? "disabled" : ""} aria-label="Mark ${escapeHtml(step.title)} complete">${step.status === "DONE" ? "✓" : ""}</button>
        <div class="step-text">${escapeHtml(step.title)}<span class="step-detail">${escapeHtml(step.detail)}</span></div>
      </div>`).join("")}</div>
      <div class="agent-row"><strong>✳ NEXT MOVE</strong> &nbsp;${nextStep ? `${escapeHtml(nextStep.title)} — ${escapeHtml(goal.nextAction.rationale)}` : "Roadmap complete — review what you built and pick a stretch goal."}</div>
      <button class="button button-secondary export-button" data-export-goal="${goal.id}" type="button">Export portfolio snapshot <span>↗</span></button>
    </article>`;
  }).join("");
}

function markdownText(value) {
  return String(value).replace(/([\\`*_{}\[\]()#+.!|>~-])/g, "\\$1").replace(/\s+/g, " ").trim();
}

function exportPortfolio(goalId) {
  const goal = goals.find((item) => item.id === Number(goalId));
  if (!goal) return;

  const completed = goal.steps.filter((step) => step.status === "DONE");
  const remaining = goal.steps.filter((step) => step.status !== "DONE");
  const progress = goal.steps.length ? Math.round((completed.length / goal.steps.length) * 100) : 0;
  const lines = [
    `# ${markdownText(goal.title)}`,
    "",
    `**Focus:** ${markdownText(goal.focus)}  `,
    `**Weekly commitment:** ${goal.hoursPerWeek} hours  `,
    `**Progress:** ${progress}% (${completed.length} of ${goal.steps.length} steps)`,
    "",
    "> Progress is self-reported. Add links to your work and review this snapshot before sharing.",
    "",
    "## Work completed",
    ...(completed.length
      ? completed.flatMap((step) => [`- **${markdownText(step.title)}** — ${markdownText(step.detail)}`])
      : ["- No steps marked complete yet."]),
    "",
    "## Up next",
    ...(remaining.length
      ? remaining.map((step) => `- **${markdownText(step.title)}** — ${markdownText(step.detail)}`)
      : ["- Roadmap complete. Choose a stretch project or deepen your existing work."]),
    "",
  ];
  const filename = markdownText(goal.title).toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/^-|-$/g, "") || "learning-roadmap";
  const url = URL.createObjectURL(new Blob([lines.join("\n")], { type: "text/markdown;charset=utf-8" }));
  const link = document.createElement("a");
  link.href = url;
  link.download = `${filename}-portfolio-snapshot.md`;
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
  showToast("Portfolio snapshot downloaded. Add links to your work before sharing.");
}

async function loadGoals() {
  try {
    goals = await request("/api/goals");
    goals = await Promise.all(goals.map(async (goal) => ({
      ...goal,
      nextAction: await request(`/api/goals/${goal.id}/next`),
    })));
    render();
  } catch (error) {
    roadmapList.innerHTML = `<div class="roadmap-card">Could not load your workspace: ${escapeHtml(error.message)}</div>`;
  }
}

function openDialog() {
  formError.textContent = "";
  dialog.showModal();
  document.querySelector("#goal-title").focus();
}

document.querySelector("#new-goal-button").addEventListener("click", openDialog);
document.querySelector("#empty-create-button").addEventListener("click", openDialog);
document.querySelector("#dialog-close").addEventListener("click", () => dialog.close());
document.querySelector("#nav-goals").addEventListener("click", () => {
  document.querySelector("#roadmap-list").scrollIntoView({ behavior: "smooth", block: "start" });
});
document.querySelector("#nav-home").addEventListener("click", () => window.scrollTo({ top: 0, behavior: "smooth" }));

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  formError.textContent = "";
  const data = Object.fromEntries(new FormData(form));
  data.hoursPerWeek = Number(data.hoursPerWeek);
  const submit = form.querySelector("button[type=submit]");
  submit.disabled = true;
  try {
    await request("/api/goals", { method: "POST", body: JSON.stringify(data) });
    form.reset();
    dialog.close();
    await loadGoals();
    document.querySelector("#roadmap-list").scrollIntoView({ behavior: "smooth", block: "center" });
    showToast("Your roadmap is ready. Start with one small step.");
  } catch (error) {
    formError.textContent = error.message;
  } finally {
    submit.disabled = false;
  }
});

roadmapList.addEventListener("click", async (event) => {
  const exportButton = event.target.closest("[data-export-goal]");
  if (exportButton) {
    exportPortfolio(exportButton.dataset.exportGoal);
    return;
  }
  const button = event.target.closest(".step-check:not(:disabled)");
  if (!button) return;
  button.disabled = true;
  try {
    await request(`/api/goals/${button.dataset.goal}/steps/${button.dataset.step}/complete`, { method: "PATCH" });
    await loadGoals();
    showToast("Nice work. Your next step is ready.");
  } catch (error) {
    button.disabled = false;
    showToast(error.message);
  }
});

let toastTimer;
function showToast(message) {
  const toast = document.querySelector("#toast");
  toast.textContent = message;
  toast.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("show"), 2800);
}

loadGoals();
