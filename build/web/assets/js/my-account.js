function loadDataHome() {
    getUserData();
    loadHeaderCart();
    loadHeaderWishlist();
    getCityData();
    getCityData2();
}

function reloadHeaders() {
    loadHeaderCart();
    loadHeaderWishlist();
}

// Expose the function globally
window.reloadHeaders = reloadHeaders;

async function getCityData() {
    const response = await fetch("CityData");
    if (response.ok) {
        const json = await response.json();
        const selectCity = document.getElementById("selectCity");
        json.forEach(city => {
            let option = document.createElement("option");
            option.innerHTML = city.name;
            option.value = city.id;
             selectCity.appendChild(option);
        });

    }
}
async function getCityData2() {
    const response = await fetch("CityData");
    if (response.ok) {
        const json = await response.json();
        const selectCity = document.getElementById("selectCityCheckout");
        json.forEach(city => {
            let option = document.createElement("option");
            option.innerHTML = city.name;
            option.value = city.id;
             selectCityCheckout.appendChild(option);
        });

    }
}

async function getUserData() {
    try {
        const response = await fetch("MyAccount");
        if (!response.ok)
            return;

        const user = await response.json();
        const usernameElement = document.getElementById("username");

        if (user.firstName && user.lastName && user.userStatus == 1) {
            document.getElementById('adminDashboardItem').style.display = 'block';

            usernameElement.innerHTML = `
                <a >
                    Hello, ${user.firstName} ${user.lastName}
                </a>
            `;
        } else if (user.firstName && user.lastName) {
            usernameElement.innerHTML = `
                <a >
                    Hello, ${user.firstName} ${user.lastName}
                </a>
            `;
        }
    } catch (error) {
        console.error("Error fetching user data:", error);
    }
}

async function getUserData2() {
    try {
        const response = await fetch("MyAccount");
        if (!response.ok)
            return;

        const user = await response.json();
        const username2Element = document.getElementById("username2");

        if (user.firstName && user.lastName && user.userStatus == 1) {

            username2Element.innerHTML = `
                <a >
                    Hello, ${user.firstName} ${user.lastName}
                </a>
            `;
        }
    } catch (error) {
        console.error("Error fetching user data:", error);
    }
}

async function getAddressesData() {
    const response = await fetch("MyAccount");
    if (response.ok) {
        const json = await response.json();

        if (json.hasOwnProperty("addressList") && json.addressList !== undefined) {
            const addressContainer = document.getElementById("addressContainer");
            addressContainer.innerHTML = ''; // Clear previous content

            // Separate default address and other addresses
            const defaultAddress = json.addressList.find(address => address.isDefault);
            const otherAddresses = json.addressList.filter(address => !address.isDefault);

            // Display default address first
            if (defaultAddress) {
                const defaultAddressCard = `
                    <div class="card rounded-0 border-0 border-bottom mb-5">
                        <div class="card-body">
                            <h5 class="card-title mb-3" style="font-weight: bold;">Default Address</h5>
                            <ul class="address-details mb-2">
                                <li>${defaultAddress.firstName} ${defaultAddress.lastName}</li>
                                <li>${defaultAddress.mobile}</li>
                                <li>${defaultAddress.lineOne}</li>
                                <li>${defaultAddress.lineTwo}</li>
                                <li>${defaultAddress.city.name}</li>
                                <li>${defaultAddress.postalCode}</li>
                            </ul>
                            <div class="col-12">
                                <a href="#" class="col-5 text-dark" style="font-weight: bold;" onclick="openEditModal(${defaultAddress.id})">Edit</a>
                                <a href="#" class="col-6 text-dark" style="font-weight: bold;"  onclick="deleteAddress(${defaultAddress.id})">Delete</a>
                            </div>
                        </div>
                    </div>
                `;
                addressContainer.insertAdjacentHTML('beforeend', defaultAddressCard);
            }

            // Display other addresses
            otherAddresses.forEach((address, index) => {
                const addressCard = `
                    <div class="card rounded-0 border-0 border-bottom mb-5">
                        <div class="card-body">
                            <h5 class="card-title mb-3" style="font-weight: bold;">Address ${index + 2}</h5>
                            <ul class="address-details mb-2">
                                <li>${address.firstName} ${address.lastName}</li>
                                <li>${address.mobile}</li>
                                <li>${address.lineOne}</li>
                                <li>${address.lineTwo}</li>
                                <li>${address.city.name}</li>
                                <li>${address.postalCode}</li>
                            </ul>
                            <div class="col-12">
                                <a href="#" class="col-5 text-dark" style="font-weight: bold;" onclick="openEditModal(${address.id})">Edit</a>
                                <a href="#" class="col-6 text-dark" style="font-weight: bold;"  onclick="deleteAddress(${address.id})">Delete</a>
                            </div>
                        </div>
                    </div>
                `;
                addressContainer.insertAdjacentHTML('beforeend', addressCard);
            });
        }
    }
}

