document.addEventListener("DOMContentLoaded", function () {

    const loginForm = document.getElementById("loginForm");

    if (!loginForm) {
        console.error("loginForm not found!");
        return;
    }

    loginForm.addEventListener("submit", async function (e) {

        e.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value.trim();

        // ==========================================
        // VALIDATION
        // ==========================================

        if (!email || !password) {
            alert("Please enter email and password.");
            return;
        }

        try {

            
            console.log("Email:", email);

            // ==========================================
            // LOGIN API
            // ==========================================

            const response = await fetch("/user/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    email: email,
                    password: password
                })

            });

            // ==========================================
            // GET RESPONSE
            // ==========================================

            const data = await response.json();

            console.log("========== LOGIN RESPONSE ==========");
            
            console.log("====================================");

            // ==========================================
            // LOGIN FAILED
            // ==========================================

            if (!response.ok) {

                alert(
                    data.message ||
                    data.error ||
                    "Invalid email or password."
                );

                return;
            }

            // ==========================================
            // CHECK JWT TOKEN
            // ==========================================

            if (!data.token) {

                console.error("JWT token not received!");

                alert(
                    "Login successful, but JWT token was not received."
                );

                return;
            }

            // ==========================================
            // SAVE LOGIN INFORMATION
            // ==========================================

            localStorage.setItem("token", data.token);

            localStorage.setItem("name", data.name || "");

            localStorage.setItem("email", data.email || "");

            localStorage.setItem(
                "role",
                data.role || "USER"
            );

            // Also save complete user response

            localStorage.setItem(
                "user",
                JSON.stringify(data)
            );

            console.log("JWT Token saved.");
            console.log("Name:", data.name);
            console.log("Email:", data.email);
            console.log("Role:", data.role);

            // ==========================================
            // GET ROLE
            // ==========================================

            const role = (data.role || "USER")
                .trim()
                .toUpperCase();

            // ==========================================
            // REDIRECT
            // ==========================================

            if (role === "ADMIN") {
                window.location.href = "admin-dashboard.html";
            } else if (role === "HR") {
                window.location.href = "hr-dashboard.html";
            } else {
                window.location.href = "dashboard.html";
            }

        } catch (error) {

            console.error(
                "Login Error:",
                error
            );

            alert(
                "Unable to connect to the server. Please make sure Spring Boot is running."
            );
        }

    });

});