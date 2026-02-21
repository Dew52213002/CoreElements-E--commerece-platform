async function loadTableProductData() {
    const popup = new Notification();
    const response = await fetch("LoadHomeData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadProductTypes(json);
            loadColors(json);
            loadBrands(json);
            loadSizes(json);
        } else {
            popup.error({
                message: "Somthing went wrong"
            });
        }
    } else {
        popup.error({
            message: "Somthing went wrongyyy"
        });
    }
}

//----------------------------------------------------------Product Types--------------------------------------------------------------------------//
function loadProductTypes(json) {
    const product_type_table = document.getElementById("product-type-table");
    product_type_table.innerHTML = "";
    
    json.productTypeList.forEach(productType => {
        let product_type_table_rows = `<tr data-id="${productType.id}" data-type="${productType.type}">
                                            <td>${productType.id}</td>
                                            <td class="d-none d-xl-table-cell">${productType.type}</td>
                                        </tr>`;
        product_type_table.innerHTML += product_type_table_rows;
    });

    const rows = product_type_table.querySelectorAll('tr');
    rows.forEach(row => {
        row.addEventListener('dblclick', function() {
            const id = this.getAttribute('data-id');
            const type = this.getAttribute('data-type');
            document.getElementById("productType").value = type;
            window.currentProductTypeId = id;
            
        });
    });
}

async function addProductType() {
    const productType = document.getElementById("productType").value;
    console.log(productType);

    const type = {
        productType: productType
    };

    const typeJson = JSON.stringify(type);

    const response = await fetch(
            "AddUpdateProductTypes",
            {
                method: "POST",
                body: typeJson,
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );
    
    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            showAlert("Product Type added successfully", 'success');
            document.getElementById("productType").value="";
            await loadTableProductData(); 
        } else { 
            showAlert(json.message,'error');
        }
    } else {
        showAlert("Product Type added failed. Please try again.",'error');
    }
}

async function updateProductType() {
    const productType = document.getElementById("productType").value;
    const id = window.currentProductTypeId;
    console.log(id);

    const typeupdate = {
        id: id,
        productType: productType
    };

    const typeJsonUpdate = JSON.stringify(typeupdate);

    const response = await fetch(
        "AddUpdateProductTypes",
        {
            method: "PUT", 
            body: typeJsonUpdate,
            headers: {
                "Content-Type": "application/json"
            }
        }
    );

    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            showAlert("Product Type updated successfully", 'success');
            document.getElementById("productType").value = "";
            await loadTableProductData(); 
        } else { 
            showAlert(json.message, 'error');
        }
    } else {
        showAlert("Product Type update failed. Please try again.", 'error');
    }
}

function filterProductTypes() {
    const searchInput = document.getElementById("searchProductType").value.toLowerCase();
    const productTypeTable = document.getElementById("product-type-table");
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

document.getElementById("searchProductType").addEventListener("input", filterProductTypes);

//----------------------------------------------------------Product Types--------------------------------------------------------------------------//

//----------------------------------------------------------Product Colors--------------------------------------------------------------------------//

function loadColors(json) {
    const product_color_table = document.getElementById("product-color-table");
    product_color_table.innerHTML = "";
    
    json.colorList.forEach(color => {
        let product_color_table_rows = `<tr data-id="${color.id}" data-value="${color.value}">
                                                                    <td>${color.id}</td>
                                                                    <td class="d-none d-xl-table-cell">${color.value}</td>
                                                                </tr>`;
        product_color_table.innerHTML += product_color_table_rows;
    });
    
    const rows = product_color_table.querySelectorAll('tr');
    rows.forEach(row => {
        row.addEventListener('dblclick', function() {
            const id = this.getAttribute('data-id');
            const value = this.getAttribute('data-value');
            document.getElementById("productColor").value = value;
            window.currentColorId = id;
            
        });
    });
}

async function addProductColor() {
    const productColor = document.getElementById("productColor").value;
    console.log(productColor);

    const color = {
        productColor: productColor
    };

    const colorJson = JSON.stringify(color);

    const response = await fetch(
        "AddUpdateColors",
        {
            method: "POST",
            body: colorJson,
            headers: {
                "Content-Type": "application/json"
            }
        }
    );

    const messageColor = document.getElementById("messageColor"); 
    messageColor.classList.add("d-none"); 

    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            messageColor.classList.remove("d-none"); 
            messageColor.classList.remove("alert-danger"); 
            messageColor.classList.add("alert-success"); 
            messageColor.textContent = "Color added successfully"; 
            document.getElementById("productColor").value = "";
            await loadTableProductData(); 
        } else { 
            messageColor.classList.remove("d-none"); 
            messageColor.classList.remove("alert-success"); 
            messageColor.classList.add("alert-danger"); 
            messageColor.textContent = json.message2;
        }
    } else {
        messageColor.classList.remove("d-none"); 
        messageColor.classList.remove("alert-success"); 
        messageColor.classList.add("alert-danger");
        messageColor.textContent = "Color added failed. Please try again.";
    }
    
    setTimeout(() => {
        messageColor.classList.add("d-none");
    }, 7000);
}


