import {Editor} from '@tiptap/core';
import StarterKit from '@tiptap/starter-kit';
import Placeholder from '@tiptap/extension-placeholder';
import CodeBlockLowlight from '@tiptap/extension-code-block-lowlight';
import {createLowlight, common} from 'lowlight';

document.addEventListener('DOMContentLoaded', () => {
    if (!document.getElementById('taskPanel')) return; // not on a board page


        const lowlight = createLowlight(common);

        // ── DOM refs ─────────────────────────────────────────────
        const panel = document.getElementById('taskPanel');
        const backdrop = document.getElementById('taskPanelBackdrop');
        const closeBtn = document.getElementById('taskPanelClose');
        const titleInput = document.getElementById('taskPanelTitle');
        const colLabel = document.getElementById('taskPanelColLabel');
        const colSelect = document.getElementById('taskPanelColumn');
        const typeSelect = document.getElementById('taskPanelType');
        const prioSelect = document.getElementById('taskPanelPriority');
        const memberSelect = document.getElementById('taskPanelAssignee');
        const commentsCount = document.getElementById('taskPanelCommentsCount');
        const commentsList = document.getElementById('taskPanelCommentsList');
        const historyList = document.getElementById('taskHistoryList');
        const historyToggle = document.getElementById('taskHistoryToggle');
        const HISTORY_PREVIEW = 2;
        let historyExpanded = false;
        let historyData = [];

        const attachmentsList = document.getElementById('taskPanelAttachmentsList');
        const attachmentsCount = document.getElementById('taskPanelAttachmentsCount');
        const attachmentsAddBtn = document.getElementById('taskAttachmentsAddBtn');
        const attachmentsFileIn = document.getElementById('taskAttachmentsFileInput');
        const attachmentsStatus = document.getElementById('taskAttachmentsStatus');

        const FILE_TYPE_MAP = {
            pdf: {color: '#EF4444', label: 'PDF'},
            doc: {color: '#3B82F6', label: 'DOC'},
            docx: {color: '#3B82F6', label: 'DOC'},
            xls: {color: '#10B981', label: 'XLS'},
            xlsx: {color: '#10B981', label: 'XLS'},
            csv: {color: '#10B981', label: 'CSV'},
            ppt: {color: '#F97316', label: 'PPT'},
            pptx: {color: '#F97316', label: 'PPT'},
            jpg: {color: '#A855F7', label: 'JPG'},
            jpeg: {color: '#A855F7', label: 'JPG'},
            png: {color: '#A855F7', label: 'PNG'},
            gif: {color: '#A855F7', label: 'GIF'},
            svg: {color: '#A855F7', label: 'SVG'},
            webp: {color: '#A855F7', label: 'WEBP'},
            mp4: {color: '#F97316', label: 'MP4'},
            mov: {color: '#F97316', label: 'MOV'},
            avi: {color: '#F97316', label: 'AVI'},
            mp3: {color: '#EC4899', label: 'MP3'},
            wav: {color: '#EC4899', label: 'WAV'},
            ogg: {color: '#EC4899', label: 'OGG'},
            zip: {color: '#F59E0B', label: 'ZIP'},
            rar: {color: '#F59E0B', label: 'RAR'},
            '7z': {color: '#F59E0B', label: '7Z'},
            tar: {color: '#F59E0B', label: 'TAR'},
            gz: {color: '#F59E0B', label: 'GZ'},
            txt: {color: '#6B7280', label: 'TXT'},
            md: {color: '#6B7280', label: 'MD'},
            json: {color: '#6366F1', label: 'JSON'},
            xml: {color: '#6366F1', label: 'XML'},
            js: {color: '#6366F1', label: 'JS'},
            ts: {color: '#6366F1', label: 'TS'},
            java: {color: '#6366F1', label: 'JAVA'},
            py: {color: '#6366F1', label: 'PY'},
            html: {color: '#6366F1', label: 'HTML'},
            css: {color: '#6366F1', label: 'CSS'},
        };

        function getFileTypeInfo(fileName) {
            if (!fileName) return {color: '#9CA3AF', label: 'FILE'};
            const dot = fileName.lastIndexOf('.');
            if (dot < 0 || dot === fileName.length - 1) return {color: '#9CA3AF', label: 'FILE'};
            const ext = fileName.slice(dot + 1).toLowerCase();
            return FILE_TYPE_MAP[ext] || {color: '#9CA3AF', label: ext.slice(0, 4).toUpperCase() || 'FILE'};
        }

        function renderAttachments(attachments) {
            attachmentsList.innerHTML = '';
            const list = Array.isArray(attachments) ? attachments : [];
            attachmentsCount.textContent = `(${list.length})`;

            if (list.length === 0) {
                const empty = document.createElement('div');
                empty.className = 'task-attachments-empty';
                empty.textContent = 'Aucune pièce jointe.';
                attachmentsList.appendChild(empty);
                return;
            }

            for (const a of list) {
                const card = document.createElement('a');
                card.className = 'task-attachment-card';
                card.title = a.fileName || '';
                card.dataset.attachmentId = a.id;
                card.href = '/uploads/' + encodeURIComponent(a.filepath || '');
                if (a.fileName) card.setAttribute('download', a.fileName);
                card.target = '_blank';
                card.rel = 'noopener';

                const info = getFileTypeInfo(a.fileName);
                const preview = document.createElement('div');
                preview.className = 'task-attachment-preview';
                preview.style.background = info.color;
                preview.textContent = info.label;
                card.appendChild(preview);

                const name = document.createElement('div');
                name.className = 'task-attachment-name';
                name.textContent = a.fileName || '—';
                card.appendChild(name);

                const removeBtn = document.createElement('button');
                removeBtn.type = 'button';
                removeBtn.className = 'task-attachment-delete-btn';
                removeBtn.title = 'Supprimer';
                removeBtn.textContent = '✕';
                removeBtn.addEventListener('click', (e) => {
                    e.preventDefault();   // prevent the <a> from triggering a download
                    e.stopPropagation();
                    removeAttachment(a);
                });
                card.appendChild(removeBtn);

                attachmentsList.appendChild(card);
            }
        }

        async function removeAttachment(attachment) {
            if (!activeTask) return;
            if (!confirm(`Supprimer la pièce jointe "${attachment.fileName || ''}" ?`)) return;

            attachmentsStatus.textContent = 'Suppression…';
            try {
                const response = await fetch('/api/tasks/remove-attachment', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id, attachmentId: attachment.id})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    attachmentsStatus.textContent = 'Échec';
                    return;
                }
                attachmentsStatus.textContent = 'Supprimé ✓';
                const detail = await fetchTaskDetails(activeTask.id);
                if (detail && activeTask?.id === detail.taskId) {
                    renderAttachments(detail.attachments || []);
                }
                setTimeout(() => {
                    attachmentsStatus.textContent = '';
                }, 2000);
            } catch (err) {
                console.error('Remove attachment failed', err);
                attachmentsStatus.textContent = 'Erreur réseau';
            }
        }

        attachmentsAddBtn.addEventListener('click', () => {
            if (!activeTask) return;
            attachmentsFileIn.value = '';
            attachmentsFileIn.click();
        });

        attachmentsFileIn.addEventListener('change', async () => {
            if (!activeTask) return;
            const file = attachmentsFileIn.files?.[0];
            if (!file) return;

            const formData = new FormData();
            formData.append('taskId', activeTask.id);
            formData.append('file', file);

            attachmentsAddBtn.disabled = true;
            attachmentsStatus.textContent = 'Envoi…';
            try {
                const response = await fetch('/api/tasks/add-attachment', {
                    method: 'POST',
                    headers: {'X-CSRF-TOKEN': csrfTokenForApi}, // no Content-Type: fetch sets the multipart boundary
                    body: formData
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    attachmentsStatus.textContent = 'Échec';
                    return;
                }

                attachmentsStatus.textContent = 'Ajouté ✓';
                const detail = await fetchTaskDetails(activeTask.id);
                if (detail && activeTask?.id === detail.taskId) {
                    renderAttachments(detail.attachments || []);
                }
                setTimeout(() => {
                    attachmentsStatus.textContent = '';
                }, 2000);
            } catch (err) {
                console.error('Upload attachment failed', err);
                attachmentsStatus.textContent = 'Erreur réseau';
            } finally {
                attachmentsAddBtn.disabled = false;
                attachmentsFileIn.value = '';
            }
        });
        const activityOut = document.getElementById('taskPanelActivity');
        const modifiedOut = document.getElementById('taskPanelModified');
        const toolbar = document.getElementById('editorToolbar');
        const actions = document.getElementById('editorActions');
        const wrapper = document.getElementById('editorWrapper');
        const trigger = document.getElementById('editTrigger');
        const editorZone = document.getElementById('editor-zone');
        const editorStatus = document.getElementById('editorStatus');
        const cancelBtn = document.getElementById('editorCancel');
        const saveBtn = document.getElementById('editorSave');
        const commentEditorZone = document.getElementById('comment-editor-zone');
        const commentEditorToolbar = document.getElementById('commentEditorToolbar');
        const commentEditorStatus = document.getElementById('commentEditorStatus');
        const commentEditorCancel = document.getElementById('commentEditorCancel');
        const commentEditorSubmit = document.getElementById('commentEditorSubmit');
        const deleteBtn = document.getElementById('taskPanelDelete');
        const csrfTokenForApi = document.querySelector('meta[name="csrf-token"]')?.content || '';
        const connectedUserId = document.querySelector('meta[name="connected-user-id"]')?.content || '';
        let titleAtOpen = '';
        let taskTypeAtOpen = '';
        let priorityAtOpen = '';
        let assigneeAtOpen = '';
        let columnAtOpen = '';

        // ── Options from rendered DOM ────────────────────────────
        function readColumns() {
            return [...document.querySelectorAll('.column[data-column-id]')].map(c => ({
                id: c.dataset.columnId,
                label: c.querySelector('.column-title')?.textContent?.trim() || ''
            }));
        }

        function readTaskTypes() {
            return [...document.querySelectorAll('.type-chip[data-type-id]')].map(c => ({
                id: c.dataset.typeId,
                label: c.querySelector('.type-label')?.textContent?.trim() || ''
            }));
        }

        function readMembers() {
            return [...document.querySelectorAll('.member-avatar[data-user-id]')].map(el => ({
                id: el.dataset.userId,
                name: el.title || el.dataset.userId
            }));
        }

        const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH'];

        function fillSelect(select, options, currentValue, {allowEmpty = false, emptyLabel = '—'} = {}) {
            select.innerHTML = '';
            if (allowEmpty) {
                const opt = document.createElement('option');
                opt.value = '';
                opt.textContent = emptyLabel;
                select.appendChild(opt);
            }
            for (const o of options) {
                const opt = document.createElement('option');
                opt.value = o.value;
                opt.textContent = o.label;
                select.appendChild(opt);
            }
            select.value = currentValue ?? '';
        }

        // ── TipTap editor (instantiated once, content swapped per task) ──
        let isEditing = false;
        let activeTask = null;

        const editor = new Editor({
            element: editorZone,
            extensions: [
                StarterKit.configure({codeBlock: false}),
                CodeBlockLowlight.configure({lowlight}),
            ],
            content: '<p></p>',
            editable: false,
            onUpdate() {
                editorStatus.textContent = 'Non sauvegardé';
                updateToolbarState();
            },
            onSelectionUpdate: updateToolbarState,
        });

        // ── Comment editor (same UI as description editor) ───────
        function updateCommentToolbarState() {
            const states = {
                bold: commentEditor.isActive('bold'),
                italic: commentEditor.isActive('italic'),
                strike: commentEditor.isActive('strike'),
                h1: commentEditor.isActive('heading', {level: 1}),
                h2: commentEditor.isActive('heading', {level: 2}),
                bulletList: commentEditor.isActive('bulletList'),
                orderedList: commentEditor.isActive('orderedList'),
                blockquote: commentEditor.isActive('blockquote'),
                code: commentEditor.isActive('code'),
            };
            commentEditorToolbar.querySelectorAll('[data-action]').forEach(btn => {
                btn.classList.toggle('is-active', !!states[btn.dataset.action]);
            });
        }

        const commentEditorWrapper = document.getElementById('commentEditorWrapper');

        function expandCommentEditor() {
            commentEditorWrapper.classList.add('editing');
            commentEditorToolbar.classList.add('visible');
            document.getElementById('commentEditorActions').classList.add('visible');
        }

        function collapseCommentEditor() {
            commentEditorWrapper.classList.remove('editing');
            commentEditorToolbar.classList.remove('visible');
            document.getElementById('commentEditorActions').classList.remove('visible');
        }

        const commentEditor = new Editor({
            element: commentEditorZone,
            extensions: [
                StarterKit.configure({codeBlock: false}),
                Placeholder.configure({placeholder: 'Écrire un commentaire…'}),
            ],
            content: '<p></p>',
            editable: true,
            onFocus() {
                expandCommentEditor();
            },
            onUpdate() {
                const empty = commentEditor.isEmpty;
                commentEditorSubmit.disabled = empty;
                commentEditorStatus.textContent = empty ? '' : 'Brouillon';
                updateCommentToolbarState();
            },
            onSelectionUpdate: updateCommentToolbarState,
        });
        commentEditorSubmit.disabled = true;

        commentEditorToolbar.addEventListener('click', e => {
            const btn = e.target.closest('[data-action]');
            if (!btn) return;
            const chain = commentEditor.chain().focus();
            const map = {
                bold: () => chain.toggleBold().run(),
                italic: () => chain.toggleItalic().run(),
                strike: () => chain.toggleStrike().run(),
                h1: () => chain.toggleHeading({level: 1}).run(),
                h2: () => chain.toggleHeading({level: 2}).run(),
                bulletList: () => chain.toggleBulletList().run(),
                orderedList: () => chain.toggleOrderedList().run(),
                blockquote: () => chain.toggleBlockquote().run(),
                code: () => chain.toggleCode().run(),
                undo: () => chain.undo().run(),
                redo: () => chain.redo().run(),
            };
            map[btn.dataset.action]?.();
        });

        function setEditMode(on) {
            isEditing = on;
            editor.setEditable(on);
            toolbar.classList.toggle('visible', on);
            actions.classList.toggle('visible', on);
            wrapper.classList.toggle('editing', on);
            trigger.style.display = on ? 'none' : '';
            if (on) editor.commands.focus('end');
        }

        function updateToolbarState() {
            const states = {
                bold: editor.isActive('bold'),
                italic: editor.isActive('italic'),
                strike: editor.isActive('strike'),
                h1: editor.isActive('heading', {level: 1}),
                h2: editor.isActive('heading', {level: 2}),
                bulletList: editor.isActive('bulletList'),
                orderedList: editor.isActive('orderedList'),
                blockquote: editor.isActive('blockquote'),
                code: editor.isActive('code'),
                codeBlock: editor.isActive('codeBlock'),
            };
            toolbar.querySelectorAll('[data-action]').forEach(btn => {
                btn.classList.toggle('is-active', !!states[btn.dataset.action]);
            });
        }

        toolbar.addEventListener('click', e => {
            const btn = e.target.closest('[data-action]');
            if (!btn) return;
            const chain = editor.chain().focus();
            const map = {
                bold: () => chain.toggleBold().run(),
                italic: () => chain.toggleItalic().run(),
                strike: () => chain.toggleStrike().run(),
                h1: () => chain.toggleHeading({level: 1}).run(),
                h2: () => chain.toggleHeading({level: 2}).run(),
                bulletList: () => chain.toggleBulletList().run(),
                orderedList: () => chain.toggleOrderedList().run(),
                blockquote: () => chain.toggleBlockquote().run(),
                code: () => chain.toggleCode().run(),
                codeBlock: () => chain.toggleCodeBlock().run(),
                undo: () => chain.undo().run(),
                redo: () => chain.redo().run(),
            };
            map[btn.dataset.action]?.();
        });

        trigger.addEventListener('click', () => setEditMode(true));
        cancelBtn.addEventListener('click', () => {
            editor.commands.setContent(activeTask?.description || '<p></p>');
            editorStatus.textContent = 'Prêt';
            setEditMode(false);
        });
        saveBtn.addEventListener('click', async () => {
            if (!activeTask) return;
            const html = editor.getHTML();
            const payloadContent = editor.isEmpty ? null : html;

            saveBtn.disabled = true;
            editorStatus.textContent = 'Sauvegarde…';
            try {
                const response = await fetch('/api/tasks/edit-content', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id, content: payloadContent})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    editorStatus.textContent = 'Non sauvegardé';
                    return;
                }
                activeTask.description = html;
                editorStatus.textContent = 'Sauvegardé ✓';
                setEditMode(false);
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Edit content failed', err);
                editorStatus.textContent = 'Erreur réseau';
            } finally {
                saveBtn.disabled = false;
            }
        });

        // ── Panel open / close ───────────────────────────────────
        function formatRelative(iso) {
            if (!iso) return '—';
            const d = new Date(iso);
            if (Number.isNaN(d.getTime())) return iso;
            const secs = Math.max(0, (Date.now() - d.getTime()) / 1000);
            if (secs < 60) return `il y a ${Math.floor(secs)} s`;
            if (secs < 3600) return `il y a ${Math.floor(secs / 60)} min`;
            if (secs < 86400) return `il y a ${Math.floor(secs / 3600)} h`;
            if (secs < 86400 * 7) return `il y a ${Math.floor(secs / 86400)} j`;
            return d.toLocaleDateString();
        }

        function hashBucket(id) {
            if (!id) return 0;
            let h = 0;
            for (let i = 0; i < id.length; i++) h = ((h << 5) - h + id.charCodeAt(i)) | 0;
            return ((h % 8) + 8) % 8;
        }

        const AVATAR_COLORS = ['#FF6B6B', '#4ECDC4', '#FFD166', '#95E1D3', '#A8DADC', '#F77F00', '#9B5DE5', '#06A77D'];

        function renderComments(comments) {
            commentsList.innerHTML = '';
            if (!comments || comments.length === 0) {
                const empty = document.createElement('div');
                empty.className = 'task-comments-empty';
                empty.textContent = 'Aucun commentaire.';
                commentsList.appendChild(empty);
                return;
            }
            for (const c of comments) {
                const item = document.createElement('div');
                item.className = 'task-comment';

                const avatar = document.createElement('div');
                avatar.className = 'task-comment-avatar';
                const author = c.authorUsername || '?';
                avatar.style.background = AVATAR_COLORS[hashBucket(c.authorId || author)];
                avatar.textContent = author.charAt(0).toUpperCase();

                const body = document.createElement('div');
                body.className = 'task-comment-body';

                const meta = document.createElement('div');
                meta.className = 'task-comment-meta';
                const name = document.createElement('span');
                name.className = 'author';
                name.textContent = author;
                meta.appendChild(name);
                if (c.lastModifiedAt) {
                    const when = document.createElement('span');
                    when.textContent = formatRelative(c.lastModifiedAt);
                    when.title = c.lastModifiedAt;
                    meta.appendChild(when);
                }

                const content = document.createElement('div');
                content.className = 'task-comment-content';
                content.innerHTML = c.content || '';

                body.append(meta, content);
                item.append(avatar, body);

                if (c.authorId && c.authorId === connectedUserId) {
                    const actions = document.createElement('div');
                    actions.className = 'task-comment-actions';

                    const editBtn = document.createElement('button');
                    editBtn.type = 'button';
                    editBtn.className = 'task-comment-edit-btn';
                    editBtn.title = 'Modifier';
                    editBtn.textContent = '✎';
                    editBtn.addEventListener('click', () => switchCommentToEdit(item, c, content));

                    const deleteBtn = document.createElement('button');
                    deleteBtn.type = 'button';
                    deleteBtn.className = 'task-comment-delete-btn';
                    deleteBtn.title = 'Supprimer';
                    deleteBtn.innerHTML = `<svg width="11" height="11" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="3 6 5 6 21 6"/>
                        <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/>
                        <path d="M10 11v6"/>
                        <path d="M14 11v6"/>
                        <path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/>
                    </svg>`;
                    deleteBtn.addEventListener('click', () => removeComment(c));

                    actions.append(editBtn, deleteBtn);
                    item.appendChild(actions);
                }

                commentsList.appendChild(item);
            }
        }

        const COMMENT_TOOLBAR_HTML = `
        <button class="toolbar-btn" type="button" data-action="bold"        title="Gras"><b>B</b></button>
        <button class="toolbar-btn" type="button" data-action="italic"      title="Italique"><i>I</i></button>
        <button class="toolbar-btn" type="button" data-action="strike"      title="Barré"><s>S</s></button>
        <div class="toolbar-divider"></div>
        <button class="toolbar-btn" type="button" data-action="h1"          title="Titre 1">H1</button>
        <button class="toolbar-btn" type="button" data-action="h2"          title="Titre 2">H2</button>
        <div class="toolbar-divider"></div>
        <button class="toolbar-btn" type="button" data-action="bulletList"  title="Liste à puces">≡</button>
        <button class="toolbar-btn" type="button" data-action="orderedList" title="Liste ordonnée">≔</button>
        <div class="toolbar-divider"></div>
        <button class="toolbar-btn" type="button" data-action="blockquote"  title="Citation">"</button>
        <button class="toolbar-btn" type="button" data-action="code"        title="Code inline">&lt;/&gt;</button>
        <div class="toolbar-divider"></div>
        <button class="toolbar-btn" type="button" data-action="undo"        title="Annuler">↩</button>
        <button class="toolbar-btn" type="button" data-action="redo"        title="Refaire">↪</button>
      `;

        function hexWithAlpha(hex, alpha) {
            const a = Math.round(alpha * 255).toString(16).padStart(2, '0');
            return hex + a;
        }

        function renderColumnTransitions(transitions) {
            historyData = Array.isArray(transitions) ? transitions : [];
            paintHistory();
        }

        function paintHistory() {
            historyList.innerHTML = '';
            if (historyData.length === 0) {
                const empty = document.createElement('li');
                empty.className = 'task-history-empty';
                empty.textContent = 'Aucun mouvement.';
                historyList.appendChild(empty);
                historyToggle.hidden = true;
                return;
            }

            const slice = historyExpanded ? historyData : historyData.slice(0, HISTORY_PREVIEW);
            for (const t of slice) {
                historyList.appendChild(buildHistoryItem(t));
            }

            if (historyData.length > HISTORY_PREVIEW) {
                historyToggle.hidden = false;
                historyToggle.textContent = historyExpanded
                    ? 'Réduire'
                    : `Voir tout (${historyData.length})`;
            } else {
                historyToggle.hidden = true;
            }
        }

        function buildHistoryItem(t) {
            const li = document.createElement('li');
            li.className = 'task-history-item';

            // Source side. "fromColumnId" present + null label means the column was removed.
            if (t.fromColumnId) {
                const from = document.createElement('span');
                from.className = 'task-history-col';
                if (t.fromColumnLabel) {
                    const fromColor = t.fromColumnColor || '#999';
                    from.style.background = hexWithAlpha(fromColor, 0.18);
                    from.style.color = fromColor;
                    from.textContent = t.fromColumnLabel;
                } else {
                    from.style.background = '#eee';
                    from.style.color = '#999';
                    from.textContent = 'supprimée';
                }
                li.appendChild(from);

                const arrow = document.createElement('span');
                arrow.className = 'task-history-arrow';
                arrow.textContent = '→';
                li.appendChild(arrow);
            } else {
                const created = document.createElement('span');
                created.className = 'task-history-arrow';
                created.textContent = 'Créée dans';
                li.appendChild(created);
            }

            // Target side. If the column was removed (label null), show a muted "supprimée" badge.
            const to = document.createElement('span');
            to.className = 'task-history-col';
            if (t.toColumnLabel) {
                const toColor = t.toColumnColor || '#999';
                to.style.background = hexWithAlpha(toColor, 0.18);
                to.style.color = toColor;
                to.textContent = t.toColumnLabel;
            } else {
                to.style.background = '#eee';
                to.style.color = '#999';
                to.textContent = 'supprimée';
            }
            li.appendChild(to);

            const meta = document.createElement('span');
            meta.className = 'task-history-meta';
            const actor = t.actorUsername ? `par ${t.actorUsername} · ` : '';
            meta.textContent = `${actor}${formatRelative(t.movedAt)}`;
            meta.title = t.movedAt || '';
            li.appendChild(meta);

            return li;
        }

        historyToggle.addEventListener('click', () => {
            historyExpanded = !historyExpanded;
            paintHistory();
        });

        function bindToolbarToEditor(toolbarEl, instance) {
            function updateState() {
                const states = {
                    bold: instance.isActive('bold'),
                    italic: instance.isActive('italic'),
                    strike: instance.isActive('strike'),
                    h1: instance.isActive('heading', {level: 1}),
                    h2: instance.isActive('heading', {level: 2}),
                    bulletList: instance.isActive('bulletList'),
                    orderedList: instance.isActive('orderedList'),
                    blockquote: instance.isActive('blockquote'),
                    code: instance.isActive('code'),
                };
                toolbarEl.querySelectorAll('[data-action]').forEach(btn => {
                    btn.classList.toggle('is-active', !!states[btn.dataset.action]);
                });
            }

            toolbarEl.addEventListener('click', e => {
                const btn = e.target.closest('[data-action]');
                if (!btn) return;
                const chain = instance.chain().focus();
                const map = {
                    bold: () => chain.toggleBold().run(),
                    italic: () => chain.toggleItalic().run(),
                    strike: () => chain.toggleStrike().run(),
                    h1: () => chain.toggleHeading({level: 1}).run(),
                    h2: () => chain.toggleHeading({level: 2}).run(),
                    bulletList: () => chain.toggleBulletList().run(),
                    orderedList: () => chain.toggleOrderedList().run(),
                    blockquote: () => chain.toggleBlockquote().run(),
                    code: () => chain.toggleCode().run(),
                    undo: () => chain.undo().run(),
                    redo: () => chain.redo().run(),
                };
                map[btn.dataset.action]?.();
            });
            return updateState;
        }

        function switchCommentToEdit(item, comment, contentEl) {
            const original = comment.content || '';

            const wrapper = document.createElement('div');
            wrapper.className = 'task-comment-edit-wrapper';

            const editorWrapper = document.createElement('div');
            editorWrapper.className = 'editor-wrapper editing';

            const toolbar = document.createElement('div');
            toolbar.className = 'editor-toolbar visible';
            toolbar.innerHTML = COMMENT_TOOLBAR_HTML;

            const zone = document.createElement('div');
            zone.className = 'comment-edit-zone';

            const actions = document.createElement('div');
            actions.className = 'editor-actions visible inline-comment-actions';
            const status = document.createElement('span');
            status.style.fontSize = '11px';
            status.style.color = '#999';
            status.textContent = 'Édition';
            const btns = document.createElement('div');
            btns.style.display = 'flex';
            btns.style.gap = '6px';
            const cancelBtn = document.createElement('button');
            cancelBtn.type = 'button';
            cancelBtn.className = 'btn-ghost';
            cancelBtn.textContent = 'Annuler';
            const saveBtn = document.createElement('button');
            saveBtn.type = 'button';
            saveBtn.className = 'btn-primary';
            saveBtn.textContent = 'Sauvegarder';
            btns.append(cancelBtn, saveBtn);
            actions.append(status, btns);

            editorWrapper.append(toolbar, zone, actions);
            wrapper.append(editorWrapper);
            contentEl.replaceWith(wrapper);
            item.classList.add('editing');

            const inlineEditor = new Editor({
                element: zone,
                extensions: [StarterKit.configure({codeBlock: false})],
                content: original || '<p></p>',
                editable: true,
            });
            const refreshState = bindToolbarToEditor(toolbar, inlineEditor);
            inlineEditor.on('update', refreshState);
            inlineEditor.on('selectionUpdate', refreshState);
            inlineEditor.commands.focus('end');

            function restore() {
                inlineEditor.destroy();
                wrapper.replaceWith(contentEl);
                item.classList.remove('editing');
            }

            cancelBtn.addEventListener('click', restore);

            saveBtn.addEventListener('click', async () => {
                if (inlineEditor.isEmpty) {
                    restore();
                    return;
                }
                const newHtml = inlineEditor.getHTML();
                if (newHtml === original) {
                    restore();
                    return;
                }
                saveBtn.disabled = true;
                status.textContent = 'Sauvegarde…';
                try {
                    const response = await fetch('/api/tasks/edit-comment', {
                        method: 'POST',
                        headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                        body: JSON.stringify({
                            taskId: activeTask.id,
                            commentId: comment.commentId,
                            content: newHtml
                        })
                    });
                    if (!response.ok) {
                        const body = await response.json().catch(() => null);
                        const msg = body?.errors
                            ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                            : (body?.message || `Erreur ${response.status}`);
                        alert(msg);
                        status.textContent = 'Non sauvegardé';
                        saveBtn.disabled = false;
                        return;
                    }
                    inlineEditor.destroy();
                    const detail = await fetchTaskDetails(activeTask.id);
                    if (detail && activeTask?.id === detail.taskId) {
                        renderComments(detail.comments || []);
                        commentsCount.textContent = `(${(detail.comments || []).length})`;
                        renderColumnTransitions(detail.columnTransitions || []);
                    }
                    window.refreshBoardTasks?.();
                } catch (err) {
                    console.error('Edit comment failed', err);
                    status.textContent = 'Erreur réseau';
                    saveBtn.disabled = false;
                }
            });
        }

        async function removeComment(comment) {
            if (!activeTask) return;
            if (!confirm('Supprimer ce commentaire ?')) return;

            try {
                const response = await fetch('/api/tasks/remove-comment', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({
                        taskId: activeTask.id,
                        commentId: comment.commentId
                    })
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    return;
                }
                const detail = await fetchTaskDetails(activeTask.id);
                if (detail && activeTask?.id === detail.taskId) {
                    renderComments(detail.comments || []);
                    commentsCount.textContent = `(${(detail.comments || []).length})`;
                    renderColumnTransitions(detail.columnTransitions || []);
                }
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Remove comment failed', err);
            }
        }

        async function fetchTaskDetails(taskId) {
            try {
                const response = await fetch(`/api/task/${encodeURIComponent(taskId)}`);
                if (!response.ok) return null;
                const body = await response.json().catch(() => null);
                return body?.task ?? null;
            } catch (err) {
                console.error('Task details fetch failed', err);
                return null;
            }
        }

        function openPanel(task) {
            activeTask = task;

            const columns = readColumns();
            const types = readTaskTypes();
            const members = readMembers();

            fillSelect(colSelect, columns.map(c => ({value: c.id, label: c.label})), task.columnId);
            fillSelect(typeSelect, types.map(t => ({value: t.id, label: t.label})), task.taskTypeId);
            fillSelect(prioSelect, PRIORITIES.map(p => ({value: p, label: p})), task.priority);
            fillSelect(memberSelect, members.map(m => ({value: m.id, label: m.name})), task.assigneeId, {
                allowEmpty: true,
                emptyLabel: 'Non assigné'
            });

            colLabel.textContent = columns.find(c => c.id === task.columnId)?.label || '—';
            titleInput.value = task.title || '';
            titleAtOpen = titleInput.value;
            taskTypeAtOpen = typeSelect.value;
            priorityAtOpen = prioSelect.value;
            assigneeAtOpen = memberSelect.value;
            columnAtOpen = colSelect.value;
            commentsCount.textContent = `(${task.commentsCount ?? 0})`;
            activityOut.textContent = formatRelative(task.lastActivityAt);
            modifiedOut.textContent = formatRelative(task.lastModifiedAt);

            // Content + comments + attachments come from the detail endpoint (lazy)
            editor.commands.setContent('<p><em style="color:#999">Chargement…</em></p>');
            commentsList.innerHTML = '<div class="task-comments-loading">Chargement…</div>';
            historyExpanded = false;
            historyData = [];
            paintHistory();
            renderAttachments([]);
            attachmentsStatus.textContent = '';
            editorStatus.textContent = 'Prêt';
            setEditMode(false);

            panel.classList.add('open');
            backdrop.classList.add('open');
            panel.setAttribute('aria-hidden', 'false');

            fetchTaskDetails(task.id).then(detail => {
                if (!detail || activeTask?.id !== task.id) return; // panel may have been closed/changed
                console.log('[task-panel] detail received', detail);
                activeTask.description = detail.content || '';
                editor.commands.setContent(activeTask.description || '<p></p>');
                renderComments(detail.comments || []);
                commentsCount.textContent = `(${(detail.comments || []).length})`;
                renderColumnTransitions(detail.columnTransitions || []);
                renderAttachments(detail.attachments || []);
            }).catch(() => {
                editor.commands.setContent('<p></p>');
                commentsList.innerHTML = '<div class="task-comments-empty">Impossible de charger les détails.</div>';
            });
        }

        function closePanel() {
            panel.classList.remove('open');
            backdrop.classList.remove('open');
            panel.setAttribute('aria-hidden', 'true');
            activeTask = null;
            setEditMode(false);
        }

        closeBtn.addEventListener('click', closePanel);
        backdrop.addEventListener('click', closePanel);
        document.addEventListener('keydown', e => {
            if (e.key === 'Escape' && panel.classList.contains('open')) closePanel();
        });

        async function persistColumnIfChanged() {
            if (!activeTask) return;
            const newColumnId = colSelect.value;
            if (newColumnId === columnAtOpen) return;

            try {
                const response = await fetch('/api/tasks/move', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({
                        taskId: activeTask.id,
                        columnId: newColumnId,
                        beforeTaskId: null,
                        afterTaskId: null
                    })
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    colSelect.value = columnAtOpen;
                    return;
                }
                columnAtOpen = newColumnId;
                activeTask.columnId = newColumnId;
                colLabel.textContent = readColumns().find(c => c.id === newColumnId)?.label || '—';
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Move task failed', err);
                colSelect.value = columnAtOpen;
            }
        }

        colSelect.addEventListener('change', persistColumnIfChanged);

        async function persistTaskTypeIfChanged() {
            if (!activeTask) return;
            const newTypeId = typeSelect.value;
            if (newTypeId === taskTypeAtOpen) return;

            try {
                const response = await fetch('/api/tasks/change-task-type', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id, taskTypeId: newTypeId})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    typeSelect.value = taskTypeAtOpen;
                    return;
                }
                taskTypeAtOpen = newTypeId;
                activeTask.taskTypeId = newTypeId;
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Change task type failed', err);
                typeSelect.value = taskTypeAtOpen;
            }
        }

        typeSelect.addEventListener('change', persistTaskTypeIfChanged);

        async function persistPriorityIfChanged() {
            if (!activeTask) return;
            const newPriority = prioSelect.value;
            if (newPriority === priorityAtOpen) return;

            try {
                const response = await fetch('/api/tasks/change-priority', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id, priority: newPriority})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    prioSelect.value = priorityAtOpen;
                    return;
                }
                priorityAtOpen = newPriority;
                activeTask.priority = newPriority;
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Change priority failed', err);
                prioSelect.value = priorityAtOpen;
            }
        }

        prioSelect.addEventListener('change', persistPriorityIfChanged);

        async function persistAssigneeIfChanged() {
            if (!activeTask) return;
            const newAssigneeId = memberSelect.value || '';
            if (newAssigneeId === assigneeAtOpen) return;

            try {
                const response = await fetch('/api/tasks/change-assignment', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id, assigneeId: newAssigneeId || null})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    memberSelect.value = assigneeAtOpen;
                    return;
                }
                assigneeAtOpen = newAssigneeId;
                activeTask.assigneeId = newAssigneeId || null;
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Change assignment failed', err);
                memberSelect.value = assigneeAtOpen;
            }
        }

        memberSelect.addEventListener('change', persistAssigneeIfChanged);

        async function persistTitleIfChanged() {
            if (!activeTask) return;
            const newTitle = titleInput.value.trim();
            if (newTitle === titleAtOpen) return;
            if (!newTitle) {
                titleInput.value = titleAtOpen;
                return;
            }

            try {
                const response = await fetch('/api/tasks/rename', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id, title: newTitle})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    titleInput.value = titleAtOpen;
                    return;
                }
                titleAtOpen = newTitle;
                activeTask.title = newTitle;
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Rename task failed', err);
                titleInput.value = titleAtOpen;
            }
        }

        titleInput.addEventListener('blur', persistTitleIfChanged);
        titleInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') {
                e.preventDefault();
                titleInput.blur();
            }
            if (e.key === 'Escape') {
                titleInput.value = titleAtOpen;
                titleInput.blur();
            }
        });

        deleteBtn.addEventListener('click', async () => {
            if (!activeTask) return;
            if (!confirm('Supprimer cette tâche ?')) return;

            deleteBtn.disabled = true;
            try {
                const response = await fetch('/api/tasks/delete', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    return;
                }
                closePanel();
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Delete task failed', err);
            } finally {
                deleteBtn.disabled = false;
            }
        });

        // ── Public API consumed by buildTaskCard ─────────────────
        // ── Comment editor handlers ──────────────────────────────
        commentEditorCancel.addEventListener('click', () => {
            commentEditor.commands.clearContent(true);
            commentEditor.commands.blur();
            commentEditorStatus.textContent = '';
            commentEditorSubmit.disabled = true;
            collapseCommentEditor();
        });

        commentEditorSubmit.addEventListener('click', async () => {
            if (!activeTask || commentEditor.isEmpty) return;
            const html = commentEditor.getHTML();

            commentEditorSubmit.disabled = true;
            commentEditorStatus.textContent = 'Envoi…';
            try {
                const response = await fetch('/api/tasks/add-comment', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': csrfTokenForApi},
                    body: JSON.stringify({taskId: activeTask.id, content: html})
                });
                if (!response.ok) {
                    const body = await response.json().catch(() => null);
                    const msg = body?.errors
                        ? Object.entries(body.errors).map(([f, m]) => `${f} : ${m}`).join('\n')
                        : (body?.message || `Erreur ${response.status}`);
                    alert(msg);
                    commentEditorStatus.textContent = 'Non envoyé';
                    commentEditorSubmit.disabled = false;
                    return;
                }

                commentEditor.commands.clearContent(true);
                commentEditor.commands.blur();
                commentEditorStatus.textContent = '';
                collapseCommentEditor();

                // Refresh comments from the detail endpoint and re-render
                const detail = await fetchTaskDetails(activeTask.id);
                if (detail && activeTask?.id === detail.taskId) {
                    renderComments(detail.comments || []);
                    commentsCount.textContent = `(${(detail.comments || []).length})`;
                    renderColumnTransitions(detail.columnTransitions || []);
                }
                window.refreshBoardTasks?.();
            } catch (err) {
                console.error('Add comment failed', err);
                commentEditorStatus.textContent = 'Erreur réseau';
                commentEditorSubmit.disabled = false;
            }
        });

        window.openTaskPanel = openPanel;
});
