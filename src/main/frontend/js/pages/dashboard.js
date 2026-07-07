
    /*<![CDATA[*/
    // ============================================================
    // Boards lazy loading
    // ============================================================
    const API_USER_BOARDS  = /*[[@{/api/user-boards}]]*/ '/api/user-boards';
    const BOARD_LINK_PREFIX = /*[[@{/boards/}]]*/ '/boards/';

    const loadingEl = document.getElementById('boardsLoading');
    const emptyEl   = document.getElementById('boardsEmpty');
    const gridEl    = document.getElementById('boardsGrid');
    const moreEl    = document.getElementById('boardsMore');
    const moreBtn   = document.getElementById('loadMoreBtn');
    const newBoardCard = gridEl.querySelector('.card-new');

    let currentPage = 1;

    function formatRelative(raw) {
    if (!raw) return '';
    const date = new Date(raw.replace(' ', 'T'));
    if (isNaN(date.getTime())) return raw;
    const diffMin = Math.floor((Date.now() - date.getTime()) / 60000);
    if (diffMin < 1)  return "à l'instant";
    if (diffMin < 60) return 'il y a ' + diffMin + ' min';
    const diffH = Math.floor(diffMin / 60);
    if (diffH < 24)   return 'il y a ' + diffH + ' h';
    const diffD = Math.floor(diffH / 24);
    if (diffD < 7)    return 'il y a ' + diffD + ' j';
    return date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'short' });
}

    async function fetchBoards(page) {
    const res = await fetch(API_USER_BOARDS + '?page=' + page, {
    credentials: 'same-origin',
    headers: { 'Accept': 'application/json' }
});
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
}

    function renderBoards(boards) {
    boards.forEach(function (board) {
        const card = document.createElement('a');
        card.className = 'card';
        card.href = BOARD_LINK_PREFIX + board.id;
        if (board.color) card.style.borderColor = board.color;
        card.innerHTML =
            '<div class="card-icon">' +
            '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#888" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
            '<rect x="3" y="3" width="7" height="7" rx="1"/>' +
            '<rect x="14" y="3" width="7" height="7" rx="1"/>' +
            '<rect x="3" y="14" width="7" height="7" rx="1"/>' +
            '<rect x="14" y="14" width="7" height="7" rx="1"/>' +
            '</svg>' +
            '</div>' +
            '<p class="card-title"></p>' +
            '<p class="card-sub"></p>';
        card.querySelector('.card-title').textContent = board.title;
        card.querySelector('.card-sub').textContent = formatRelative(board.lastActivityAt);
        gridEl.insertBefore(card, newBoardCard);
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

    document.addEventListener('DOMContentLoaded', async function () {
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
} catch (e) {
    loadingEl.innerHTML = '<p>Erreur de chargement.</p>';
    console.error(e);
}
});

    moreBtn.addEventListener('click', function () {
    loadPage(currentPage + 1).catch(function (e) { console.error(e); });
});
    /*]]>*/
