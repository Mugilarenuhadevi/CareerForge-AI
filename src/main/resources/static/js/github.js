document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("githubForm");

    if (form) {
        form.addEventListener("submit", analyzeGithub);
    }

});


async function analyzeGithub(event) {

    event.preventDefault();

    const githubInput = document.getElementById("githubUrl");

    if (!githubInput) {

        alert("GitHub URL input not found.");

        return;
    }

    const githubUrl = githubInput.value.trim();

    if (!githubUrl) {

        alert("Please enter a GitHub repository URL.");

        return;
    }

    // Validate GitHub repository URL
    if (!githubUrl.startsWith("https://github.com/")) {

        alert(
            "Please enter a valid GitHub repository URL.\n\n" +
            "Example:\n" +
            "https://github.com/username/repository"
        );

        return;
    }

    const button = event.submitter;

    if (button) {
        button.disabled = true;
        button.innerText = "Analyzing...";
    }

    try {

        // IMPORTANT:
        // Backend expects parameter name = githubUrl

        const formData = new FormData();

        formData.append("githubUrl", githubUrl);

        console.log("Sending GitHub URL:", githubUrl);

        const response = await fetch("/github/review", {

            method: "POST",

            body: formData

        });

        console.log("Response Status:", response.status);

        if (!response.ok) {

            let errorMessage = "GitHub Review Failed";

            try {

                const errorText = await response.text();

                if (errorText) {
                    errorMessage = errorText;
                }

            } catch (e) {

                console.log("Could not read error response.");

            }

            throw new Error(errorMessage);
        }

        const data = await response.json();

        console.log("GitHub Analysis Result:", data);

        // ==============================
        // DISPLAY RESULT
        // ==============================

        const resultSection =
            document.getElementById("githubResult");

        if (resultSection) {
            resultSection.style.display = "block";
        }

        const repositoryName =
            document.getElementById("repositoryName");

        if (repositoryName) {
            repositoryName.innerText =
                data.repositoryName || "N/A";
        }

        const description =
            document.getElementById("description");

        if (description) {
            description.innerText =
                data.description || "No description available";
        }

        const language =
            document.getElementById("language");

        if (language) {
            language.innerText =
                data.language || "Not specified";
        }

        const stars =
            document.getElementById("stars");

        if (stars) {
            stars.innerText =
                data.stars ?? 0;
        }

        const forks =
            document.getElementById("forks");

        if (forks) {
            forks.innerText =
                data.forks ?? 0;
        }

        const summary =
            document.getElementById("aiSummary");

        if (summary) {
            summary.innerText =
                data.aiSummary || "No summary available";
        }

        const strengths =
            document.getElementById("strengths");

        if (strengths) {
            strengths.innerText =
                data.strengths || "No strengths available";
        }

        const weaknesses =
            document.getElementById("weaknesses");

        if (weaknesses) {
            weaknesses.innerText =
                data.weaknesses || "No weaknesses available";
        }

        const suggestions =
            document.getElementById("suggestions");

        if (suggestions) {
            suggestions.innerText =
                data.suggestions || "No suggestions available";
        }

        const interviewQuestions =
            document.getElementById("interviewQuestions");

        if (interviewQuestions) {
            interviewQuestions.innerText =
                data.interviewQuestions ||
                "No interview questions available";
        }

        alert("GitHub Repository Analyzed Successfully!");

    }

    catch (error) {

        console.error("GitHub Analysis Error:", error);

        alert(
            "Error while analyzing GitHub Repository\n\n" +
            error.message
        );

    }

    finally {

        if (button) {

            button.disabled = false;

            button.innerText =
                "Analyze Repository";
        }
    }
}