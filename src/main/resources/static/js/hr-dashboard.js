// =========================================================
// HR DASHBOARD
// =========================================================

document.addEventListener("DOMContentLoaded", function () {

    loadHRProfile();

    loadDashboard();

    loadJobs();


    // =====================================================
    // LOGOUT
    // =====================================================

    const logoutBtn =
        document.getElementById("logoutBtn");

    if (logoutBtn) {

        logoutBtn.addEventListener("click", function (e) {

            e.preventDefault();

            Auth.clear();

            window.location.href = "login.html";

        });

    }


    // =====================================================
    // JOB FORM
    // =====================================================

    const jobForm =
        document.getElementById("jobForm");

    if (jobForm) {

        jobForm.addEventListener(
            "submit",
            postJob
        );

    }

});


// =========================================================
// LOAD HR PROFILE
// =========================================================

function loadHRProfile() {

    const userData =
        localStorage.getItem("user");

    if (!userData) {

        console.log(
            "No logged-in user found."
        );

        return;

    }

    try {

        const user =
            JSON.parse(userData);

        console.log(
            "HR USER:",
            user
        );


        if (
            user.role &&
            user.role.toUpperCase() !== "HR"
        ) {

            alert(
                "Access denied. HR only."
            );

            window.location.href =
                "dashboard.html";

            return;

        }


        const nameElement =
            document.getElementById("hrName");

        const emailElement =
            document.getElementById("hrEmail");

        const settingsEmail =
            document.getElementById(
                "settingsEmail"
            );


        if (nameElement) {

            nameElement.textContent =
                user.name || "HR";

        }


        if (emailElement) {

            emailElement.textContent =
                user.email || "";

        }


        if (settingsEmail) {

            settingsEmail.textContent =
                user.email || "";

        }

    }

    catch (error) {

        console.error(
            "Error loading HR profile:",
            error
        );

    }

}


// =========================================================
// LOAD DASHBOARD
// =========================================================

async function loadDashboard() {

    console.log(
        "Loading HR dashboard..."
    );


    try {

        const response =
            await fetch(
                "/hr/dashboard/applications"
            );


        console.log(
            "Applications status:",
            response.status
        );


        if (!response.ok) {

            throw new Error(
                "Failed to load applications"
            );

        }


        const applications =
            await response.json();


        console.log(
            "APPLICATIONS:",
            applications
        );


        updateStatistics(
            applications
        );


        displayCandidates(
            applications
        );

    }

    catch (error) {

        console.error(
            "Dashboard error:",
            error
        );


        const tableBody =
            document.getElementById(
                "candidateTableBody"
            );


        if (tableBody) {

            tableBody.innerHTML = `
                <tr>
                    <td colspan="6"
                        style="text-align:center;">
                        Unable to load candidates
                    </td>
                </tr>
            `;

        }

    }

}


// =========================================================
// UPDATE STATISTICS
// =========================================================

function updateStatistics(
    applications
) {

    const total =
        applications.length;


    const pending =
        applications.filter(
            app =>
                !app.status ||
                app.status.toUpperCase()
                === "PENDING"
        ).length;


    const shortlisted =
        applications.filter(
            app =>
                app.status &&
                app.status.toUpperCase()
                === "SHORTLISTED"
        ).length;


    const rejected =
        applications.filter(
            app =>
                app.status &&
                app.status.toUpperCase()
                === "REJECTED"
        ).length;


    setText(
        "totalCandidates",
        total
    );


    setText(
        "pendingCandidates",
        pending
    );


    setText(
        "shortlistedCandidates",
        shortlisted
    );


    setText(
        "rejectedCandidates",
        rejected
    );


    setText(
        "reportTotal",
        total
    );


    setText(
        "reportPending",
        pending
    );


    setText(
        "reportShortlisted",
        shortlisted
    );


    setText(
        "reportRejected",
        rejected
    );

}


// =========================================================
// DISPLAY CANDIDATES
// =========================================================

