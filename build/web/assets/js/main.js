/*
 Template Name: ShopGrids - Bootstrap 5 eCommerce HTML Template.
 Author: GrayGrids
 */

(function () {
    //===== Preloader

    window.onload = function () {
        window.setTimeout(fadeout, 500);
    }

    function fadeout() {
        document.querySelector('.preloader').style.opacity = '0';
        document.querySelector('.preloader').style.display = 'none';
    }

    /*=====================================
     Sticky
     ======================================= */
    window.onscroll = function () {
        var header_navbar = document.querySelector(".navbar-area");
        var sticky = header_navbar.offsetTop;

        // show or hide the back-top-top button
        var backToTo = document.querySelector(".scroll-top");
        if (document.body.scrollTop > 50 || document.documentElement.scrollTop > 50) {
            backToTo.style.display = "flex";
        } else {
            backToTo.style.display = "none";
        }
    };

    //===== mobile-menu-btn
    let navbarToggler = document.querySelector(".mobile-menu-btn");
    navbarToggler.addEventListener('click', function () {
        navbarToggler.classList.toggle("active");
    });

})();

document.addEventListener("DOMContentLoaded", function () {
    // Get all form elements
    const forms = document.querySelectorAll('.fmyaccount');

    // Function to show the selected form and hide others
    function showForm(formId) {
        forms.forEach(form => {
            if (form.id === formId) {
                form.style.display = 'block'; // Show the selected form
            } else {
                form.style.display = 'none'; // Hide other forms
            }
        });
    }
    // Add click event listeners to sidebar items
    document.getElementById('showForm1').addEventListener('click', function () {
        showForm('form1');
    });
    document.getElementById('showForm2').addEventListener('click', function () {
        showForm('form2');
    });
    document.getElementById('showForm3').addEventListener('click', function () {
        showForm('form3');
    });
    // Initially show the first form
    showForm('form1');
});


function showAlert(message, type = 'success') {
    const alertElement = document.getElementById('message');
    alertElement.innerHTML = message; // Set the alert message
    // Remove existing classes
    alertElement.classList.remove('d-none', 'fade', 'alert-danger', 'alert-success');
    // Add the appropriate class based on the type
    if (type === 'success') {
        alertElement.classList.add('alert-success'); // Green color for success
    } else {
        alertElement.classList.add('alert-danger'); // Red color for error
    }
    alertElement.classList.add('show'); // Show the alert
    // Hide the alert after 5 seconds
    setTimeout(hideAlert, 7000);
}

function hideAlert() {
    const alertElement = document.getElementById('message');
    alertElement.classList.remove('show'); // Remove show class
    alertElement.classList.add('fade'); // Add fade class
    alertElement.classList.add('d-none'); // Hide the alert
}
document.addEventListener('DOMContentLoaded', function () {
    // Get all increment and decrement buttons
    const incrementButtons = document.querySelectorAll('.increment');
    const decrementButtons = document.querySelectorAll('.decrement');
    // Add event listeners for increment buttons
    incrementButtons.forEach(button => {
        button.addEventListener('click', function () {
            const input = this.previousElementSibling; // Get the input element
            let value = parseInt(input.value); // Parse the current value
            input.value = value + 1; // Increment the value
        });
    });
    // Add event listeners for decrement buttons
    decrementButtons.forEach(button => {
        button.addEventListener('click', function () {
            const input = this.nextElementSibling; // Get the input element
            let value = parseInt(input.value); // Parse the current value
            if (value > 1) { // Prevent decrementing below 1
                input.value = value - 1; // Decrement the value
            }
        });
    });
});




