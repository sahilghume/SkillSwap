/**
 * Feedback page script.
 * Loads received feedback, average rating, and submitted feedback from backend APIs,
 * loads ACCEPTED exchange requests for submission, and submits via POST /api/feedback/submit.
 */
let currentUserId = null;
let submittedFeedbackList = [];

document.addEventListener("DOMContentLoaded", async function () {
    if (!SkillSwapAPI.requireAuth()) return;

    document.getElementById("submitFeedbackForm").addEventListener("submit", handleSubmitFeedback);

    await initializeFeedbackPage();
});

async function initializeFeedbackPage() {
    try {
        const profile = await SkillSwapAPI.request("/api/users/profile");
        currentUserId = profile.id;

        const navUserEl = document.getElementById("navUserName");
        if (navUserEl && profile.name) {
            navUserEl.textContent = profile.name;
        }

        await refreshFeedbackPageData();
    } catch (error) {
        SkillSwapAPI.showAlert(
            "feedbackAlert",
            error.message || "Failed to load feedback page.",
            "danger"
        );
    }
}

async function refreshFeedbackPageData() {
    await Promise.all([
        loadReceivedFeedbackAndRating(),
        loadSubmittedFeedback()
    ]);
    await loadAcceptedRequestsDropdown();
}

async function loadReceivedFeedbackAndRating() {
    if (!currentUserId) return;

    const [feedbackList, avgRating] = await Promise.all([
        SkillSwapAPI.request(`/api/feedback/user/${currentUserId}`),
        SkillSwapAPI.request(`/api/feedback/user/${currentUserId}/rating`)
    ]);

    const list = feedbackList || [];
    const ratingVal = typeof avgRating === "number" ? avgRating : Number(avgRating) || 0;

    document.getElementById("avgRatingDisplay").textContent = `${ratingVal.toFixed(1)} / 5.0`;
    document.getElementById("avgRatingStars").innerHTML = renderWholeStars(Math.round(ratingVal));
    document.getElementById("totalFeedbackCount").textContent =
        list.length === 1 ? "1 review received" : `${list.length} reviews received`;

    const receivedBadge = document.getElementById("receivedCountBadge");
    if (receivedBadge) {
        receivedBadge.textContent = list.length;
    }

    const listContainer = document.getElementById("receivedFeedbackList");
    if (!list.length) {
        listContainer.innerHTML = `
            <div class="ss-empty-state">
                <i class="bi bi-star fs-2 d-block mb-2 text-primary"></i>
                No feedback received from peers yet.
            </div>`;
        return;
    }

    listContainer.innerHTML = list.map((fb) => {
        const reviewer = SkillSwapAPI.escapeHtml(fb.reviewerName);
        const comment = SkillSwapAPI.escapeHtml(fb.comment || "No written comment provided.");
        const dateStr = SkillSwapAPI.escapeHtml(SkillSwapAPI.formatDate(fb.createdAt));

        return `
            <div class="border rounded p-3 mb-3 bg-light">
                <div class="d-flex justify-content-between align-items-start mb-2">
                    <div>
                        <div class="fw-bold">${reviewer}</div>
                        <div class="small text-muted">Exchange Request #${fb.exchangeRequestId} • ${dateStr}</div>
                    </div>
                    <div class="text-nowrap">${SkillSwapAPI.renderProficiencyStars(fb.rating)}</div>
                </div>
                <p class="mb-0 small">${comment}</p>
            </div>`;
    }).join("");
}

async function loadSubmittedFeedback() {
    const container = document.getElementById("submittedFeedbackList");
    const badge = document.getElementById("submittedCountBadge");

    const list = await SkillSwapAPI.request("/api/feedback/submitted");
    submittedFeedbackList = list || [];

    if (badge) {
        badge.textContent = submittedFeedbackList.length;
    }

    if (!submittedFeedbackList.length) {
        container.innerHTML = `
            <div class="ss-empty-state">
                <i class="bi bi-chat-square-quote fs-2 d-block mb-2 text-primary"></i>
                You have not submitted any feedback yet.
            </div>`;
        return;
    }

    container.innerHTML = submittedFeedbackList.map((fb) => {
        const reviewee = SkillSwapAPI.escapeHtml(fb.revieweeName || "Peer");
        const comment = SkillSwapAPI.escapeHtml(fb.comment || "No written comment provided.");
        const dateStr = SkillSwapAPI.escapeHtml(SkillSwapAPI.formatDate(fb.createdAt));

        return `
            <div class="border rounded p-3 mb-3 bg-light">
                <div class="d-flex justify-content-between align-items-start mb-2">
                    <div>
                        <div class="fw-bold">To: ${reviewee}</div>
                        <div class="small text-muted">Exchange Request #${fb.exchangeRequestId} • ${dateStr}</div>
                    </div>
                    <div class="text-nowrap">${SkillSwapAPI.renderProficiencyStars(fb.rating)}</div>
                </div>
                <p class="mb-0 small">${comment}</p>
            </div>`;
    }).join("");
}