function displayCandidates(
    applications
) {

    const tableBody =
        document.getElementById(
            "candidateTableBody"
        );


    if (!tableBody) {

        return;

    }


    tableBody.innerHTML = "";


    if (
        !applications ||
        applications.length === 0
    ) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="6"
                    style="text-align:center;">
                    No candidates have applied yet.
                </td>
            </tr>
        `;

        return;

    }


    applications.forEach(
        (application, index) => {

            const row =
                document.createElement("tr");


            const score =
                application.matchScore ?? 0;


            const status =
                application.status ||
                "PENDING";


            let statusClass =
                "status-pending";


            if (
                status.toUpperCase()
                === "SHORTLISTED"
            ) {

                statusClass =
                    "status-shortlisted";

            }


            if (
                status.toUpperCase()
                === "REJECTED"
            ) {

                statusClass =
                    "status-rejected";

            }


            row.innerHTML = `

                <td>
                    ${index + 1}
                </td>

                <td>
                    Candidate #${application.userId}
                </td>

                <td>
                    User ID: ${application.userId}
                </td>

                <td>
                    ${score}%
                </td>

                <td>

                    <span class="${statusClass}">
                        ${escapeHtml(status)}
                    </span>

                </td>

                <td>

                    <button
                        class="btn btn-sm btn-primary"
                        onclick="viewCandidate(
                            ${application.id}
                        )">

                        <i class="fa-solid fa-eye"></i>
                        View

                    </button>

                    <button
                        class="btn btn-sm btn-success"
                        onclick="updateApplicationStatus(
                            ${application.id},
                            'SHORTLISTED'
                        )">

                        Shortlist

                    </button>


                    <button
                        class="btn btn-sm btn-danger"
                        onclick="updateApplicationStatus(
                            ${application.id},
                            'REJECTED'
                        )">

                        Reject

                    </button>

                </td>

            `;


            tableBody.appendChild(row);

        }
    );

}


// =========================================================
// VIEW CANDIDATE DETAILS
// =========================================================

async function viewCandidate(
    applicationId
) {

    console.log(
        "Loading candidate:",
        applicationId
    );


    try {

        const response =
            await fetch(
                `/hr/dashboard/candidate/${applicationId}`
            );


        console.log(
            "Candidate details status:",
            response.status
        );


        if (!response.ok) {

            const errorText =
                await response.text();

            console.error(
                "Candidate details error:",
                errorText
            );

            throw new Error(
                "Unable to load candidate details"
            );

        }


        const candidate =
            await response.json();


        console.log(
            "CANDIDATE DETAILS:",
            candidate
        );


        showCandidateModal(
            candidate
        );

    }

    catch (error) {

        console.error(
            "View candidate error:",
            error
        );


        alert(
            "Unable to load candidate details."
        );

    }

}


// =========================================================
// SHOW CANDIDATE DETAILS
// =========================================================

function showCandidateModal(
    candidate
) {

    // Remove old modal if already exists

    const oldModal =
        document.getElementById(
            "candidateDetailsModal"
        );

    if (oldModal) {

        oldModal.remove();

    }


    const modal =
        document.createElement("div");


    modal.id =
        "candidateDetailsModal";


    modal.style.position =
        "fixed";

    modal.style.top =
        "0";

    modal.style.left =
        "0";

    modal.style.width =
        "100%";

    modal.style.height =
        "100%";

    modal.style.background =
        "rgba(0,0,0,0.65)";

    modal.style.zIndex =
        "9999";

    modal.style.overflowY =
        "auto";


    const missingSkills =
        candidate.missingSkills ||
        "None";


    const suggestions =
        candidate.suggestions ||
        "No suggestions available.";


    modal.innerHTML = `

        <div style="
            max-width:850px;
            margin:50px auto;
            background:white;
            border-radius:15px;
            padding:30px;
            box-shadow:0 10px 40px rgba(0,0,0,0.3);
        ">

            <div style="
                display:flex;
                justify-content:space-between;
                align-items:center;
                margin-bottom:25px;
            ">

                <div>

                    <h3 style="margin:0;">
                        Candidate Details
                    </h3>

                    <p style="
                        margin:5px 0 0;
                        color:#777;
                    ">
                        Application #${candidate.applicationId}
                    </p>

                </div>


                <button
                    onclick="closeCandidateModal()"
                    style="
                        border:none;
                        background:#f1f1f1;
                        width:40px;
                        height:40px;
                        border-radius:50%;
                        font-size:20px;
                    ">

                    ×

                </button>

            </div>


            <!-- CANDIDATE -->

            <div style="
                background:#f8f9fa;
                padding:20px;
                border-radius:12px;
                margin-bottom:20px;
            ">

                <h5>
                    <i class="fa-solid fa-user"></i>
                    Candidate Information
                </h5>

                <p>
                    <strong>Name:</strong>
                    ${escapeHtml(
        candidate.name || "-"
    )}
                </p>

                <p>
                    <strong>Email:</strong>
                    ${escapeHtml(
        candidate.email || "-"
    )}
                </p>

                <p>
                    <strong>User ID:</strong>
                    ${candidate.userId ?? "-"}
                </p>

            </div>


            <!-- RESUME -->

            <div style="
                background:#f8f9fa;
                padding:20px;
                border-radius:12px;
                margin-bottom:20px;
            ">

                <h5>
                    <i class="fa-solid fa-file-lines"></i>
                    Resume Information
                </h5>

                <p>
                    <strong>Resume:</strong>
                    ${escapeHtml(
        candidate.resumeFileName || "-"
    )}
                </p>

                <p>
                    <strong>Skills:</strong>
                    ${escapeHtml(
        candidate.skills || "-"
    )}
                </p>

                <p>
                    <strong>Resume Score:</strong>
                    ${candidate.resumeScore ?? 0}%
                </p>

                <p>
                    <strong>Missing Skills:</strong>
                    ${escapeHtml(
        missingSkills
    )}
                </p>

            </div>


            <!-- JOB -->

            <div style="
                background:#f8f9fa;
                padding:20px;
                border-radius:12px;
                margin-bottom:20px;
            ">

                <h5>
                    <i class="fa-solid fa-briefcase"></i>
                    Job Information
                </h5>

                <p>
                    <strong>Job Title:</strong>
                    ${escapeHtml(
        candidate.jobTitle || "-"
    )}
                </p>

                <p>
                    <strong>Company:</strong>
                    ${escapeHtml(
        candidate.company || "-"
    )}
                </p>

                <p>
                    <strong>Required Skills:</strong>
                    ${escapeHtml(
        candidate.requiredSkills || "-"
    )}
                </p>

                <p>
                    <strong>Minimum Score:</strong>
                    ${candidate.minimumScore ?? 0}%
                </p>

            </div>


            <!-- MATCH -->

            <div style="
                background:#eef7ff;
                padding:20px;
                border-radius:12px;
                margin-bottom:20px;
            ">

                <h5>
                    <i class="fa-solid fa-chart-line"></i>
                    Recruitment Analysis
                </h5>

                <p>
                    <strong>Match Score:</strong>
                    ${candidate.matchScore ?? 0}%
                </p>

                <p>
                    <strong>Application Status:</strong>
                    ${escapeHtml(
        candidate.status || "PENDING"
    )}
                </p>

            </div>


            <!-- SUGGESTIONS -->

            <div style="
                background:#fff8e6;
                padding:20px;
                border-radius:12px;
                margin-bottom:20px;
            ">

                <h5>
                    <i class="fa-solid fa-lightbulb"></i>
                    AI Suggestions
                </h5>

                <p>
                    ${escapeHtml(
        suggestions
    )}
                </p>

            </div>


            <!-- ACTIONS -->

            <div style="
                display:flex;
                gap:10px;
                justify-content:flex-end;
            ">

                <button
                    class="btn btn-success"
                    onclick="
                        updateApplicationStatus(
                            ${candidate.applicationId},
                            'SHORTLISTED'
                        );
                        closeCandidateModal();
                    ">

                    <i class="fa-solid fa-check"></i>
                    Shortlist

                </button>


                <button
                    class="btn btn-danger"
                    onclick="
                        updateApplicationStatus(
                            ${candidate.applicationId},
                            'REJECTED'
                        );
                        closeCandidateModal();
                    ">

                    <i class="fa-solid fa-xmark"></i>
                    Reject

                </button>


                <button
                    class="btn btn-secondary"
                    onclick="
                        closeCandidateModal();
                    ">

                    Close

                </button>

            </div>

        </div>

    `;


    document.body.appendChild(
        modal
    );

}


// =========================================================
// CLOSE CANDIDATE MODAL
// =========================================================

function closeCandidateModal() {

    const modal =
        document.getElementById(
            "candidateDetailsModal"
        );


    if (modal) {

        modal.remove();

    }

}


// =========================================================
// UPDATE APPLICATION STATUS
// =========================================================

async function updateApplicationStatus(
    applicationId,
    status
) {

    try {

        const response =
            await fetch(
                `/hr/dashboard/status/${applicationId}?status=${status}`,
                {
                    method: "PUT"
                }
            );


        if (!response.ok) {

            const errorText =
                await response.text();

            console.error(
                "Status error:",
                errorText
            );

            throw new Error(
                "Status update failed"
            );

        }


        const updated =
            await response.json();


        console.log(
            "STATUS UPDATED:",
            updated
        );


        alert(
            `Candidate ${status.toLowerCase()} successfully!`
        );


        loadDashboard();

    }

    catch (error) {

        console.error(
            "Status update error:",
            error
        );


        alert(
            "Unable to update candidate status."
        );

    }

}


// =========================================================
// LOAD JOBS
// =========================================================

async function loadJobs() {

    const jobList =
        document.getElementById(
            "jobList"
        );


    if (!jobList) {

        return;

    }


    try {

        const response =
            await fetch(
                "/job/all"
            );


        if (!response.ok) {

            throw new Error(
                "Failed to load jobs"
            );

        }


        const jobs =
            await response.json();


        console.log(
            "JOBS:",
            jobs
        );


        jobList.innerHTML = "";


        if (
            !jobs ||
            jobs.length === 0
        ) {

            jobList.innerHTML =
                "<p>No jobs available.</p>";

            return;

        }


        jobs.forEach(
            job => {

                const card =
                    document.createElement(
                        "div"
                    );


                card.className =
                    "job-card";


                card.innerHTML = `

                    <h5>
                        ${escapeHtml(
                    job.jobTitle ||
                    "Job"
                )}
                    </h5>

                    <p>

                        <strong>
                            Company:
                        </strong>

                        ${escapeHtml(
                    job.company || "-"
                )}

                    </p>

                    <p>

                        <strong>
                            Skills:
                        </strong>

                        ${escapeHtml(
                    job.requiredSkills ||
                    "-"
                )}

                    </p>

                    <p>

                        <strong>
                            Minimum Score:
                        </strong>

                        ${job.minimumScore ?? 0}%

                    </p>

                `;


                jobList.appendChild(
                    card
                );

            }
        );

    }

    catch (error) {

        console.error(
            "Job loading error:",
            error
        );


        jobList.innerHTML =
            "<p>Unable to load jobs.</p>";

    }

}


// =========================================================
// POST NEW JOB
// =========================================================

async function postJob(
    event
) {

    event.preventDefault();


    const jobTitle =
        document.getElementById(
            "jobTitle"
        ).value.trim();


    const company =
        document.getElementById(
            "company"
        ).value.trim();


    const requiredSkills =
        document.getElementById(
            "requiredSkills"
        ).value.trim();


    const minimumScore =
        document.getElementById(
            "minimumScore"
        ).value;


    if (
        jobTitle === "" ||
        company === "" ||
        requiredSkills === "" ||
        minimumScore === ""
    ) {

        alert(
            "Please fill all job details."
        );

        return;

    }


    const jobData = {

        jobTitle:
        jobTitle,

        company:
        company,

        requiredSkills:
        requiredSkills,

        minimumScore:
            Number(minimumScore)

    };


    try {

        const response =
            await fetch(
                "/job/add",
                {

                    method: "POST",

                    headers: {

                        "Content-Type":
                            "application/json"

                    },

                    body:
                        JSON.stringify(
                            jobData
                        )

                }
            );


        if (!response.ok) {

            const errorText =
                await response.text();

            console.error(
                "JOB ERROR:",
                errorText
            );

            throw new Error(
                "Job creation failed"
            );

        }


        const job =
            await response.json();


        console.log(
            "JOB CREATED:",
            job
        );


        alert(
            "Job posted successfully!"
        );


        const form =
            document.getElementById(
                "jobForm"
            );


        if (form) {

            form.reset();

        }


        const minimumScoreElement =
            document.getElementById(
                "minimumScore"
            );


        if (minimumScoreElement) {

            minimumScoreElement.value =
                70;

        }


        loadJobs();

    }

    catch (error) {

        console.error(
            "Post job error:",
            error
        );


        alert(
            "Unable to post job."
        );

    }

}


// =========================================================
// HELPER
// =========================================================

function setText(
    id,
    value
) {

    const element =
        document.getElementById(
            id
        );


    if (element) {

        element.textContent =
            value;

    }

}


// =========================================================
// HTML ESCAPE
// =========================================================

function escapeHtml(
    value
) {

    const div =
        document.createElement(
            "div"
        );


    div.textContent =
        value ?? "";


    return div.innerHTML;

}