async function updateProductColor() {
    const productColor = document.getElementById("productColor").value;
    const id = window.currentColorId;
    console.log(id);

    const colorupdate = {
        id: id,
        productColor: productColor
    };

    const colorJsonUpdate = JSON.stringify(colorupdate);

    const response = await fetch(
        "AddUpdateColors",
        {
            method: "PUT", 
            body: colorJsonUpdate,
            headers: {
                "Content-Type": "application/json"
            }
        }
    );

    const messageColor = document.getElementById("messageColor"); 
    messageColor.classList.add("d-none");

    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            messageColor.classList.remove("d-none"); 
            messageColor.classList.remove("alert-danger");
            messageColor.classList.add("alert-success");
            messageColor.textContent = "Color updated successfully";
            document.getElementById("productColor").value = "";
            await loadTableProductData(); 
        } else { 
            messageColor.classList.remove("d-none");
            messageColor.classList.remove("alert-success");
            messageColor.classList.add("alert-danger");
            messageColor.textContent = json.message2;
        }
    } else {
        messageColor.classList.remove("d-none");
        messageColor.classList.remove("alert-success");
        messageColor.classList.add("alert-danger");
        messageColor.textContent = "Color update failed. Please try again.";
    }
    
    setTimeout(() => {
        messageColor.classList.add("d-none");
    }, 7000);
}

function filterProductColor() {
    const searchInput = document.getElementById("searchProductColor").value.toLowerCase();
    const productColorTable = document.getElementById("product-color-table");
    const rows = productColorTable.getElementsByTagName("tr");

    for (let i = 0; i < rows.length; i++) {
        const row = rows[i];
        const productColor = row.getAttribute("data-value").toLowerCase();

        if (productColor.includes(searchInput)) {
            row.style.display = "";
        } else {
            row.style.display = "none";
        }
    }
}

document.getElementById("searchProductColor").addEventListener("input", filterProductColor);


//----------------------------------------------------------Product Colors--------------------------------------------------------------------------//

//----------------------------------------------------------Product Brands--------------------------------------------------------------------------//

function loadBrands(json) {
    const product_brand_table = document.getElementById("product-brand-table");
    product_brand_table.innerHTML = "";
    
    json.brandList.forEach(brand => {
        let product_brand_table_rows = `<tr data-id="${brand.id}" data-name="${brand.name}">
                                                                    <td>${brand.id}</td>
                                                                    <td class="d-none d-xl-table-cell">${brand.name}</td>
                                                                </tr>`;
        product_brand_table.innerHTML += product_brand_table_rows;
    });
    
    const rows = product_brand_table.querySelectorAll('tr');
    rows.forEach(row => {
        row.addEventListener('dblclick', function() {
            const id = this.getAttribute('data-id');
            const value = this.getAttribute('data-name');
            document.getElementById("productBrand").value = value;
            window.currentBrandId = id;
            
        });
    });
    
}

