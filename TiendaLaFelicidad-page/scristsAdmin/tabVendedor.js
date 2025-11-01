document.addEventListener("DOMContentLoaded", () => {
    const tabs = document.querySelectorAll('.tab_btn');
    const all_content = document.querySelectorAll('.content');
    const line = document.querySelector('.line');

 
    const activeTab = document.querySelector('.tab_btn.active');
    if(activeTab) {
        line.style.width = activeTab.offsetWidth + "px";
        line.style.left = activeTab.offsetLeft + "px";
    }

    tabs.forEach((tab, index) => {
        tab.addEventListener('click', (e) => {
            // Activar pestaña
            tabs.forEach(t => t.classList.remove('active'));
            tab.classList.add('active');

            // Mover línea
            line.style.width = tab.offsetWidth + "px";
            line.style.left = tab.offsetLeft + "px";

            // Mostrar contenido correspondiente
            all_content.forEach(content => content.classList.remove('active'));
            all_content[index].classList.add('active');
        });
    });
});
