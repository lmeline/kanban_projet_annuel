import {postJSON, extractErrorMessage} from './http.js';
import {diceBearAvatarUrl} from './avatar-color.js';
import {createPopover} from './popover.js';

function hexWithAlpha(hex, alpha) {
    const a = Math.round(alpha * 255).toString(16).padStart(2, '0');
    return hex + a;
}

const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH'];

function formatRelative(iso) {
    if (!iso) return '';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return '';
    const secs = Math.max(0, (Date.now() - d.getTime()) / 1000);
    if (secs < 60) return `il y a ${Math.floor(secs)} s`;
    if (secs < 3600) return `il y a ${Math.floor(secs / 60)} min`;
    if (secs < 86400) return `il y a ${Math.floor(secs / 3600)} h`;
    if (secs < 86400 * 7) return `il y a ${Math.floor(secs / 86400)} j`;
    return d.toLocaleDateString();
}

// ─── Lazy load tasks (read side, lit la projection list_tasks) ───
export function initTasks(boardId) {
    // Deep-link from the dashboard: /boards/{id}?openTask={taskId} auto-opens that task's panel.
    const requestedTaskId = new URLSearchParams(window.location.search).get('openTask');
    let requestedTaskOpened = false;

    const typeFilterChips = document.getElementById('typeFilterChips');
    // Re-read live each time: new task types added via the manage popover append
    // a chip to #typeFilterChips without reloading the page, and the
    // new-task type dropdown must see them immediately.
    function taskTypes() {
        return new Map(
            [...(typeFilterChips?.querySelectorAll('.type-filter-chip[data-type-id]:not([data-type-id=""])') || [])].map(chip => [
                chip.dataset.typeId,
                {label: chip.textContent.trim(), color: chip.dataset.color || '#888'}
            ])
        );
    }

    // Re-read live each time: a member added via the "add member" popover appends
    // a new .member-avatar to the DOM without reloading the page, and the
    // new-task assignee dropdown must see it immediately.
    function membersById() {
        return new Map(
            [...document.querySelectorAll('.member-avatar[data-user-id]')].map(el => [
                el.dataset.userId,
                {name: el.title || '?'}
            ])
        );
    }

    function buildTaskCard(task) {
        const card = document.createElement('div');
        card.className = 'task-card';
        card.dataset.taskId = task.id;
        card.addEventListener('click', () => window.openTaskPanel?.(task));

        const tt = taskTypes().get(task.taskTypeId);
        if (tt) {
            const tag = document.createElement('span');
            tag.className = 'task-type-tag';
            tag.style.background = hexWithAlpha(tt.color, 0.18);
            tag.style.color = tt.color;
            tag.textContent = tt.label;
            card.appendChild(tag);
        }

        const title = document.createElement('div');
        title.className = 'task-title';
        title.textContent = task.title;
        card.appendChild(title);

        const footer = document.createElement('div');
        footer.className = 'task-footer';

        const meta = document.createElement('div');
        meta.className = 'task-meta';

        if (task.priority) {
            const p = document.createElement('span');
            p.className = `task-priority p-${task.priority.toLowerCase()}`;
            p.textContent = task.priority;
            meta.appendChild(p);
        }

        if (task.commentsCount && task.commentsCount > 0) {
            const c = document.createElement('span');
            c.className = 'task-comments';
            c.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>';
            c.append(String(task.commentsCount));
            meta.appendChild(c);
        }

        if (task.lastActivityAt) {
            const t = document.createElement('span');
            t.className = 'task-activity';
            t.textContent = formatRelative(task.lastActivityAt);
            t.title = task.lastActivityAt;
            meta.appendChild(t);
        }

        footer.appendChild(meta);

        if (task.assigneeId) {
            const m = membersById().get(task.assigneeId);
            const a = document.createElement('div');
            a.className = 'task-assignee member-avatar';
            a.title = m?.name || task.assigneeId;
            const img = document.createElement('img');
            img.src = diceBearAvatarUrl(task.assigneeId);
            img.alt = '';
            img.setAttribute('aria-hidden', 'true');
            a.appendChild(img);
            footer.appendChild(a);
        }

        card.appendChild(footer);
        return card;
    }

    function renderTasks(tasks) {
        const byColumn = new Map();
        for (const t of tasks) {
            if (!byColumn.has(t.columnId)) byColumn.set(t.columnId, []);
            byColumn.get(t.columnId).push(t);
        }

        document.querySelectorAll('.column[data-column-id]').forEach(col => {
            const list = (byColumn.get(col.dataset.columnId) || [])
                .slice()
                .sort((a, b) => (a.position ?? 0) - (b.position ?? 0));
            const body = col.querySelector('.column-body');
            body.innerHTML = '';
            if (list.length === 0) {
                const empty = document.createElement('div');
                empty.className = 'empty-state';
                empty.textContent = 'Aucune tâche';
                body.appendChild(empty);
            } else {
                list.forEach(t => body.appendChild(buildTaskCard(t)));
            }
            const count = col.querySelector('.column-count');
            if (count) count.textContent = String(list.length);
        });
    }

    // Active filter state derived from DOM (.active classes maintained by chip toggles)
    let allTasks = [];

    function activeIds(selector, attr) {
        return new Set(
            [...document.querySelectorAll(selector)].map(el => el.dataset[attr])
        );
    }

    const filtersCountBadge = document.getElementById('filtersCountBadge');

    function updateFiltersCountBadge() {
        if (!filtersCountBadge) return;
        const typeActive = typeFilterChips?.querySelector('.type-filter-chip.active:not([data-type-id=""])');
        const prioritiesActive = document.querySelectorAll('.priority-chip.active[data-priority]').length;
        const count = (typeActive ? 1 : 0) + prioritiesActive;
        filtersCountBadge.hidden = count === 0;
        filtersCountBadge.textContent = String(count);
    }

    function applyFilters() {
        const assignees = activeIds('.member-avatar.active[data-user-id]', 'userId');
        const selectedType = typeFilterChips?.querySelector('.type-filter-chip.active')?.dataset.typeId || '';
        const priorities = activeIds('.priority-chip.active[data-priority]', 'priority');

        const filtered = allTasks.filter(task => {
            if (assignees.size > 0 && (!task.assigneeId || !assignees.has(task.assigneeId))) return false;
            if (selectedType && task.taskTypeId !== selectedType) return false;
            if (priorities.size > 0 && (!task.priority || !priorities.has(task.priority))) return false;
            return true;
        });
        renderTasks(filtered);
        updateFiltersCountBadge();
    }

    // Single delegated listener: existing toggle handlers (on each chip/avatar) fire first
    // and flip the .active class, then this one re-renders with the updated state.
    const filtersBar = document.querySelector('.filters-bar');
    filtersBar?.addEventListener('click', (e) => {
        const isFilterTarget =
            e.target.closest('.member-avatar[data-user-id]') ||
            e.target.closest('.priority-chip[data-priority]');
        if (!isFilterTarget) return;
        applyFilters();
    });

    // "Filtres" popover (type + priorité)
    const filtersBtn = document.getElementById('filtersBtn');
    const filtersPopover = document.getElementById('filtersPopover');
    if (filtersBtn && filtersPopover) {
        const popover = createPopover({panel: filtersPopover, trigger: filtersBtn});
        filtersBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            popover.toggle();
        });
    }

    // Type filter chips: single-select, clicking one selects it exclusively ("Tous" clears it).
    typeFilterChips?.addEventListener('click', (e) => {
        const chip = e.target.closest('.type-filter-chip');
        if (!chip) return;
        typeFilterChips.querySelectorAll('.type-filter-chip.active').forEach(c => c.classList.remove('active'));
        chip.classList.add('active');
        applyFilters();
    });

    // Wire toggle for priority chips (the only group not already wired elsewhere)
    document.querySelectorAll('.priority-chip[data-priority]').forEach(chip => {
        chip.addEventListener('click', () => chip.classList.toggle('active'));
    });

    async function loadTasks() {
        let response;
        try {
            response = await fetch(`/api/tasks/retrieve-board-tasks?boardId=${encodeURIComponent(boardId)}`);
        } catch (err) {
            console.error('Tasks fetch failed', err);
            return;
        }
        if (!response.ok) {
            console.error('Tasks endpoint returned', response.status);
            return;
        }
        const body = await response.json().catch(() => null);
        if (!body || !Array.isArray(body.tasks)) return;
        allTasks = body.tasks;
        applyFilters();

        if (requestedTaskId && !requestedTaskOpened) {
            requestedTaskOpened = true;
            const task = allTasks.find(t => t.id === requestedTaskId);
            if (task) {
                window.openTaskPanel?.(task);
                const url = new URL(window.location.href);
                url.searchParams.delete('openTask');
                window.history.replaceState({}, '', url);
            }
        }
    }

    // ── New Task inline form ───────────────────────────────
    // Only one inline form open at a time across the whole board.
    // Opening another column closes the previous one.
    let activeInlineForm = null;

    function closeInlineForm() {
        if (!activeInlineForm) return;
        const {form, addBtn, column} = activeInlineForm;
        form.remove();
        column.appendChild(addBtn);
        activeInlineForm = null;
    }

    function openInlineForm(column) {
        const types = taskTypes();
        if (types.size === 0) {
            alert('Aucun type de tâche disponible sur ce board.');
            return;
        }
        closeInlineForm();

        const columnId = column.dataset.columnId;
        const addBtn = column.querySelector('.add-task-btn');
        if (!addBtn) return;
        addBtn.remove();

        const form = document.createElement('form');
        form.className = 'new-task-inline';
        form.autocomplete = 'off';

        const titleInput = document.createElement('input');
        titleInput.type = 'text';
        titleInput.required = true;
        titleInput.maxLength = 50;
        titleInput.placeholder = 'Titre de la tâche…';
        form.appendChild(titleInput);

        const row = document.createElement('div');
        row.className = 'row';

        const typeSelect = document.createElement('select');
        typeSelect.required = true;
        for (const [id, info] of types.entries()) {
            const opt = document.createElement('option');
            opt.value = id;
            opt.textContent = info.label || '—';
            typeSelect.appendChild(opt);
        }

        const prioritySelect = document.createElement('select');
        prioritySelect.required = true;
        PRIORITIES.forEach(v => {
            const opt = document.createElement('option');
            opt.value = v;
            opt.textContent = v;
            if (v === 'MEDIUM') opt.selected = true;
            prioritySelect.appendChild(opt);
        });

        row.append(typeSelect, prioritySelect);
        form.appendChild(row);

        const assigneeRow = document.createElement('div');
        assigneeRow.className = 'row';

        const assigneeSelect = document.createElement('select');
        const unassignedOpt = document.createElement('option');
        unassignedOpt.value = '';
        unassignedOpt.textContent = 'Non assigné';
        assigneeSelect.appendChild(unassignedOpt);
        for (const [id, info] of membersById().entries()) {
            const opt = document.createElement('option');
            opt.value = id;
            opt.textContent = info.name || '—';
            assigneeSelect.appendChild(opt);
        }

        assigneeRow.appendChild(assigneeSelect);
        form.appendChild(assigneeRow);

        const actions = document.createElement('div');
        actions.className = 'new-task-inline-actions';

        const cancelBtn = document.createElement('button');
        cancelBtn.type = 'button';
        cancelBtn.className = 'new-task-inline-cancel';
        cancelBtn.textContent = 'Annuler';

        const submitBtn = document.createElement('button');
        submitBtn.type = 'submit';
        submitBtn.className = 'new-task-inline-submit';
        submitBtn.textContent = 'Créer';

        actions.append(cancelBtn, submitBtn);
        form.appendChild(actions);

        column.appendChild(form);
        activeInlineForm = {form, addBtn, column};

        cancelBtn.addEventListener('click', closeInlineForm);

        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const title = titleInput.value.trim();
            if (!title) return;

            submitBtn.disabled = true;
            try {
                const response = await postJSON('/api/tasks/create', {
                    boardId,
                    title,
                    columnId,
                    taskTypeId: typeSelect.value,
                    priority: prioritySelect.value,
                    assigneeId: assigneeSelect.value || null
                });
                if (!response.ok) {
                    alert(await extractErrorMessage(response));
                    submitBtn.disabled = false;
                    return;
                }
                closeInlineForm();
                await loadTasks();
            } catch (err) {
                console.error('Create task failed', err);
                submitBtn.disabled = false;
            }
        });

        titleInput.focus();
    }

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape' && activeInlineForm) closeInlineForm();
    });

    // Delegation: a single listener on the kanban container catches
    // every "+ Ajouter" click, whichever column was the target.
    const kanbanContainer = document.querySelector('.kanban-container');
    kanbanContainer?.addEventListener('click', (e) => {
        const btn = e.target.closest('.add-task-btn');
        if (!btn) return;
        const column = btn.closest('.column[data-column-id]');
        if (!column) return;
        openInlineForm(column);
    });

    // Exposed so the task panel module can refresh the grid after a mutation
    // (rename, type change, etc.) without diverging from the source of truth.
    window.refreshBoardTasks = loadTasks;

    // ── Drag-and-drop tasks across / inside columns ────────
    function previousTaskCard(el) {
        let p = el.previousElementSibling;
        while (p && !p.classList.contains('task-card')) p = p.previousElementSibling;
        return p;
    }

    function nextTaskCard(el) {
        let n = el.nextElementSibling;
        while (n && !n.classList.contains('task-card')) n = n.nextElementSibling;
        return n;
    }

    async function persistMove(event) {
        const card = event.item;
        if (!card?.dataset?.taskId) return;

        const newColumn = event.to.closest('.column[data-column-id]');
        if (!newColumn) return;

        // Same column + same position → no-op
        if (event.from === event.to && event.oldIndex === event.newIndex) return;

        const beforeEl = previousTaskCard(card);
        const afterEl = nextTaskCard(card);

        const payload = {
            taskId: card.dataset.taskId,
            columnId: newColumn.dataset.columnId,
            beforeTaskId: beforeEl?.dataset.taskId || null,
            afterTaskId: afterEl?.dataset.taskId || null,
        };

        try {
            const response = await postJSON('/api/tasks/move', payload);
            if (!response.ok) {
                alert(await extractErrorMessage(response));
            }
        } catch (err) {
            console.error('Move task failed', err);
        } finally {
            // Always reload from the source of truth so the UI matches the back.
            await loadTasks();
        }
    }

    function makeColumnBodySortable(body) {
        if (!window.Sortable) return;
        window.Sortable.create(body, {
            group: 'kanban-tasks',
            animation: 150,
            filter: '.empty-state',
            preventOnFilter: false,
            ghostClass: 'task-card-ghost',
            onEnd: persistMove,
        });
    }

    document.querySelectorAll('.column-body').forEach(makeColumnBodySortable);

    // Exposed so columns.js can wire up drag-and-drop on a column added
    // dynamically (via the "add column" popover), since it isn't present
    // in the DOM at the time the loop above runs.
    window.initColumnSortable = makeColumnBodySortable;

    loadTasks();
}