async function addProductBrand() {
    const productBrand = document.getElementById("productBrand").value;
    console.log(productBrand);

    const brand = {
        productBrand: productBrand
    };

    const brandJson = JSON.stringify(brand);

    const response = await fetch(
        "AddUpdateBrands",
        {
            method: "POST",
            body: brandJson,
            headers: {
                "Content-Type": "application/json"
            }
        }
    );

    const messageBrand = document.getElementById("messageBrand"); 
    messageBrand.classList.add("d-none"); 

    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            messageBrand.classList.remove("d-none"); 
            messageBrand.classList.remove("alert-danger"); 
            messageBrand.classList.add("alert-success"); 
            messageBrand.textContent = "Brand added successfully"; 
            document.getElementById("productBrand").value = "";
            await loadTableProductData(); 
        } else { 
            messageBrand.classList.remove("d-none"); 
            messageBrand.classList.remove("alert-success"); 
            messageBrand.classList.add("alert-danger"); 
            messageBrand.textContent = json.message;
        }
    } else {
        messageBrand.classList.remove("d-none"); 
        messageBrand.classList.remove("alert-success"); 
        messageBrand.classList.add("alert-danger");
        messageBrand.textContent = "Brand added failed. Please try again.";
    }
    
    setTimeout(() => {
        messageBrand.classList.add("d-none");
    }, 7000);
}


async function updateProductBrand() {
    const productBrand = document.getElementById("productBrand").value;
    const id = window.currentBrandId;
    console.log(id);

    const brandupdate = {
        id: id,
        productBrand: productBrand
    };

    const brandJsonUpdate = JSON.stringify(brandupdate);

    const response = await fetch(
        "AddUpdateBrands",
        {
            method: "PUT", 
            body: brandJsonUpdate,
            headers: {
                "Content-Type": "application/json"
            }
        }
    );

    const messageBrand = document.getElementById("messageBrand"); 
    messageBrand.classList.add("d-none");

    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            messageBrand.classList.remove("d-none"); 
            messageBrand.classList.remove("alert-danger");
            messageBrand.classList.add("alert-success");
            messageBrand.textContent = "Brand updated successfully";
            document.getElementById("productBrand").value = "";
            await loadTableProductData(); 
        } else { 
            messageBrand.classList.remove("d-none");
            messageBrand.classList.remove("alert-success");
            messageBrand.classList.add("alert-danger");
            messageBrand.textContent = json.message;
        }
    } else {
        messageBrand.classList.remove("d-none");
        messageBrand.classList.remove("alert-success");
        messageBrand.classList.add("alert-danger");
        messageBrand.textContent = "Brand update failed. Please try again.";
    }
    
    setTimeout(() => {
        messageBrand.classList.add("d-none");
    }, 7000);
}

function filterProductBrand() {
    const searchInput = document.getElementById("searchProductBrand").value.toLowerCase();
    const productBrandTable = document.getElementById("product-brand-table");
    const rows = productBrandTable.getElementsByTagName("tr");

    for (let i = 0; i < rows.length; i++) {
        const row = rows[i];
        const productBrand = row.getAttribute("data-value").toLowerCase();

        if (productBrand.includes(searchInput)) {
            row.style.display = "";
        } else {
            row.style.display = "none";
        }
    }
}

document.getElementById("searchProductBrand").addEventListener("input", filterProductBrand);

//----------------------------------------------------------Product Brands--------------------------------------------------------------------------//

//----------------------------------------------------------Product Sizes--------------------------------------------------------------------------//

