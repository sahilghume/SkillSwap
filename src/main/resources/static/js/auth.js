/**
 * Authentication handlers for Login, Registration, Logout,
 * and Regex-based Email & Password Validation.
 */
const EMAIL_REGEX = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
const STRONG_PASSWORD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/;

document.addEventListener("DOMContentLoaded", function () {
    initLogoutButtons();
    initLoginPage();
    initRegisterPage();
});

function validateEmailValue(email) {
    if (!email) {
        return ["Email address is required. Please enter a valid email address, e.g. user@example.com."];
    }
    if (email.length > 150) {
        return ["Email address cannot exceed 150 characters."];
    }
    if (!EMAIL_REGEX.test(email)) {
        return ["Please enter a valid email address, e.g. user@example.com."];
    }
    return [];
}

function validatePasswordValue(password) {
    if (!password) {
        return ["Password is required."];
    }

    const errors = [];
    if (password.length < 8) {
        errors.push("Password must contain at least 8 characters.");
    }
    if (!/[A-Z]/.test(password)) {
        errors.push("Password must contain at least one uppercase letter.");
    }
    if (!/[a-z]/.test(password)) {
        errors.push("Password must contain at least one lowercase letter.");
    }
    if (!/\d/.test(password)) {
        errors.push("Password must contain at least one number.");
    }
    if (!/[^A-Za-z0-9]/.test(password)) {
        errors.push("Password must contain at least one special character.");
    }

    if (!errors.length && !STRONG_PASSWORD_REGEX.test(password)) {
        errors.push("Password does not meet security complexity requirements.");
    }
    return errors;
}

function setFieldErrors(inputId, errorContainerId, messages) {
    const input = document.getElementById(inputId);
    const errorEl = document.getElementById(errorContainerId);
    if (!input || !errorEl) return true;

    if (!messages || !messages.length) {
        input.classList.remove("is-invalid");
        errorEl.classList.add("d-none");
        errorEl.innerHTML = "";
        return true;
    }

    input.classList.add("is-invalid");
    errorEl.classList.remove("d-none");

    if (messages.length === 1) {
        errorEl.textContent = messages[0];
    } else {
        const listHtml = messages
            .map((msg) => `<li>${SkillSwapAPI.escapeHtml(msg)}</li>`)
            .join("");
        errorEl.innerHTML = `<ul class="mb-0 ps-3">${listHtml}</ul>`;
    }
    return false;
}

function bindLiveValidation(inputId, errorContainerId, validatorFn) {
    const input = document.getElementById(inputId);
    if (!input) return;
    input.addEventListener("input", function () {
        if (input.classList.contains("is-invalid")) {
            setFieldErrors(inputId, errorContainerId, validatorFn(input.value));
        }
    });
}

function initLogoutButtons() {
    const logoutButtons = document.querySelectorAll(".js-logout-btn");
    logoutButtons.forEach((btn) => {
        btn.addEventListener("click", async function (e) {
            e.preventDefault();
            try {
                await SkillSwapAPI.request("/api/users/logout", {
                    method: "POST",
                    auth: false
                });
            } catch (err) {
                console.warn("Logout request error:", err);
            } finally {
                SkillSwapAPI.redirectToLogin("logout");
            }
        });
    });
}

