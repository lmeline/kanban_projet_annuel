import {postJSON} from './http.js';

// Inline Editing — Board title & color (ADMIN/OWNER only; button only renders for them)
export function initBoardInfo(boardId) {
    const editBoardBtn = document.getElementById('editBoardBtn');
    if (!editBoardBtn) return;

    const boardView = document.getElementById('boardView');
    const boardEditForm = document.getElementById('boardEditForm');
    const cancelBoardBtn = document.getElementById('cancelBoardBtn');
    const saveBoardBtn = document.getElementById('saveBoardBtn');
    const inputBoardTitle = document.getElementById('inputBoardTitle');
    const inputBoardColor = document.getElementById('inputBoardColor');
    const boardTitleDisplay = document.getElementById('boardTitleDisplay');
    const boardColorDisplay = document.getElementById('boardColorDisplay');

    const toggleEdit = () => {
        boardView.classList.toggle('hidden');
        boardEditForm.classList.toggle('active');
        if (boardEditForm.classList.contains('active')) inputBoardTitle.focus();
    };

    editBoardBtn.addEventListener('click', toggleEdit);
    cancelBoardBtn.addEventListener('click', toggleEdit);

    saveBoardBtn.addEventListener('click', async () => {
        const newTitle = inputBoardTitle.value.trim();
        const newColor = inputBoardColor.value;
        if (!newTitle) return alert('Titre requis');

        saveBoardBtn.disabled = true;
        try {
            const response = await postJSON('/api/boards/update-infos', {boardId, title: newTitle, color: newColor});
            if (response.ok) {
                boardTitleDisplay.textContent = newTitle;
                boardColorDisplay.style.background = newColor;
                document.title = `${newTitle} — Kanban`;
                toggleEdit();
            }
        } catch (err) {
            console.error(err);
        } finally {
            saveBoardBtn.disabled = false;
        }
    });
}
