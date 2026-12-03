document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("roadmapForm");

    if (form) {

        form.addEventListener("submit", generateRoadmap);

    }

    loadLatestRoadmap();

});


async function generateRoadmap(event) {

    event.preventDefault();

    const skillsInput =
        document.getElementById("skills");

    if (!skillsInput) {

        alert("Skills input not found.");

        return;

    }

    const skills =
        skillsInput.value.trim();

    if (skills === "") {

        alert("Please Enter Your Skills");

        return;

    }


    try {

        // Backend expects:
        // @RequestParam("skills")

        const formData = new FormData();

        formData.append("skills", skills);


        console.log("Skills Sent:", skills);


        const response = await fetch(
            "/roadmap/generate",
            {
                method: "POST",
                body: formData
            }
        );


        console.log(
            "Roadmap Response Status:",
            response.status
        );


        if (!response.ok) {

            let errorMessage =
                "Roadmap Generation Failed";

            try {

                const errorText =
                    await response.text();

                if (errorText) {

                    errorMessage =
                        errorText;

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
            "Roadmap Result:",
            data
        );


        displayRoadmap(data);


        alert(
            "Career Roadmap Generated Successfully"
        );

    }


    catch (error) {

        console.error(
            "Roadmap Generation Error:",
            error
        );

        alert(
            "Error Generating Roadmap\n\n" +
            error.message
        );

    }

}


function displayRoadmap(data) {


    const day30 =
        document.getElementById("day30");

    if (day30) {

        day30.innerText =
            data.day30Plan ||
            "No Day 30 plan available.";

    }


    const day60 =
        document.getElementById("day60");

    if (day60) {

        day60.innerText =
            data.day60Plan ||
            "No Day 60 plan available.";

    }


    const day90 =
        document.getElementById("day90");

    if (day90) {

        day90.innerText =
            data.day90Plan ||
            "No Day 90 plan available.";

    }


    const projects =
        document.getElementById("projects");

    if (projects) {

        projects.innerText =
            data.recommendedProjects ||
            "No projects available.";

    }


    const courses =
        document.getElementById("courses");

    if (courses) {

        courses.innerText =
            data.recommendedCourses ||
            "No courses available.";

    }


    const certifications =
        document.getElementById("certifications");

    if (certifications) {

        certifications.innerText =
            data.certifications ||
            "No certifications available.";

    }

}


async function loadLatestRoadmap() {

    try {

        const response =
            await fetch("/roadmap/latest");


        if (!response.ok) {

            return;

        }


        const data =
            await response.json();


        displayRoadmap(data);

    }


    catch (error) {

        console.log(
            "No previous roadmap found."
        );

    }

}