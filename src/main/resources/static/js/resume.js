document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("resumeForm");

    if (form) {
        form.addEventListener("submit", uploadResume);
    }

    loadLatestResume();
});


// ==========================================
// UPLOAD RESUME
// ==========================================

async function uploadResume(event) {

    event.preventDefault();

    const fileInput =
        document.getElementById("resumeFile");

    if (!fileInput ||
        fileInput.files.length === 0) {

        alert("Please select a Resume PDF.");
        return;
    }

    const file = fileInput.files[0];

    if (file.type !== "application/pdf") {

        alert("Please select a PDF file.");
        return;
    }


    const formData = new FormData();

    formData.append("file", file);


    try {

        console.log("Uploading resume...");
        console.log("File:", file.name);


        const response =
            await fetch("/resume/upload", {

                method: "POST",
                body: formData

            });


        console.log(
            "Upload response status:",
            response.status
        );


        if (!response.ok) {

            const errorText =
                await response.text();

            console.error(
                "Upload error:",
                errorText
            );

            throw new Error(
                "Resume upload failed. Status: "
                + response.status
            );
        }


        const data =
            await response.json();
        if (data && data.id) { localStorage.setItem("resumeId", data.id); }


        console.log(
            "UPLOAD RESPONSE:",
            data
        );


        // ======================================
        // SCORE
        // ======================================

        const scoreElement =
            document.getElementById("resumeScore");

        if (scoreElement) {

            scoreElement.textContent =
                data.score ?? 0;
        }


        // ======================================
        // ATS SCORE
        // ======================================

        const atsElement =
            document.getElementById("atsScore");

        if (atsElement) {

            atsElement.textContent =
                (data.score ?? 0) + "%";
        }


        // ======================================
        // EXTRACTED SKILLS
        // ======================================

        const skillsElement =
            document.getElementById("resumeSkills")
            || document.getElementById("skills");

        if (skillsElement) {

            skillsElement.textContent =
                data.skills ||
                "No skills detected";
        }


        // ======================================
        // MISSING SKILLS
        // ======================================

        const missingElement =
            document.getElementById(
                "resumeMissingSkills"
            )
            ||
            document.getElementById(
                "missingSkills"
            );


        if (missingElement) {

            if (
                data.missingSkills &&
                data.missingSkills.length > 0
            ) {

                missingElement.textContent =
                    data.missingSkills.join(", ");

            } else {

                missingElement.textContent =
                    "No missing skills";
            }
        }


        // ======================================
        // AI / CAREER SUGGESTIONS
        // ======================================

        const suggestionsElement =
            document.getElementById(
                "resumeSuggestions"
            )
            ||
            document.getElementById(
                "suggestions"
            );


        if (suggestionsElement) {

            suggestionsElement.textContent =
                data.suggestions ||
                "No suggestions available";
        }


        // ======================================
        // STATUS
        // ======================================

        const statusElement =
            document.getElementById(
                "resumeStatus"
            );

        if (statusElement) {

            statusElement.textContent =
                "Uploaded Successfully";
        }


        alert(
            "Resume Uploaded Successfully!"
        );


    } catch (error) {

        console.error(
            "UPLOAD ERROR:",
            error
        );

        alert(
            "Error Uploading Resume"
        );
    }
}


// ==========================================
// LOAD LATEST RESUME
// ==========================================

async function loadLatestResume() {

    try {

        const response =
            await fetch("/resume/latest");


        console.log(
            "Latest resume status:",
            response.status
        );


        if (response.status === 204) {

            console.log(
                "No previous resume found."
            );

            return;
        }


        if (!response.ok) {

            console.error(
                "Failed to load latest resume."
            );

            return;
        }


        const data =
            await response.json();
        if (data && data.id) { localStorage.setItem("resumeId", data.id); }


        console.log(
            "LATEST RESUME:",
            data
        );


        // ======================================
        // SCORE
        // ======================================

        const scoreElement =
            document.getElementById(
                "resumeScore"
            );

        if (scoreElement) {

            scoreElement.textContent =
                data.score ?? 0;
        }


        // ======================================
        // ATS SCORE
        // ======================================

        const atsElement =
            document.getElementById(
                "atsScore"
            );

        if (atsElement) {

            atsElement.textContent =
                (data.score ?? 0) + "%";
        }


        // ======================================
        // SKILLS
        // ======================================

        const skillsElement =
            document.getElementById(
                "resumeSkills"
            )
            ||
            document.getElementById(
                "skills"
            );

        if (skillsElement) {

            skillsElement.textContent =
                data.skills ||
                "No skills detected";
        }


        // ======================================
        // MISSING SKILLS
        // ======================================

        const missingElement =
            document.getElementById(
                "resumeMissingSkills"
            )
            ||
            document.getElementById(
                "missingSkills"
            );

        if (missingElement) {

            if (
                data.missingSkills &&
                data.missingSkills.length > 0
            ) {

                missingElement.textContent =
                    data.missingSkills.join(", ");

            } else {

                missingElement.textContent =
                    "No missing skills";
            }
        }


        // ======================================
        // SUGGESTIONS
        // ======================================

        const suggestionsElement =
            document.getElementById(
                "resumeSuggestions"
            )
            ||
            document.getElementById(
                "suggestions"
            );

        if (suggestionsElement) {

            suggestionsElement.textContent =
                data.suggestions ||
                "No suggestions available";
        }


        // ======================================
        // STATUS
        // ======================================

        const statusElement =
            document.getElementById(
                "resumeStatus"
            );

        if (statusElement) {

            statusElement.textContent =
                "Latest Resume Loaded";
        }


    } catch (error) {

        console.error(
            "LOAD LATEST RESUME ERROR:",
            error
        );
    }
}