// Stable per-id color bucket, shared by member avatars (filter bar, search results)
// and task-card assignee avatars — one hash, used everywhere an id needs a color.
export const AVATAR_BUCKET_COLORS = ['#FF6B6B', '#4ECDC4', '#FFD166', '#95E1D3', '#A8DADC', '#F77F00', '#9B5DE5', '#06A77D'];

export function hashBucket(id) {
    let h = 0;
    for (let i = 0; i < id.length; i++) h = ((h << 5) - h + id.charCodeAt(i)) | 0;
    return ((h % 8) + 8) % 8;
}

// DiceBear "croodles" character avatar, deterministic per seed (user id).
export function diceBearAvatarUrl(seed) {
    return `https://api.dicebear.com/10.x/croodles-neutral/svg?seed=${encodeURIComponent(seed)}`;
}
