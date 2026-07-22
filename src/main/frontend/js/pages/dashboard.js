// --- UTILS ---
function formatRelative(raw) {
    if (!raw) return '';

    const date = new Date(raw.replace(' ', 'T'));
    if (isNaN(date.getTime())) return raw;

    const diffMin = Math.floor((Date.now() - date.getTime()) / 60000);
    if (diffMin < 1) return "à l'instant";
    if (diffMin < 60) return `il y a ${diffMin} min`;

    const diffH = Math.floor(diffMin / 60);
    if (diffH < 24) return `il y a ${diffH} h`;

    const diffD = Math.floor(diffH / 24);
    if (diffD < 7) return `il y a ${diffD} j`;

    return date.toLocaleDateString('fr-FR', {day: 'numeric', month: 'short'});
}

const MAX_VISIBLE_MEMBERS = 4;

function diceBearAvatarUrl(seed) {
    return `https://api.dicebear.com/10.x/lorelei-neutral/svg?seed=${encodeURIComponent(seed)}`;
}

function createMemberAvatar(seed, title) {
    const avatar = document.createElement('div');
    avatar.className = 'w-6 h-6 rounded-full ring-2 ring-zen-light-card dark:ring-zen-dark-card overflow-hidden flex items-center justify-center';
    avatar.title = title;
    const img = document.createElement('img');
    img.src = diceBearAvatarUrl(seed);
    img.alt = '';
    img.className = 'w-full h-full object-cover';
    img.setAttribute('aria-hidden', 'true');
    avatar.appendChild(img);
    return avatar;
}

function buildMemberAvatars(members) {
    const container = document.createElement('div');
    container.className = 'flex items-center -space-x-2';
    if (!members || members.length === 0) return container;

    members.slice(0, MAX_VISIBLE_MEMBERS).forEach((member) => {
        container.appendChild(createMemberAvatar(member.id, member.username));
    });

    const remaining = members.length - MAX_VISIBLE_MEMBERS;
    if (remaining > 0) {
        const extra = document.createElement('div');
        extra.className = 'w-6 h-6 rounded-full ring-2 ring-zen-light-card dark:ring-zen-dark-card flex items-center justify-center text-[9px] font-bold text-zen-light-text dark:text-zen-dark-text bg-zen-light-bg dark:bg-zen-dark-bg';
        extra.textContent = `+${remaining}`;
        container.appendChild(extra);
    }

    return container;
}

function createBoardCard(board, linkPrefix) {
    const card = document.createElement('a');
    card.className = 'bg-zen-light-card dark:bg-zen-dark-card p-6 rounded-2xl shadow-sm border border-zen-light-border dark:border-zen-dark-border hover:shadow-md dark:hover:border-zen-dark-border transition-all cursor-pointer flex flex-col justify-between min-h-[140px]';
    card.href = linkPrefix + board.id;
    if (board.color) card.style.borderColor = board.color;

    card.innerHTML = `
        <p class="card-title text-xs font-bold uppercase tracking-widest text-zen-light-text dark:text-zen-dark-text truncate"></p>
        <div class="card-bottom-row flex items-center justify-between mt-3">
            <div class="flex items-center gap-3 text-zen-light-text dark:text-zen-dark-text text-[10px]">
                <span class="flex items-center space-x-1"><i class="fa-solid fa-list-check"></i> <span class="card-tasks-count"></span></span>
                <span class="flex items-center space-x-1"><i class="fa-regular fa-clock"></i> <span class="card-sub"></span></span>
            </div>
        </div>
    `;
    card.querySelector('.card-title').textContent = board.title;
    card.querySelector('.card-tasks-count').textContent = board.tasksCount ?? 0;
    card.querySelector('.card-sub').textContent = formatRelative(board.lastActivityAt);
    card.querySelector('.card-bottom-row').prepend(buildMemberAvatars(board.members));

    return card;
}

const PRIORITY_BADGE_CLASSES = {
    LOW: 'bg-emerald-500/15 text-emerald-600 dark:text-emerald-400',
    MEDIUM: 'bg-amber-500/15 text-amber-600 dark:text-amber-400',
    HIGH: 'bg-red-500/15 text-red-600 dark:text-red-400'
};

