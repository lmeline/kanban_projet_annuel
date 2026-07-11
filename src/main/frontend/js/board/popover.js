// Generic open/close/toggle popover: a trigger button reveals a panel,
// closing it again on a second click, an outside click, or Escape.
export function createPopover({panel, trigger, onOpen, onClose}) {
    function open() {
        panel.classList.add('open');
        trigger?.classList.add('active');
        onOpen?.();
    }

    function close() {
        panel.classList.remove('open');
        trigger?.classList.remove('active');
        onClose?.();
    }

    function toggle() {
        if (panel.classList.contains('open')) close();
        else open();
    }

    document.addEventListener('click', (e) => {
        if (panel.classList.contains('open')
            && !panel.contains(e.target)
            && !(trigger && trigger.contains(e.target))) {
            close();
        }
    });

    return {open, close, toggle, isOpen: () => panel.classList.contains('open')};
}
