/**
 * Exchange Requests page script.
 * Loads sent & received requests and status filters, and handles Accept, Reject, Cancel.
 */
document.addEventListener("DOMContentLoaded", async function () {
    if (!SkillSwapAPI.requireAuth()) return;

    await Promise.all([
        SkillSwapAPI.loadNavbarProfile(),
        loadAllExchangeRequests()
    ]);
});

async function loadAllExchangeRequests() {
    try {
        const [
            sentAll,
            receivedAll,
            sentPending,
            receivedPending,
            sentAccepted,
            receivedAccepted,
            sentRejected,
            receivedRejected
        ] = await Promise.all([
            SkillSwapAPI.request("/api/exchange-requests/sent"),
            SkillSwapAPI.request("/api/exchange-requests/received"),
            SkillSwapAPI.request("/api/exchange-requests/sent/status/PENDING"),
            SkillSwapAPI.request("/api/exchange-requests/received/status/PENDING"),
            SkillSwapAPI.request("/api/exchange-requests/sent/status/ACCEPTED"),
            SkillSwapAPI.request("/api/exchange-requests/received/status/ACCEPTED"),
            SkillSwapAPI.request("/api/exchange-requests/sent/status/REJECTED"),
            SkillSwapAPI.request("/api/exchange-requests/received/status/REJECTED")
        ]);

        const sentTagged = (sentAll || []).map((r) => ({ ...r, direction: "SENT" }));
        const receivedTagged = (receivedAll || []).map((r) => ({ ...r, direction: "RECEIVED" }));

        const pendingCombined = [
            ...(receivedPending || []).map((r) => ({ ...r, direction: "RECEIVED" })),
            ...(sentPending || []).map((r) => ({ ...r, direction: "SENT" }))
        ];
        const acceptedCombined = [
            ...(receivedAccepted || []).map((r) => ({ ...r, direction: "RECEIVED" })),
            ...(sentAccepted || []).map((r) => ({ ...r, direction: "SENT" }))
        ];
        const rejectedCombined = [
            ...(receivedRejected || []).map((r) => ({ ...r, direction: "RECEIVED" })),
            ...(sentRejected || []).map((r) => ({ ...r, direction: "SENT" }))
        ];

        document.getElementById("countReceived").textContent = receivedTagged.length;
        document.getElementById("countSent").textContent = sentTagged.length;
        document.getElementById("countPending").textContent = pendingCombined.length;
        document.getElementById("countAccepted").textContent = acceptedCombined.length;
        document.getElementById("countRejected").textContent = rejectedCombined.length;

        renderRequestsTable("receivedTableContainer", receivedTagged, "No received exchange requests.");
        renderRequestsTable("sentTableContainer", sentTagged, "No sent exchange requests.");
        renderRequestsTable("pendingTableContainer", pendingCombined, "No pending exchange requests.");
        renderRequestsTable("acceptedTableContainer", acceptedCombined, "No accepted exchange requests.");
        renderRequestsTable("rejectedTableContainer", rejectedCombined, "No rejected exchange requests.");
    } catch (error) {
        SkillSwapAPI.showAlert(
            "requestsAlert",
            error.message || "Failed to load exchange requests.",
            "danger"
        );
    }
}

function renderRequestsTable(containerId, requests, emptyMessage) {
    const container = document.getElementById(containerId);
    if (!container) return;

    if (!requests.length) {
        container.innerHTML = `
            <div class="ss-empty-state">
                <i class="bi bi-inbox fs-3 d-block mb-2"></i>
                ${SkillSwapAPI.escapeHtml(emptyMessage)}
            </div>`;
        return;
    }

    const rowsHtml = requests.map((req) => {
        const actionsHtml = buildActionButtons(req);
        return `
            <tr>
                <td class="fw-semibold">${SkillSwapAPI.escapeHtml(req.senderName)}</td>
                <td class="fw-semibold">${SkillSwapAPI.escapeHtml(req.receiverName)}</td>
                <td><span class="badge ss-badge-teach">${SkillSwapAPI.escapeHtml(req.offeredSkill)}</span></td>
                <td><span class="badge ss-badge-learn">${SkillSwapAPI.escapeHtml(req.requestedSkill)}</span></td>
                <td>${SkillSwapAPI.getStatusBadge(req.status)}</td>
                <td class="small text-muted">${SkillSwapAPI.escapeHtml(SkillSwapAPI.formatDate(req.createdAt))}</td>
                <td class="text-end">${actionsHtml}</td>
            </tr>`;
    }).join("");

    container.innerHTML = `
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                    <tr>
                        <th>Sender</th>
                        <th>Receiver</th>
                        <th>Offered Skill</th>
                        <th>Requested Skill</th>
                        <th>Status</th>
                        <th>Created At</th>
                        <th class="text-end">Actions</th>
                    </tr>
                </thead>
                <tbody>${rowsHtml}</tbody>
            </table>
        </div>`;

    container.querySelectorAll(".js-request-action").forEach((btn) => {
        btn.addEventListener("click", () => {
            handleRequestAction(Number(btn.dataset.id), btn.dataset.action, btn);
        });
    });
}

function buildActionButtons(req) {
    if (req.status !== "PENDING") {
        return '<span class="text-muted small">—</span>';
    }

    if (req.direction === "RECEIVED") {
        return `
            <div class="d-inline-flex gap-1">
                <button type="button" class="btn btn-success btn-sm js-request-action"
                        data-id="${req.id}" data-action="accept">
                    Accept
                </button>
                <button type="button" class="btn btn-outline-danger btn-sm js-request-action"
                        data-id="${req.id}" data-action="reject">
                    Reject
                </button>
            </div>`;
    }

    if (req.direction === "SENT") {
        return `
            <button type="button" class="btn btn-outline-secondary btn-sm js-request-action"
                    data-id="${req.id}" data-action="cancel">
                Cancel
            </button>`;
    }

    return '<span class="text-muted small">—</span>';
}

async function handleRequestAction(requestId, action, btn) {
    SkillSwapAPI.clearAlert("requestsAlert");
    SkillSwapAPI.setButtonLoading(btn, true, "Updating...");

    try {
        const updated = await SkillSwapAPI.request(`/api/exchange-requests/${requestId}/${action}`, {
            method: "PUT"
        });

        const verbMap = {
            accept: "accepted",
            reject: "rejected",
            cancel: "cancelled"
        };
        SkillSwapAPI.showAlert(
            "requestsAlert",
            `Exchange request #${updated.id || requestId} ${verbMap[action] || "updated"} successfully.`,
            "success"
        );
        await loadAllExchangeRequests();
    } catch (error) {
        SkillSwapAPI.showAlert(
            "requestsAlert",
            error.message || `Unable to ${action} exchange request.`,
            "danger"
        );
        SkillSwapAPI.setButtonLoading(btn, false);
    }
}

