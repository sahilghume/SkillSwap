/**
 * Find Matches page script.
 * Loads reciprocal matches from GET /api/user-skills/matches
 * and allows sending exchange requests via POST /api/exchange-requests/send.
 */
let skillIdByName = new Map();

document.addEventListener("DOMContentLoaded", async function () {
    if (!SkillSwapAPI.requireAuth()) return;

    await Promise.all([
        SkillSwapAPI.loadNavbarProfile(),
        loadSkillsMapAndMatches()
    ]);
});

async function loadSkillsMapAndMatches() {
    const container = document.getElementById("matchesContainer");
    try {
        const [skills, matches] = await Promise.all([
            SkillSwapAPI.request("/api/skills"),
            SkillSwapAPI.request("/api/user-skills/matches")
        ]);

        skillIdByName = new Map();
        (skills || []).forEach((s) => {
            if (s.skillName) {
                skillIdByName.set(s.skillName.trim().toLowerCase(), s.id);
            }
        });

        renderMatches(matches || []);
    } catch (error) {
        container.innerHTML = "";
        SkillSwapAPI.showAlert(
            "matchesAlert",
            error.message || "Failed to load skill matches.",
            "danger"
        );
    }
}

function renderMatches(matches) {
    const container = document.getElementById("matchesContainer");

    if (!matches.length) {
        container.innerHTML = `
            <div class="col-12">
                <div class="ss-card ss-empty-state">
                    <i class="bi bi-people fs-2 d-block mb-2 text-primary"></i>
                    <h2 class="h6 fw-bold text-dark">No reciprocal matches found yet</h2>
                    <p class="small mb-3">Make sure you have added both TEACH and LEARN skills in My Skills.</p>
                    <a href="/my-skills" class="btn btn-primary btn-sm">Go to My Skills</a>
                </div>
            </div>`;
        return;
    }

    container.innerHTML = matches.map((match, idx) => {
        const name = SkillSwapAPI.escapeHtml(match.name);
        const location = SkillSwapAPI.escapeHtml(match.location || "Location not specified");
        const bio = SkillSwapAPI.escapeHtml(match.bio || "No bio provided.");
        const theyTeach = SkillSwapAPI.escapeHtml(match.skillToLearn);
        const theyWant = SkillSwapAPI.escapeHtml(match.skillToTeach);

        return `
            <div class="col-12 col-md-6 col-xl-4">
                <div class="ss-card h-100 p-4 d-flex flex-column">
                    <div class="d-flex align-items-start justify-content-between mb-3">
                        <div>
                            <h2 class="h5 fw-bold mb-1">${name}</h2>
                            <div class="text-muted small">
                                <i class="bi bi-geo-alt me-1 text-primary"></i>${location}
                            </div>
                        </div>
                        <span class="ss-stat-icon"><i class="bi bi-person-check"></i></span>
                    </div>

                    <p class="small text-secondary mb-3">${bio}</p>

                    <div class="bg-light rounded p-3 mb-3 small">
                        <div class="mb-2">
                            <span class="text-muted d-block">Skill They Can Teach:</span>
                            <span class="badge ss-badge-teach mt-1">${theyTeach}</span>
                        </div>
                        <div>
                            <span class="text-muted d-block">Skill They Want to Learn:</span>
                            <span class="badge ss-badge-learn mt-1">${theyWant}</span>
                        </div>
                    </div>

                    <button type="button"
                            class="btn btn-primary mt-auto js-send-request-btn"
                            data-index="${idx}"
                            data-receiver-id="${match.userId}"
                            data-offered-name="${SkillSwapAPI.escapeHtml(match.skillToTeach)}"
                            data-requested-name="${SkillSwapAPI.escapeHtml(match.skillToLearn)}"
                            data-receiver-name="${name}">
                        <i class="bi bi-send me-1"></i>Send Exchange Request
                    </button>
                </div>
            </div>`;
    }).join("");

    container.querySelectorAll(".js-send-request-btn").forEach((btn) => {
        btn.addEventListener("click", () => handleSendRequest(btn));
    });
}

async function handleSendRequest(btn) {
    SkillSwapAPI.clearAlert("matchesAlert");

    const receiverId = Number(btn.dataset.receiverId);
    const offeredName = (btn.dataset.offeredName || "").trim().toLowerCase();
    const requestedName = (btn.dataset.requestedName || "").trim().toLowerCase();
    const receiverName = btn.dataset.receiverName || "this user";

    const offeredSkillId = skillIdByName.get(offeredName);
    const requestedSkillId = skillIdByName.get(requestedName);

    if (!receiverId || !offeredSkillId || !requestedSkillId) {
        SkillSwapAPI.showAlert(
            "matchesAlert",
            "Unable to resolve skill IDs for this match. Please refresh and try again.",
            "danger"
        );
        return;
    }

    SkillSwapAPI.setButtonLoading(btn, true, "Sending...");

    try {
        await SkillSwapAPI.request("/api/exchange-requests/send", {
            method: "POST",
            body: {
                receiverId,
                offeredSkillId,
                requestedSkillId
            }
        });

        SkillSwapAPI.showAlert(
            "matchesAlert",
            `Exchange request sent to ${receiverName} successfully!`,
            "success"
        );
        btn.classList.remove("btn-primary");
        btn.classList.add("btn-success");
        btn.innerHTML = '<i class="bi bi-check-circle me-1"></i>Request Sent';
        btn.disabled = true;
    } catch (error) {
        SkillSwapAPI.showAlert(
            "matchesAlert",
            error.message || "Unable to send exchange request.",
            "danger"
        );
        SkillSwapAPI.setButtonLoading(btn, false);
    }
}

