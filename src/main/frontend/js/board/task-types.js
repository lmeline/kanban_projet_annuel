import {postJSON, extractErrorMessage} from './http.js';
import {initColorPicker} from './color-picker.js';

// Filter toggle behavior on a chip (skipped when editing)
function wireUpFilterToggle(chip) {
    chip.addEventListener('click', () => {
        if (chip.dataset.mode === 'edit') return;
        chip.classList.toggle('active');
        // Filter logic to be implemented with tasks
    });
}

// Inline Editing — Task Types (ADMIN/OWNER only; edit button only renders for them)
function wireUpTypeChip(chip, boardId) {
    const editBtn = chip.querySelector('.edit-type-btn');
    const cancelBtn = chip.querySelector('.cancel-type-btn');
    const saveBtn = chip.querySelector('.save-type-btn');
    const deleteBtn = chip.querySelector('.delete-type-btn');
    if (!editBtn) return; // chip rendered for non-admin: no edit affordance

    editBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        chip.dataset.mode = 'edit';
        const input = chip.querySelector('.input-edit-type-label');
        input.focus();
        input.select();
    });

    cancelBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        chip.querySelector('.input-edit-type-label').value = chip.dataset.originalLabel;
        chip.querySelector('.input-edit-type-color').value = chip.dataset.originalColor;
        chip.dataset.mode = 'view';
    });

    deleteBtn.addEventListener('click', async (e) => {
        e.stopPropagation();
        const label = chip.dataset.originalLabel;
        if (!confirm(`Supprimer le type "${label}" ?`)) return;

        const taskTypeId = chip.dataset.typeId;
        deleteBtn.disabled = true;
        try {
            const response = await postJSON('/api/boards/remove-task-type', {boardId, taskTypeId});
            if (response.ok) {
                chip.remove();
            } else {
                alert(await extractErrorMessage(response));
            }
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
        } finally {
            deleteBtn.disabled = false;
        }
    });

    saveBtn.addEventListener('click', async (e) => {
        e.stopPropagation();
        const taskTypeId = chip.dataset.typeId;
        const newLabel = chip.querySelector('.input-edit-type-label').value.trim();
        const newColor = chip.querySelector('.input-edit-type-color').value;
        if (!newLabel) return alert('Label requis');

        saveBtn.disabled = true;
        try {
            const response = await postJSON('/api/boards/update-task-type-infos', {
                boardId,
                taskTypeId,
                label: newLabel,
                color: newColor
            });
            if (response.ok) {
                chip.querySelector('.type-label').textContent = newLabel;
                chip.querySelector('.type-dot').style.background = newColor;
                chip.dataset.originalLabel = newLabel;
                chip.dataset.originalColor = newColor;
                chip.dataset.mode = 'view';
            } else {
                alert(await extractErrorMessage(response));
            }
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
        } finally {
            saveBtn.disabled = false;
        }
    });
}

// Build a chip for a freshly-added task type from the template
function buildTaskTypeChip(id, label, color, boardId) {
    const template = document.getElementById('task-type-chip-template');
    const chip = template.content.firstElementChild.cloneNode(true);
    chip.dataset.typeId = id;
    chip.dataset.originalLabel = label;
    chip.dataset.originalColor = color;
    chip.querySelector('.type-dot').style.background = color;
    chip.querySelector('.type-label').textContent = label;
    chip.querySelector('.input-edit-type-color').value = color;
    chip.querySelector('.input-edit-type-label').value = label;
    chip.querySelectorAll('input[type="color"]').forEach(initColorPicker);
    wireUpTypeChip(chip, boardId);
    wireUpFilterToggle(chip);
    return chip;
}

// Add Task Type
function initAddTaskType(boardId) {
    const addChip = document.querySelector('.type-chip-add');
    if (!addChip) return;

    const addBtn = addChip.querySelector('.add-type-btn');
    const saveAddBtn = addChip.querySelector('.save-type-add-btn');
    const cancelAddBtn = addChip.querySelector('.cancel-type-add-btn');
    const labelInput = addChip.querySelector('.input-add-type-label');
    const colorInput = addChip.querySelector('.input-add-type-color');
    const defaultColor = colorInput.value;

    const resetAddForm = () => {
        labelInput.value = '';
        colorInput.value = defaultColor;
        addChip.dataset.mode = 'view';
    };

    addBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        addChip.dataset.mode = 'edit';
        labelInput.focus();
    });

    cancelAddBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        resetAddForm();
    });

    saveAddBtn.addEventListener('click', async (e) => {
        e.stopPropagation();
        const label = labelInput.value.trim();
        const color = colorInput.value;
        if (!label) return alert('Label requis');

        saveAddBtn.disabled = true;
        try {
            const response = await postJSON('/api/boards/add-task-type', {boardId, label, color});
            if (response.ok) {
                const body = await response.json().catch(() => null);
                if (body?.taskTypeId == null) {
                    alert('Réponse serveur inattendue (taskTypeId manquant)');
                    return;
                }
                const newChip = buildTaskTypeChip(body.taskTypeId, label, color, boardId);
                addChip.parentNode.insertBefore(newChip, addChip);
                resetAddForm();
            } else {
                alert(await extractErrorMessage(response));
            }
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
        } finally {
            saveAddBtn.disabled = false;
        }
    });
}

export function initTaskTypes(boardId) {
    document.querySelectorAll('.type-chip:not(.type-chip-add)').forEach(chip => {
        wireUpTypeChip(chip, boardId);
        wireUpFilterToggle(chip);
    });
    initAddTaskType(boardId);
}
