document.addEventListener('DOMContentLoaded', () => {
    const menuToggle = document.getElementById('menu-toggle');
    const sidebar = document.querySelector('.sidebar');
    const mainContent = document.querySelector('.main-content');

    if (menuToggle && sidebar && mainContent) {
        menuToggle.addEventListener('click', () => {
            const isActive = sidebar.classList.toggle('active');
            mainContent.classList.toggle('shifted');
            console.log('Menú toggled desde menu.js. Estado:', isActive ? 'Abierto' : 'Cerrado');
        });

        // Ajuste inicial para pantallas pequeñas
        if (window.innerWidth <= 768) {
            sidebar.classList.remove('active');
            mainContent.classList.remove('shifted');
        }
    } else {
        console.error('Elementos del menú no encontrados en menu.js:', { menuToggle, sidebar, mainContent });
    }
});