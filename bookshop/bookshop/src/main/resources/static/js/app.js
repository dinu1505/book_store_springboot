// Automatically highlight the current navigation page

document.addEventListener("DOMContentLoaded", function () {

    const currentPath = window.location.pathname;

    const navigationLinks = {
        home: currentPath === "/",
        books: currentPath.startsWith("/books"),
        categories: currentPath.startsWith("/categories"),
        about: currentPath.startsWith("/about"),
        cart: currentPath.startsWith("/cart"),
        login: currentPath.startsWith("/login"),
        orders: currentPath.startsWith("/my-orders"),
        admin: currentPath.startsWith("/admin"),
        "super-admin": currentPath.startsWith("/super-admin")
    };

    document.querySelectorAll(".navbar .nav-link[data-nav]").forEach(link => {

        const page = link.getAttribute("data-nav");

        // Remove previous active styling
        link.classList.remove("active");
        link.removeAttribute("aria-current");

        // Highlight the current page
        if (navigationLinks[page]) {
            link.classList.add("active");
            link.setAttribute("aria-current", "page");
        }

    });

});