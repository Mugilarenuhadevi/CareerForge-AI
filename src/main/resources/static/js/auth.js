/* =========================================================
   auth.js  -  shared JWT handling for every page

   Login (js/login.js) stores:  token, name, email, role, user
   This file:
     1. adds  Authorization: Bearer <token>  to every API call
        (it wraps window.fetch, so existing fetch() code keeps working)
     2. 401  -> clears the session and sends the user to login.html
        403  -> sends the user to the dashboard of their own role
     3. Auth.requireRole([...]) protects a page in the browser
        (the REAL protection is on the server; this only avoids
         showing a page the user cannot use)
   ========================================================= */
(function () {

    // Used only when a page is opened from file:// or another port
    var API_ORIGIN = "http://localhost:8080";
    var BASE = (location.protocol === "file:") ? API_ORIGIN : "";

    // Calls that must NOT carry a token
    var PUBLIC_PATHS = ["/user/login", "/user/register"];

    var nativeFetch = window.fetch.bind(window);

    function getToken() { return localStorage.getItem("token"); }

    function getUser() {
        try { return JSON.parse(localStorage.getItem("user")) || {}; }
        catch (e) { return {}; }
    }

    function getRole() {
        return (localStorage.getItem("role") || getUser().role || "")
            .toString().toUpperCase();
    }

    function homeFor(role) {
        if (role === "ADMIN") return "admin-dashboard.html";
        if (role === "HR") return "hr-dashboard.html";
        return "dashboard.html";
    }

    function clear() {
        ["token", "name", "email", "role", "user", "resumeId"]
            .forEach(function (k) { localStorage.removeItem(k); });
    }

    function logout() {
        clear();
        window.location.href = "login.html";
    }

    function currentPage() {
        return location.pathname.split("/").pop();
    }

    function isPublic(path) {
        return PUBLIC_PATHS.some(function (p) { return path.indexOf(p) === 0; });
    }

    window.fetch = async function (input, init) {

        if (typeof input !== "string") {
            return nativeFetch(input, init);
        }

        var path = input.indexOf(API_ORIGIN) === 0
            ? input.substring(API_ORIGIN.length)
            : input;

        // external URL or relative file -> not our API
        if (path.charAt(0) !== "/") {
            return nativeFetch(input, init);
        }

        init = init || {};
        var headers = new Headers(init.headers || {});
        var publicCall = isPublic(path);

        if (!publicCall && getToken()) {
            headers.set("Authorization", "Bearer " + getToken());
        }

        init.headers = headers;

        var response = await nativeFetch(BASE + path, init);

        if (!publicCall) {

            if (response.status === 401) {
                clear();
                alert("Your session has expired. Please login again.");
                window.location.href = "login.html";
            }

            if (response.status === 403) {
                var role = getRole();
                var home = homeFor(role);
                // wrong-role page: go to the right dashboard
                if (role && currentPage() && currentPage() !== home
                        && /dashboard\.html$/.test(currentPage())) {
                    window.location.href = home;
                }
            }
        }

        return response;
    };

    function requireRole(allowed) {

        if (!getToken()) {
            window.location.href = "login.html";
            return false;
        }

        var role = getRole();

        if (allowed.indexOf(role) === -1) {
            alert("Access denied for your account type.");
            window.location.href = homeFor(role);
            return false;
        }

        return true;
    }

    window.Auth = {
        getToken: getToken,
        getUser: getUser,
        getRole: getRole,
        homeFor: homeFor,
        clear: clear,
        logout: logout,
        requireRole: requireRole
    };
})();