function loadSizes(json) {
    const product_size_table = document.getElementById("product-size-table");
    product_size_table.innerHTML = "";
    
    json.sizeList.forEach(size => {
        let product_size_table_rows = `<tr data-id="${size.id}" data-value="${size.value}">
                                                                    <td>${size.id}</td>
                                                                    <td class="d-none d-xl-table-cell">${size.value}</td>
                                                                </tr>`;
        product_size_table.innerHTML += product_size_table_rows;
    });
    
    const rows = product_size_table.querySelectorAll('tr');
    rows.forEach(row => {
        row.addEventListener('dblclick', function() {
            const id = this.getAttribute('data-id');
            const value = this.getAttribute('data-value');
            document.getElementById("productSize").value = value;
            window.currentSizeId = id;
            
        });
    });
}

async function addProductSize() {
    const productSize = document.getElementById("productSize").value;
    console.log(productSize);

    const size = {
        productSize: productSize
    };

    const sizeJson = JSON.stringify(size);

    const response = await fetch(
        "AddUpdateSizes",
        {
            method: "POST",
            body: sizeJson,
            headers: {
                "Content-Type": "application/json"
            }
        }
    );

    const messageSize = document.getElementById("messageSize"); 
    messageSize.classList.add("d-none"); 

    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            messageSize.classList.remove("d-none"); 
            messageSize.classList.remove("alert-danger"); 
            messageSize.classList.add("alert-success"); 
            messageSize.textContent = "Size added successfully"; 
            document.getElementById("productSize").value = "";
            await loadTableProductData(); 
        } else { 
            messageSize.classList.remove("d-none"); 
            messageSize.classList.remove("alert-success"); 
            messageSize.classList.add("alert-danger"); 
            messageSize.textContent = json.message;
        }
    } else {
        messageSize.classList.remove("d-none"); 
        messageSize.classList.remove("alert-success"); 
        messageSize.classList.add("alert-danger");
        messageSize.textContent = "Size added failed. Please try again.";
    }
    
    setTimeout(() => {
        messageSize.classList.add("d-none");
    }, 7000);
}


async function updateProductSize() {
    const productSize = document.getElementById("productSize").value;
    const id = window.currentSizeId;
    console.log(id);

    const sizeupdate = {
        id: id,
        productSize: productSize
    };

    const sizeJsonUpdate = JSON.stringify(sizeupdate);

    const response = await fetch(
        "AddUpdateSizes",
        {
            method: "PUT", 
            body: sizeJsonUpdate,
            headers: {
                "Content-Type": "application/json"
            }
        }
    );

    const messageSize = document.getElementById("messageSize"); 
    messageSize.classList.add("d-none");

    if (response.ok) { 
        const json = await response.json();
        if (json.status) {
            messageSize.classList.remove("d-none"); 
            messageSize.classList.remove("alert-danger");
            messageSize.classList.add("alert-success");
            messageSize.textContent = "Size updated successfully";
            document.getElementById("productSize").value = "";
            await loadTableProductData(); 
        } else { 
            messageSize.classList.remove("d-none");
            messageSize.classList.remove("alert-success");
            messageSize.classList.add("alert-danger");
            messageSize.textContent = json.message;
        }
    } else {
        messageSize.classList.remove("d-none");
        messageSize.classList.remove("alert-success");
        messageSize.classList.add("alert-danger");
        messageSize.textContent = "Size update failed. Please try again.";
    }
    
    setTimeout(() => {
        messageSize.classList.add("d-none");
    }, 7000);
}

function filterProductSizes() {
    const searchInput = document.getElementById("searchProductSize").value.toLowerCase();
    const productSizeTable = document.getElementById("product-size-table");
    const rows = productSizeTable.getElementsByTagName("tr");

    for (let i = 0; i < rows.length; i++) {
        const row = rows[i];
        const productSize = row.getAttribute("data-value").toLowerCase();

        if (productSize.includes(searchInput)) {
            row.style.display = "";
        } else {
            row.style.display = "none";
        }
    }
}

document.getElementById("searchProductSize").addEventListener("input", filterProductSizes);

//----------------------------------------------------------Product Sizes--------------------------------------------------------------------------//