function createTaskCard(task, boardLinkPrefix) {
    const card = document.createElement('a');
    card.className = 'bg-zen-light-card dark:bg-zen-dark-card p-6 rounded-2xl shadow-sm border border-zen-light-border dark:border-zen-dark-border hover:shadow-md transition cursor-pointer flex flex-col justify-between min-h-[140px]';
    card.href = `${boardLinkPrefix}${task.boardId}?openTask=${encodeURIComponent(task.id)}`;

    card.innerHTML = `
        <div>
            <h3 class="task-title text-xs font-bold uppercase tracking-widest text-zen-light-text dark:text-zen-dark-text"></h3>
            <span class="task-board flex items-center gap-1 text-[10px] text-zen-light-text dark:text-zen-dark-text opacity-70 mt-1"><span class="task-board-name truncate min-w-0"></span></span>
        </div>
        <div class="flex items-center justify-between text-zen-light-text dark:text-zen-dark-text text-[10px] mt-4">
            <div class="flex items-center gap-1.5">
                <span class="task-priority text-[9px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full whitespace-nowrap"></span>
                <span class="task-type text-[9px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-full whitespace-nowrap bg-zen-light-bg dark:bg-zen-dark-bg text-zen-light-text dark:text-zen-dark-text"></span>
            </div>
            <div class="flex items-center gap-3">
                <span class="flex items-center space-x-1"><i class="fa-regular fa-comment"></i> <span class="task-comments"></span></span>
                <span class="flex items-center space-x-1"><i class="fa-regular fa-clock"></i> <span class="task-activity"></span></span>
            </div>
        </div>
    `;
    card.querySelector('.task-title').textContent = task.title;
    card.querySelector('.task-comments').textContent = task.commentsCount ?? 0;
    card.querySelector('.task-activity').textContent = formatRelative(task.lastActivityAt);

    const typeEl = card.querySelector('.task-type');
    if (task.taskTypeName) {
        typeEl.textContent = task.taskTypeName;
        if (task.taskTypeColor) {
            const alpha = Math.round(0.18 * 255).toString(16).padStart(2, '0');
            typeEl.style.background = task.taskTypeColor + alpha;
            typeEl.style.color = task.taskTypeColor;
        }
    } else {
        typeEl.remove();
    }

    const boardEl = card.querySelector('.task-board');
    if (task.boardName) {
        boardEl.querySelector('.task-board-name').textContent = task.boardName;
    } else {
        boardEl.remove();
    }

    const priorityEl = card.querySelector('.task-priority');
    if (task.priority) {
        priorityEl.textContent = task.priority;
        priorityEl.className += ` ${PRIORITY_BADGE_CLASSES[task.priority] || 'bg-zen-light-bg dark:bg-zen-dark-bg text-zen-light-text dark:text-zen-dark-text'}`;
    }

    return card;
}

