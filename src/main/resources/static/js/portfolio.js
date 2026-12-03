document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("portfolioForm");

    if (form) {
        form.addEventListener("submit", analyzePortfolio);
    }

    loadLatestPortfolio();

});


async function analyzePortfolio(event) {

    event.preventDefault();

    const portfolioInput =
        document.getElementById("portfolioUrl");

    if (!portfolioInput) {

        alert("Portfolio URL input not found.");

        return;
    }

    const portfolioUrl =
        portfolioInput.value.trim();

    if (portfolioUrl === "") {

        alert("Please Enter Portfolio URL");

        return;
    }


    const button = event.submitter;

    if (button) {

        button.disabled = true;
        button.innerText = "Analyzing...";

    }


    try {

        // IMPORTANT:
        // Controller expects @RequestParam("portfolioUrl")
        // Therefore send FormData.

        const formData = new FormData();

        formData.append("portfolioUrl", portfolioUrl);


        console.log("Portfolio URL Sent:", portfolioUrl);


        const response = await fetch("/portfolio/review", {

            method: "POST",

            body: formData

        });


        console.log(
            "Portfolio Response Status:",
            response.status
        );


        if (!response.ok) {

            let errorMessage =
                "Portfolio Review Failed";

            try {

                const errorText =
                    await response.text();

                if (errorText) {
                    errorMessage = errorText;
                }

            } catch (e) {

                console.log(
                    "Could not read error response."
                );

            }

            throw new Error(errorMessage);

        }


        const data =
            await response.json();


        console.log(
            "Portfolio Analysis Result:",
            data
        );


        displayPortfolio(data);


        alert(
            "Portfolio Reviewed Successfully"
        );

    }


    catch (error) {

        console.error(
            "Portfolio Analysis Error:",
            error
        );

        alert(
            "Error while reviewing Portfolio\n\n" +
            error.message
        );

    }


    finally {

        if (button) {

            button.disabled = false;

            button.innerText =
                "Analyze Portfolio";

        }

    }

}


function displayPortfolio(data) {

    const score =
        document.getElementById("portfolioScore");

    if (score) {

        score.innerText =
            data.portfolioScore ?? 0;

    }


    const summary =
        document.getElementById("portfolioSummary");

    if (summary) {

        summary.innerText =
            data.portfolioSummary ||
            "No summary available.";

    }


    const uiReview =
        document.getElementById("uiReview");

    if (uiReview) {

        uiReview.innerText =
            data.uiReview ||
            "No UI review available.";

    }


    const projectReview =
        document.getElementById("projectReview");

    if (projectReview) {

        projectReview.innerText =
            data.projectReview ||
            "No project review available.";

    }


    const missingSkills =
        document.getElementById("missingSkills");

    if (missingSkills) {

        missingSkills.innerText =
            data.missingSkills ||
            "No missing skills identified.";

    }


    const suggestions =
        document.getElementById("suggestions");

    if (suggestions) {

        suggestions.innerText =
            data.suggestions ||
            "No suggestions available.";

    }

}


async function loadLatestPortfolio() {

    try {

        const response =
            await fetch("/portfolio/latest");


        if (!response.ok) {

            return;

        }


        const data =
            await response.json();


        displayPortfolio(data);

    }


    catch (error) {

        console.log(
            "No previous portfolio found."
        );

    }

}