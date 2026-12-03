// =========================================================
// REGISTER PAGE
// =========================================================

document.addEventListener(
    "DOMContentLoaded",
    function () {

        const form =
            document.getElementById("registerForm");

        const userAccount =
            document.getElementById("userAccount");

        const hrAccount =
            document.getElementById("hrAccount");

        const hrTokenSection =
            document.getElementById("hrTokenSection");

        const invitationToken =
            document.getElementById("invitationToken");


        // =====================================================
        // ACCOUNT TYPE CHANGE
        // =====================================================

        if (userAccount) {

            userAccount.addEventListener(
                "change",
                function () {

                    if (userAccount.checked) {

                        hrTokenSection.style.display =
                            "none";

                        invitationToken.value = "";

                        invitationToken.required =
                            false;
                    }

                }
            );

        }


        if (hrAccount) {

            hrAccount.addEventListener(
                "change",
                function () {

                    if (hrAccount.checked) {

                        hrTokenSection.style.display =
                            "block";

                        invitationToken.required =
                            true;
                    }

                }
            );

        }


        // =====================================================
        // REGISTER FORM SUBMIT
        // =====================================================

        if (form) {

            form.addEventListener(
                "submit",
                registerUser
            );

        }

    }
);


// =========================================================
// REGISTER USER
// =========================================================

async function registerUser(event) {

    event.preventDefault();


    // =====================================================
    // GET FORM VALUES
    // =====================================================

    const name =
        document
            .getElementById("name")
            .value
            .trim();


    const email =
        document
            .getElementById("email")
            .value
            .trim();


    const password =
        document
            .getElementById("password")
            .value
            .trim();


    const invitationToken =
        document
            .getElementById("invitationToken")
            .value
            .trim();


    // =====================================================
    // GET ACCOUNT TYPE
    // =====================================================

    const selectedAccount =
        document.querySelector(
            'input[name="accountType"]:checked'
        );


    if (!selectedAccount) {

        alert(
            "Please select an account type."
        );

        return;
    }


    const accountType =
        selectedAccount.value;


    // =====================================================
    // BASIC VALIDATION
    // =====================================================

    if (
        name === "" ||
        email === "" ||
        password === ""
    ) {

        alert(
            "Please fill all required fields."
        );

        return;
    }


    // =====================================================
    // HR TOKEN VALIDATION
    // =====================================================

    if (
        accountType === "HR" &&
        invitationToken === ""
    ) {

        alert(
            "Please enter the HR invitation token."
        );

        return;
    }


    // =====================================================
    // DISABLE BUTTON
    // =====================================================

    const registerButton =
        document.getElementById(
            "registerButton"
        );


    if (registerButton) {

        registerButton.disabled = true;

        registerButton.innerHTML =
            '<i class="fa-solid fa-spinner fa-spin"></i> Registering...';
    }


    try {


        // =================================================
        // NORMAL USER REGISTRATION
        // =================================================

        if (accountType === "USER") {

            const user = {

                name: name,

                email: email,

                password: password

            };


            


            const response =
                await fetch(
                    "http://localhost:8080/user/register",
                    {

                        method: "POST",

                        headers: {

                            "Content-Type":
                                "application/json"

                        },

                        body:
                            JSON.stringify(user)

                    }
                );


            // =============================================
            // HANDLE RESPONSE
            // =============================================

            if (!response.ok) {

                const message =
                    await readError(response);

                console.error(
                    "USER REGISTRATION ERROR:",
                    message
                );

                throw new Error(
                    message ||
                    "User registration failed."
                );
            }


            const data =
                await response.json();


            console.log(
                "USER REGISTERED:",
                data
            );


            alert(
                "User registration successful!"
            );


            window.location.href =
                "login.html";


            return;
        }


        // =================================================
        // HR REGISTRATION
        // =================================================

        if (accountType === "HR") {

            const hrData = {

                name: name,

                email: email,

                password: password,

                invitationToken:
                invitationToken

            };


            


            const response =
                await fetch(
                    "http://localhost:8080/user/register/hr",
                    {

                        method: "POST",

                        headers: {

                            "Content-Type":
                                "application/json"

                        },

                        body:
                            JSON.stringify(hrData)

                    }
                );


            // =============================================
            // HANDLE HR ERROR
            // =============================================

            if (!response.ok) {

                const message =
                    await readError(response);


                console.error(
                    "HR REGISTRATION ERROR:",
                    message
                );


                throw new Error(
                    message ||
                    "HR registration failed."
                );
            }


            // =============================================
            // SUCCESS
            // =============================================

            const data =
                await response.json();


            console.log(
                "HR REGISTERED:",
                data
            );


            alert(
                "HR registration successful!"
            );


            window.location.href =
                "login.html";

        }

    }


    catch (error) {

        console.error(
            "REGISTRATION ERROR:",
            error
        );


        alert(
            "Registration Failed:\n\n"
            + error.message
        );

    }


    finally {

        // =================================================
        // ENABLE BUTTON AGAIN
        // =================================================

        if (registerButton) {

            registerButton.disabled =
                false;

            registerButton.innerHTML =
                '<i class="fa-solid fa-user-plus"></i> Register';
        }

    }

}

// Reads the "message" field of the server's JSON error body
async function readError(response) {
    try {
        const data = await response.json();
        return data.message || data.error || "Request failed.";
    } catch (e) {
        return "Request failed (status " + response.status + ").";
    }
}
