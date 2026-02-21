payhere.onCompleted = function onCompleted(orderId) {
    const popup = new Notification();
    popup.success({
        message: "Payment completed. OrderID:" + orderId
    });
};

// Payment window closed
payhere.onDismissed = function onDismissed() {
    // Note: Prompt user to pay again or show an error page
    console.log("Payment dismissed");
};

// Error occurred
payhere.onError = function onError(error) {
    // Note: show an error page
    console.log("Error:" + error);
};

async function loadCheckoutData() {
    const popup = new Notification();
    const response = await fetch("LoadCheckOutData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            console.log(json);
            loadCartCheckout(json);
            loadAddressCheckout(json);
            loadDeliveryType(json);
            setInputsReadOnly();
        } else {
            popup.error({
                message: json.message
            });
        }
    } else {
        if (response.status === 401) {
            window.location = "sign-in.html";
        }
    }
}

function loadCartCheckout(json) {
    const checkout_cart_items = document.getElementById("checkout-cart-items");
    checkout_cart_items.innerHTML = "";
    const deliveryTypes = json.deliveryTypes;

    let total = 0;
    let totalQty = 0;

    json.cartList.forEach(cart => {
        let productSubTotal = cart.product.price * cart.qty;
        total += productSubTotal;
        totalQty += cart.qty;

        let checkout_cart_card = `
            <tr>
                <th scope="row"><a class="cart-img"><img src="product-images\\${cart.product.id}\\image1.png" alt="#"></a></th>
                <td>
                    <h5 class="font-size-16 text-truncate"><a href="#" class="text-dark">${cart.product.title}</a></h5>
                    <p class="quantity" id="header-cart-item-qty">${cart.qty} - <span class="amount">${new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(cart.product.price)}</span></p>
                </td>
                <td><p class="quantity" id="header-cart-item-qty">Rs.<span class="amount">${new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(productSubTotal)}</span></p></td>
            </tr>`;
        checkout_cart_items.innerHTML += checkout_cart_card;
    });
    const shippingPrice = deliveryTypes.length > 0 ? deliveryTypes[0].price : 0; 
    const ftotal = total + shippingPrice; 
    document.getElementById("checkout-cart-subtotal").innerHTML = "Rs. " + new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(total);
    document.getElementById("shipping-price").innerHTML = "Rs. " + new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(shippingPrice);
    document.getElementById("checkout-cart-total").innerHTML = "Rs. " + new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(ftotal);
}


function loadDeliveryType(json) {
    const delivery_type = document.getElementById("delivery-type");
    delivery_type.innerHTML = "";
    
    json.deliveryTypes.forEach(deliveryType => {
        
        let delivery_type_card = ` <h6 class="font-size-16 mb-0">${deliveryType.name}<span class="float-end ms-2">${"Rs. " + new Intl.NumberFormat("en-US",
                            {minimumFractionDigits: 2})
                            .format(deliveryType.price)}</span></h6>`;
        delivery_type.innerHTML += delivery_type_card;
    });
    
}

function populateAddressForm(firstName, lastName, mobile, lineOne, lineTwo, id, postalCode, selectedAddressId) {
    document.getElementById("firstName").value = firstName;
    document.getElementById("lastName").value = lastName;
    document.getElementById("mobile").value = mobile;
    document.getElementById("lineOne").value = lineOne;
    document.getElementById("lineTwo").value = lineTwo;
    document.getElementById("selectCityCheckout").value = id;
    document.getElementById("zip-code").value = postalCode;
    document.getElementById("selectedAddressId").value = selectedAddressId;
    
    
    console.log(selectedAddressId);
}
function loadAddressCheckout(json) {
    if (json.hasOwnProperty("addressList") && json.addressList !== undefined) {
        const checkout_address_items = document.getElementById("checkout-address-items");
        checkout_address_items.innerHTML = ''; // Clear previous content

        // Separate default address and other addresses
        const defaultAddress = json.addressList.find(address => address.isDefault);
        const otherAddresses = json.addressList.filter(address => !address.isDefault);

        // Display default address first
        if (defaultAddress) {
            const defaultAddressCard = createAddressCard(defaultAddress, "Default Address");
            checkout_address_items.insertAdjacentHTML('beforeend', defaultAddressCard);
        }

        // Display other addresses
        otherAddresses.forEach((address, index) => {
            const addressCard = createAddressCard(address, `Address ${index + 2}`);
            checkout_address_items.insertAdjacentHTML('beforeend', addressCard);
        });
    }
}

function createAddressCard(address, title) {
    return `
        <div class="col-lg-4 col-sm-6 mb-3" onclick="populateAddressForm('${address.firstName}', '${address.lastName}', '${address.mobile}', '${address.lineOne}', '${address.lineTwo}', '${address.city.id}', '${address.postalCode}','${address.id}')">
            <div data-bs-toggle="collapse">
                <label class="card-radio-label mb-0">
                    <input type="radio" name="address" id="${address.id}" class="card-radio-input" value="${address.id}">
                    <div class="card-radio text-truncate p-3">
                        <h5 class="card-title mb-3" style="font-weight: bold;">${title}</h5>
                        <ul class="address-details mb-2">
                            <li>${address.firstName} ${address.lastName}</li>
                            <li>${address.mobile}</li>
                            <li>${address.lineOne}</li>
                            <li>${address.lineTwo}</li>
                            <li>${address.city.name}</li>
                            <li>${address.postalCode}</li>
                        </ul>
                    </div>
                </label>
            </div>
        </div>
    `;
}

function setInputsReadOnly() {
    document.getElementById("firstName").readOnly = true;
    document.getElementById("lastName").readOnly = true;
    document.getElementById("mobile").readOnly = true;
    document.getElementById("lineOne").readOnly = true;
    document.getElementById("lineTwo").readOnly = true;
    document.getElementById("selectCityCheckout").disabled = true; // Disable the select dropdown
    document.getElementById("zip-code").readOnly = true;
}

async function checkout() {
     let selectedAddressId = document.getElementById("selectedAddressId").value;
    let data = {
        selectedAddressId: selectedAddressId // Include the selected address ID
    };
    let dataJSON = JSON.stringify(data);
    console.log(dataJSON);
    const response = await fetch("CheckOut", {
        method: "POST",
        headers: { // Corrected 'header' to 'headers'
            "Content-Type": "application/json"
        },
        body: dataJSON
    });

    const popup = new Notification();
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            console.log(json);
            // PayHere Process
            payhere.startPayment(json.payhereJson);
        } else {
            popup.error({
                message: json.message
            });
        }
    } else {
        popup.error({
            message: "Something went wrong. Please try again!"
        });
    }
}



