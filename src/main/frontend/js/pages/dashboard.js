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

function createBoardCard(board, linkPrefix) {
    const card = document.createElement('a');
    card.className = 'bg-zen-light-card dark:bg-zen-dark-card p-6 rounded-2xl shadow-sm border border-[#e6e1d6] dark:border-[#544c44] hover:shadow-md dark:hover:border-zen-dark-btn transition-all cursor-pointer flex flex-col justify-between min-h-[140px]';
    card.href = linkPrefix + board.id;
    if (board.color) card.style.borderColor = board.color;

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
    card.querySelector('.card-title').textContent = board.title;
    card.querySelector('.card-sub').textContent = formatRelative(board.lastActivityAt);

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

    async function fetchBoards(page) {
        const response = await fetch(`${API_USER_BOARDS}?page=${page}`, {
            credentials: 'same-origin',
            headers: {'Accept': 'application/json'}
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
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
            moreEl.style.display = result.hasNext ? 'block' : 'none';
            currentPage = page;
        } finally {
            moreBtn.disabled = false;
        }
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
            renderBoards(result.items);
            if (result.hasNext) moreEl.style.display = 'block';
        } catch (error) {
            loadingEl.innerHTML = '<p>Erreur de chargement.</p>';
            console.error(error);
        }
    }

    moreBtn.addEventListener('click', () => {
        loadPage(currentPage + 1).catch((error) => console.error(error));
    });

    init();
});

// --- NEW BOARD MODAL (create + Stripe checkout) ---
const COLOR_PALETTE = [
    '#EF4444', '#F97316', '#F59E0B', '#EAB308', '#84CC16',
    '#22C55E', '#10B981', '#14B8A6', '#06B6D4', '#0EA5E9',
    '#3B82F6', '#6366F1', '#8B5CF6', '#A855F7', '#D946EF',
    '#EC4899', '#92400E', '#6B7280', '#1F2937', '#9CA3AF'
];

function initColorPicker(input) {
    const wrapper = document.createElement('div');
    wrapper.className = 'color-picker';
    input.parentNode.insertBefore(wrapper, input);
    wrapper.appendChild(input);

    const initial = (input.value || '#3B82F6').toLowerCase();

    const swatch = document.createElement('button');
    swatch.type = 'button';
    swatch.className = 'color-picker-swatch';
    input.className.split(/\s+/).filter(Boolean).forEach((c) => swatch.classList.add(c));
    swatch.style.background = initial;
    wrapper.appendChild(swatch);

    const popover = document.createElement('div');
    popover.className = 'color-picker-popover';
    for (const color of COLOR_PALETTE) {
        const option = document.createElement('button');
        option.type = 'button';
        option.className = 'color-picker-option';
        option.dataset.color = color;
        option.style.background = color;
        if (color.toLowerCase() === initial) option.classList.add('selected');
        popover.appendChild(option);
    }
    wrapper.appendChild(popover);

    swatch.addEventListener('click', (e) => {
        e.stopPropagation();
        popover.classList.toggle('open');
    });
    popover.addEventListener('click', (e) => {
        const opt = e.target.closest('.color-picker-option');
        if (!opt) return;
        input.value = opt.dataset.color;
        swatch.style.background = opt.dataset.color;
        popover.querySelectorAll('.selected').forEach((s) => s.classList.remove('selected'));
        opt.classList.add('selected');
        popover.classList.remove('open');
    });
}

document.addEventListener('click', () => {
    document.querySelectorAll('.color-picker-popover.open').forEach((p) => p.classList.remove('open'));
});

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

    initColorPicker(colorInput);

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
