import {postJSON, extractErrorMessage} from './http.js';
import {initColorPicker} from './color-picker.js';
import {createPopover} from './popover.js';

const EDIT_ICON_SVG = '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>';
const CHECK_ICON_SVG = '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>';
const CROSS_ICON_SVG = '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>';
const TRASH_ICON_SVG = '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>';
const PLUS_ICON_SVG = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>';

// Inline Editing — Columns (ADMIN/OWNER only; edit button only renders for them)
function wireUpColumnInlineEdit(column, boardId) {
    const editBtn = column.querySelector('.edit-column-btn');
    if (!editBtn) return; // viewer is not ADMIN/OWNER: no edit affordance

    const saveBtn = column.querySelector('.save-column-btn');
    const cancelBtn = column.querySelector('.cancel-column-btn');
    const deleteBtn = column.querySelector('.delete-column-btn');
    const colorInput = column.querySelector('.input-edit-column-color');
    const labelInput = column.querySelector('.input-edit-column-label');
    const dot = column.querySelector('.column-color-dot');
    const title = column.querySelector('.column-title');

    editBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        column.dataset.mode = 'edit';
        labelInput.focus();
        labelInput.select();
    });

    cancelBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        labelInput.value = column.dataset.originalLabel;
        colorInput.value = column.dataset.originalColor;
        column.dataset.mode = 'view';
    });

    saveBtn.addEventListener('click', async (e) => {
        e.stopPropagation();
        const newLabel = labelInput.value.trim();
        const newColor = colorInput.value;
        if (!newLabel) return alert('Label requis');

        saveBtn.disabled = true;
        let response;
        try {
            response = await postJSON('/api/boards/update-column-infos', {
                boardId,
                columnId: column.dataset.columnId,
                label: newLabel,
                color: newColor
            });
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
            saveBtn.disabled = false;
            return;
        }
        saveBtn.disabled = false;

        if (!response.ok) {
            alert(await extractErrorMessage(response));
            return;
        }

        title.textContent = newLabel;
        dot.style.background = newColor;
        column.dataset.originalLabel = newLabel;
        column.dataset.originalColor = newColor;
        column.dataset.mode = 'view';
    });

    labelInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') saveBtn.click();
        if (e.key === 'Escape') cancelBtn.click();
    });

    deleteBtn?.addEventListener('click', async (e) => {
        e.stopPropagation();
        const name = column.dataset.originalLabel || labelInput.value;
        if (!confirm(`Supprimer la colonne « ${name} » ?`)) return;

        deleteBtn.disabled = true;
        let response;
        try {
            response = await postJSON('/api/boards/remove-column', {boardId, columnId: column.dataset.columnId});
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
            deleteBtn.disabled = false;
            return;
        }
        deleteBtn.disabled = false;

        if (!response.ok) {
            alert(await extractErrorMessage(response));
            return;
        }

        column.remove();
    });
}

function buildColumnDom(columnId, label, color) {
    const col = document.createElement('div');
    col.className = 'column';
    col.dataset.columnId = columnId;
    col.dataset.originalLabel = label;
    col.dataset.originalColor = color;
    col.dataset.mode = 'view';

    const header = document.createElement('div');
    header.className = 'column-header';

    const headerView = document.createElement('div');
    headerView.className = 'column-header-view';
    headerView.innerHTML = `
        <div class="column-title-group">
          <span class="column-color-dot" style="background:${color}"></span>
          <span class="column-title"></span>
        </div>
        <span class="column-count">0</span>
        <button class="edit-column-btn" type="button" title="Modifier la colonne">${EDIT_ICON_SVG}</button>`;
    headerView.querySelector('.column-title').textContent = label;

    const headerEdit = document.createElement('div');
    headerEdit.className = 'column-header-edit';
    headerEdit.innerHTML = `
        <input type="color" class="input-edit-column-color">
        <input type="text"  class="input-edit-column-label" maxlength="50">
        <button class="save-column-btn"   type="button" title="Valider">${CHECK_ICON_SVG}</button>
        <button class="cancel-column-btn" type="button" title="Annuler">${CROSS_ICON_SVG}</button>
        <button class="delete-column-btn" type="button" title="Supprimer la colonne">${TRASH_ICON_SVG}</button>`;
    headerEdit.querySelector('.input-edit-column-color').value = color;
    headerEdit.querySelector('.input-edit-column-label').value = label;

    header.append(headerView, headerEdit);

    const body = document.createElement('div');
    body.className = 'column-body';
    body.innerHTML = '<div class="empty-state">Aucune tâche</div>';

    const addTaskBtn = document.createElement('button');
    addTaskBtn.className = 'add-task-btn';
    addTaskBtn.innerHTML = `${PLUS_ICON_SVG}Ajouter`;

    col.append(header, body, addTaskBtn);
    return col;
}

