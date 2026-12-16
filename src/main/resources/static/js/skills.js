/**
 * Skills Catalogue page script.
 * Connects to /api/skills (GET, POST /add, PUT /{id}, DELETE /{id}).
 */
let allSkills = [];
let skillModalInstance = null;

document.addEventListener("DOMContentLoaded", async function () {
    if (!SkillSwapAPI.requireAuth()) return;

    const modalEl = document.getElementById("skillModal");
    skillModalInstance = new bootstrap.Modal(modalEl);

    document.getElementById("openAddSkillModalBtn").addEventListener("click", openAddSkillModal);
    document.getElementById("skillForm").addEventListener("submit", handleSaveSkill);
    document.getElementById("skillSearchInput").addEventListener("input", handleSearch);

    await Promise.all([
        SkillSwapAPI.loadNavbarProfile(),
        loadSkills()
    ]);
});

async function loadSkills() {
    try {
        allSkills = await SkillSwapAPI.request("/api/skills");
        renderSkillsTable(allSkills || []);
    } catch (error) {
        SkillSwapAPI.showAlert(
            "skillsAlert",
            error.message || "Failed to load skills catalogue.",
            "danger"
        );
    }
}

function handleSearch(event) {
    const query = event.target.value.trim().toLowerCase();
    if (!query) {
        renderSkillsTable(allSkills);
        return;
    }
    const filtered = allSkills.filter((skill) => {
        const name = (skill.skillName || "").toLowerCase();
        const desc = (skill.description || "").toLowerCase();
        return name.includes(query) || desc.includes(query);
    });
    renderSkillsTable(filtered);
}

function renderSkillsTable(skills) {
    const tbody = document.getElementById("skillsTableBody");
    const countEl = document.getElementById("skillsTotalCount");
    countEl.textContent = skills.length;

    if (!skills.length) {
        tbody.innerHTML = `
            <tr>
                <td colspan="3" class="ss-empty-state">
                    <i class="bi bi-collection fs-3 d-block mb-2"></i>
                    No skills found in the catalogue.
                </td>
            </tr>`;
        return;
    }

    tbody.innerHTML = skills
        .map((skill) => {
            const id = skill.id;
            const name = SkillSwapAPI.escapeHtml(skill.skillName);
            const desc = SkillSwapAPI.escapeHtml(skill.description || "No description provided.");
            return `
                <tr>
                    <td class="fw-semibold text-primary">${name}</td>
                    <td>${desc}</td>
                    <td class="text-end">
                        <button type="button" class="btn btn-outline-primary btn-sm me-1 js-edit-skill" data-id="${id}">
                            <i class="bi bi-pencil"></i> Edit
                        </button>
                        <button type="button" class="btn btn-outline-danger btn-sm js-delete-skill" data-id="${id}">
                            <i class="bi bi-trash"></i> Delete
                        </button>
                    </td>
                </tr>`;
        })
        .join("");

    tbody.querySelectorAll(".js-edit-skill").forEach((btn) => {
        btn.addEventListener("click", () => openEditSkillModal(Number(btn.dataset.id)));
    });
    tbody.querySelectorAll(".js-delete-skill").forEach((btn) => {
        btn.addEventListener("click", () => handleDeleteSkill(Number(btn.dataset.id), btn));
    });
}

function openAddSkillModal() {
    document.getElementById("skillModalLabel").textContent = "Add New Skill";
    document.getElementById("skillIdInput").value = "";
    document.getElementById("skillNameInput").value = "";
    document.getElementById("skillDescriptionInput").value = "";
}

function openEditSkillModal(skillId) {
    const skill = allSkills.find((s) => s.id === skillId);
    if (!skill) return;

    document.getElementById("skillModalLabel").textContent = "Edit Skill";
    document.getElementById("skillIdInput").value = skill.id;
    document.getElementById("skillNameInput").value = skill.skillName || "";
    document.getElementById("skillDescriptionInput").value = skill.description || "";
    skillModalInstance.show();
}

async function handleSaveSkill(event) {
    event.preventDefault();
    SkillSwapAPI.clearAlert("skillsAlert");

    const id = document.getElementById("skillIdInput").value.trim();
    const skillName = document.getElementById("skillNameInput").value.trim();
    const description = document.getElementById("skillDescriptionInput").value.trim();
    const saveBtn = document.getElementById("saveSkillBtn");

    if (!skillName) {
        SkillSwapAPI.showAlert("skillsAlert", "Skill name is required.");
        return;
    }

    SkillSwapAPI.setButtonLoading(saveBtn, true, "Saving...");

    try {
        if (id) {
            await SkillSwapAPI.request(`/api/skills/${id}`, {
                method: "PUT",
                body: { skillName, description }
            });
            SkillSwapAPI.showAlert("skillsAlert", "Skill updated successfully.", "success");
        } else {
            await SkillSwapAPI.request("/api/skills/add", {
                method: "POST",
                body: { skillName, description }
            });
            SkillSwapAPI.showAlert("skillsAlert", "Skill added to catalogue.", "success");
        }

        skillModalInstance.hide();
        await loadSkills();
    } catch (error) {
        SkillSwapAPI.showAlert(
            "skillsAlert",
            error.message || "Unable to save skill.",
            "danger"
        );
    } finally {
        SkillSwapAPI.setButtonLoading(saveBtn, false);
    }
}

async function handleDeleteSkill(skillId, btn) {
    if (!confirm("Are you sure you want to delete this skill?")) {
        return;
    }

    SkillSwapAPI.clearAlert("skillsAlert");
    SkillSwapAPI.setButtonLoading(btn, true, "Deleting...");

    try {
        await SkillSwapAPI.request(`/api/skills/${skillId}`, {
            method: "DELETE"
        });
        SkillSwapAPI.showAlert("skillsAlert", "Skill deleted successfully.", "success");
        await loadSkills();
    } catch (error) {
        SkillSwapAPI.showAlert(
            "skillsAlert",
            error.message || "Unable to delete skill.",
            "danger"
        );
        SkillSwapAPI.setButtonLoading(btn, false);
    }
}

