async function loadCartItems() {
    const popup = new Notification();
    const response = await fetch("LoadCartItems");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            const cart_item_container = document.getElementById("cart-item-container");
            cart_item_container.innerHTML = "";

            let total = 0;
            let totalQty = 0;
            json.cartItems.forEach(cart => {
                let productSubTotal = cart.product.price * cart.qty;
                total += productSubTotal;
                totalQty += cart.qty;

                let tableData = `<div class="card-body">
                                <div class="row cart-item mb-3">
                                    <div class="col-md-3 text-center">
                                        <a class="cart-img" href="single-product.html?id=${cart.product.id}">
                                            <img style="height: 200px;" src="product-images/${cart.product.id}/image1.png" alt="#">
                                        </a>
                                    </div>
                                    <div class="col-md-5">
                                        <h6><a href="single-product.html?id=${cart.product.id}">${cart.product.title}</a></h6>
                                        <p class="text-muted">Brand: ${cart.product.brand.name}</p>
                                        <p class="text-muted">Color: ${cart.product.color.value}</p>
                                        <p class="text-muted">Size: ${cart.product.size.value}</p>
                                        <p class="text-muted">
                                            <span>${new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(cart.product.price)}</span>
                                        </p>
                                    </div>
                                    <div class="col-md-2 text-center">
                                        <div class="input-group rounded-0 mb-2">
                                            <button class="btn btn-outline-secondary btn-sm rounded-0 decrement" type="button">-</button>
                                            <input style="max-width:100px" type="text" class="form-control form-control-sm text-center quantity-input" value="${cart.qty}">
                                            <button class="btn btn-outline-secondary btn-sm rounded-0 increment" type="button">+</button>
                                        </div>
                
                                        <div class="col-12">
                                            <div class="d-grid">
                                                <div class="button">
                                                    <a class="btn col-12" type="submit" onclick="removefromCart(${cart.product.id});">Remove</a>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="col-md-2 text-center">
                                        <p class="fw-bold mb-5">Rs. <span>${new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(productSubTotal)}</span></p>
                                    </div>
                                </div>
                                <hr>
                            </div>`;
                cart_item_container.innerHTML += tableData;
            });
            document.getElementById("order-total-quantity").innerHTML = totalQty;
            document.getElementById("order-total-amount-cart").innerHTML = "Rs. " + new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(total);
            attachEventListeners(); // Attach event listeners after loading items
        } else {
            
        }
    } else {
        popup.error({ message: "Cart Items loading failed..." });
    }
}

async function removefromCart(productId) {
    const popup = new Notification(); // Ensure this is correctly initialized
    const response = await fetch("RemoveFromCart?prId=" + productId);
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            const cartResponse = await fetch("LoadCartItems");
            if (cartResponse.ok) {
                const cartJson = await cartResponse.json();
                if (cartJson.status && cartJson.cartItems.length === 0) {

                    location.reload();
                    reloadHeaders();
                    
                    
                } else {
                    loadCartItems();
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


async function attachEventListeners() {
    const incrementButtons = document.querySelectorAll('.increment');
    const decrementButtons = document.querySelectorAll('.decrement');

    incrementButtons.forEach(button => {
        button.addEventListener('click', async function () {
            const input = this.previousElementSibling; // Get the input element
            let value = parseInt(input.value); // Parse the current value
            input.value = value + 1; // Increment the value
            await updateCartQuantity(input, value + 1); // Wait for the update to complete
            await loadCartItems();
            await reloadHeaders();
        });
    });

    decrementButtons.forEach(button => {
        button.addEventListener('click', async function () {
            const input = this.nextElementSibling; // Get the input element
            let value = parseInt(input.value); // Parse the current value
            if (value > 1) { // Prevent decrementing below 1
                input.value = value - 1; // Decrement the value
                await updateCartQuantity(input, value - 1); // Wait for the update to complete
                await loadCartItems();
                await reloadHeaders();
            }
        });
    });
}

async function updateCartQuantity(input, newQuantity) {
    const productId = input.closest('.cart-item').querySelector('.cart-img').href.split('=')[1]; // Get product ID from the cart item
    const response = await fetch(`UpdateCartQuantity?prId=${productId}&qty=${newQuantity}`, {
        method: 'GET'
    });
    if (!response.ok) {
        console.error("Failed to update cart quantity");
    }
}

document.addEventListener('DOMContentLoaded', loadCartItems);
