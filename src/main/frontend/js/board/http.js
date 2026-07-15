export function getCsrfToken() {
    return document.querySelector('meta[name="csrf-token"]').content;
}

export function postJSON(url, body) {
    return fetch(url, {
        method: 'POST',
        headers: {'Content-Type': 'application/json', 'X-CSRF-TOKEN': getCsrfToken()},
        body: JSON.stringify(body)
    });
}

// Shared helper — extracts a readable message from an error response
export async function extractErrorMessage(response) {
    const body = await response.json().catch(() => null);
    if (body?.errors) {
        return Object.entries(body.errors)
            .map(([field, msg]) => `${field} : ${msg}`)
            .join('\n');
    }
    return body?.error || `Erreur (${response.status})`;
}
