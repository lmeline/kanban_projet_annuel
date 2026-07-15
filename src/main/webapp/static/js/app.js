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
      formTitle.textContent = "Cr\xE9ez votre compte";
      loginForm.classList.add("hidden");
      signupForm.classList.remove("hidden");
      signupBtn.classList.remove("text-zen-light-text", "dark:text-zen-dark-text", "text-zen-dark-text", "dark:text-zen-light-text", "text-zen-dark-column");
      signupBtn.classList.add("text-zen-dark-text");
      loginBtn.classList.remove("text-zen-dark-text", "dark:text-zen-light-text", "text-zen-dark-column");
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
  var MEMBER_AVATAR_COLORS = [
    "bg-red-400",
    "bg-orange-400",
    "bg-amber-500",
    "bg-lime-500",
    "bg-emerald-500",
    "bg-sky-500",
    "bg-violet-500",
    "bg-pink-500"
  ];
  var MAX_VISIBLE_MEMBERS = 4;
  function createMemberAvatar(label, colorClass, title) {
    const avatar = document.createElement("div");
    avatar.className = `w-6 h-6 rounded-full ring-2 ring-zen-light-card dark:ring-zen-dark-card flex items-center justify-center text-[9px] font-bold text-white ${colorClass}`;
    avatar.title = title;
    avatar.textContent = label;
    return avatar;
  }
  function buildMemberAvatars(members) {
    const container = document.createElement("div");
    container.className = "flex items-center -space-x-2";
    if (!members || members.length === 0)
      return container;
    members.slice(0, MAX_VISIBLE_MEMBERS).forEach((member) => {
      const initial = (member.username || "?").trim().charAt(0).toUpperCase() || "?";
      const colorClass = MEMBER_AVATAR_COLORS[member.colorBucket % MEMBER_AVATAR_COLORS.length];
      container.appendChild(createMemberAvatar(initial, colorClass, member.username));
    });
    const remaining = members.length - MAX_VISIBLE_MEMBERS;
    if (remaining > 0) {
      const extra = document.createElement("div");
      extra.className = "w-6 h-6 rounded-full ring-2 ring-zen-light-card dark:ring-zen-dark-card flex items-center justify-center text-[9px] font-bold text-zen-light-text dark:text-white bg-[#e6e1d6] dark:bg-[#544c44]";
      extra.textContent = `+${remaining}`;
      container.appendChild(extra);
    }
    return container;
  }
  function createBoardCard(board, linkPrefix) {
    const card = document.createElement("a");
    card.className = "bg-zen-light-card dark:bg-zen-dark-card p-6 rounded-2xl shadow-sm border border-[#e6e1d6] dark:border-[#544c44] hover:shadow-md dark:hover:border-zen-dark-btn transition-all cursor-pointer flex flex-col justify-between min-h-[140px]";
    card.href = linkPrefix + board.id;
    if (board.color)
      card.style.borderColor = board.color;
    card.innerHTML = `
        <p class="card-title text-xs font-bold uppercase tracking-widest text-zen-light-text dark:text-white truncate"></p>
        <div class="card-bottom-row flex items-center justify-between mt-3">
            <div class="flex items-center gap-3 text-[#8c7e6d] dark:text-[#a39485] text-[10px]">
                <span class="flex items-center space-x-1"><i class="fa-solid fa-list-check"></i> <span class="card-tasks-count"></span></span>
                <span class="flex items-center space-x-1"><i class="fa-regular fa-clock"></i> <span class="card-sub"></span></span>
            </div>
        </div>
    `;
    card.querySelector(".card-title").textContent = board.title;
    card.querySelector(".card-tasks-count").textContent = board.tasksCount ?? 0;
    card.querySelector(".card-sub").textContent = formatRelative(board.lastActivityAt);
    card.querySelector(".card-bottom-row").prepend(buildMemberAvatars(board.members));
    return card;
  }
  var PRIORITY_BADGE_CLASSES = {
    LOW: "bg-emerald-500/15 text-emerald-600 dark:text-emerald-400",
    MEDIUM: "bg-amber-500/15 text-amber-600 dark:text-amber-400",
    HIGH: "bg-red-500/15 text-red-600 dark:text-red-400"
  };
  function createTaskCard(task, boardLinkPrefix) {
    const card = document.createElement("a");
    card.className = "bg-zen-light-card dark:bg-zen-dark-card p-6 rounded-2xl shadow-sm border border-[#e6e1d6] dark:border-[#544c44] hover:shadow-md transition cursor-pointer flex flex-col justify-between min-h-[140px]";
    card.href = boardLinkPrefix + task.boardId;
    card.innerHTML = `
        <h3 class="task-title text-xs font-bold uppercase tracking-widest text-zen-light-text dark:text-white"></h3>
        <div class="flex items-center justify-between text-[#8c7e6d] dark:text-[#a39485] text-[10px] mt-4">
            <span class="task-priority text-[9px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full whitespace-nowrap"></span>
            <div class="flex items-center gap-3">
                <span class="flex items-center space-x-1"><i class="fa-regular fa-comment"></i> <span class="task-comments"></span></span>
                <span class="flex items-center space-x-1"><i class="fa-regular fa-clock"></i> <span class="task-activity"></span></span>
            </div>
        </div>
    `;
    card.querySelector(".task-title").textContent = task.title;
    card.querySelector(".task-comments").textContent = task.commentsCount ?? 0;
    card.querySelector(".task-activity").textContent = formatRelative(task.lastActivityAt);
    const priorityEl = card.querySelector(".task-priority");
    if (task.priority) {
      priorityEl.textContent = task.priority;
      priorityEl.className += ` ${PRIORITY_BADGE_CLASSES[task.priority] || "bg-[#e6e1d6] dark:bg-[#544c44] text-[#8c7e6d] dark:text-[#a39485]"}`;
    }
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
  document.addEventListener("DOMContentLoaded", () => {
    const loadingEl = document.getElementById("tasksLoading");
    const emptyEl = document.getElementById("tasksEmpty");
    const gridEl = document.getElementById("tasksGrid");
    const moreEl = document.getElementById("tasksMore");
    const moreBtn = document.getElementById("loadMoreTasksBtn");
    if (!loadingEl || !emptyEl || !gridEl || !moreEl || !moreBtn) {
      return;
    }
    const cp = window.contextPath || "";
    const API_USER_TASKS = `${cp}/api/user-tasks`;
    const BOARD_LINK_PREFIX = `${cp}/boards/`;
    let currentPage = 1;
    async function fetchTasks(page) {
      const response = await fetch(`${API_USER_TASKS}?page=${page}`, {
        credentials: "same-origin",
        headers: { "Accept": "application/json" }
      });
      if (!response.ok)
        throw new Error(`HTTP ${response.status}`);
      return response.json();
    }
    function renderTasks(tasks) {
      tasks.forEach((task) => {
        gridEl.appendChild(createTaskCard(task, BOARD_LINK_PREFIX));
      });
    }
    async function loadPage(page) {
      moreBtn.disabled = true;
      try {
        const result = await fetchTasks(page);
        renderTasks(result.items);
        moreEl.style.display = result.hasNext ? "block" : "none";
        currentPage = page;
      } finally {
        moreBtn.disabled = false;
      }
    }
    async function init() {
      try {
        const result = await fetchTasks(1);
        loadingEl.style.display = "none";
        if (result.items.length === 0) {
          emptyEl.style.display = "block";
          return;
        }
        gridEl.style.display = "grid";
        renderTasks(result.items);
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
  var COLOR_PALETTE = [
    "#EF4444",
    "#F97316",
    "#F59E0B",
    "#EAB308",
    "#84CC16",
    "#22C55E",
    "#10B981",
    "#14B8A6",
    "#06B6D4",
    "#0EA5E9",
    "#3B82F6",
    "#6366F1",
    "#8B5CF6",
    "#A855F7",
    "#D946EF",
    "#EC4899",
    "#92400E",
    "#6B7280",
    "#1F2937",
    "#9CA3AF"
  ];
  function initColorPicker(input) {
    const wrapper = document.createElement("div");
    wrapper.className = "color-picker";
    input.parentNode.insertBefore(wrapper, input);
    wrapper.appendChild(input);
    const initial = (input.value || "#3B82F6").toLowerCase();
    const swatch = document.createElement("button");
    swatch.type = "button";
    swatch.className = "color-picker-swatch";
    input.className.split(/\s+/).filter(Boolean).forEach((c) => swatch.classList.add(c));
    swatch.style.background = initial;
    wrapper.appendChild(swatch);
    const popover = document.createElement("div");
    popover.className = "color-picker-popover";
    for (const color of COLOR_PALETTE) {
      const option = document.createElement("button");
      option.type = "button";
      option.className = "color-picker-option";
      option.dataset.color = color;
      option.style.background = color;
      if (color.toLowerCase() === initial)
        option.classList.add("selected");
      popover.appendChild(option);
    }
    wrapper.appendChild(popover);
    swatch.addEventListener("click", (e) => {
      e.stopPropagation();
      popover.classList.toggle("open");
    });
    popover.addEventListener("click", (e) => {
      const opt = e.target.closest(".color-picker-option");
      if (!opt)
        return;
      input.value = opt.dataset.color;
      swatch.style.background = opt.dataset.color;
      popover.querySelectorAll(".selected").forEach((s) => s.classList.remove("selected"));
      opt.classList.add("selected");
      popover.classList.remove("open");
    });
  }
  document.addEventListener("click", () => {
    document.querySelectorAll(".color-picker-popover.open").forEach((p) => p.classList.remove("open"));
  });
  document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("newBoardModal");
    if (!modal)
      return;
    const cp = window.contextPath || "";
    const API_BOARD_CHECKOUT = `${cp}/api/payments/board-checkout`;
    const csrf = document.querySelector('meta[name="csrf-token"]')?.content || "";
    const openBtn = document.getElementById("newBoardBtn");
    const newBoardCard = document.querySelector(".card-new");
    const nameInput = document.getElementById("nbName");
    const colorInput = document.getElementById("nbColor");
    const errorEl = document.getElementById("nbError");
    const continueBtn = document.getElementById("nbContinue");
    const cancelBtn = document.getElementById("nbCancel");
    initColorPicker(colorInput);
    function openModal(e) {
      if (e)
        e.preventDefault();
      errorEl.textContent = "";
      nameInput.value = "";
      continueBtn.disabled = false;
      modal.style.display = "flex";
      nameInput.focus();
    }
    function closeModal() {
      modal.style.display = "none";
    }
    if (openBtn)
      openBtn.addEventListener("click", openModal);
    if (newBoardCard)
      newBoardCard.addEventListener("click", openModal);
    cancelBtn.addEventListener("click", closeModal);
    modal.addEventListener("click", (e) => {
      if (e.target === modal)
        closeModal();
    });
    continueBtn.addEventListener("click", async () => {
      const name = nameInput.value.trim();
      if (!name) {
        errorEl.textContent = "Le nom est requis";
        return;
      }
      continueBtn.disabled = true;
      try {
        const response = await fetch(API_BOARD_CHECKOUT, {
          method: "POST",
          credentials: "same-origin",
          headers: { "Content-Type": "application/json", "Accept": "application/json", "X-CSRF-Token": csrf },
          body: JSON.stringify({ name, color: colorInput.value.toUpperCase() })
        });
        if (!response.ok)
          throw new Error(`HTTP ${response.status}`);
        const data = await response.json();
        window.location = data.checkoutUrl;
      } catch (error) {
        console.error(error);
        errorEl.textContent = "Erreur lors de la cr\xE9ation de la session de paiement.";
        continueBtn.disabled = false;
      }
    });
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

  // src/main/frontend/js/pages/payment-success.js
  document.addEventListener("DOMContentLoaded", () => {
    const spinner = document.getElementById("spinner");
    const msg = document.getElementById("msg");
    const homeLink = document.getElementById("homeLink");
    if (!spinner || !msg || !homeLink) {
      return;
    }
    const cp = window.contextPath || "";
    const BOARD_PREFIX = `${cp}/boards/`;
    const HOME_URL = `${cp}/home`;
    homeLink.href = HOME_URL;
    const boardId = new URLSearchParams(window.location.search).get("board_id");
    let tries = 0;
    function showHomeLink(text) {
      spinner.style.display = "none";
      msg.textContent = text;
      homeLink.classList.remove("hidden");
    }
    async function poll() {
      tries++;
      try {
        const res = await fetch(BOARD_PREFIX + boardId, {
          credentials: "same-origin",
          headers: { "Accept": "text/html" }
        });
        if (res.ok) {
          window.location = BOARD_PREFIX + boardId;
          return;
        }
      } catch (e) {
        console.error(e);
      }
      if (tries > 40) {
        showHomeLink("Ton tableau arrive dans un instant.");
        return;
      }
      setTimeout(poll, 1500);
    }
    if (boardId) {
      poll();
    } else {
      showHomeLink("Session introuvable.");
    }
  });

  // src/main/frontend/js/app.js
  document.addEventListener("DOMContentLoaded", () => {
    console.log("Kanban front bundle loaded");
  });
})();
