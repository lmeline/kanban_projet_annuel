import {postJSON, extractErrorMessage} from './http.js';
import {createPopover} from './popover.js';
import {diceBearAvatarUrl} from './avatar-color.js';

// Member filter chips: click toggles the active (filter) state.
function initMemberFilterToggle() {
    document.querySelectorAll('.member-avatar').forEach(el => {
        el.addEventListener('click', (e) => {
            if (e.target.closest('.member-action-btn')) return; // overlay button has its own handler
            el.classList.toggle('active');
        });
    });
}

// ─── Member actions: OWNER manage (change role / remove), self leave ───
function initMemberActions(boardId) {
    const memberActionPopover = document.getElementById('memberActionPopover');
    let currentActionTarget = null;

    function openMemberActionPopover(avatar, mode) {
        currentActionTarget = avatar;
        document.getElementById('memberActionName').textContent = avatar.dataset.userName || avatar.title;
        memberActionPopover.className = `member-action-popover open mode-${mode}`;
        memberActionPopover.style.left = `${avatar.offsetLeft}px`;

        if (mode === 'manage') {
            const currentRole = avatar.dataset.role;
            memberActionPopover.querySelectorAll('.member-action-role').forEach(btn => {
                btn.classList.toggle('current', btn.dataset.roleValue === currentRole);
            });
        }
    }

    function closeMemberActionPopover() {
        memberActionPopover.classList.remove('open', 'mode-manage', 'mode-leave');
        currentActionTarget = null;
    }

    function bindMemberActionTrigger(btn) {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const avatar = btn.closest('.member-avatar');
            openMemberActionPopover(avatar, btn.dataset.action);
        });
    }

    document.querySelectorAll('.member-avatar .member-action-btn').forEach(bindMemberActionTrigger);

    // Role change
    memberActionPopover.querySelectorAll('.member-action-role').forEach(btn => {
        btn.addEventListener('click', async (e) => {
            e.stopPropagation();
            if (!currentActionTarget || btn.classList.contains('current')) return;
            const target = currentActionTarget;
            const newRole = btn.dataset.roleValue;

            btn.disabled = true;
            let response;
            try {
                response = await postJSON('/api/boards/change-member-role', {boardId, memberId: target.dataset.userId, role: newRole});
            } catch (err) {
                console.error(err);
                alert('Erreur réseau');
                btn.disabled = false;
                return;
            }
            btn.disabled = false;

            if (!response.ok) {
                alert(await extractErrorMessage(response));
                return;
            }

            target.dataset.role = newRole;
            closeMemberActionPopover();
        });
    });

    // Remove member (OWNER kicking someone else)
    memberActionPopover.querySelector('.member-action-remove').addEventListener('click', async (e) => {
        e.stopPropagation();
        if (!currentActionTarget) return;
        const target = currentActionTarget;
        const name = target.dataset.userName || target.title;
        if (!confirm(`Retirer ${name} du board ?`)) return;

        let response;
        try {
            response = await postJSON('/api/boards/remove-member', {boardId, memberId: target.dataset.userId});
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
            return;
        }

        if (!response.ok) {
            alert(await extractErrorMessage(response));
            return;
        }

        target.remove();
        closeMemberActionPopover();
    });

    // Leave board (self, non-OWNER only)
    memberActionPopover.querySelector('.member-action-leave').addEventListener('click', async (e) => {
        e.stopPropagation();
        if (!currentActionTarget) return;
        if (!confirm('Quitter ce board ?')) return;

        const target = currentActionTarget;
        let response;
        try {
            response = await postJSON('/api/boards/remove-member', {boardId, memberId: target.dataset.userId});
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
            return;
        }

        if (!response.ok) {
            alert(await extractErrorMessage(response));
            return;
        }

        window.location.href = '/home';
    });

    document.addEventListener('click', (e) => {
        if (memberActionPopover.classList.contains('open') && !memberActionPopover.contains(e.target)) {
            closeMemberActionPopover();
        }
    });
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') closeMemberActionPopover();
    });

    return {bindMemberActionTrigger};
}

