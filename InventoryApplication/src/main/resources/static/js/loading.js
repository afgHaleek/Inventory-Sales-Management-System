document.addEventListener("DOMContentLoaded", function () {
    const overlay = document.getElementById("loader");

    // Show loader on form submit
    document.querySelectorAll("form").forEach(form => {
        form.addEventListener("submit", () => {
            if (overlay) overlay.style.display = "flex";
        });
    });

    // Show loader on anchor clicks that navigate
    document.querySelectorAll("a").forEach(anchor => {
        anchor.addEventListener("click", e => {
            const href = anchor.getAttribute("href");
            if (
                href &&
                !href.startsWith("#") &&
                !href.startsWith("javascript") &&
                !anchor.hasAttribute("target") // avoid showing loader for target="_blank"
            ) {
                overlay.style.display = "flex";
            }
        });
    });
});
