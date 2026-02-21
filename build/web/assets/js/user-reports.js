async function productreportTable() {

    const popup = new Notification();
    const response = await fetch("LoadUserData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadUserReports(json);
        } else {
            popup.error({
                message: "Something went wrong! Try again shortly"
            });
        }
    } else {
        popup.error({
            message: "Something went wrong! Try again shortly"
        });
    }
}

//----------------------------------------------------------Product Types--------------------------------------------------------------------------//
function loadUserReports(json) {
    const user_table = document.getElementById("user-table");
    user_table.innerHTML = "";
    
    json.useList.forEach(user => {
        let user_table_rows = `
<tr >
                                                <td>${user.id}</td>
                                                <td>${user.firstName}</td>
                                                <td>${user.lastName}</td>
                                                <td>${user.email}</td>
                                                
                                            </tr>`;
        user_table.innerHTML += user_table_rows;
    });

}


function generateReport() {
    const reportContent = document.querySelector(".card").innerHTML;

    const printWindow = window.open("", "", "width=800,height=600");

    printWindow.document.write(`
        <html>
            <head>
                <title>Product Report</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; }
                    table { width: 100%; border-collapse: collapse; }
                    th, td { border: 1px solid #000; padding: 8px; text-align: left; }
                    th { background-color: #f2f2f2; }
                    img { max-height: 150px; }
                </style>
            </head>
            <body>
                <h2>Product Report</h2>
                ${reportContent}
            </body>
        </html>
    `);

    printWindow.document.close();
    printWindow.focus();
    printWindow.print();
    printWindow.close();
}