// Add Column popover in board title row (ADMIN/OWNER only)
function initAddColumn(boardId) {
    const addColumnBtn = document.getElementById('addColumnBtn');
    const addColumnPopover = document.getElementById('addColumnPopover');
    if (!addColumnBtn || !addColumnPopover) return;

    const labelInput = addColumnPopover.querySelector('.input-add-column-label');
    const colorInput = addColumnPopover.querySelector('.input-add-column-color');
    const saveAddBtn = addColumnPopover.querySelector('.save-column-add-btn');
    const cancelAddBtn = addColumnPopover.querySelector('.cancel-column-add-btn');
    const defaultColor = colorInput.value;
    const kanbanContainer = document.querySelector('.kanban-container');

    const popover = createPopover({
        panel: addColumnPopover,
        trigger: addColumnBtn,
        onOpen: () => labelInput.focus(),
        onClose: () => {
            labelInput.value = '';
            colorInput.value = defaultColor;
        }
    });

    addColumnBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        popover.toggle();
    });

    cancelAddBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        popover.close();
    });

    saveAddBtn.addEventListener('click', async (e) => {
        e.stopPropagation();
        const label = labelInput.value.trim();
        const color = colorInput.value;
        if (!label) return alert('Label requis');

        saveAddBtn.disabled = true;
        let response;
        try {
            response = await postJSON('/api/boards/add-column', {boardId, label, color});
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
            saveAddBtn.disabled = false;
            return;
        }
        saveAddBtn.disabled = false;

        if (!response.ok) {
            alert(await extractErrorMessage(response));
            return;
        }

        const body = await response.json().catch(() => null);
        if (body?.columnId == null) {
            alert('Réponse serveur inattendue (columnId manquant)');
            return;
        }

        const newCol = buildColumnDom(body.columnId, label, color);
        kanbanContainer.appendChild(newCol);
        newCol.querySelectorAll('input[type="color"]').forEach(initColorPicker);
        wireUpColumnInlineEdit(newCol, boardId);
        window.initColumnSortable?.(newCol.querySelector('.column-body'));
        popover.close();
    });

    labelInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') saveAddBtn.click();
        if (e.key === 'Escape') cancelAddBtn.click();
    });
}

// Rearrange Columns (ADMIN/OWNER only)
function initRearrange(boardId) {
    const rearrangeBtn = document.getElementById('rearrangeBoardBtn');
    const rearrangeValidate = document.getElementById('rearrangeValidateBtn');
    const rearrangeCancel = document.getElementById('rearrangeCancelBtn');
    if (!rearrangeBtn || !rearrangeValidate || !rearrangeCancel || !window.Sortable) return;

    const kanban = document.querySelector('.kanban-container');
    let sortable = null;
    let initialOrder = [];

    const currentOrder = () =>
        [...kanban.querySelectorAll('.column[data-column-id]')].map(c => c.dataset.columnId);

    const enterRearrange = () => {
        initialOrder = currentOrder();
        document.body.classList.add('rearranging');
        sortable = window.Sortable.create(kanban, {
            animation: 150,
            draggable: '.column[data-column-id]',
            ghostClass: 'sortable-ghost',
            dragClass: 'sortable-drag',
        });
    };

    const exitRearrange = () => {
        sortable?.destroy();
        sortable = null;
        document.body.classList.remove('rearranging');
    };

    const revertOrder = () => {
        const byId = new Map(
            [...kanban.querySelectorAll('.column[data-column-id]')].map(c => [c.dataset.columnId, c])
        );
        for (const id of initialOrder) {
            const el = byId.get(id);
            if (el) kanban.appendChild(el); // appendChild moves the node in DOM order
        }
    };

    rearrangeBtn.addEventListener('click', enterRearrange);

    rearrangeCancel.addEventListener('click', () => {
        revertOrder();
        exitRearrange();
    });

    rearrangeValidate.addEventListener('click', async () => {
        const orderedIds = currentOrder();
        if (orderedIds.join() === initialOrder.join()) {
            exitRearrange();
            return;
        }

        rearrangeValidate.disabled = true;
        let response;
        try {
            response = await postJSON('/api/boards/rearrange-columns', {boardId, columnIds: orderedIds});
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
            rearrangeValidate.disabled = false;
            return;
        }
        rearrangeValidate.disabled = false;

        if (!response.ok) {
            alert(await extractErrorMessage(response));
            return; // stay in rearrange mode so the user can retry or cancel
        }

        exitRearrange();
    });
}

export function initColumns(boardId) {
    document.querySelectorAll('.column[data-column-id]').forEach(col => wireUpColumnInlineEdit(col, boardId));
    initAddColumn(boardId);
    initRearrange(boardId);
}
