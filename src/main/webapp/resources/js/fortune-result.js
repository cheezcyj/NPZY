(() => {
    const name = document.getElementById('guest-name');
    if (name) {
        try {
            const nickname = sessionStorage.getItem('fortune-nickname');
            if (nickname) name.textContent = nickname + '님의 ';
        } catch {
            // Nicknames are optional when storage is unavailable.
        }
    }

    const tabs = Array.from(document.querySelectorAll('[role="tab"]'));
    function showTab(index) {
        tabs.forEach((tab, i) => {
            const selected = index === i;
            tab.setAttribute('aria-selected', String(selected));
            tab.tabIndex = selected ? 0 : -1;
            document.getElementById(tab.getAttribute('aria-controls')).hidden = !selected;
        });
        tabs[index].focus({ preventScroll: true });
    }
    tabs.forEach((tab, index) => {
        tab.addEventListener('click', () => showTab(index));
        tab.addEventListener('keydown', event => {
            const destination = {
                ArrowLeft: (index + tabs.length - 1) % tabs.length,
                ArrowRight: (index + 1) % tabs.length,
                Home: 0,
                End: tabs.length - 1
            }[event.key];
            if (destination !== undefined) {
                event.preventDefault();
                showTab(destination);
            }
        });
    });
})();
