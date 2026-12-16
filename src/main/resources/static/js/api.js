/**
 * Shared API & UI helper for SkillSwap frontend.
 * Handles JWT attachment, response parsing (JSON & plain text),
 * unauthorized redirects, alerts, and safe HTML rendering.
 */
const SkillSwapAPI = (function () {
    const TOKEN_KEY = "token";

    function getToken() {
        return sessionStorage.getItem(TOKEN_KEY);
    }

    function setToken(token) {
        sessionStorage.setItem(TOKEN_KEY, token);
    }

    function clearSession() {
        sessionStorage.removeItem(TOKEN_KEY);
    }

    function redirectToLogin(reason) {
        clearSession();
        const query = reason ? `?${encodeURIComponent(reason)}=true` : "";
        window.location.href = `/login${query}`;
    }

    function requireAuth() {
        const token = getToken();
        if (!token) {
            redirectToLogin();
            return false;
        }
        return true;
    }

    /**
     * Parses response text safely as JSON if possible, otherwise returns plain text.
     */
    function parseResponseBody(text, contentType) {
        if (!text) {
            return null;
        }
        const trimmed = text.trim();
        const looksLikeJson =
            (contentType && contentType.includes("application/json")) ||
            trimmed.startsWith("{") ||
            trimmed.startsWith("[");

        if (looksLikeJson) {
            try {
                return JSON.parse(trimmed);
            } catch (e) {
                return text;
            }
        }
        if (trimmed === "0" || /^\d+(\.\d+)?$/.test(trimmed)) {
            return Number(trimmed);
        }
        return text;
    }

    /**
     * Extracts a readable error message from backend error responses.
     */
    function extractErrorMessage(data, status) {
        if (!data) {
            return `Request failed with status ${status}.`;
        }
        if (typeof data === "string") {
            return data;
        }
        if (typeof data === "object") {
            if (data.message) {
                return data.message;
            }
            if (data.error) {
                return data.error;
            }
            // Handle MethodArgumentNotValidException map: { field: message }
            const values = Object.entries(data)
                .map(([field, msg]) => `${field}: ${msg}`)
                .join(" | ");
            if (values) {
                return values;
            }
        }
        return `Request failed with status ${status}.`;
    }

    function isTokenExpiredLocally(token) {
        try {
            const parts = token.split(".");
            if (parts.length !== 3) return true;
            const base64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
            const payload = JSON.parse(atob(base64));
            if (payload && typeof payload.exp === "number") {
                return Date.now() >= payload.exp * 1000;
            }
            return false;
        } catch (e) {
            return false;
        }
    }

    async function verifySessionStillValid(token) {
        if (!token || isTokenExpiredLocally(token)) {
            return false;
        }
        try {
            const checkRes = await fetch("/api/users/profile", {
                method: "GET",
                headers: {
                    "Accept": "application/json",
                    "Authorization": `Bearer ${token}`
                }
            });
            return checkRes.ok;
        } catch (e) {
            return false;
        }
    }

    /**
     * Wrapper around fetch() for SkillSwap REST APIs.
     */
    async function request(url, options = {}) {
        const {
            method = "GET",
            body = null,
            auth = true,
            headers = {}
        } = options;

        const requestHeaders = {
            "Accept": "application/json, text/plain, */*",
            ...headers
        };

        let token = null;
        if (auth) {
            token = getToken();
            if (!token) {
                redirectToLogin();
                throw new Error("Authentication required.");
            }
            requestHeaders["Authorization"] = `Bearer ${token}`;
        }

        const fetchOptions = {
            method,
            headers: requestHeaders
        };

        if (body !== null && body !== undefined) {
            requestHeaders["Content-Type"] = "application/json";
            fetchOptions.body = typeof body === "string" ? body : JSON.stringify(body);
        }

        const response = await fetch(url, fetchOptions);

        if (response.status === 401 && auth) {
            // Confirm whether the JWT truly expired or Spring Security blocked an /error dispatch
            // while the user's token is still valid.
            const isProfileCheck = url.split("?")[0] === "/api/users/profile";
            const sessionAlive = isProfileCheck ? false : await verifySessionStillValid(token);

            if (!sessionAlive) {
                redirectToLogin("expired");
                throw new Error("Session expired. Please log in again.");
            }

            const err = new Error(
                "Request could not be processed by the server. Your session is still active; please check your input or whether this action was already completed."
            );
            err.status = 401;
            throw err;
        }

        if (response.status === 204) {
            return null;
        }

        const contentType = response.headers.get("content-type") || "";
        const rawText = await response.text();
        const data = parseResponseBody(rawText, contentType);

        if (!response.ok) {
            const message = extractErrorMessage(data, response.status);
            const err = new Error(message);
            err.status = response.status;
            err.data = data;
            throw err;
        }

        return data;
    }

    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return "";
        }
        return String(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function showAlert(containerId, message, type = "danger") {
        const container = document.getElementById(containerId);
        if (!container) return;

        container.innerHTML = "";
        const alertDiv = document.createElement("div");
        alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
        alertDiv.setAttribute("role", "alert");

        const msgSpan = document.createElement("span");
        msgSpan.textContent = message;
        alertDiv.appendChild(msgSpan);

        const closeBtn = document.createElement("button");
        closeBtn.type = "button";
        closeBtn.className = "btn-close";
        closeBtn.setAttribute("data-bs-dismiss", "alert");
        closeBtn.setAttribute("aria-label", "Close");
        alertDiv.appendChild(closeBtn);

        container.appendChild(alertDiv);
    }

    function clearAlert(containerId) {
        const container = document.getElementById(containerId);
        if (container) {
            container.innerHTML = "";
        }
    }

    function setButtonLoading(button, isLoading, loadingText = "Processing...") {
        if (!button) return;
        if (isLoading) {
            button.dataset.originalHtml = button.innerHTML;
            button.disabled = true;
            button.innerHTML = `<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>${escapeHtml(loadingText)}`;
        } else {
            button.disabled = false;
            if (button.dataset.originalHtml) {
                button.innerHTML = button.dataset.originalHtml;
            }
        }
    }

    function formatDate(isoString) {
        if (!isoString) return "—";
        const date = new Date(isoString);
        if (Number.isNaN(date.getTime())) {
            return String(isoString);
        }
        return date.toLocaleString(undefined, {
            year: "numeric",
            month: "short",
            day: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    function renderProficiencyStars(level) {
        const num = Number(level) || 0;
        let html = "";
        for (let i = 1; i <= 5; i++) {
            html += i <= num
                ? '<i class="bi bi-star-fill ss-star-filled"></i>'
                : '<i class="bi bi-star ss-star-empty"></i>';
        }
        return `${html} <span class="ms-1 small text-muted">(${num}/5)</span>`;
    }

    function getStatusBadge(status) {
        const map = {
            PENDING: "bg-warning text-dark",
            ACCEPTED: "bg-success",
            REJECTED: "bg-danger",
            CANCELLED: "bg-secondary"
        };
        const cls = map[status] || "bg-secondary";
        return `<span class="badge ${cls}">${escapeHtml(status)}</span>`;
    }

    async function loadNavbarProfile() {
        const navUserEl = document.getElementById("navUserName");
        if (!navUserEl || !getToken()) return;
        try {
            const profile = await request("/api/users/profile");
            if (profile && profile.name) {
                navUserEl.textContent = profile.name;
            }
            return profile;
        } catch (err) {
            console.error("Failed to load navbar profile:", err);
            return null;
        }
    }

    return {
        getToken,
        setToken,
        clearSession,
        redirectToLogin,
        requireAuth,
        request,
        escapeHtml,
        showAlert,
        clearAlert,
        setButtonLoading,
        formatDate,
        renderProficiencyStars,
        getStatusBadge,
        loadNavbarProfile
    };
})();

