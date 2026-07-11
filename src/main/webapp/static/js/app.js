(() => {
  // src/main/frontend/js/pages/auth.js
  function showError(id, message) {
    const errorEl = document.getElementById(id);
    if (errorEl) {
      errorEl.textContent = message;
      errorEl.classList.remove("hidden");
    }
  }
  function hideError(id) {
    const errorEl = document.getElementById(id);
    if (errorEl) {
      errorEl.classList.add("hidden");
    }
  }
  document.addEventListener("DOMContentLoaded", () => {
    const loginBtn = document.getElementById("loginBtn");
    const signupBtn = document.getElementById("signupBtn");
    const formTitle = document.getElementById("formTitle");
    const loginForm = document.getElementById("loginForm");
    const signupForm = document.getElementById("signupForm");
    const switchBg = document.getElementById("switchBg");
    const cp = window.contextPath || "";
    if (!loginBtn || !signupBtn || !formTitle || !loginForm || !signupForm || !switchBg) {
      console.log({ loginBtn, signupBtn, formTitle, loginForm, signupForm, switchBg });
      return;
    }
    async function submitLogin(event) {
      event.preventDefault();
      hideError("login-error");
      try {
        const response = await fetch(cp + "/api/auth/login", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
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
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ username, email, password, passwordConfirmation })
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
      formTitle.textContent = "Login to your Account";
      signupForm.classList.add("hidden");
      loginForm.classList.remove("hidden");
      loginBtn.classList.remove("text-zen-light-text", "dark:text-zen-dark-text");
      loginBtn.classList.add("text-zen-dark-text", "dark:text-zen-light-text");
      signupBtn.classList.remove("text-zen-dark-text", "dark:text-zen-light-text");
      signupBtn.classList.add("text-zen-light-text", "dark:text-zen-dark-text");
      switchBg.style.left = "4px";
    }
    function showSignup() {
      formTitle.textContent = "Create your Account";
      loginForm.classList.add("hidden");
      signupForm.classList.remove("hidden");
      signupBtn.classList.remove("text-zen-light-text", "dark:text-zen-dark-text");
      signupBtn.classList.add("text-zen-dark-text", "dark:text-zen-light-text");
      loginBtn.classList.remove("text-zen-dark-text", "dark:text-zen-light-text");
      loginBtn.classList.add("text-zen-light-text", "dark:text-zen-dark-text");
      switchBg.style.left = "calc(50% - 4px)";
    }
    switchBg.className = "absolute top-1 left-1 h-[calc(100%-8px)] w-[calc(50%-4px)] rounded-lg transition-all duration-300 bg-zen-light-btn dark:bg-zen-dark-btn";
    loginForm.addEventListener("submit", submitLogin);
    signupForm.addEventListener("submit", submitRegister);
    loginBtn.addEventListener("click", showLogin);
    signupBtn.addEventListener("click", showSignup);
    showLogin();
  });

  // src/main/frontend/js/pages/dashboard.js
  function formatRelative(raw) {
    if (!raw)
      return "";
    const date = new Date(raw.replace(" ", "T"));
    if (isNaN(date.getTime()))
      return raw;
    const diffMin = Math.floor((Date.now() - date.getTime()) / 6e4);
    if (diffMin < 1)
      return "\xE0 l'instant";
    if (diffMin < 60)
      return `il y a ${diffMin} min`;
    const diffH = Math.floor(diffMin / 60);
    if (diffH < 24)
      return `il y a ${diffH} h`;
    const diffD = Math.floor(diffH / 24);
    if (diffD < 7)
      return `il y a ${diffD} j`;
    return date.toLocaleDateString("fr-FR", { day: "numeric", month: "short" });
  }
  function createBoardCard(board, linkPrefix) {
    const card = document.createElement("a");
    card.className = "bg-zen-light-card dark:bg-zen-dark-card p-6 rounded-2xl shadow-sm border border-[#e6e1d6] dark:border-[#544c44] hover:shadow-md dark:hover:border-zen-dark-btn transition-all cursor-pointer flex flex-col justify-between min-h-[140px]";
    card.href = linkPrefix + board.id;
    if (board.color)
      card.style.borderColor = board.color;
    card.innerHTML = `
        <div class="text-[#8c7e6d] dark:text-[#a39485]">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <rect x="3" y="3" width="7" height="7" rx="1"/>
                <rect x="14" y="3" width="7" height="7" rx="1"/>
                <rect x="3" y="14" width="7" height="7" rx="1"/>
                <rect x="14" y="14" width="7" height="7" rx="1"/>
            </svg>
        </div>
        <p class="card-title text-sm font-semibold text-zen-light-text dark:text-white truncate"></p>
        <p class="card-sub text-[10px] uppercase tracking-widest text-[#8c7e6d] dark:text-[#a39485] mt-1"></p>
    `;
    card.querySelector(".card-title").textContent = board.title;
    card.querySelector(".card-sub").textContent = formatRelative(board.lastActivityAt);
    return card;
  }
  document.addEventListener("DOMContentLoaded", () => {
    const loadingEl = document.getElementById("boardsLoading");
    const emptyEl = document.getElementById("boardsEmpty");
    const gridEl = document.getElementById("boardsGrid");
    const moreEl = document.getElementById("boardsMore");
    const moreBtn = document.getElementById("loadMoreBtn");
    if (!loadingEl || !emptyEl || !gridEl || !moreEl || !moreBtn) {
      return;
    }
    const cp = window.contextPath || "";
    const API_USER_BOARDS = `${cp}/api/user-boards`;
    const BOARD_LINK_PREFIX = `${cp}/boards/`;
    const newBoardCard = gridEl.querySelector(".card-new");
    let currentPage = 1;
    async function fetchBoards(page) {
      const response = await fetch(`${API_USER_BOARDS}?page=${page}`, {
        credentials: "same-origin",
        headers: { "Accept": "application/json" }
      });
      if (!response.ok)
        throw new Error(`HTTP ${response.status}`);
      return response.json();
    }
    function renderBoards(boards) {
      boards.forEach((board) => {
        gridEl.insertBefore(createBoardCard(board, BOARD_LINK_PREFIX), newBoardCard);
      });
    }
    async function loadPage(page) {
      moreBtn.disabled = true;
      try {
        const result = await fetchBoards(page);
        renderBoards(result.items);
        moreEl.style.display = result.hasNext ? "block" : "none";
        currentPage = page;
      } finally {
        moreBtn.disabled = false;
      }
    }
    async function init() {
      try {
        const result = await fetchBoards(1);
        loadingEl.style.display = "none";
        if (result.items.length === 0) {
          emptyEl.style.display = "block";
          return;
        }
        gridEl.style.display = "grid";
        renderBoards(result.items);
        if (result.hasNext)
          moreEl.style.display = "block";
      } catch (error) {
        loadingEl.innerHTML = "<p>Erreur de chargement.</p>";
        console.error(error);
      }
    }
    moreBtn.addEventListener("click", () => {
      loadPage(currentPage + 1).catch((error) => console.error(error));
    });
    init();
  });

  // src/main/frontend/js/pages/info.js
  document.addEventListener("DOMContentLoaded", () => {
    const profileForm = document.getElementById("profileForm");
    const passwordForm = document.getElementById("passwordForm");
    if (!profileForm || !passwordForm) {
      return;
    }
    const cp = window.contextPath || "";
    const paths = {
      profile: `${cp}/api/user/update-infos`,
      password: `${cp}/api/user/change-password`
    };
    const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute("content");
    function showFieldErrors(prefix, errors) {
      Object.keys(errors).forEach((key) => {
        const span = document.getElementById("err-" + prefix + "-" + key);
        const input = span ? span.closest("div").querySelector("input") : null;
        if (span) {
          span.textContent = errors[key];
          span.classList.remove("hidden");
        }
        if (input)
          input.classList.add("border-red-400");
      });
    }
    function clearFieldErrors(prefix) {
      document.querySelectorAll('[id^="err-' + prefix + '-"]').forEach((span) => {
        span.classList.add("hidden");
        span.textContent = "";
        const input = span.closest("div").querySelector("input");
        if (input)
          input.classList.remove("border-red-400");
      });
    }
    function notify(id, message, type) {
      const el = document.getElementById(id);
      el.textContent = message;
      el.className = type === "success" ? "mb-4 px-3 py-2 rounded-lg text-xs bg-emerald-50 text-emerald-700 border border-emerald-200 dark:bg-emerald-950/30 dark:text-emerald-400 dark:border-emerald-900/50" : "mb-4 px-3 py-2 rounded-lg text-xs bg-red-50 text-red-700 border border-red-200 dark:bg-red-950/30 dark:text-red-400 dark:border-red-900/50";
      setTimeout(() => {
        el.classList.add("hidden");
      }, 5e3);
    }
    function setLoading(btnId, loading, originalText) {
      const el = document.getElementById(btnId);
      el.disabled = loading;
      el.innerHTML = loading ? '<span class="spinner"></span>Envoi...' : originalText;
    }
    profileForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      clearFieldErrors("profile");
      setLoading("btn-profile", true);
      try {
        const resp = await fetch(paths.profile, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrfToken
          },
          body: JSON.stringify({
            userName: document.getElementById("userName").value,
            email: document.getElementById("email").value
          })
        });
        const data = await resp.json().catch(() => ({}));
        if (resp.ok) {
          notify("notif-profile", "Profil mis \xE0 jour.", "success");
        } else if (data.errors) {
          showFieldErrors("profile", data.errors);
        } else {
          notify("notif-profile", data.error || "Erreur inconnue.", "error");
        }
      } catch (ex) {
        notify("notif-profile", "Erreur r\xE9seau.", "error");
      } finally {
        setLoading("btn-profile", false, "Enregistrer");
      }
    });
    passwordForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      clearFieldErrors("password");
      const newPwd = document.getElementById("newPassword").value;
      const confirmPwd = document.getElementById("newPasswordConfirmation").value;
      if (newPwd !== confirmPwd) {
        showFieldErrors("password", { newPasswordConfirmation: "Les mots de passe ne correspondent pas." });
        return;
      }
      setLoading("btn-password", true);
      try {
        const resp = await fetch(paths.password, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "X-CSRF-Token": csrfToken
          },
          body: JSON.stringify({
            currentPassword: document.getElementById("currentPassword").value,
            newPassword: newPwd,
            newPasswordConfirmation: confirmPwd
          })
        });
        const data = await resp.json().catch(() => ({}));
        if (resp.ok) {
          notify("notif-password", "Mot de passe modifi\xE9.", "success");
          e.target.reset();
        } else if (data.errors) {
          showFieldErrors("password", data.errors);
        } else {
          notify("notif-password", data.error || "Erreur inconnue.", "error");
        }
      } catch (ex) {
        notify("notif-password", "Erreur r\xE9seau.", "error");
      } finally {
        setLoading("btn-password", false, "Mettre \xE0 jour");
      }
    });
  });

  // src/main/frontend/js/app.js
  document.addEventListener("DOMContentLoaded", () => {
    console.log("Kanban front bundle loaded");
  });
})();
