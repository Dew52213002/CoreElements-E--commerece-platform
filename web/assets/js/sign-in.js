
async function signIn() {
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    const signIn = {
        email: email,
        password: password
    };

    const signInJson = JSON.stringify(signIn);

    const response = await fetch(
            "SignIn",
            {
                method: "POST",
                body: signInJson,
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) {//success
        const json = await response.json();
        if (json.status) {//if true
            if (json.message == "1") {
                window.location = "verify-account.html";
            } else {
                window.location = "index.html";
                reloadHeaders();
            }
        } else {//when status false
            showAlert(json.message, 'error');
        }
    } else {
        showAlert("Sign in failed. Please try again", 'error');
    }

}



