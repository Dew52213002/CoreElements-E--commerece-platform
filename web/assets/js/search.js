async function loadSearchProductData(firstResult = 0) {
    const popup = new Notification();
    const response = await fetch(`LoadSearchData?firstResult=${firstResult}&pageSize=9`);
    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            // Only load options on first load (when firstResult is 0)
            if (firstResult === 0) {
                loadOptions("category", json.categoryList, "name");
                loadOptions("brand", json.brandList, "name");
                loadOptions("productType", json.productTypeList, "type");
                loadOptions("color", json.colorList, "value");
                loadOptions("size", json.sizeList, "value");
            }
            updateProductView(json);
            
            // Generate pagination for initial load
            const totalProducts = json.totalCount || 0;
            const currentPage = Math.floor(firstResult / 9) + 1;
            const totalPages = Math.ceil(totalProducts / 9);
            generatePagination(currentPage, totalPages, true); // true indicates this is initial load
        } else {
            popup.error({message: "Something went wrong"});
        }
    } else {
        popup.error({message: "Something went wrong"});
    }
}

document.addEventListener("DOMContentLoaded", function () {
    const urlParams = new URLSearchParams(window.location.search);
    const categoryParam = urlParams.get("category");

    if (categoryParam) {
        // Wait until data is loaded
        const checkAndSelectCategory = setInterval(() => {
            const categoryItems = document.querySelectorAll("#category-options li");
            if (categoryItems.length > 0) {
                categoryItems.forEach(li => {
                    const a = li.querySelector("a");
                    if (a && a.textContent.trim().toLowerCase() === categoryParam.toLowerCase()) {
                        li.click(); // Simulate click
                    }
                });
                clearInterval(checkAndSelectCategory);
            }
        }, 100);
    }
});

function updateProductView(json) {
    const container = document.getElementById("search-page-product-container");
    container.innerHTML = "";
    if (json.productList && json.productList.length > 0) {
        json.productList.forEach(item => {
            let product_card = `
                <div class="col-lg-4 col-md-6 col-12">
                    <div class="single-product">
                        <div class="product-image">
                            <a href="single-product.html?id=${item.id}">
                                <img src="product-images/${item.id}/image1.png" >
                            </a>
                            <div class="button">
                                <a class="btn" onclick="addToWishlist(${item.id});"><i class="lni lni-heart"></i></a>
                            </div>
                        </div>
                        <div class="product-info"><h4 class="title">
                                <a href="single-product.html?id=${item.id}">${item.title}</a>
                            </h4>
                            <span class="similer-product-brand">Brand: ${item.brand.name}</span><span class="category" id="similer-product-color">Color: ${item.color.value}</span>
                                <span class="category" id="similer-product-size">Size: ${item.size.value}</span>
                            
            
            
                            <div class="price mt-0">
                                <span class="current-price">Rs. ${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item.price)}</span>
                            </div>
                        </div>
                    </div>
                </div>`;
            container.innerHTML += product_card; // Append the product card to the container
        });
    } else {
        // If no products found, display a message
        container.innerHTML = '<p>No products found.</p>';
    }
}

function loadOptions(prefix, dataList, property) {
    let options = document.getElementById(prefix + "-options");
    let li = document.getElementById(prefix + "-li");
    options.innerHTML = "";

    dataList.forEach(item => {
        let li_clone = li.cloneNode(true);
        li_clone.querySelector("#" + prefix + "-a").innerHTML = item[property];

        li_clone.addEventListener("click", function () {
            // If prefix is one of the single-selection filters like color, size, etc.
            if (prefix === "color" || prefix === "size" || prefix === "brand" || prefix === "productType" || prefix === "category") {
                // Deactivate all other items
                const siblings = options.querySelectorAll("li");
                siblings.forEach(sibling => {
                    sibling.classList.remove("active");
                    const icon = sibling.querySelector("i");
                    if (icon) {
                        icon.classList.remove("fa-square");
                        icon.classList.add("fa-square-o");
                    }
                });

                // Activate only the clicked one
                li_clone.classList.add("active");
                const icon = li_clone.querySelector("i");
                if (icon) {
                    icon.classList.remove("fa-square-o");
                    icon.classList.add("fa-square");
                }
            } else {
                // For multi-select filters (if any), toggle instead
                li_clone.classList.toggle("active");
                const icon = li_clone.querySelector("i");
                if (icon) {
                    icon.classList.toggle("fa-square-o");
                    icon.classList.toggle("fa-square");
                }
            }
            searchProduct(0); // Reset to first page when filters change
        });
        options.appendChild(li_clone);
    });
}

function searchByName() {
    const input = document.getElementById("searchProductName").value.toLowerCase().trim();
    const container = document.getElementById("search-page-product-container");
    const products = container.querySelectorAll(".single-product");

    let foundAny = false;

    products.forEach(product => {
        const titleElement = product.querySelector(".title a");
        const titleText = titleElement.textContent.toLowerCase();

        if (titleText.includes(input)) {
            product.closest(".col-lg-4").style.display = "";
            foundAny = true;
        } else {
            product.closest(".col-lg-4").style.display = "none";
        }
    });

    // Show 'no products found' message if nothing matches
    const noResultsMsgId = "no-results-message";
    let existingMsg = document.getElementById(noResultsMsgId);

    if (!foundAny) {
        if (!existingMsg) {
            const msg = document.createElement("p");
            msg.id = noResultsMsgId;
            msg.className = "text-center w-100";
            msg.innerText = "No products found.";
            container.appendChild(msg);
        }
    } else {
        if (existingMsg) {
            existingMsg.remove();
        }
    }
}