async function loadAcceptedRequestsDropdown() {
    const select = document.getElementById("exchangeRequestSelect");
    try {
        const [sentAccepted, receivedAccepted] = await Promise.all([
            SkillSwapAPI.request("/api/exchange-requests/sent/status/ACCEPTED"),
            SkillSwapAPI.request("/api/exchange-requests/received/status/ACCEPTED")
        ]);

        const combined = [...(sentAccepted || []), ...(receivedAccepted || [])];
        const submittedIds = new Set(
            submittedFeedbackList.map((fb) => Number(fb.exchangeRequestId))
        );

        if (!combined.length) {
            select.innerHTML = '<option value="">No accepted exchange requests available</option>';
            return;
        }

        select.innerHTML = '<option value="">Select an accepted exchange request...</option>' +
            combined.map((req) => {
                const alreadySubmitted = submittedIds.has(Number(req.id));
                const suffix = alreadySubmitted ? " [Feedback Submitted]" : "";
                const label = `#${req.id}: ${req.senderName} (${req.offeredSkill}) ↔ ${req.receiverName} (${req.requestedSkill})${suffix}`;
                return `<option value="${req.id}" ${alreadySubmitted ? "disabled" : ""}>${SkillSwapAPI.escapeHtml(label)}</option>`;
            }).join("");
    } catch (error) {
        select.innerHTML = '<option value="">Unable to load accepted requests</option>';
    }
}

async function handleSubmitFeedback(event) {
    event.preventDefault();
    SkillSwapAPI.clearAlert("feedbackAlert");

    const exchangeRequestId = Number(document.getElementById("exchangeRequestSelect").value);
    const rating = Number(document.getElementById("feedbackRating").value);
    const comment = document.getElementById("feedbackComment").value.trim();
    const submitBtn = document.getElementById("submitFeedbackBtn");

    if (!exchangeRequestId) {
        SkillSwapAPI.showAlert("feedbackAlert", "Please select an accepted exchange request.");
        return;
    }
    if (Number.isNaN(rating) || rating < 1 || rating > 5) {
        SkillSwapAPI.showAlert("feedbackAlert", "Rating must be between 1 and 5.");
        return;
    }
    if (comment.length > 1000) {
        SkillSwapAPI.showAlert("feedbackAlert", "Comment cannot exceed 1000 characters.");
        return;
    }

    SkillSwapAPI.setButtonLoading(submitBtn, true, "Submitting...");

    try {
        const createdFeedback = await SkillSwapAPI.request("/api/feedback/submit", {
            method: "POST",
            body: {
                exchangeRequestId,
                rating,
                comment: comment || null
            }
        });

        const revieweeLabel = createdFeedback && createdFeedback.revieweeName
            ? ` for ${createdFeedback.revieweeName}`
            : "";

        SkillSwapAPI.showAlert(
            "feedbackAlert",
            `Feedback submitted successfully${revieweeLabel}!`,
            "success"
        );
        document.getElementById("submitFeedbackForm").reset();

        await refreshFeedbackPageData();
    } catch (error) {
        SkillSwapAPI.showAlert(
            "feedbackAlert",
            error.message || "Unable to submit feedback.",
            "danger"
        );
    } finally {
        SkillSwapAPI.setButtonLoading(submitBtn, false);
    }
}

function renderWholeStars(count) {
    let html = "";
    for (let i = 1; i <= 5; i++) {
        html += i <= count
            ? '<i class="bi bi-star-fill ss-star-filled me-1"></i>'
            : '<i class="bi bi-star ss-star-empty me-1"></i>';
    }
    return html;
}
