async function verifyAccount() {
    const verificationCode = document.getElementById("verificationCode").value;

    const verification = {
        verificationCode: verificationCode
    };

    const verificationJson = JSON.stringify(verification);

    const response = await fetch(
            "VerifyAccount",
            {
                method: "POST",
                body: verificationJson,
                header: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) { // success
        const json = await response.json();
        if (json.status) { // if true
            
            window.location = "index.html";

        } else { // when status false
            
            if (json.message === "1") {
                window.location = "sign-in.html";
            } else {
                showAlert(json.message);
            }
            showAlert(json.message); // Use showAlert to display the message
        }
    } else {
        showAlert("Verification failed. Please try again.");
    }

}

