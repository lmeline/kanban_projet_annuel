document.addEventListener('DOMContentLoaded', () => {
    const profileForm = document.getElementById('profileForm');
    const passwordForm = document.getElementById('passwordForm');

    if (!profileForm || !passwordForm) {
        return;
    }

    const cp = window.contextPath || '';
    const paths = {
        profile: `${cp}/api/user/update-infos`,
        password: `${cp}/api/user/change-password`
    };

    const csrfToken = document.querySelector('meta[name="csrf-token"]').getAttribute('content');

    function showFieldErrors(prefix, errors) {
        Object.keys(errors).forEach((key) => {
            const span = document.getElementById('err-' + prefix + '-' + key);
            const input = span ? span.closest('div').querySelector('input') : null;
            if (span) {
                span.textContent = errors[key];
                span.classList.remove('hidden');
            }
            if (input) input.classList.add('border-red-400');
        });
    }

    function clearFieldErrors(prefix) {
        document.querySelectorAll('[id^="err-' + prefix + '-"]').forEach((span) => {
            span.classList.add('hidden');
            span.textContent = '';
            const input = span.closest('div').querySelector('input');
            if (input) input.classList.remove('border-red-400');
        });
    }

    function notify(id, message, type) {
        const el = document.getElementById(id);
        el.textContent = message;
        el.className = type === 'success'
            ? 'mb-4 px-3 py-2 rounded-lg text-xs bg-emerald-50 text-emerald-700 border border-emerald-200 dark:bg-emerald-950/30 dark:text-emerald-400 dark:border-emerald-900/50'
            : 'mb-4 px-3 py-2 rounded-lg text-xs bg-red-50 text-red-700 border border-red-200 dark:bg-red-950/30 dark:text-red-400 dark:border-red-900/50';
        setTimeout(() => {
            el.classList.add('hidden');
        }, 5000);
    }

    function setLoading(btnId, loading, originalText) {
        const el = document.getElementById(btnId);
        el.disabled = loading;
        el.innerHTML = loading
            ? '<span class="spinner"></span>Envoi...'
            : originalText;
    }

    profileForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        clearFieldErrors('profile');
        setLoading('btn-profile', true);

        try {
            const resp = await fetch(paths.profile, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-CSRF-Token': csrfToken
                },
                body: JSON.stringify({
                    userName: document.getElementById('userName').value,
                    email: document.getElementById('email').value
                })
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                notify('notif-profile', 'Profil mis à jour.', 'success');
            } else if (data.errors) {
                showFieldErrors('profile', data.errors);
            } else {
                notify('notif-profile', data.error || 'Erreur inconnue.', 'error');
            }
        } catch (ex) {
            notify('notif-profile', 'Erreur réseau.', 'error');
        } finally {
            setLoading('btn-profile', false, 'Enregistrer');
        }
    });

    passwordForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        clearFieldErrors('password');

        const newPwd = document.getElementById('newPassword').value;
        const confirmPwd = document.getElementById('newPasswordConfirmation').value;
        if (newPwd !== confirmPwd) {
            showFieldErrors('password', {newPasswordConfirmation: 'Les mots de passe ne correspondent pas.'});
            return;
        }

        setLoading('btn-password', true);

        try {
            const resp = await fetch(paths.password, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-CSRF-Token': csrfToken
                },
                body: JSON.stringify({
                    currentPassword: document.getElementById('currentPassword').value,
                    newPassword: newPwd,
                    newPasswordConfirmation: confirmPwd
                })
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                notify('notif-password', 'Mot de passe modifié.', 'success');
                e.target.reset();
            } else if (data.errors) {
                showFieldErrors('password', data.errors);
            } else {
                notify('notif-password', data.error || 'Erreur inconnue.', 'error');
            }
        } catch (ex) {
            notify('notif-password', 'Erreur réseau.', 'error');
        } finally {
            setLoading('btn-password', false, 'Mettre à jour');
        }
    });

    const params = new URLSearchParams(window.location.search);
    if (params.get('error') === 'owns-boards') {
        notify('notif-delete', "Vous ne pouvez pas supprimer votre compte tant que vous êtes propriétaire d'un tableau. Retirez-vous de vos tableaux (ou supprimez-les) avant de réessayer.", 'error');
    }
});
