var modelList;

async function loadProductData() {

    const response = await fetch("LoadProductData");

    if (response.ok) {//success
        const json = await response.json();
        if (json.status) {//if true
            loadSelect("brand", json.brandList, "name");
//            categoryList = json.categoryList;
            loadSelect("category",json.categoryList,"name");          
            loadSelect("size", json.sizeList, "value");
            loadSelect("color", json.colorList, "value");
            loadSelect("type", json.productTypeList, "type");

        } else {//when status false
            document.getElementById("message").innerHTML = "Unable to load product data! Please try again later.";
        }
    } else {
        document.getElementById("message").innerHTML = "Unable to load product data! Please try again later.";
    }
}

function loadSelect(selectId, list, property) {
    const select = document.getElementById(selectId);

    list.forEach(item => {
        const option = document.createElement("option");
        option.value = item.id;
        option.innerHTML = item[property];
        select.appendChild(option);
    });
}


async function saveProduct() {
    const categoryId = document.getElementById("category").value;
    const productTypeId = document.getElementById("type").value;
    const title = document.getElementById("title").value;
    const description = document.getElementById("description").value;
    const brandId = document.getElementById("brand").value;
    const colorId = document.getElementById("color").value;
    const sizeId = document.getElementById("size").value;
    const qty = document.getElementById("qty").value;
    const price = document.getElementById("price").value;

    const image1 = document.getElementById("img1").files[0];
    const image2 = document.getElementById("img2").files[0];
    const image3 = document.getElementById("img3").files[0];
    const image4 = document.getElementById("img4").files[0];

    const form = new FormData();
    form.append("categoryId", categoryId);
    form.append("productTypeId", productTypeId);
    form.append("title", title);
    form.append("description", description);
    form.append("brandId", brandId);
    form.append("colorId", colorId);
    form.append("sizeId", sizeId);
    form.append("qty", qty);
    form.append("price", price);
    form.append("image1", image1);
    form.append("image2", image2);
    form.append("image3", image3);
    form.append("image4", image4);

    const response = await fetch("SaveProduct", {
        method: "POST",
        body: form
    });
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            showAlert("New product added successfully");
            
            document.getElementById("category").value = 0;
            document.getElementById("type").value = 0;
            document.getElementById("title").value="";
            document.getElementById("description").value = "";
            document.getElementById("brand").value = 0;
            document.getElementById("color").value = 0;
            document.getElementById("size").value = 0;
            document.getElementById("qty").value = 1;
            document.getElementById("price").value="0.00";
            document.getElementById("img1").value = "";
            document.getElementById("img2").value = "";
            document.getElementById("img3").value = "";
            document.getElementById("img4").value = "";
            
            loadProductDataAddProductPage();
        } else {
            if (json.message === "Please login") {
                window.location = "sign-in.html";
            } else {
                showAlert(json.message, 'error');
            }
        }
    } else {

    }
}

async function loadProductDataAddProductPage() {

    const popup = new Notification();
    const response = await fetch("LoadHomeData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadLetestProducts(json);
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

function loadLetestProducts(json) {
    const new_arrival_product_container_admin = document.getElementById("new-arrival-product-container-admin");
    new_arrival_product_container_admin.innerHTML = "";

    json.productList.forEach(item => {
        const productId = item.id;
        console.log(productId);
        let product_card = ` 



<div class="card mb-2 rounded-0"  data-title="${item.title}" data-color="${item.color.value}" data-brand="${item.brand.name}">
                                        <div class="card-body">
                                            <div class="row cart-item mb-3">
                                                <div class="col-md-3 text-center">
                                                    <img src="product-images\\${item.id}\\image1.png" alt="Product 1"
                                                         class="img-fluid rounded" style="height: 200px;">
                                                </div>
                                                <div class="col-md-9">
                                                    <p class="mb-0 text-dark" style="font-weight:bold;">${item.title}</p>
                                                    <p class="mb-0" >Brand: ${item.brand.name}</p>
                                                    <p class="mb-0" >Color: ${item.color.value}</p>
                                                    <p class="mb-0">Size: ${item.size.value}</p>
                                                    <p class="mb-0">Rs. ${new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(item.price)}</p>
                                                </div>
                                            </div>
                                            <hr>
                                        </div>
                                    </div>`;
        new_arrival_product_container_admin.innerHTML += product_card;
    });
}

document.getElementById("searchProductType").addEventListener("input", function() {
    const searchTerm = this.value.toLowerCase();
    const productCards = document.querySelectorAll("#new-arrival-product-container-admin .card");
    productCards.forEach(card => {
        const title = card.getAttribute("data-title").toLowerCase();
        const color = card.getAttribute("data-color").toLowerCase();
        const brand = card.getAttribute("data-brand").toLowerCase();
        // Check if the search term matches title, color, or brand
        if (title.includes(searchTerm) || color.includes(searchTerm) || brand.includes(searchTerm)) {
            card.style.display = ""; // Show the card
        } else {
            card.style.display = "none"; // Hide the card
        }
    });
});


