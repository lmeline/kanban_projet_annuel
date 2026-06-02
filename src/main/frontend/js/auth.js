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

// --- FORMULAIRES ---

const loginForm = `
    <div id="login-error" class="hidden p-3 mb-4 text-xs text-red-800 bg-red-100 rounded-lg dark:bg-red-900/30 dark:text-red-400 border border-red-200 dark:border-red-800" role="alert"></div>
    <div>
        <label
            for="username"
            class="block text-xs font-bold text-zen-light-text dark:text-zen-dark-text uppercase tracking-wider mb-1"
            >Username</label
        >
        <input
            type="text"
            id="username"
            name="username"
            required
            placeholder="johndoe"
            class="w-full px-4 py-2.5 bg-zen-light-bg dark:bg-zen-dark-bg border border-zen-light-btn dark:border-zen-dark-column rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-zen-light-text/50 dark:placeholder-zen-dark-text/50 text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
        />
    </div>

    <div>
        <label
            for="password"
            class="block text-xs font-bold text-zen-light-text dark:text-zen-dark-text uppercase tracking-wider mb-1"
            >Password</label
        >
        <input
            type="password"
            id="password"
            name="password"
            required
            placeholder="••••••••"
            class="w-full px-4 py-2.5 bg-zen-light-bg dark:bg-zen-dark-bg border border-zen-light-btn dark:border-zen-dark-column rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-zen-light-text/50 dark:placeholder-zen-dark-text/50 text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
        />
    </div>
    <div class="flex items-center justify-between text-xs font-medium text-zen-light-text dark:text-zen-dark-text">
            <label
            class="flex items-center space-x-2 cursor-pointer select-none"
            >
            <input
                type="checkbox"
                name="remember-me"
                class="w-3.5 h-3.5 accent-zen-light-btn dark:accent-zen-dark-btn rounded border-zen-light-btn dark:border-zen-dark-column"
            />
            <span>Remember me</span>
            </label>
            <a
            href="#"
            class="hover:text-zen-light-btn dark:hover:text-zen-dark-btn hover:underline transition"
            >Forgot Password?</a
            >
    </div>

    <button type="submit" class="w-full mt-2 bg-zen-light-btn hover:opacity-90 dark:bg-zen-dark-btn dark:hover:opacity-90 text-white font-semibold py-3 px-4 rounded-xl shadow-md transition-all duration-200 text-sm active:scale-[0.99] transform">
        Login
    </button>
`;

const signupForm = `
    <div id="register-error" class="hidden p-3 mb-4 text-xs text-red-800 bg-red-100 rounded-lg dark:bg-red-900/30 dark:text-red-400 border border-red-200 dark:border-red-800" role="alert"></div>
     <div class="space-y-3">
         <div>
             <label
                for="username"
                class="block text-xs font-bold text-zen-light-text dark:text-zen-dark-text uppercase tracking-wider mb-1"
                >Username</label
            >
            <input
                type="text"
                id="username"
                name="username"
                required
                placeholder="johndoe"
                class="w-full px-4 py-2 bg-zen-light-bg dark:bg-zen-dark-bg border border-zen-light-btn dark:border-zen-dark-column rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-zen-light-text/50 dark:placeholder-zen-dark-text/50 text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
            />
        </div>
        <div>
            <label
                for="email"
                class="block text-xs font-bold text-zen-light-text dark:text-zen-dark-text uppercase tracking-wider mb-1"
                >Email</label
            >
            <input
                type="email"
                id="email"
                name="email"
                required
                placeholder="name@okina.com"
                class="w-full px-4 py-2 bg-zen-light-bg dark:bg-zen-dark-bg border border-zen-light-btn dark:border-zen-dark-column rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-zen-light-text/50 dark:placeholder-zen-dark-text/50 text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
            />
        </div>
        <div>
            <label
                for="password"
                class="block text-xs font-bold text-zen-light-text dark:text-zen-dark-text uppercase tracking-wider mb-1"
                >Password</label
            >
            <input
                type="password"
                id="password"
                name="password"
                required
                placeholder="••••••••"
                class="w-full px-4 py-2 bg-zen-light-bg dark:bg-zen-dark-bg border border-zen-light-btn dark:border-zen-dark-column rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-zen-light-text/50 dark:placeholder-zen-dark-text/50 text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
            />
        </div>
        <div>
             <label
                for="passwordConfirmation"
                class="block text-xs font-bold text-zen-light-text dark:text-zen-dark-text uppercase tracking-wider mb-1"
                >Confirm Password</label
            >
            <input
                type="password"
                id="passwordConfirmation"
                name="passwordConfirmation"
                required
                placeholder="••••••••"
                class="w-full px-4 py-2 bg-zen-light-bg dark:bg-zen-dark-bg border border-zen-light-btn dark:border-zen-dark-column rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-zen-light-text/50 dark:placeholder-zen-dark-text/50 text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
            />
        </div>
    </div>

    <button type="submit" class="w-full mt-4 bg-zen-light-btn hover:opacity-90 dark:bg-zen-dark-btn dark:hover:opacity-90 text-white font-semibold py-3 px-4 rounded-xl shadow-md transition-all duration-200 text-sm active:scale-[0.99] transform">
        S'inscrire
    </button>
`;

