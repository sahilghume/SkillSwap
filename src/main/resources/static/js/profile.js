/**
 * Profile page script.
 * Fetches profile via GET /api/users/profile and updates via PUT /api/users/profile.
 */
document.addEventListener("DOMContentLoaded", async function () {
    if (!SkillSwapAPI.requireAuth()) return;

    await loadProfile();

    const form = document.getElementById("profileForm");
    form.addEventListener("submit", handleProfileUpdate);
});

async function loadProfile() {
    try {
        const profile = await SkillSwapAPI.request("/api/users/profile");
        populateProfileUI(profile);
    } catch (error) {
        SkillSwapAPI.showAlert(
            "profileAlert",
            error.message || "Failed to load profile.",
            "danger"
        );
    }
}

function populateProfileUI(profile) {
    if (!profile) return;

    const navUserEl = document.getElementById("navUserName");
    if (navUserEl && profile.name) {
        navUserEl.textContent = profile.name;
    }

    document.getElementById("summaryName").textContent = profile.name || "-";
    document.getElementById("summaryEmail").textContent = profile.email || "-";
    document.getElementById("summaryLocation").textContent = profile.location || "Not specified";
    document.getElementById("summaryBio").textContent = profile.bio || "No bio added yet.";
    document.getElementById("summaryCreatedAt").textContent = SkillSwapAPI.formatDate(profile.createdAt);

    document.getElementById("profileName").value = profile.name || "";
    document.getElementById("profileEmail").value = profile.email || "";
    document.getElementById("profileLocation").value = profile.location || "";
    document.getElementById("profileBio").value = profile.bio || "";
}

async function handleProfileUpdate(event) {
    event.preventDefault();
    SkillSwapAPI.clearAlert("profileAlert");

    const name = document.getElementById("profileName").value.trim();
    const location = document.getElementById("profileLocation").value.trim();
    const bio = document.getElementById("profileBio").value.trim();
    const saveBtn = document.getElementById("saveProfileBtn");

    if (!name) {
        SkillSwapAPI.showAlert("profileAlert", "Name cannot be empty.");
        return;
    }
    if (name.length > 100) {
        SkillSwapAPI.showAlert("profileAlert", "Name cannot exceed 100 characters.");
        return;
    }
    if (location.length > 100) {
        SkillSwapAPI.showAlert("profileAlert", "Location cannot exceed 100 characters.");
        return;
    }
    if (bio.length > 500) {
        SkillSwapAPI.showAlert("profileAlert", "Bio cannot exceed 500 characters.");
        return;
    }

    SkillSwapAPI.setButtonLoading(saveBtn, true, "Saving...");

    try {
        const message = await SkillSwapAPI.request("/api/users/profile", {
            method: "PUT",
            body: { name, bio, location }
        });

        SkillSwapAPI.showAlert(
            "profileAlert",
            typeof message === "string" ? message : "Profile updated successfully!",
            "success"
        );
        await loadProfile();
    } catch (error) {
        SkillSwapAPI.showAlert(
            "profileAlert",
            error.message || "Unable to update profile.",
            "danger"
        );
    } finally {
        SkillSwapAPI.setButtonLoading(saveBtn, false);
    }
}

