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
  var API_USER_BOARDS = (
    /*[[@{/api/user-boards}]]*/
    "/api/user-boards"
  );
  var BOARD_LINK_PREFIX = (
    /*[[@{/boards/}]]*/
    "/boards/"
  );
  var loadingEl = document.getElementById("boardsLoading");
  var emptyEl = document.getElementById("boardsEmpty");
  var gridEl = document.getElementById("boardsGrid");
  var moreEl = document.getElementById("boardsMore");
  var moreBtn = document.getElementById("loadMoreBtn");
  var newBoardCard = gridEl.querySelector(".card-new");
  var currentPage = 1;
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
      return "il y a " + diffMin + " min";
    const diffH = Math.floor(diffMin / 60);
    if (diffH < 24)
      return "il y a " + diffH + " h";
    const diffD = Math.floor(diffH / 24);
    if (diffD < 7)
      return "il y a " + diffD + " j";
    return date.toLocaleDateString("fr-FR", { day: "numeric", month: "short" });
  }
  async function fetchBoards(page) {
    const res = await fetch(API_USER_BOARDS + "?page=" + page, {
      credentials: "same-origin",
      headers: { "Accept": "application/json" }
    });
    if (!res.ok)
      throw new Error("HTTP " + res.status);
    return res.json();
  }
  function renderBoards(boards) {
    boards.forEach(function(board) {
      const card = document.createElement("a");
      card.className = "card";
      card.href = BOARD_LINK_PREFIX + board.id;
      if (board.color)
        card.style.borderColor = board.color;
      card.innerHTML = '<div class="card-icon"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#888" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/></svg></div><p class="card-title"></p><p class="card-sub"></p>';
      card.querySelector(".card-title").textContent = board.title;
      card.querySelector(".card-sub").textContent = formatRelative(board.lastActivityAt);
      gridEl.insertBefore(card, newBoardCard);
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
  document.addEventListener("DOMContentLoaded", async function() {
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
    } catch (e) {
      loadingEl.innerHTML = "<p>Erreur de chargement.</p>";
      console.error(e);
    }
  });
  moreBtn.addEventListener("click", function() {
    loadPage(currentPage + 1).catch(function(e) {
      console.error(e);
    });
  });

  // src/main/frontend/js/app.js
  document.addEventListener("DOMContentLoaded", () => {
    console.log("Kanban front bundle loaded");
  });
})();
