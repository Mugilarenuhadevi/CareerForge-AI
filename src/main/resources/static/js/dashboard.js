document.addEventListener("DOMContentLoaded", function () {

    // ================================
    // LOAD USER PROFILE
    // ================================

    loadUserProfile();


    // ================================
    // PROFILE DROPDOWN
    // ================================

    const profileButton =
        document.getElementById("profileButton");

    const profileDropdown =
        document.getElementById("profileDropdown");


    if (profileButton) {

        profileButton.addEventListener("click", function (event) {

            event.stopPropagation();

            profileDropdown.classList.toggle("show");

        });

    }


    // Close dropdown when clicking outside

    document.addEventListener("click", function (event) {

        if (
            profileDropdown &&
            !profileDropdown.contains(event.target) &&
            !profileButton.contains(event.target)
        ) {

            profileDropdown.classList.remove("show");

        }

    });


    // ================================
    // LOGOUT
    // ================================

    const logoutButton =
        document.getElementById("logoutButton");


    if (logoutButton) {

        logoutButton.addEventListener("click", function () {

            const confirmLogout =
                confirm("Are you sure you want to logout?");


            if (confirmLogout) {

                // Remove logged-in user

                Auth.clear();

                // Go to login page

                window.location.href = "login.html";

            }

        });

    }


    // ================================
    // LOAD DASHBOARD DATA
    // ================================

    loadDashboardData();

});


// =====================================================
// LOAD USER PROFILE
// =====================================================

function loadUserProfile() {

    const storedUser =
        localStorage.getItem("user");


    // If user is not logged in

    if (!storedUser) {

        window.location.href = "login.html";

        return;

    }


    try {

        const user =
            JSON.parse(storedUser);


        // Get values

        const name =
            user.name || "User";

        const email =
            user.email || "Email not available";

        const role =
            user.role || "USER";


        // ================================
        // TOP PROFILE
        // ================================

        const profileName =
            document.getElementById("profileName");


        if (profileName) {

            profileName.textContent = name;

        }


        // ================================
        // WELCOME MESSAGE
        // ================================

        const welcomeName =
            document.getElementById("welcomeName");


        if (welcomeName) {

            welcomeName.textContent = name;

        }


        // ================================
        // DROPDOWN NAME
        // ================================

        const dropdownName =
            document.getElementById("dropdownName");


        if (dropdownName) {

            dropdownName.textContent = name;

        }


        // ================================
        // DROPDOWN EMAIL
        // ================================

        const dropdownEmail =
            document.getElementById("dropdownEmail");


        if (dropdownEmail) {

            dropdownEmail.textContent = email;

        }


        // ================================
        // DROPDOWN ROLE
        // ================================

        const dropdownRole =
            document.getElementById("dropdownRole");


        if (dropdownRole) {

            dropdownRole.textContent =
                role.toUpperCase();

        }

    }

    catch (error) {

        console.error(
            "Error reading user information:",
            error
        );

    }

}


// =====================================================
// LOAD DASHBOARD DATA
// =====================================================

async function loadDashboardData() {

    try {

        // ==========================================
        // LOAD LATEST RESUME
        // ==========================================

        const resumeResponse =
            await fetch("/resume/latest");


        if (resumeResponse.ok && resumeResponse.status !== 204) {

            const resume =
                await resumeResponse.json();


            const resumeScore =
                resume.score || 0;


            document.getElementById(
                "resumeScore"
            ).textContent = resumeScore;

        }


        // ==========================================
        // PORTFOLIO
        // ==========================================

        try {

            const portfolioResponse =
                await fetch("/portfolio/latest");


            if (portfolioResponse.ok && portfolioResponse.status !== 204) {

                const portfolio =
                    await portfolioResponse.json();


                document.getElementById(
                    "portfolioScore"
                ).textContent =
                    portfolio.portfolioScore || 0;

            }

        }

        catch (error) {

            console.log(
                "Portfolio data not available"
            );

        }


        // ==========================================
        // GITHUB
        // ==========================================

        try {

            const githubResponse =
                await fetch("/github/latest");


            if (githubResponse.ok && githubResponse.status !== 204) {

                const github =
                    await githubResponse.json();


                document.getElementById(
                    "githubScore"
                ).textContent =
                    github.githubScore || 0;

            }

        }

        catch (error) {

            console.log(
                "GitHub data not available"
            );

        }


        // ==========================================
        // CALCULATE OVERALL SCORE
        // ==========================================

        calculateOverallScore();


        // ==========================================
        // LOAD CHART
        // ==========================================

        createScoreChart();


    }

    catch (error) {

        console.error(
            "Dashboard data loading error:",
            error
        );

    }

}


// =====================================================
// CALCULATE OVERALL SCORE
// =====================================================

function calculateOverallScore() {

    const resumeScore =
        parseInt(
            document.getElementById(
                "resumeScore"
            ).textContent
        ) || 0;


    const portfolioScore =
        parseInt(
            document.getElementById(
                "portfolioScore"
            ).textContent
        ) || 0;


    const githubScore =
        parseInt(
            document.getElementById(
                "githubScore"
            ).textContent
        ) || 0;


    let total = 0;

    let count = 0;


    if (resumeScore > 0) {

        total += resumeScore;

        count++;

    }


    if (portfolioScore > 0) {

        total += portfolioScore;

        count++;

    }


    if (githubScore > 0) {

        total += githubScore;

        count++;

    }


    let overallScore = 0;


    if (count > 0) {

        overallScore =
            Math.round(total / count);

    }


    document.getElementById(
        "overallScore"
    ).textContent =
        overallScore;

}


// =====================================================
// CREATE SCORE CHART
// =====================================================

function createScoreChart() {

    const canvas =
        document.getElementById(
            "scoreChart"
        );


    if (!canvas) {

        return;

    }


    const resumeScore =
        parseInt(
            document.getElementById(
                "resumeScore"
            ).textContent
        ) || 0;


    const portfolioScore =
        parseInt(
            document.getElementById(
                "portfolioScore"
            ).textContent
        ) || 0;


    const githubScore =
        parseInt(
            document.getElementById(
                "githubScore"
            ).textContent
        ) || 0;


    new Chart(canvas, {

        type: "bar",

        data: {

            labels: [
                "Resume",
                "Portfolio",
                "GitHub"
            ],

            datasets: [

                {

                    label: "Score",

                    data: [
                        resumeScore,
                        portfolioScore,
                        githubScore
                    ]

                }

            ]

        },

        options: {

            responsive: true,

            scales: {

                y: {

                    beginAtZero: true,

                    max: 100

                }

            }

        }

    });

}