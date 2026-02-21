
async function loadWishlistItems() {
    const popup = new Notification();
    const response = await fetch("LoadWishlistItems");
    if (response.ok) {
        const json = await response.json();
        const wishlist_item_container = document.getElementById("wishlist-item-container");
        wishlist_item_container.innerHTML = "";
        if (json.status) {
            if (json.wishlistItems.length > 0) {
                json.wishlistItems.forEach(wishlist => {

                    let tableData = `<div class="card-body">
                                <div class="row cart-item mb-3">
                                    <div class="col-md-2 text-center">
                                        <a class="cart-img" href="single-product.html?id=${wishlist.product.id}"><img style="height: 200px;" 
                                                       src="product-images\\${wishlist.product.id}\\image1.png" alt="#"></a>
                                    </div>
                                    <div class="col-md-8">
                                        <h6 class="card-title">${wishlist.product.title}</h6>
                                        <p class="text-muted">Brand: ${wishlist.product.brand.name}</p>
                                        <p class="text-muted">Color: ${wishlist.product.color.value}</p>
                                        <p class="text-muted">Size: ${wishlist.product.size.value}</p>
                                        <p class="text-muted"><span>${new Intl.NumberFormat("en-US",
                            {minimumFractionDigits: 2})
                            .format(wishlist.product.price)}
                                            </span></p>
                                    </div>
                                    <div class="col-md-2 text-center">
                                        <div class="button align-items-end mt-5 mb-4">
                                            <a class="btn col-12" onclick="removefromWishlist(${wishlist.product.id});">Remove</a>
                                        </div>
                                        <div class="button" href="single-product.html?id=${wishlist.product.id}">
                                            <a class="btn col-12" href="single-product.html?id=${wishlist.product.id}">Add to cart</a>
                                        </div>
                                    </div>
                                </div>
                                <hr>

                            </div>
                                    `;

                    wishlist_item_container.innerHTML += tableData;
                });
            } else {
                wishlist_item_container.innerHTML = `
                    <div class="card-body mt-5 mb-5">
                        <h3 class="text-center" style="font-weight: bold;">Your Wishlist is empty</h3>
                    </div>
                `;
            }
        } else {
            popup.error({
                message: "Wishlist Items loading failed..."
            });
        }
    }
}
async function removefromWishlist(productId) {
    const popup = new Notification(); // Ensure this is correctly initialized
    const response = await fetch("RemoveFromWhishlist?prId=" + productId);
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            const wishlistResponse = await fetch("LoadWishlistItems");
            if (wishlistResponse.ok) {
                const wishlistJson = await wishlistResponse.json();
                if (wishlistJson.status && wishlistJson.wishlistItems.length === 0) {

                    location.reload();
                    reloadHeaders();
                    
                    
                } else {
                    loadWishlistItems();
                    reloadHeaders();
                }
            }
        } else {
            popup.error({message: json.message});
        }
    } else {
        console.error("Fetch error:", response.statusText);
        popup.error({message: "Something went wrong. Try again"});
    }
}









