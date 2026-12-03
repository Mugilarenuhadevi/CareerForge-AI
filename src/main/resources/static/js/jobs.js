document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("jobForm");

    if (form) {
        form.addEventListener("submit", recommendJob);
    }

    loadLatestRecommendation();
    loadOpenPositions();
    loadMyApplications();
});


// ---------------------------------------------------------
// helpers
// ---------------------------------------------------------

async function errorMessage(response, fallback) {
    try {
        const data = await response.json();
        return data.message || fallback;
    } catch (e) {
        return fallback;
    }
}

function setText(id, value) {
    const element = document.getElementById(id);
    if (element) {
        element.textContent = value || "-";
    }
}

function escapeHtml(value) {
    const div = document.createElement("div");
    div.textContent = value ?? "";
    return div.innerHTML;
}


// ---------------------------------------------------------
// AI JOB RECOMMENDATION
// ---------------------------------------------------------

async function recommendJob(event) {

    event.preventDefault();

    const skills = document.getElementById("skills").value.trim();

    if (skills === "") {
        alert("Please Enter Your Skills");
        return;
    }

    try {

        const response = await fetch("/job/recommend", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ skills: skills })
        });

        if (!response.ok) {
            throw new Error(
                await errorMessage(response, "Job Recommendation Failed")
            );
        }

        displayJob(await response.json());

    } catch (error) {
        console.error(error);
        // e.g. "The AI service (Ollama) is not running ..."
        alert(error.message || "Error Generating Job Recommendation");
    }
}

// textContent (not innerHTML): AI output is never treated as HTML
function displayJob(data) {
    setText("recommendedJob", data.recommendedJob);
    setText("companies", data.companies);
    setText("salaryRange", data.salaryRange);
    setText("reason", data.reason);
    setText("missingSkills", data.missingSkills);
    setText("learningPath", data.learningPath);
}

async function loadLatestRecommendation() {
    try {
        const response = await fetch("/job/recommendation/latest");

        if (!response.ok || response.status === 204) {
            return;
        }

        displayJob(await response.json());

    } catch (error) {
        console.log(error);
    }
}


// ---------------------------------------------------------
// OPEN POSITIONS (jobs posted by HR) + APPLY
// ---------------------------------------------------------

async function loadOpenPositions() {

    const box = document.getElementById("openPositions");

    if (!box) { return; }

    try {

        const response = await fetch("/job/all");

        if (!response.ok) {
            box.textContent = "Unable to load jobs.";
            return;
        }

        const jobs = await response.json();

        if (!jobs || jobs.length === 0) {
            box.textContent = "No open positions yet.";
            return;
        }

        box.innerHTML = "";

        jobs.forEach(job => {

            const row = document.createElement("div");
            row.className = "border rounded p-3 mb-2 d-flex justify-content-between align-items-center";

            row.innerHTML = `
                <div>
                    <strong>${escapeHtml(job.jobTitle)}</strong>
                    - ${escapeHtml(job.company)}<br>
                    <small>Skills: ${escapeHtml(job.requiredSkills)}</small>
                </div>
            `;

            const button = document.createElement("button");
            button.className = "btn btn-success btn-sm";
            button.textContent = "Apply";
            button.addEventListener("click", () => applyForJob(job.id, button));

            row.appendChild(button);
            box.appendChild(row);
        });

    } catch (error) {
        console.error(error);
        box.textContent = "Unable to load jobs.";
    }
}

async function applyForJob(jobId, button) {

    try {

        // The application uses your most recent uploaded resume
        const resumeResponse = await fetch("/resume/latest");

        if (resumeResponse.status === 204) {
            alert("Please upload your resume first (Resume page).");
            return;
        }

        if (!resumeResponse.ok) {
            alert("Unable to load your resume.");
            return;
        }

        const resume = await resumeResponse.json();

        button.disabled = true;

        const response = await fetch("/application/apply", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                jobId: jobId,
                resumeId: resume.id
            })
        });

        if (!response.ok) {
            button.disabled = false;
            alert(await errorMessage(response, "Application failed."));
            return;
        }

        const application = await response.json();

        alert("Application submitted! Your match score: "
            + application.matchScore + "%");

        button.textContent = "Applied";
        loadMyApplications();

    } catch (error) {
        console.error(error);
        button.disabled = false;
        alert("Unable to submit the application.");
    }
}


// ---------------------------------------------------------
// MY APPLICATIONS
// ---------------------------------------------------------

async function loadMyApplications() {

    const box = document.getElementById("myApplications");

    if (!box) { return; }

    try {

        const response = await fetch("/user/dashboard/me");

        if (!response.ok) {
            box.textContent = "Unable to load your applications.";
            return;
        }

        const applications = await response.json();

        if (!applications || applications.length === 0) {
            box.textContent = "You have not applied for any job yet.";
            return;
        }

        box.innerHTML = applications.map(app => `
            <div class="border rounded p-2 mb-2">
                <strong>${escapeHtml(app.jobTitle)}</strong>
                - ${escapeHtml(app.company)}
                | Match: ${escapeHtml(String(app.matchScore ?? 0))}%
                | Status: <span class="badge bg-secondary">${escapeHtml(app.status)}</span>
            </div>
        `).join("");

    } catch (error) {
        console.error(error);
        box.textContent = "Unable to load your applications.";
    }
}
