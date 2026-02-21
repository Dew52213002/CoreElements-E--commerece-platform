function indexOnloadFunctions() {
    checkSessionCart();
    checkSessionWishlist();
}
async function checkSessionCart() {
    const popup = new Notification();
    const response = await fetch("CheckSessionCart");
    if (response.ok) {
        
    } else {
        popup.error({
            message: "Something went wrong! Try again shortly"
        });
    }
}

async function checkSessionWishlist() {
    const popup = new Notification();
    const response = await fetch("CheckSessionWishlist");
    if (response.ok) {
        
    } else {
        popup.error({
            message: "Something went wrong! Try again shortly"
        });
    }
}

async function loadProductDataHome() {

    const popup = new Notification();
    const response = await fetch("LoadHomeData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadNewArrivals(json);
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

function loadNewArrivals(json) {
    const new_arrival_product_container = document.getElementById("new-arrival-product-container");
    new_arrival_product_container.innerHTML = "";

    json.productList.forEach(item => {
        const productId = item.id;
        console.log(productId);
        let product_card = `   <div class="col-lg-3 col-md-6 col-12">
                        <!-- Start Single Product -->
                        <div class="single-product">
                            <div class="product-image" >
                                <a href="single-product.html?id=${item.id}"><img class=""  src="product-images\\${item.id}\\image1.png" alt="#"></a>
                                <div class="button">
                                    <a class="btn" onclick="addToWishlist(${item.id});"><i class="lni lni-heart"></i></a>
                                </div>
                            </div>
                            <div class="product-info">
        <h4 class="title">
                                    <a href="single-product.html?id=${item.id}">${item.title}</a>
                                </h4>
                                <span class="similer-product-brand" id="similer-product-brand">Brand: ${item.brand.name}</span>
                                
                                <span class="category" id="similer-product-color">Color: ${item.color.value}</span>
                                <span class="category" id="similer-product-size">Size: ${item.size.value}</span>
                                <div class="price mt-0">
                                    <span class="price current-price">Rs. ${new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(item.price)}</span>
                                </div>
                            </div>
                        </div>
                        <!-- End Single Product -->
                    </div>`;
        new_arrival_product_container.innerHTML += product_card;
    });
}

async function addToWishlist(productId) {
    console.log(productId);
    const popup = new Notification();
    const response = await fetch("AddtoWishlist?prId=" + productId);
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            window.location(loadHeaderWishlist());
        } else {
            console.error("Error adding to wishlist:", json.message);
            popup.error({message: json.message});
        }
    } else {
        console.error("Fetch error:", response.statusText);
        popup.error({message: "Something went wrong. Try again"});
    }
}

async function addToCart(productId, qty) {
console.log(productId);
    const popup = new Notification();
    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);
    if (response.ok) {
        const json = await response.json(); // await response.text();
        if (json.status) {
            window.location(loadHeaderCart());
        } else {
            
        }
    } else {
        popup.error({
            message: "Something went wrong. Try again"
        });
    }
}

async function saveEmail(){
    const popup = new Notification();
    const emailFooter = document.getElementById("emailfooter").value;
    
    const email ={
        emailFooter:emailFooter
    };
    
    const emailJson = JSON.stringify(email);
    
    const response = await fetch(
            "SaveEmail",
            {
                method: "POST",
                body: emailJson,
                header: {
                    "Content-Type": "application/json"
                }
            }
    );
    
    if (response.ok) {
        const json = await response.json();
        if (json.status) { 
            popup.success({message: "Subscribe Successfully"});
        } else { 
            popup.error({message: json.message});
        }
    } else {
        showAlert("Registration failed. Please try again.", 'error');
    }
}







