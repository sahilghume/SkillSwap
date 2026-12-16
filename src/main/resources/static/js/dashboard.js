/**
 * Dashboard page script.
 * Loads real user profile, skills, matches, exchange requests, and feedback data.
 */
document.addEventListener("DOMContentLoaded", async function () {
    if (!SkillSwapAPI.requireAuth()) return;

    await loadDashboardData();
});

async function loadDashboardData() {
    try {
        const profile = await SkillSwapAPI.request("/api/users/profile");
        renderProfileSummary(profile);

        const navUserEl = document.getElementById("navUserName");
        if (navUserEl && profile && profile.name) {
            navUserEl.textContent = profile.name;
        }

        const [mySkills, matches, sentRequests, receivedRequests, feedbackList, avgRating] =
            await Promise.all([
                SkillSwapAPI.request("/api/user-skills/my-skills"),
                SkillSwapAPI.request("/api/user-skills/matches"),
                SkillSwapAPI.request("/api/exchange-requests/sent"),
                SkillSwapAPI.request("/api/exchange-requests/received"),
                SkillSwapAPI.request(`/api/feedback/user/${profile.id}`),
                SkillSwapAPI.request(`/api/feedback/user/${profile.id}/rating`)
            ]);

        renderSkillsSummary(mySkills || []);
        renderMatchesSummary(matches || []);
        renderRequestsSummary(sentRequests || [], receivedRequests || []);
        renderFeedbackSummary(feedbackList || [], avgRating);
    } catch (error) {
        SkillSwapAPI.showAlert(
            "dashboardAlert",
            error.message || "Failed to load dashboard data.",
            "danger"
        );
    }
}

function renderProfileSummary(profile) {
    const nameEl = document.getElementById("welcomeUserName");
    const metaEl = document.getElementById("dashboardProfileMeta");
    const bioEl = document.getElementById("dashboardProfileBio");

    nameEl.textContent = profile.name || "User";

    const parts = [];
    if (profile.email) parts.push(profile.email);
    if (profile.location) parts.push(profile.location);
    metaEl.textContent = parts.join(" • ") || "Profile loaded";

    bioEl.textContent = profile.bio
        ? profile.bio
        : "No bio added yet. Update your profile to let peers know about your skills.";
}

function renderSkillsSummary(skills) {
    const teachCount = skills.filter((s) => s.skillType === "TEACH").length;
    const learnCount = skills.filter((s) => s.skillType === "LEARN").length;

    document.getElementById("mySkillsCount").textContent = skills.length;
    document.getElementById("mySkillsBreakdown").textContent =
        `${teachCount} Teaching • ${learnCount} Learning`;
}

function renderMatchesSummary(matches) {
    document.getElementById("matchesCount").textContent = matches.length;
    document.getElementById("matchesSubtitle").textContent =
        matches.length === 1
            ? "1 reciprocal skill match found"
            : `${matches.length} reciprocal skill matches found`;
}

function renderRequestsSummary(sent, received) {
    const pendingReceived = received.filter((r) => r.status === "PENDING").length;
    const total = sent.length + received.length;

    document.getElementById("requestsCount").textContent = total;
    document.getElementById("requestsBreakdown").textContent =
        `${received.length} Received (${pendingReceived} Pending) • ${sent.length} Sent`;
}

function renderFeedbackSummary(feedbackList, avgRating) {
    const ratingNum = typeof avgRating === "number" ? avgRating : Number(avgRating) || 0;
    document.getElementById("averageRatingValue").textContent = `${ratingNum.toFixed(1)} / 5`;
    document.getElementById("feedbackCountText").textContent =
        feedbackList.length === 1
            ? "Based on 1 received review"
            : `Based on ${feedbackList.length} received reviews`;
}

