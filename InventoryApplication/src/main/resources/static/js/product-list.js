
const searchInput = document.getElementById('keywordSearch');
let debounceTimer;

// Restore focus after page reload
window.addEventListener('load', () => {
    const shouldFocus = localStorage.getItem('focusSearch') === 'true';
    if (shouldFocus && searchInput) {
        searchInput.focus();
        // Optionally move caret to end
        const value = searchInput.value;
        searchInput.value = '';
        searchInput.value = value;
    }
    localStorage.removeItem('focusSearch');
});

// Debounced input listener
searchInput?.addEventListener('input', function () {
    clearTimeout(debounceTimer);
    debounceTimer = setTimeout(() => {
        localStorage.setItem('focusSearch', 'true');
        document.getElementById('filterForm').submit();
    }, 800);
});



