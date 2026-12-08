document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('clearModal');
    const openBtn = document.getElementById('openClearModalBtn');
    const cancelBtn = document.getElementById('cancelClearBtn');
    const lastClearedCell = document.getElementById('last-cleared');

    if (lastClearedCell && lastClearedCell.dataset.iso) {
        const dateObj = new Date(lastClearedCell.dataset.iso);
        if (!isNaN(dateObj.getTime())) {
            lastClearedCell.textContent = new Intl.DateTimeFormat('ru-RU', {
                year: 'numeric', month: '2-digit', day: '2-digit',
                hour: '2-digit', minute: '2-digit', second: '2-digit'
            }).format(dateObj);
        }
    }

    function openModal() {
        modal.classList.add('open');
        modal.setAttribute('aria-hidden', 'false');
    }

    function closeModal() {
        modal.classList.remove('open');
        modal.setAttribute('aria-hidden', 'true');
    }

    if (openBtn) openBtn.addEventListener('click', openModal);
    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);

    if (modal) {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) closeModal();
        });
    }

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape' && modal && modal.classList.contains('open')) {
            closeModal();
        }
    });
});
