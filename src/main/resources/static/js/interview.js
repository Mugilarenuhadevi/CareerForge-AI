document.addEventListener("DOMContentLoaded", () => {

    const generateBtn =
        document.getElementById("generateQuestions");

    if (generateBtn) {
        generateBtn.addEventListener(
            "click",
            generateInterview
        );
    }

    const submitBtn =
        document.getElementById("submitAnswer");

    if (submitBtn) {
        submitBtn.addEventListener(
            "click",
            submitAnswer
        );
    }

});


// =====================================================
// GENERATE INTERVIEW QUESTIONS
// =====================================================

async function generateInterview() {

    const skillsElement =
        document.getElementById("skills");

    if (!skillsElement) {
        alert("Skills input not found.");
        return;
    }

    const skills =
        skillsElement.value.trim();

    if (skills === "") {

        alert("Please Enter Your Skills");

        return;
    }


    // Get logged-in user
    let user = null;

    try {

        user =
            JSON.parse(
                localStorage.getItem("user")
            );

    } catch (error) {

        console.error(
            "USER DATA ERROR:",
            error
        );
    }


    const userId =
        user && user.id
            ? user.id
            : null;


    /*
     * Resume ID is optional for now.
     * If your resume page stores it in localStorage,
     * this will automatically use it.
     */

    const resumeId =
        localStorage.getItem("resumeId")
            ? Number(
                localStorage.getItem("resumeId")
            )
            : null;


    console.log(
        "Interview Skills:",
        skills
    );

    console.log(
        "User ID:",
        userId
    );

    console.log(
        "Resume ID:",
        resumeId
    );


    try {

        const response =
            await fetch(
                "/interview/questions",
                {

                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({

                        skills: skills,

                        resumeId:
                        resumeId,

                        userId:
                        userId

                    })

                }
            );


        console.log(
            "Interview response status:",
            response.status
        );


        // ==========================================
        // ERROR
        // ==========================================

        if (!response.ok) {

            const errorText =
                await response.text();

            console.error(
                "INTERVIEW GENERATION ERROR:",
                errorText
            );

            throw new Error(
                "Failed to generate interview questions. Status: "
                + response.status
            );
        }


        // ==========================================
        // READ RESPONSE
        // ==========================================

        const questions =
            await response.json();


        console.log(
            "INTERVIEW QUESTIONS:",
            questions
        );


        const questionsContainer =
            document.getElementById(
                "questions"
            );


        if (!questionsContainer) {

            alert(
                "Questions display area not found."
            );

            return;
        }


        questionsContainer.innerHTML = "";


        // ==========================================
        // DISPLAY QUESTIONS
        // ==========================================

        if (
            !questions ||
            questions.length === 0
        ) {

            questionsContainer.innerHTML =
                "<p>No questions were generated.</p>";

            return;
        }


        questions.forEach(
            (question, index) => {

                const div =
                    document.createElement(
                        "div"
                    );

                div.className =
                    "interview-question";


                div.innerHTML = `
                    <div class="question-card">

                        <h5>
                            Question ${index + 1}
                        </h5>

                        <p>
                            ${escapeHtml(
                    question.questionText
                )}
                        </p>

                        <button
                            type="button"
                            class="answer-question-btn"
                            onclick="selectQuestion(
                                ${question.id},
                                '${escapeJs(
                    question.questionText
                )}'
                            )">

                            Answer This Question

                        </button>

                    </div>
                `;


                questionsContainer.appendChild(
                    div
                );

            }
        );


        alert(
            "Interview Questions Generated Successfully!"
        );

    }
    catch (error) {

        console.error(
            "GENERATE INTERVIEW ERROR:",
            error
        );

        alert(
            "Error Generating Interview Questions. Check the browser console."
        );

    }

}


// =====================================================
// SELECT QUESTION
// =====================================================

let selectedQuestionId = null;

let selectedQuestionText = "";


function selectQuestion(
    questionId,
    questionText
) {

    selectedQuestionId =
        questionId;

    selectedQuestionText =
        questionText;


    const questionElement =
        document.getElementById(
            "selectedQuestion"
        );

    if (questionElement) {

        questionElement.textContent =
            questionText;

    }


    const answerElement =
        document.getElementById(
            "answer"
        );

    if (answerElement) {

        answerElement.value = "";

        answerElement.focus();

    }


    console.log(
        "Selected Question ID:",
        questionId
    );

}


// =====================================================
// SUBMIT ANSWER
// =====================================================

async function submitAnswer() {

    const answerElement =
        document.getElementById(
            "answer"
        );


    if (!answerElement) {

        alert(
            "Answer box not found."
        );

        return;
    }


    const answer =
        answerElement.value.trim();


    if (answer === "") {

        alert(
            "Please Enter Your Answer"
        );

        return;
    }


    if (!selectedQuestionId) {

        alert(
            "Please select a question first."
        );

        return;
    }


    let user = null;


    try {

        user =
            JSON.parse(
                localStorage.getItem("user")
            );

    } catch (error) {

        console.error(
            error
        );

    }


    const userId =
        user && user.id
            ? user.id
            : null;


    try {

        const response =
            await fetch(
                "/interview/evaluate",
                {

                    method: "POST",

                    headers: {

                        "Content-Type":
                            "application/json"

                    },

                    body: JSON.stringify({

                        questionId:
                        selectedQuestionId,

                        userId:
                        userId,

                        question:
                        selectedQuestionText,

                        answer:
                        answer

                    })

                }
            );


        console.log(
            "Evaluation status:",
            response.status
        );


        if (!response.ok) {

            const errorText =
                await response.text();

            console.error(
                "EVALUATION ERROR:",
                errorText
            );

            throw new Error(
                "Evaluation failed"
            );

        }


        const data =
            await response.json();


        console.log(
            "EVALUATION RESULT:",
            data
        );


        // ==========================================
        // DISPLAY SCORE
        // ==========================================

        const scoreElement =
            document.getElementById(
                "interviewScore"
            );


        if (scoreElement) {

            scoreElement.textContent =
                (data.score ?? 0)
                + "/10";

        }


        // ==========================================
        // DISPLAY FEEDBACK
        // ==========================================

        const feedbackElement =
            document.getElementById(
                "feedback"
            );


        if (feedbackElement) {

            feedbackElement.textContent =
                data.feedback ||
                "No feedback available.";

        }


        alert(
            "Answer Evaluated Successfully!"
        );

    }
    catch (error) {

        console.error(
            "ANSWER EVALUATION ERROR:",
            error
        );

        alert(
            "Error Evaluating Answer"
        );

    }

}


// =====================================================
// HTML SAFETY
// =====================================================

function escapeHtml(text) {

    if (!text) {
        return "";
    }

    return text
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}


// =====================================================
// JAVASCRIPT STRING SAFETY
// =====================================================

function escapeJs(text) {

    if (!text) {
        return "";
    }

    return text
        .replace(/\\/g, "\\\\")
        .replace(/'/g, "\\'")
        .replace(/"/g, '\\"')
        .replace(/\n/g, "\\n")
        .replace(/\r/g, "\\r");

}