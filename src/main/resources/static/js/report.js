document.addEventListener("DOMContentLoaded", () => {

    loadReport();

});

async function loadReport() {

    try {

        const response = await fetch("/dashboard");

        if (!response.ok) {

            throw new Error("Unable to load dashboard report");

        }

        const data = await response.json();

        // Scores
        document.getElementById("resumeScore").innerHTML =
            data.resumeScore;

        document.getElementById("portfolioScore").innerHTML =
            data.portfolioScore;

        document.getElementById("githubScore").innerHTML =
            data.githubScore;

        document.getElementById("overallScore").innerHTML =
            data.overallScore;

        // Career Level
        document.getElementById("careerLevel").innerHTML =
            data.careerLevel;

        // Recommended Job
        document.getElementById("recommendedJob").innerHTML =
            data.recommendedJob;

        // Chart
        const ctx = document.getElementById("scoreChart");

        if (ctx) {

            new Chart(ctx, {

                type: "bar",

                data: {

                    labels: [

                        "Resume",

                        "Portfolio",

                        "GitHub",

                        "Overall"

                    ],

                    datasets: [

                        {

                            label: "Score",

                            data: [

                                data.resumeScore,

                                data.portfolioScore,

                                data.githubScore,

                                data.overallScore

                            ],

                            backgroundColor: [

                                "#3B82F6",

                                "#10B981",

                                "#F59E0B",

                                "#EF4444"

                            ],

                            borderRadius: 8

                        }

                    ]

                },

                options: {

                    responsive: true,

                    plugins: {

                        legend: {

                            display: false

                        }

                    },

                    scales: {

                        y: {

                            beginAtZero: true,

                            max: 100

                        }

                    }

                }

            });

        }

        // Strengths
        const strengths = document.getElementById("strengths");

        if (strengths) {

            strengths.innerHTML = "";

            if (data.resumeScore >= 70) {

                strengths.innerHTML +=
                    "<li>Strong Resume Score</li>";

            }

            if (data.portfolioScore >= 70) {

                strengths.innerHTML +=
                    "<li>Good Portfolio Quality</li>";

            }

            if (data.githubScore >= 70) {

                strengths.innerHTML +=
                    "<li>Good GitHub Repository</li>";

            }

        }

        // Weaknesses
        const weaknesses = document.getElementById("weaknesses");

        if (weaknesses) {

            weaknesses.innerHTML = "";

            if (data.resumeScore < 70) {

                weaknesses.innerHTML +=
                    "<li>Improve Resume</li>";

            }

            if (data.portfolioScore < 70) {

                weaknesses.innerHTML +=
                    "<li>Improve Portfolio</li>";

            }

            if (data.githubScore < 70) {

                weaknesses.innerHTML +=
                    "<li>Improve GitHub Projects</li>";

            }

        }

        // Suggestions
        const suggestions = document.getElementById("suggestions");

        if (suggestions) {

            suggestions.innerHTML =

                "<ul>" +

                "<li>Build more real-world projects.</li>" +

                "<li>Improve Resume ATS Score.</li>" +

                "<li>Keep GitHub repositories updated.</li>" +

                "<li>Create an attractive Portfolio.</li>" +

                "<li>Practice Interview Questions regularly.</li>" +

                "</ul>";

        }

    }

    catch (error) {

        console.error(error);

        alert("Unable to load report");

    }

}

// Download Report

function downloadReport() {

    window.print();

}