async function searchProduct(firstResult) {
    const popup = new Notification();

    const category_name = document.querySelector("#category-options .active a")?.innerText;
    const brand_name = document.querySelector("#brand-options .active span")?.innerText;
    const color_name = document.querySelector("#color-options .active span")?.innerText;
    const size_value = document.querySelector("#size-options .active span")?.innerText;
    const productType_value = document.querySelector("#productType-options .active span")?.innerText;

    const price_range_start = $("#slider-range").slider("values", 0);
    const price_range_end = $("#slider-range").slider("values", 1);

    const data = {
        firstResult: firstResult,
        pageSize: 9,
        categoryName: category_name,
        brandName: brand_name,
        colorName: color_name,
        sizeName: size_value,
        productTypeName: productType_value,
        priceStart: price_range_start,
        priceEnd: price_range_end
    };

    try {
        const response = await fetch("SearchProducts", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(data)
        });

        const json = await response.json();

        if (json.status) {
            updateProductView(json);

            // Generate pagination
            const totalProducts = json.totalCount || 0;
            const currentPage = Math.floor(firstResult / 9) + 1;
            const totalPages = Math.ceil(totalProducts / 9);

            generatePagination(currentPage, totalPages, false); // false indicates this is search result
            popup.success({message: "Products updated successfully."});
        } else {
            popup.error({message: "Something went wrong. Please try again later."});
        }
    } catch (error) {
        popup.error({message: "Network error. Please try again later."});
    }
}

function generatePagination(currentPage, totalPages, isInitialLoad = false) {
    const container = document.getElementById("pagination-container");
    container.innerHTML = "";

    if (totalPages <= 1)
        return;

    const nav = document.createElement("nav");
    nav.setAttribute("aria-label", "Page navigation");
    const ul = document.createElement("ul");
    ul.className = "pagination";

    // Previous button
    const prevLi = document.createElement("li");
    prevLi.className = "page-item" + (currentPage === 1 ? " disabled" : "");
    const prevLink = document.createElement(currentPage === 1 ? "span" : "a");
    prevLink.className = "page-link";
    prevLink.setAttribute("aria-label", "Previous");
    if (currentPage !== 1) {
        prevLink.href = "#";
        prevLink.addEventListener("click", (e) => {
            e.preventDefault();
            const targetPage = (currentPage - 2) * 9;
            if (isInitialLoad || !hasActiveFilters()) {
                loadSearchProductData(targetPage);
            } else {
                searchProduct(targetPage);
            }
        });
    } else {
        prevLink.setAttribute("tabindex", "-1");
        prevLink.setAttribute("aria-disabled", "true");
    }
    prevLink.innerHTML = "&laquo;";
    prevLi.appendChild(prevLink);
    ul.appendChild(prevLi);

    // Numbered page links
    for (let i = 1; i <= totalPages; i++) {
        const li = document.createElement("li");
        li.className = "page-item" + (i === currentPage ? " active" : "");
        const a = document.createElement(i === currentPage ? "span" : "a");
        a.className = "page-link";
        if (i !== currentPage) {
            a.href = "#";
            a.addEventListener("click", (e) => {
                e.preventDefault();
                const targetPage = (i - 1) * 9;
                if (isInitialLoad || !hasActiveFilters()) {
                    loadSearchProductData(targetPage);
                } else {
                    searchProduct(targetPage);
                }
            });
        } else {
            a.setAttribute("aria-current", "page");
        }
        a.innerText = i;
        li.appendChild(a);
        ul.appendChild(li);
    }

    // Next button
    const nextLi = document.createElement("li");
    nextLi.className = "page-item" + (currentPage === totalPages ? " disabled" : "");
    const nextLink = document.createElement(currentPage === totalPages ? "span" : "a");
    nextLink.className = "page-link";
    nextLink.setAttribute("aria-label", "Next");
    if (currentPage !== totalPages) {
        nextLink.href = "#";
        nextLink.addEventListener("click", (e) => {
            e.preventDefault();
            const targetPage = currentPage * 9;
            if (isInitialLoad || !hasActiveFilters()) {
                loadSearchProductData(targetPage);
            } else {
                searchProduct(targetPage);
            }
        });
    } else {
        nextLink.setAttribute("tabindex", "-1");
        nextLink.setAttribute("aria-disabled", "true");
    }
    nextLink.innerHTML = "&raquo;";
    nextLi.appendChild(nextLink);
    ul.appendChild(nextLi);

    nav.appendChild(ul);
    container.appendChild(nav);
}

// Helper function to check if any filters are active
function hasActiveFilters() {
    const activeFilters = document.querySelectorAll("#category-options .active, #brand-options .active, #color-options .active, #size-options .active, #productType-options .active");
    const searchInput = document.getElementById("searchProductName").value.trim();
    const priceStart = $("#slider-range").slider("values", 0);
    const priceEnd = $("#slider-range").slider("values", 1);
    const defaultMin = $("#slider-range").slider("option", "min");
    const defaultMax = $("#slider-range").slider("option", "max");
    
    return activeFilters.length > 0 || searchInput.length > 0 || priceStart !== defaultMin || priceEnd !== defaultMax;
}

// Price slider change listener
$(function () {
    $("#slider-range").on("slidestop", function () {
        searchProduct(0);
    });
});