document.addEventListener("DOMContentLoaded", () => {
    const loginBtn = document.getElementById("loginBtn");
    const signupBtn = document.getElementById("signupBtn");

    const lightImg = document.getElementById("lightImg");
    const darkImg = document.getElementById("darkImg");

    const formTitle = document.getElementById("formTitle");
    const formContent = document.getElementById("formContent");
    const switchBg = document.getElementById("switchBg");

    const cp = window.contextPath || '';

    if (
        !loginBtn ||
        !signupBtn ||
        !formTitle ||
        !formContent ||
        !switchBg
    ) {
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
                    username: formContent.querySelector("#username").value,
                    password: formContent.querySelector("#password").value
                })
            });
            
            const data = await response.json();
            if (response.ok) {
                if (data.redirectUrl) {
                    window.location.href = cp + data.redirectUrl;
                    return;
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
        
        const username = formContent.querySelector("#username").value;
        const email = formContent.querySelector("#email").value;
        const password = formContent.querySelector("#password").value;
        const passwordConfirmation = formContent.querySelector("#passwordConfirmation").value;

        if (password !== passwordConfirmation) {
            showError("register-error", "Les mots de passe ne correspondent pas.");
            return;
        }
        
        try {
            const response = await fetch(cp + "/api/auth/register", {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify({
                    username,
                    email,
                    password,
                    passwordConfirmation
                })
            });
            
            const data = await response.json();
            if (response.ok) {
                if (data.redirectUrl) {
                    window.location.href = cp + data.redirectUrl;
                    return;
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
        formTitle.textContent = "Login to your Account";
        formContent.innerHTML = loginForm;
        
        formContent.removeEventListener("submit", submitRegister);
        formContent.addEventListener("submit", submitLogin);

        loginBtn.classList.remove("text-zen-light-text", "dark:text-zen-dark-text");
        loginBtn.classList.add("text-zen-dark-text", "dark:text-zen-light-text");
        
        signupBtn.classList.remove("text-zen-dark-text", "dark:text-zen-light-text");
        signupBtn.classList.add("text-zen-light-text", "dark:text-zen-dark-text");

        switchBg.style.left = "4px";
        switchBg.className = "absolute top-1 left-1 h-[calc(100%-8px)] w-[calc(50%-4px)] rounded-lg transition-all duration-300 bg-zen-light-btn dark:bg-zen-dark-btn";
    }

    function showSignup() {
        formTitle.textContent = "Create your Account";
        formContent.innerHTML = signupForm;
        
        formContent.removeEventListener("submit", submitLogin);
        formContent.addEventListener("submit", submitRegister);

        signupBtn.classList.remove("text-zen-light-text", "dark:text-zen-dark-text");
        signupBtn.classList.add("text-zen-dark-text", "dark:text-zen-light-text");
        
        loginBtn.classList.remove("text-zen-dark-text", "dark:text-zen-light-text");
        loginBtn.classList.add("text-zen-light-text", "dark:text-zen-dark-text");

        switchBg.style.left = "calc(50% - 4px)";
        switchBg.className = "absolute top-1 left-1 h-[calc(100%-8px)] w-[calc(50%-4px)] rounded-lg transition-all duration-300 bg-zen-light-btn dark:bg-zen-dark-btn";
    }

    loginBtn.addEventListener("click", showLogin);
    signupBtn.addEventListener("click", showSignup);

    showLogin();
});
