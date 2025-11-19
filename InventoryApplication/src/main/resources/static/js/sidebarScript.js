document.addEventListener("DOMContentLoaded", function () {
    const open = document.getElementById('open-sidebar');
    const sidebar = document.getElementById('sidebar');
    const close = document.getElementById('close-sidebar');

    open.addEventListener('click', () => {
        sidebar.classList.remove('-translate-x-full');
        sidebar.classList.add('translate-x-0');
    });

    close.addEventListener('click', () => {
        sidebar.classList.remove('translate-x-0');
        sidebar.classList.add('-translate-x-full');
    });


});