// ─── Add member: search + add ───
function initAddMember(boardId, bindMemberActionTrigger) {
    const addMemberBtn = document.getElementById('addMemberBtn');
    const memberSearchPopover = document.getElementById('memberSearchPopover');
    const memberSearchInput = document.getElementById('memberSearchInput');
    const memberSearchResults = document.getElementById('memberSearchResults');
    if (!addMemberBtn || !memberSearchPopover) return;

    // IDs des members déjà affichés (initiaux + ceux ajoutés en session)
    function existingMemberIds() {
        return new Set(
            [...document.querySelectorAll('.member-avatar[data-user-id]')]
                .map(el => el.dataset.userId)
        );
    }

    let searchController = null;
    let debounceTimer;

    async function renderResults(query) {
        // Annule toujours toute requête précédente avant la branche d'affichage
        // (sinon une vieille réponse peut écraser le hint après un backspace rapide)
        searchController?.abort();
        searchController = null;

        const q = query.trim();
        if (q.length < 2) {
            memberSearchResults.innerHTML = '<div class="member-search-hint">Tape au moins 2 caractères</div>';
            return;
        }

        searchController = new AbortController();
        memberSearchResults.innerHTML = '<div class="member-search-hint">Recherche...</div>';

        let users;
        try {
            const url = `/api/users/search?query=${encodeURIComponent(q)}&boardId=${encodeURIComponent(boardId)}`;
            const response = await fetch(url, {signal: searchController.signal});
            if (!response.ok) {
                memberSearchResults.innerHTML = '<div class="member-search-empty">Erreur de recherche</div>';
                return;
            }
            const body = await response.json();
            users = body.users ?? [];
        } catch (err) {
            if (err.name === 'AbortError') return;   // requête remplacée, on ne touche pas au DOM
            console.error(err);
            memberSearchResults.innerHTML = '<div class="member-search-empty">Erreur réseau</div>';
            return;
        }

        // Filtre supplémentaire : exclut les users ajoutés en session (le back ne les connaît pas encore)
        const sessionAdded = existingMemberIds();
        const matches = users.filter(u => !sessionAdded.has(u.id));

        memberSearchResults.innerHTML = '';
        if (matches.length === 0) {
            memberSearchResults.innerHTML = '<div class="member-search-empty">Aucun utilisateur trouvé</div>';
            return;
        }

        matches.forEach(user => {
            const item = document.createElement('div');
            item.className = 'member-search-result';
            item.dataset.userId = user.id;

            const avatar = document.createElement('div');
            avatar.className = 'avatar-mini';
            const avatarImg = document.createElement('img');
            avatarImg.src = diceBearAvatarUrl(user.id);
            avatarImg.alt = '';
            avatarImg.setAttribute('aria-hidden', 'true');
            avatar.appendChild(avatarImg);

            const info = document.createElement('div');
            info.className = 'info';
            const name = document.createElement('span');
            name.className = 'name';
            name.textContent = user.username;
            const email = document.createElement('span');
            email.className = 'email';
            email.textContent = user.email;
            info.append(name, email);

            item.append(avatar, info);
            item.addEventListener('click', () => addMember(user));
            memberSearchResults.appendChild(item);
        });
    }

    async function addMember(user) {
        popover.close();   // feedback immédiat : on referme tout de suite

        let response;
        try {
            response = await postJSON('/api/boards/add-member', {boardId, memberId: user.id});
        } catch (err) {
            console.error(err);
            alert('Erreur réseau');
            return;
        }

        if (!response.ok) {
            alert(await extractErrorMessage(response));
            return;
        }

        // 2xx → on insère l'avatar dans le stack
        const filtersBar = document.querySelector('.member-filters');
        const addWrapper = document.querySelector('.add-member-wrapper');

        const newAvatar = document.createElement('div');
        newAvatar.className = 'member-avatar';
        newAvatar.title = user.username;
        newAvatar.dataset.userId = user.id;
        newAvatar.dataset.role = 'MEMBER';
        newAvatar.dataset.userName = user.username;
        const img = document.createElement('img');
        img.src = diceBearAvatarUrl(user.id);
        img.alt = '';
        img.setAttribute('aria-hidden', 'true');
        newAvatar.appendChild(img);
        newAvatar.addEventListener('click', (e) => {
            if (e.target.closest('.member-action-btn')) return;
            newAvatar.classList.toggle('active');
        });

        // If the connected user is OWNER (manage popover exists with that mode wired),
        // expose a manage trigger on the freshly added avatar. We detect ownership by
        // checking whether any existing manage button is rendered in the current page.
        const viewerIsOwner = !!document.querySelector('.member-action-btn[data-action="manage"]');
        if (viewerIsOwner) {
            const trigger = document.createElement('button');
            trigger.type = 'button';
            trigger.className = 'member-action-btn';
            trigger.dataset.action = 'manage';
            trigger.title = 'Gérer ce membre';
            trigger.textContent = '⋯';
            bindMemberActionTrigger(trigger);
            newAvatar.appendChild(trigger);
        }

        filtersBar.insertBefore(newAvatar, addWrapper);
    }

    const popover = createPopover({
        panel: memberSearchPopover,
        trigger: addMemberBtn,
        onOpen: () => {
            memberSearchInput.value = '';
            renderResults('');
            memberSearchInput.focus();
        },
        onClose: () => {
            searchController?.abort();
            searchController = null;
            clearTimeout(debounceTimer);
        }
    });

    // Debounce sur la saisie
    memberSearchInput.addEventListener('input', (e) => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => renderResults(e.target.value), 200);
    });

    addMemberBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        popover.toggle();
    });

    // Escape → close
    memberSearchInput.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            popover.close();
            addMemberBtn.focus();
        }
    });
}

export function initMembers(boardId) {
    initMemberFilterToggle();
    const {bindMemberActionTrigger} = initMemberActions(boardId);
    initAddMember(boardId, bindMemberActionTrigger);
}
