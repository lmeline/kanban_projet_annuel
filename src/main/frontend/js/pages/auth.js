// --- UTILS ---
function showError(id, message) {
    const errorEl = document.getElementById(id);
    if (errorEl) {
        errorEl.textContent = message;
        errorEl.classList.remove('hidden');
    }
}

function hideError(id) {
    const errorEl = document.getElementById(id);
    if (errorEl) {
        errorEl.classList.add('hidden');
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const loginBtn = document.getElementById("loginBtn");
    const signupBtn = document.getElementById("signupBtn");

    const formTitle = document.getElementById("formTitle");
    const loginForm = document.getElementById("loginForm");
    const signupForm = document.getElementById("signupForm");
    const switchBg = document.getElementById("switchBg");

    const cp = window.contextPath || '';

    if (!loginBtn || !signupBtn || !formTitle || !loginForm || !signupForm || !switchBg) {
        console.log({loginBtn, signupBtn, formTitle, loginForm, signupForm, switchBg});
        return;
    }

    async function submitLogin(event) {
        event.preventDefault();
        hideError("login-error");
        try {
            const response = await fetch(cp + "/api/auth/login", {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify({
                    username: document.getElementById("login-username").value,
                    password: document.getElementById("login-password").value
                })
            });

            const data = await response.json();
            if (response.ok) {
                if (data.redirectUrl) {
                    window.location.href = cp + data.redirectUrl;
                }
            } else {
                showError("login-error", data.error || "Identifiants invalides.");
            }
        } catch (error) {
            console.error(error);
            showError("login-error", "Une erreur est survenue.");
        }
    }

    async function submitRegister(event) {
        event.preventDefault();
        hideError("register-error");

        const username = document.getElementById("signup-username").value;
        const email = document.getElementById("signup-email").value;
        const password = document.getElementById("signup-password").value;
        const passwordConfirmation = document.getElementById("signup-passwordConfirmation").value;

        if (password !== passwordConfirmation) {
            showError("register-error", "Les mots de passe ne correspondent pas.");
            return;
        }

        try {
            const response = await fetch(cp + "/api/auth/register", {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify({username, email, password, passwordConfirmation})
            });

            const data = await response.json();
            if (response.ok) {
                if (data.redirectUrl) {
                    window.location.href = cp + data.redirectUrl;
                }
            } else {
                showError("register-error", data.error || "Inscription impossible.");
            }
        } catch (error) {
            console.error(error);
            showError("register-error", "Une erreur est survenue.");
        }
    }

    function showLogin() {
        formTitle.textContent = "Connectez-vous ";
        signupForm.classList.add("hidden");
        loginForm.classList.remove("hidden");

        loginBtn.classList.remove("text-zen-light-text", "dark:text-zen-dark-text", "text-zen-dark-text", "dark:text-zen-light-text", "text-zen-dark-column");
        loginBtn.classList.add("text-zen-dark-text");

        signupBtn.classList.remove("text-zen-dark-text", "dark:text-zen-light-text", "text-zen-dark-column");
        signupBtn.classList.add("text-zen-light-text", "dark:text-zen-dark-text");

        switchBg.style.left = "4px";
    }

    function showSignup() {

        formTitle.textContent = "Créez votre compte";
        loginForm.classList.add("hidden");
        signupForm.classList.remove("hidden");

        signupBtn.classList.remove("text-zen-light-text", "dark:text-zen-dark-text", "text-zen-dark-text", "dark:text-zen-light-text", "text-zen-dark-column");
        signupBtn.classList.add("text-zen-dark-text");

        loginBtn.classList.remove("text-zen-dark-text", "dark:text-zen-light-text", "text-zen-dark-column");
        loginBtn.classList.add("text-zen-light-text", "dark:text-zen-dark-text");

        switchBg.style.left = "calc(50% - 4px)";
    }

    switchBg.className = "absolute top-1 left-1 h-[calc(100%-8px)] w-[calc(50%-4px)] rounded-lg transition-all duration-300 bg-zen-light-btn dark:bg-zen-dark-column";

    loginForm.addEventListener("submit", submitLogin);
    signupForm.addEventListener("submit", submitRegister);

    loginBtn.addEventListener("click", showLogin);
    signupBtn.addEventListener("click", showSignup);

    showLogin();
});