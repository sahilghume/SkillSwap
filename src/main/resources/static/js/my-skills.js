/**
 * My Skills page script.
 * Connects to /api/skills and /api/user-skills/* endpoints.
 */
document.addEventListener("DOMContentLoaded", async function () {
    if (!SkillSwapAPI.requireAuth()) return;

    const skillTypeSelect = document.getElementById("skillTypeSelect");
    skillTypeSelect.addEventListener("change", toggleProficiencyVisibility);
    toggleProficiencyVisibility();

    document.getElementById("addUserSkillForm").addEventListener("submit", handleAddUserSkill);

    await Promise.all([
        SkillSwapAPI.loadNavbarProfile(),
        loadCatalogDropdown(),
        loadMySkills()
    ]);
});

function toggleProficiencyVisibility() {
    const skillType = document.getElementById("skillTypeSelect").value;
    const wrapper = document.getElementById("proficiencyFieldWrapper");
    const proficiencySelect = document.getElementById("proficiencySelect");

    if (skillType === "LEARN") {
        wrapper.classList.add("d-none");
        proficiencySelect.required = false;
    } else {
        wrapper.classList.remove("d-none");
        proficiencySelect.required = true;
    }
}

async function loadCatalogDropdown() {
    const select = document.getElementById("catalogSkillSelect");
    try {
        const skills = await SkillSwapAPI.request("/api/skills");
        if (!skills || !skills.length) {
            select.innerHTML = '<option value="">No skills available in catalogue</option>';
            return;
        }
        select.innerHTML = '<option value="">Select a skill...</option>' +
            skills.map((s) => `<option value="${s.id}">${SkillSwapAPI.escapeHtml(s.skillName)}</option>`).join("");
    } catch (error) {
        select.innerHTML = '<option value="">Unable to load skills</option>';
        SkillSwapAPI.showAlert("mySkillsAlert", error.message || "Failed to load skills catalogue.");
    }
}