function initLoginPage() {
    const loginForm = document.getElementById("loginForm");
    if (!loginForm) return;

    if (SkillSwapAPI.getToken()) {
        window.location.href = "/dashboard";
        return;
    }

    const params = new URLSearchParams(window.location.search);
    if (params.get("registered") === "true") {
        SkillSwapAPI.showAlert(
            "authAlert",
            "Registration successful! Please log in with your email and password.",
            "success"
        );
    } else if (params.get("expired") === "true") {
        SkillSwapAPI.showAlert(
            "authAlert",
            "Your session has expired. Please log in again.",
            "warning"
        );
    } else if (params.get("logout") === "true") {
        SkillSwapAPI.showAlert(
            "authAlert",
            "You have been logged out successfully.",
            "info"
        );
    }

    bindLiveValidation("email", "emailError", (val) => validateEmailValue(val.trim()));
    bindLiveValidation("password", "passwordError", (val) => validatePasswordValue(val));

    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();
        SkillSwapAPI.clearAlert("authAlert");

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const submitBtn = document.getElementById("loginSubmitBtn");

        const emailValid = setFieldErrors("email", "emailError", validateEmailValue(email));
        const passwordValid = setFieldErrors("password", "passwordError", validatePasswordValue(password));

        if (!emailValid || !passwordValid) {
            return;
        }

        SkillSwapAPI.setButtonLoading(submitBtn, true, "Logging in...");

        try {
            const data = await SkillSwapAPI.request("/api/users/login", {
                method: "POST",
                auth: false,
                body: { email, password }
            });

            if (data && data.token) {
                SkillSwapAPI.setToken(data.token);
                window.location.href = "/dashboard";
            } else {
                const msg = (data && data.message) ? data.message : "Invalid email or password.";
                SkillSwapAPI.showAlert("authAlert", msg, "danger");
            }
        } catch (error) {
            SkillSwapAPI.showAlert(
                "authAlert",
                error.message || "Unable to log in. Please try again.",
                "danger"
            );
        } finally {
            SkillSwapAPI.setButtonLoading(submitBtn, false);
        }
    });
}

function initRegisterPage() {
    const registerForm = document.getElementById("registerForm");
    if (!registerForm) return;

    const validateName = (val) => {
        const trimmed = val.trim();
        if (!trimmed) return ["Name is required."];
        if (trimmed.length > 100) return ["Name cannot exceed 100 characters."];
        return [];
    };
    const validateLocation = (val) =>
        val.trim().length > 100 ? ["Location cannot exceed 100 characters."] : [];
    const validateBio = (val) =>
        val.trim().length > 500 ? ["Bio cannot exceed 500 characters."] : [];

    bindLiveValidation("name", "nameError", validateName);
    bindLiveValidation("email", "emailError", (val) => validateEmailValue(val.trim()));
    bindLiveValidation("password", "passwordError", (val) => validatePasswordValue(val));
    bindLiveValidation("location", "locationError", validateLocation);
    bindLiveValidation("bio", "bioError", validateBio);

    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();
        SkillSwapAPI.clearAlert("authAlert");

        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const location = document.getElementById("location").value.trim();
        const bio = document.getElementById("bio").value.trim();
        const submitBtn = document.getElementById("registerSubmitBtn");

        const nameValid = setFieldErrors("name", "nameError", validateName(name));
        const emailValid = setFieldErrors("email", "emailError", validateEmailValue(email));
        const passwordValid = setFieldErrors("password", "passwordError", validatePasswordValue(password));
        const locationValid = setFieldErrors("location", "locationError", validateLocation(location));
        const bioValid = setFieldErrors("bio", "bioError", validateBio(bio));

        if (!nameValid || !emailValid || !passwordValid || !locationValid || !bioValid) {
            return;
        }

        SkillSwapAPI.setButtonLoading(submitBtn, true, "Creating account...");

        try {
            const result = await SkillSwapAPI.request("/api/users/register", {
                method: "POST",
                auth: false,
                body: {
                    name,
                    email,
                    password,
                    location: location || null,
                    bio: bio || null
                }
            });

            const responseText = typeof result === "string" ? result.trim() : "";

            if (responseText.toLowerCase().includes("already registered")) {
                setFieldErrors("email", "emailError", [responseText]);
                SkillSwapAPI.showAlert("authAlert", responseText, "danger");
                return;
            }

            SkillSwapAPI.showAlert(
                "authAlert",
                responseText || "User registered successfully! Redirecting to login...",
                "success"
            );
            registerForm.reset();

            setTimeout(() => {
                window.location.href = "/login?registered=true";
            }, 1200);
        } catch (error) {
            SkillSwapAPI.showAlert(
                "authAlert",
                error.message || "Registration failed. Please check your details.",
                "danger"
            );
        } finally {
            SkillSwapAPI.setButtonLoading(submitBtn, false);
        }
    });
}
