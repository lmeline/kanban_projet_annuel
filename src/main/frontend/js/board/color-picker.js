// Color picker: replaces native <input type="color"> with a 20-swatch palette
export const COLOR_PALETTE = [
    '#EF4444', '#F97316', '#F59E0B', '#EAB308', '#84CC16',
    '#22C55E', '#10B981', '#14B8A6', '#06B6D4', '#0EA5E9',
    '#3B82F6', '#6366F1', '#8B5CF6', '#A855F7', '#D946EF',
    '#EC4899', '#92400E', '#6B7280', '#1F2937', '#9CA3AF'
];

export function initColorPicker(input) {
    if (input.dataset.pickerized === '1') return;
    input.dataset.pickerized = '1';

    const wrapper = document.createElement('div');
    wrapper.className = 'color-picker';
    input.parentNode.insertBefore(wrapper, input);
    wrapper.appendChild(input);

    const initial = (input.value || '#9CA3AF').toLowerCase();

    const swatch = document.createElement('button');
    swatch.type = 'button';
    swatch.className = 'color-picker-swatch';
    // Re-apply the input's original classes so existing sizing rules (e.g. width/height/border-radius) still match.
    input.className.split(/\s+/).filter(c => c).forEach(c => swatch.classList.add(c));
    swatch.style.background = initial;
    wrapper.appendChild(swatch);

    const popover = document.createElement('div');
    popover.className = 'color-picker-popover';
    for (const color of COLOR_PALETTE) {
        const option = document.createElement('button');
        option.type = 'button';
        option.className = 'color-picker-option';
        option.dataset.color = color;
        option.style.background = color;
        if (color.toLowerCase() === initial) option.classList.add('selected');
        popover.appendChild(option);
    }
    wrapper.appendChild(popover);

    swatch.addEventListener('click', (e) => {
        e.stopPropagation();
        document.querySelectorAll('.color-picker-popover.open').forEach(p => {
            if (p !== popover) p.classList.remove('open');
        });
        popover.classList.toggle('open');
    });

    popover.addEventListener('click', (e) => {
        const opt = e.target.closest('.color-picker-option');
        if (!opt) return;
        const color = opt.dataset.color;
        input.value = color;
        swatch.style.background = color;
        popover.querySelectorAll('.selected').forEach(s => s.classList.remove('selected'));
        opt.classList.add('selected');
        popover.classList.remove('open');
        input.dispatchEvent(new Event('change', {bubbles: true}));
    });
}

// Close any open picker on outside click.
document.addEventListener('click', () => {
    document.querySelectorAll('.color-picker-popover.open').forEach(p => p.classList.remove('open'));
});

document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('input[type="color"]').forEach(initColorPicker);
});