async function loadMySkills() {
    const tbody = document.getElementById("mySkillsTableBody");
    const countEl = document.getElementById("mySkillsTotalCount");

    try {
        const mySkills = await SkillSwapAPI.request("/api/user-skills/my-skills");
        const list = mySkills || [];
        countEl.textContent = list.length;

        if (!list.length) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="4" class="ss-empty-state">
                        <i class="bi bi-award fs-3 d-block mb-2"></i>
                        You haven't added any skills yet. Use the form above to add skills to teach or learn.
                    </td>
                </tr>`;
            return;
        }

        tbody.innerHTML = list.map((item) => {
            const isTeach = item.skillType === "TEACH";
            const typeBadge = isTeach
                ? '<span class="badge ss-badge-teach px-3 py-2">TEACH</span>'
                : '<span class="badge ss-badge-learn px-3 py-2">LEARN</span>';

            const levelOptions = [1, 2, 3, 4, 5].map((lvl) =>
                `<option value="${lvl}" ${Number(item.proficiencyLevel) === lvl ? "selected" : ""}>${lvl}</option>`
            ).join("");

            const proficiencyCell = isTeach
                ? SkillSwapAPI.renderProficiencyStars(item.proficiencyLevel)
                : '<span class="text-muted small">Not required (Learning)</span>';

            const actionControls = isTeach
                ? `
                    <select class="form-select form-select-sm js-proficiency-input"
                            style="width: 72px;" data-id="${item.id}" aria-label="Proficiency level">
                        ${levelOptions}
                    </select>
                    <button type="button" class="btn btn-outline-primary btn-sm js-update-skill" data-id="${item.id}">
                        Update
                    </button>
                    <button type="button" class="btn btn-outline-danger btn-sm js-remove-skill" data-id="${item.id}">
                        Remove
                    </button>`
                : `
                    <button type="button" class="btn btn-outline-danger btn-sm js-remove-skill" data-id="${item.id}">
                        Remove
                    </button>`;

            return `
                <tr>
                    <td class="fw-semibold">${SkillSwapAPI.escapeHtml(item.skillName)}</td>
                    <td>${typeBadge}</td>
                    <td>${proficiencyCell}</td>
                    <td class="text-end">
                        <div class="d-inline-flex align-items-center gap-2">
                            ${actionControls}
                        </div>
                    </td>
                </tr>`;
        }).join("");

        tbody.querySelectorAll(".js-update-skill").forEach((btn) => {
            btn.addEventListener("click", () => handleUpdateProficiency(Number(btn.dataset.id), btn));
        });
        tbody.querySelectorAll(".js-remove-skill").forEach((btn) => {
            btn.addEventListener("click", () => handleRemoveUserSkill(Number(btn.dataset.id), btn));
        });
    } catch (error) {
        SkillSwapAPI.showAlert("mySkillsAlert", error.message || "Failed to load your skills.");
    }
}

async function handleAddUserSkill(event) {
    event.preventDefault();
    SkillSwapAPI.clearAlert("mySkillsAlert");

    const skillId = document.getElementById("catalogSkillSelect").value;
    const skillType = document.getElementById("skillTypeSelect").value;
    const proficiencySelect = document.getElementById("proficiencySelect");
    const submitBtn = document.getElementById("addUserSkillBtn");

    if (!skillId) {
        SkillSwapAPI.showAlert("mySkillsAlert", "Please select a skill from the list.");
        return;
    }
    if (!skillType || (skillType !== "TEACH" && skillType !== "LEARN")) {
        SkillSwapAPI.showAlert("mySkillsAlert", "Please select TEACH or LEARN.");
        return;
    }

    // Existing backend (@RequestParam Integer proficiencyLevel + UserSkill @NotNull)
    // requires proficiencyLevel 1..5 for all skill types; send 1 as fallback for LEARN
    // while keeping the field hidden and unrequired in the UI.
    let proficiencyLevel = 1;
    if (skillType === "TEACH") {
        proficiencyLevel = Number(proficiencySelect.value);
        if (Number.isNaN(proficiencyLevel) || proficiencyLevel < 1 || proficiencyLevel > 5) {
            SkillSwapAPI.showAlert("mySkillsAlert", "Proficiency level must be between 1 and 5 for TEACH skills.");
            return;
        }
    }

    SkillSwapAPI.setButtonLoading(submitBtn, true, "Adding...");

    try {
        const url = `/api/user-skills/add/${encodeURIComponent(skillId)}?skillType=${encodeURIComponent(skillType)}&proficiencyLevel=${encodeURIComponent(proficiencyLevel)}`;
        const message = await SkillSwapAPI.request(url, { method: "POST" });

        SkillSwapAPI.showAlert(
            "mySkillsAlert",
            typeof message === "string" ? message : "User skill added successfully.",
            "success"
        );
        await loadMySkills();
    } catch (error) {
        SkillSwapAPI.showAlert("mySkillsAlert", error.message || "Unable to add skill.");
    } finally {
        SkillSwapAPI.setButtonLoading(submitBtn, false);
    }
}

async function handleUpdateProficiency(userSkillId, btn) {
    SkillSwapAPI.clearAlert("mySkillsAlert");
    const select = document.querySelector(`.js-proficiency-input[data-id="${userSkillId}"]`);
    const proficiencyLevel = Number(select ? select.value : 0);

    if (Number.isNaN(proficiencyLevel) || proficiencyLevel < 1 || proficiencyLevel > 5) {
        SkillSwapAPI.showAlert("mySkillsAlert", "Proficiency level must be between 1 and 5.");
        return;
    }

    SkillSwapAPI.setButtonLoading(btn, true, "Saving...");

    try {
        const url = `/api/user-skills/update/${encodeURIComponent(userSkillId)}?proficiencyLevel=${encodeURIComponent(proficiencyLevel)}`;
        const message = await SkillSwapAPI.request(url, { method: "PUT" });

        SkillSwapAPI.showAlert(
            "mySkillsAlert",
            typeof message === "string" ? message : "Proficiency level updated successfully.",
            "success"
        );
        await loadMySkills();
    } catch (error) {
        SkillSwapAPI.showAlert("mySkillsAlert", error.message || "Unable to update proficiency.");
        SkillSwapAPI.setButtonLoading(btn, false);
    }
}

async function handleRemoveUserSkill(userSkillId, btn) {
    if (!confirm("Remove this skill from your profile?")) {
        return;
    }

    SkillSwapAPI.clearAlert("mySkillsAlert");
    SkillSwapAPI.setButtonLoading(btn, true, "Removing...");

    try {
        const message = await SkillSwapAPI.request(`/api/user-skills/remove/${encodeURIComponent(userSkillId)}`, {
            method: "DELETE"
        });

        SkillSwapAPI.showAlert(
            "mySkillsAlert",
            typeof message === "string" ? message : "User skill removed successfully.",
            "success"
        );
        await loadMySkills();
    } catch (error) {
        SkillSwapAPI.showAlert("mySkillsAlert", error.message || "Unable to remove skill.");
        SkillSwapAPI.setButtonLoading(btn, false);
    }
}

