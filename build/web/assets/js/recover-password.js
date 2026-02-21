async function recoverPassword() {
    const email = document.getElementById("email").value;
    
    const recoverPasswordData = {
        email: email
    };
    
    try {
        const response = await fetch(
            "RecoverPassword",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(recoverPasswordData)
            }
        );
        
        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                // Hide the form and show success message
                hideAlert();
                document.querySelector('.recoverEmailSend').innerHTML = `
                    <div class="alert alert-success text-center" role="alert">
                        We have sent you an email with instructions to reset your password.
                    </div>
                `;
            } else {
                showAlert(json.message);
            }
        } else {
            showAlert("Recover password failed. Please try again.");
        }
    } catch (error) {
        showAlert("Network error: " + error.message);
    }
}
