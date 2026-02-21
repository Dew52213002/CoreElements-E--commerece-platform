async function resetPassword(){
    const newPassword = document.getElementById("newPassword").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    
    const resetPassword = {
        newPassword: newPassword,
        confirmPassword: confirmPassword
    };

    const resetPasswordJson = JSON.stringify(resetPassword);

    const response = await fetch(
            "ResetPassword",
            {
                method: "PUT",
                body: resetPasswordJson,
                header: {
                    "Content-Type": "application/json"
                }
            }
    );
    
    if (response.ok) { // success
        const json = await response.json();
        if (json.status) { // if true
            window.location = "my-account.html";
        } else { // when status false
            showAlert(json.message); // Use showAlert to display the message
        }
    } else {
        showAlert("Reset password failed. Please try again.");
    }
}


