async function productreportTable() {

    const popup = new Notification();
    const response = await fetch("LoadHomeData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadProductReports(json);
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
function loadProductReports(json) {
    const product_table = document.getElementById("product-table");
    product_table.innerHTML = "";
    
    json.productList.forEach(product => {
        let product_table_rows = `
<tr data-id="${product.id}" data-type="${product.title} ">
                                                <td>${product.title}</td>
                                                <td class="d-none d-xl-table-cell"><img src="product-images\\${product.id}\\image1.png" alt="Product 1"
                                                         class="img-fluid rounded" style="height: 200px;"></td>
                                                <td class="d-none d-xl-table-cell">${product.category.name}</td>
                                                <td class="d-none d-xl-table-cell">${product.productType.type}</td>
                                                
                                                <td class="d-none d-md-table-cell">${product.color.value}</td>
                                                <td class="d-none d-md-table-cell">${product.size.value}</td>
                                                <td class="d-none d-md-table-cell">${product.brand.name}</td>
                                                <td class="d-none d-md-table-cell">Rs. ${new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(product.price)}</td>
                                            </tr>`;
        product_table.innerHTML += product_table_rows;
    });

}

function filterProductsRp() {
    const searchInput = document.getElementById("searchProductinReportPage").value.toLowerCase();
    const productTypeTable = document.getElementById("product-table");
    const rows = productTypeTable.getElementsByTagName("tr");

    for (let i = 0; i < rows.length; i++) {
        const row = rows[i];
        const productType = row.getAttribute("data-type").toLowerCase();

        if (productType.includes(searchInput)) {
            row.style.display = "";
        } else {
            row.style.display = "none";
        }
    }
}
document.getElementById("searchProductinReportPage").addEventListener("input", filterProductsRp);

function generateReport() {
    // Get the table HTML
    const reportContent = document.querySelector(".card").innerHTML;

    // Create a new printable window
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
                <h2>User Report</h2>
                ${reportContent}
            </body>
        </html>
    `);

    printWindow.document.close();
    printWindow.focus();
    printWindow.print();
    printWindow.close();
}