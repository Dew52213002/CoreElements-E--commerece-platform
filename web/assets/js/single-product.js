async function loadData() {
    const searchParams = new URLSearchParams(window.location.search);

    if (searchParams.has("id")) {
        const productId = searchParams.get("id");
        console.log(productId);
        const response = await fetch("LoadSingleProduct?id=" + productId);
        if (response.ok) {
            const json = await response.json();
            console.log(json);
            if (json.status) {
                console.log("Product ID:", json.product.id);
                console.log("Image Path:", "product-images/" + json.product.id + "/image1.png");
                document.getElementById("image1").src = "product-images/" + json.product.id + "/image1.png";
                document.getElementById("image2").src = "product-images/" + json.product.id + "/image2.png";
                document.getElementById("image3").src = "product-images/" + json.product.id + "/image3.png";
                document.getElementById("image4").src = "product-images/" + json.product.id + "/image4.png";
                document.getElementById("current").src = "product-images/" + json.product.id + "/image1.png";

                document.getElementById("product-title").innerHTML = json.product.title;
                document.getElementById("title-header").innerHTML = json.product.title;
                document.getElementById("product-brand").innerHTML = json.product.brand.name;
                document.getElementById("product-price").innerHTML = new Intl.NumberFormat(
                        "en-US",
                        {minimumFractionDigits: 2})
                        .format(json.product.price);
                document.getElementById("product-description").innerHTML = json.product.description;
                document.getElementById("product-color").innerHTML = json.product.color.value;
                document.getElementById("product-size").innerHTML = json.product.size.value;
                document.getElementById("product-qty").innerHTML = json.product.qty;

                const addToCartMain = document.getElementById("add-to-cart-main");
                const addToWishlisMain = document.getElementById("add-to-wishlist-main");
                addToCartMain.addEventListener(
                        "click", (e) => {
                    addToCart(json.product.id, document.getElementById("add-to-cart-qty").value);
                    e.preventDefault();
                });
                addToWishlisMain.addEventListener(
                        "click", (e) => {
                    addToWishlist(json.product.id);
                    e.preventDefault();
                });

                //similer-products
                let similer_product_main = document.getElementById("smiler-product-main");
                let productHtml = document.getElementById("similer-product");
                similer_product_main.innerHTML = "";
                json.productList.forEach(item => {
                    let productCloneHtml = productHtml.cloneNode(true);
                    productCloneHtml.querySelector("#similer-product-div1").href = "single-product.html?id="+ item.id;
                    productCloneHtml.querySelector("#similer-product-image").src = "product-images\\" + item.id + "\\image1.png";
                    productCloneHtml.querySelector("#similer-product-image-click").href = "single-product.html?id="+ item.id;

                    productCloneHtml.querySelector("#similer-product-brand").innerHTML = "Brand: " + item.brand.name;
                    productCloneHtml.querySelector("#similer-product-title").innerHTML =  item.title;
                    productCloneHtml.querySelector("#similer-product-title").href = "single-product.html?id="+ item.id;
                    productCloneHtml.querySelector("#similer-product-color").innerHTML = "Color: " + item.color.value;
                    productCloneHtml.querySelector("#similer-product-size").innerHTML = "Size: " + item.size.value;
                    productCloneHtml.querySelector("#similer-product-add-wishlist").addEventListener("click", () => addToWishlist(item.id));
                    productCloneHtml.querySelector("#similer-product-price").innerHTML = "Rs. " + new Intl.NumberFormat(
                            "en-US",
                            {minimumFractionDigits: 2})
                            .format(item.price);
                    ;

                    // append the clone code
                    similer_product_main.appendChild(productCloneHtml);

                });
                //similer-products-end

            } else {
                window.location = "index.html";
            }
        } else {
            window.location = "index.html";
        }
    }
}

async function addToCart(productId, qty) {
console.log(productId);
    const popup = new Notification();
    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);
    if (response.ok) {
        const json = await response.json(); // await response.text();
        if (json.status) {
            reloadHeaders();
            window.location(loadHeaderCart());
        } else {
            
        }
    } else {
        popup.error({
            message: "Something went wrong. Try again"
        });
    }
}



async function addToWishlist(productId) {
    console.log(productId);
    const popup = new Notification();// link notification js in single-product.html
    const response = await fetch("AddtoWishlist?prId=" + productId );
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
             reloadHeaders();
            window.location(loadHeaderWishlist());
        } else {
           
        }
    } else {
       console.error("Fetch error:", response.statusText);
        popup.error({ message: "Something went wrong. Try again" });
    }
}