document.addEventListener('DOMContentLoaded', () => {
    const loadingEl = document.getElementById('boardsLoading');
    const emptyEl = document.getElementById('boardsEmpty');
    const gridEl = document.getElementById('boardsGrid');
    const moreEl = document.getElementById('boardsMore');
    const moreBtn = document.getElementById('loadMoreBtn');

    if (!loadingEl || !emptyEl || !gridEl || !moreEl || !moreBtn) {
        return;
    }

    const cp = window.contextPath || '';
    const API_USER_BOARDS = `${cp}/api/user-boards`;
    const BOARD_LINK_PREFIX = `${cp}/boards/`;
    const newBoardCard = gridEl.querySelector('.card-new');

    let currentPage = 1;
    let hasNext = false;
    const extraCards = [];

    async function fetchBoards(page) {
        const response = await fetch(`${API_USER_BOARDS}?page=${page}`, {
            credentials: 'same-origin',
            headers: {'Accept': 'application/json'}
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return response.json();
    }

    function renderBoards(boards, track) {
        boards.forEach((board) => {
            const card = createBoardCard(board, BOARD_LINK_PREFIX);
            gridEl.insertBefore(card, newBoardCard);
            if (track) extraCards.push(card);
        });
    }

    function updateMoreButton() {
        if (currentPage > 1) {
            moreBtn.textContent = 'Voir moins';
            moreEl.style.display = 'block';
        } else if (hasNext) {
            moreBtn.textContent = 'Voir plus';
            moreEl.style.display = 'block';
        } else {
            moreEl.style.display = 'none';
        }
    }

    async function loadMore() {
        moreBtn.disabled = true;
        try {
            const result = await fetchBoards(currentPage + 1);
            renderBoards(result.items, true);
            hasNext = result.hasNext;
            currentPage += 1;
            updateMoreButton();
        } finally {
            moreBtn.disabled = false;
        }
    }

    function collapse() {
        extraCards.splice(0).forEach((card) => card.remove());
        currentPage = 1;
        updateMoreButton();
    }

    async function init() {
        try {
            const result = await fetchBoards(1);
            loadingEl.style.display = 'none';

            if (result.items.length === 0) {
                emptyEl.style.display = 'block';
                return;
            }

            gridEl.style.display = 'grid';
            renderBoards(result.items, false);
            hasNext = result.hasNext;
            updateMoreButton();
        } catch (error) {
            loadingEl.innerHTML = '<p>Erreur de chargement.</p>';
            console.error(error);
        }
    }

    moreBtn.addEventListener('click', () => {
        if (currentPage > 1) {
            collapse();
        } else {
            loadMore().catch((error) => console.error(error));
        }
    });

    init();
});

// --- MY TASKS ---
document.addEventListener('DOMContentLoaded', () => {
    const loadingEl = document.getElementById('tasksLoading');
    const emptyEl = document.getElementById('tasksEmpty');
    const gridEl = document.getElementById('tasksGrid');
    const moreEl = document.getElementById('tasksMore');
    const moreBtn = document.getElementById('loadMoreTasksBtn');

    if (!loadingEl || !emptyEl || !gridEl || !moreEl || !moreBtn) {
        return;
    }

    const cp = window.contextPath || '';
    const API_USER_TASKS = `${cp}/api/user-tasks`;
    const BOARD_LINK_PREFIX = `${cp}/boards/`;

    let currentPage = 1;
    let hasNext = false;
    const extraCards = [];

    async function fetchTasks(page) {
        const response = await fetch(`${API_USER_TASKS}?page=${page}`, {
            credentials: 'same-origin',
            headers: {'Accept': 'application/json'}
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return response.json();
    }

    function renderTasks(tasks, track) {
        tasks.forEach((task) => {
            const card = createTaskCard(task, BOARD_LINK_PREFIX);
            gridEl.appendChild(card);
            if (track) extraCards.push(card);
        });
    }

    function updateMoreButton() {
        if (currentPage > 1) {
            moreBtn.textContent = 'Voir moins';
            moreEl.style.display = 'block';
        } else if (hasNext) {
            moreBtn.textContent = 'Voir plus';
            moreEl.style.display = 'block';
        } else {
            moreEl.style.display = 'none';
        }
    }

    async function loadMore() {
        moreBtn.disabled = true;
        try {
            const result = await fetchTasks(currentPage + 1);
            renderTasks(result.items, true);
            hasNext = result.hasNext;
            currentPage += 1;
            updateMoreButton();
        } finally {
            moreBtn.disabled = false;
        }
    }

    function collapse() {
        extraCards.splice(0).forEach((card) => card.remove());
        currentPage = 1;
        updateMoreButton();
    }

    async function init() {
        try {
            const result = await fetchTasks(1);
            loadingEl.style.display = 'none';

            if (result.items.length === 0) {
                emptyEl.style.display = 'block';
                return;
            }

            gridEl.style.display = 'grid';
            renderTasks(result.items, false);
            hasNext = result.hasNext;
            updateMoreButton();
        } catch (error) {
            loadingEl.innerHTML = '<p>Erreur de chargement.</p>';
            console.error(error);
        }
    }

    moreBtn.addEventListener('click', () => {
        if (currentPage > 1) {
            collapse();
        } else {
            loadMore().catch((error) => console.error(error));
        }
    });

    init();
});

// --- NEW BOARD MODAL (create + Stripe checkout) ---
// Color input is turned into a swatch + palette by board/color-picker.js's
// own global DOMContentLoaded init (bundled on every page), so it isn't wired up here.

document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('newBoardModal');
    if (!modal) return;

    const cp = window.contextPath || '';
    const API_BOARD_CHECKOUT = `${cp}/api/payments/board-checkout`;
    const csrf = document.querySelector('meta[name="csrf-token"]')?.content || '';

    const openBtn = document.getElementById('newBoardBtn');
    const newBoardCard = document.querySelector('.card-new');
    const nameInput = document.getElementById('nbName');
    const colorInput = document.getElementById('nbColor');
    const errorEl = document.getElementById('nbError');
    const continueBtn = document.getElementById('nbContinue');
    const cancelBtn = document.getElementById('nbCancel');

    function openModal(e) {
        if (e) e.preventDefault();
        errorEl.textContent = '';
        nameInput.value = '';
        continueBtn.disabled = false;
        modal.style.display = 'flex';
        nameInput.focus();
    }

    function closeModal() {
        modal.style.display = 'none';
    }

    if (openBtn) openBtn.addEventListener('click', openModal);
    if (newBoardCard) newBoardCard.addEventListener('click', openModal);
    cancelBtn.addEventListener('click', closeModal);
    modal.addEventListener('click', (e) => {
        if (e.target === modal) closeModal();
    });

    continueBtn.addEventListener('click', async () => {
        const name = nameInput.value.trim();
        if (!name) {
            errorEl.textContent = 'Le nom est requis';
            return;
        }
        continueBtn.disabled = true;
        try {
            const response = await fetch(API_BOARD_CHECKOUT, {
                method: 'POST',
                credentials: 'same-origin',
                headers: {'Content-Type': 'application/json', 'Accept': 'application/json', 'X-CSRF-Token': csrf},
                body: JSON.stringify({name, color: colorInput.value.toUpperCase()})
            });
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            const data = await response.json();
            window.location = data.checkoutUrl;
        } catch (error) {
            console.error(error);
            errorEl.textContent = 'Erreur lors de la création de la session de paiement.';
            continueBtn.disabled = false;
        }
    });
});
