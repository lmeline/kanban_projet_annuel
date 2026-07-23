document.addEventListener('DOMContentLoaded', () => {
    const spinner = document.getElementById('spinner');
    const msg = document.getElementById('msg');
    const homeLink = document.getElementById('homeLink');

    if (!spinner || !msg || !homeLink) {
        return;
    }

    const cp = window.contextPath || '';
    const BOARD_PREFIX = `${cp}/boards/`;
    const HOME_URL = `${cp}/home`;

    homeLink.href = HOME_URL;

    const boardId = new URLSearchParams(window.location.search).get('board_id');
    let tries = 0;

    function showHomeLink(text) {
        spinner.style.display = 'none';
        msg.textContent = text;
        homeLink.classList.remove('hidden');
    }

    async function poll() {
        tries++;
        try {
            // Poll the target board directly: 200 once it exists, 404 until then.
            // Robust to how many boards the user has (no list pagination/ordering).
            const res = await fetch(BOARD_PREFIX + boardId, {
                credentials: 'same-origin', headers: {'Accept': 'text/html'}
            });
            if (res.ok) {
                window.location = BOARD_PREFIX + boardId;
                return;
            }
        } catch (e) {
            console.error(e);
        }

        if (tries > 40) { // ~60 s
            showHomeLink('Ton tableau arrive dans un instant.');
            return;
        }
        setTimeout(poll, 1500);
    }

    if (boardId) {
        poll();
    } else {
        showHomeLink('Session introuvable.');
    }
});