async function addAddresses() {
    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const mobile = document.getElementById("mobile").value;
    const lineOne = document.getElementById("lineOne").value;
    const lineTwo = document.getElementById("lineTwo").value;
    const cityId = document.getElementById("selectCity").value;
    const postalCode = document.getElementById("postalCode").value;
    const isDefault = document.getElementById("isDefault").checked;

    const address = {
        firstName: firstName,
        lastName: lastName,
        mobile: mobile,
        lineOne: lineOne,
        lineTwo: lineTwo,
        cityId: cityId,
        postalCode: postalCode,
        isDefault: isDefault
    };

    const addressJson = JSON.stringify(address);

    const response = await fetch(
            "AddAddresses",
            {
                method: "POST",
                body: addressJson,
                headers: {
                    "Content-type": "application/json"
                }
            }

    );
    
    if (response.ok) { // success
        const popup = new Notification();
        const json = await response.json();
        if (json.status) { // if true
            popup.success({
                message: "Address added successfully!"
            });
            getAddressesData();
            document.getElementById("firstName").value = "";
            document.getElementById("lastName").value = "";
            document.getElementById("mobile").value = "";
            document.getElementById("lineOne").value = "";
            document.getElementById("lineTwo").value = "";
            document.getElementById("selectCity").value = 0;
            document.getElementById("postalCode").value = "";
            document.getElementById("isDefault").checked = false;
            
             getAddressesData();
           
        } else { // when status false
            showAlert(json.message); // Use showAlert to display the message
        }
    } else {
        showAlert("Registration failed. Please try again.");
    }
}

async function loadHeaderCart() {
    const popup = new Notification();
    const response = await fetch("LoadCartItems");
    const shoppingItemDropdown = document.getElementById("shopping-item-dropdown");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            const side_panel_cart_item_list = document.getElementById("side-panal-cart-item-list");

            side_panel_cart_item_list.innerHTML = "";

            let total = 0;
            let totalQty = 0;
            if (json.cartItems.length > 0) {
                json.cartItems.forEach(cart => {
                    let productSubTotal = cart.product.price * cart.qty;
                    total += productSubTotal;
                    totalQty += cart.qty;
                    let cartItem = `<li >
                                            <a  class="remove" title="Remove this item" onclick="removefromCart(${cart.product.id});"><i
                                                    class="lni lni-close"></i></a>
                                            <div class="cart-img-head">
                                                <a class="cart-img" href="single-product.html?id=${cart.product.id}"><img
                                                       src="product-images\\${cart.product.id}\\image1.png" alt="#"></a>
                                            </div>

                                            <div class="content">
                                                <h4><a href="single-product.html?id=${cart.product.id}">${cart.product.title}
                                                        </a></h4>
                                                <p class="quantity" id="header-cart-item-qty">${cart.qty} - <span class="amount">${new Intl.NumberFormat("en-US",
                            {minimumFractionDigits: 2})
                            .format(productSubTotal)}</span></p>
                                            </div>
                                        </li>`;
                    side_panel_cart_item_list.innerHTML += cartItem;
                });
                document.getElementById("cart-badge").textContent = totalQty;

                document.getElementById("cart-header-count").textContent =
                        `${totalQty} Item${totalQty !== 1 ? 's' : ''}`;
                console.log(total);
                document.getElementById("order-total-amount").innerHTML = "Rs. " + new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(total);
                
                shoppingItemDropdown.style.display = 'block';
            } else {
                
                shoppingItemDropdown.style.display = 'none';
            }
            
            


        } else {

        }
    } else {
        popup.error({
            message: "Cart Items loading failed..."
        });
    }

}

async function loadHeaderWishlist() {
    const popup = new Notification();
    const response = await fetch("LoadWishlistItems");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            let totalWishlistQty = 0;
            if (json.wishlistItems.length > 0) {
                json.wishlistItems.forEach(wishlist => {
                    let pwishlist = wishlist.product;
                    pwishlist = 1;
                    // Assuming wishlist has a quantity property
                    totalWishlistQty += pwishlist; // Accumulate the quantity
                });
                // Update the wishlist badge with the total quantity
                document.getElementById("wishlist-badge").textContent = totalWishlistQty;
            } else {
                // Handle case where wishlist loading failed
                console.error(json.message);
            }
        }
    } else {
        popup.error({
            message: "Wishlist Items loading failed..."
        });
    }
}

function openEditModal(addressId) {
    fetch(`GetAddress?id=${addressId}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Network response was not ok');
                }
                return response.json();
            })
            .then(data => {
                if (data.status) {
                    const address = data.address;
                    document.getElementById("editFirstName").value = address.firstName;
                    document.getElementById("editLastName").value = address.lastName;
                    document.getElementById("editMobile").value = address.mobile;
                    document.getElementById("editLineOne").value = address.lineOne;
                    document.getElementById("editLineTwo").value = address.lineTwo;
                    document.getElementById("editPostalCode").value = address.postalCode;
                    document.getElementById("editIsDefault").checked = address.isDefault;
                    document.getElementById("editAddressId").value = address.id; // Set the address ID

                    // Fetch the list of cities to populate the dropdown
                    fetch("CityData") // Adjust the endpoint as necessary
                            .then(cityResponse => {
                                if (!cityResponse.ok) {
                                    throw new Error('Network response was not ok');
                                }
                                return cityResponse.json();
                            })
                            .then(cityData => {
                                const citySelect = document.getElementById("editCitySelect");
                                citySelect.innerHTML = ''; // Clear existing options
                                cityData.forEach(city => {
                                    const option = document.createElement("option");
                                    option.value = city.id; // Assuming city has an id property
                                    option.textContent = city.name; // Assuming city has a name property
                                    citySelect.appendChild(option);
                                });
                                // Set the selected city
                                citySelect.value = address.city.id;
                            })
                            .catch(error => console.error("Error fetching city data:", error));

                    // Show the modal
                    const editAddressModal = new bootstrap.Modal(document.getElementById('editAddressModal'));
                    editAddressModal.show();
                } else {
                    console.error(data.message);
                }
            })
            .catch(error => console.error("Error fetching address data:", error));
}


async function updateAddress() {
    const address = {
        id: document.getElementById("editAddressId").value,
        firstName: document.getElementById("editFirstName").value.trim(),
        lastName: document.getElementById("editLastName").value.trim(),
        mobile: document.getElementById("editMobile").value.trim(),
        lineOne: document.getElementById("editLineOne").value.trim(),
        lineTwo: document.getElementById("editLineTwo").value.trim(),
        postalCode: document.getElementById("editPostalCode").value.trim(),
        cityId: document.getElementById("editCitySelect").value,
        isDefault: document.getElementById("editIsDefault").checked
    };

    const addressJson = JSON.stringify(address);
    const popup = new Notification();

    const response = await fetch("UpdateAddress", {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: addressJson
    });


    if (response.ok) {
        const result = await response.json();
        if (result.status) {
            popup.success({message: "Address updated successfully!"});
            getAddressesData(); // Refresh the addresses
            const editAddressModal = bootstrap.Modal.getInstance(document.getElementById('editAddressModal'));
            editAddressModal.hide();
            getAddressesData();
        } else {
            popup.error({message: result.message});
        }
    } else {
        popup.error({
            message: "Sign in failed. Please try again"
        });
    }

}

async function deleteAddress(addressId) {
    const popup = new Notification();
    const response = await fetch(`DeleteAddress?id=${addressId}`, {
        method: "DELETE"
    });
    if (response.ok) {
        const result = await response.json();
        if (result.status) {
            popup.success({message: "Address deleted successfully!"});
            getAddressesData(); // Refresh the address list
        } else {
            popup.error({message: result.message});
        }
    } else {
        popup.error({
            message: "Failed to delete address. Please try again."
        });
    }
}

async function perchesHistory() {

    const popup = new Notification();
    const response = await fetch("OrderLoadData");
    if (response.ok) {
        const json = await response.json();
        
        if (json.status) {
            console.log(json);
            loadPerchesHistory(json);
        } else {
        }
    } else {
        popup.error({
            message: "Something went wrong! Try again shortly"
        });
    }
}

function loadPerchesHistory(json) {
    const perches_history_table = document.getElementById("perches-histpry-table");
    perches_history_table.innerHTML = "";
    
    json.orderItems.forEach((item) => {
        let perches_histpry_table_rows = `
<tr >
                                                <td>${item.orderCode}</td>
                                                <td class="d-none d-xl-table-cell">${item.date}</td>
                                                <td class="d-none d-md-table-cell">${item.item}</td>
                                                <td class="d-none d-xl-table-cell">${item.qty}</td>
                                                 <td class="d-none d-md-table-cell">${item.total}</td>
                                                <td class="d-none d-md-table-cell">${item.status}</td>
                                               
                                                
                                </td>
                                            </tr>`;
        perches_history_table.innerHTML += perches_histpry_table_rows;
    });

}

function generateReport() {
    const table = document.getElementById("perches-histpry-table");
    const newWindow = window.open('', '', 'height=600,width=800');
    newWindow.document.write('<html><head><title>Perches History Report</title>');
    newWindow.document.write('<link rel="stylesheet" href="assets/css/bootstrap.min.css" />');
    newWindow.document.write('</head><body>');
    newWindow.document.write('<h1>Perches History Report</h1>');
    newWindow.document.write('<table border="1" style="width:100%; border-collapse: collapse;">');
    newWindow.document.write('<thead><tr><th>Order Id</th><th>Date</th><th>Item</th><th>Qty</th><th>Total(Rs.)</th><th>Status</th></tr></thead>');
    newWindow.document.write('<tbody>');
    
    Array.from(table.rows).forEach(row => {
        newWindow.document.write('<tr>');
        Array.from(row.cells).forEach(cell => {
            newWindow.document.write(`<td>${cell.innerHTML}</td>`);
        });
        newWindow.document.write('</tr>');
    });
    
    newWindow.document.write('</tbody></table>');
    newWindow.document.write('</body></html>');
    newWindow.document.close();
    newWindow.print();
}






