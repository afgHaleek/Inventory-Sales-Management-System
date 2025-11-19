const productData = {};
let currentRowIndex = 0;

document.addEventListener('DOMContentLoaded', () => {
    const options = document.querySelectorAll('#productOptionsTemplate option[data-price]');
    options.forEach(option => {
        const id = option.value;
        const price = parseFloat(option.getAttribute('data-price'));
        if (id) productData[id] = price;
    });

    document.getElementById('globalDiscount').addEventListener('input', calculateAllTotals);

    addItemRow();
});

function addItemRow() {
    const template = document.getElementById('itemRowTemplate').content.cloneNode(true);
    const rowHTML = template.firstElementChild.outerHTML.replace(/__INDEX__/g, currentRowIndex);

    const container = document.getElementById('itemsContainer');
    container.insertAdjacentHTML('beforeend', rowHTML);

    const row = container.lastElementChild;
    const select = row.querySelector('.product-select');
    const priceDisplay = row.querySelector('.price-value');
    const priceInput = row.querySelector('.price-input');

    // Clone product options
    document.querySelectorAll('#productOptionsTemplate option').forEach(opt => {
        select.appendChild(opt.cloneNode(true));
    });

    select.addEventListener("change", function () {
        const selectedOption = this.options[this.selectedIndex];
        const price = parseFloat(selectedOption.dataset.price || 0);
        const stock = parseInt(selectedOption.dataset.stock || 0);

        priceDisplay.textContent = `${price.toFixed(2)}`;
        priceInput.value = price;

        row.querySelector(".stock-info").textContent = stock;

        updateRowTotals(row);
    });

    setupRowEventListeners(row);
    currentRowIndex++;
}

function setupRowEventListeners(row) {
    const select = row.querySelector('.product-select');
    const qty = row.querySelector('.quantity-input');
    const discount = row.querySelector('.item-discount-input');

    // Already handled select change in addItemRow()

    qty.addEventListener('input', () => updateRowTotals(row)); // ✅ Now does stock check too
    discount.addEventListener('input', () => updateRowTotals(row)); // ✅ Unified handler
}

function updateProductPrice(row, productId) {
    const price = productData[productId] || 0;
    row.querySelector('.price-value').textContent = price.toFixed(2);
    row.querySelector('.price-input').value = price;
}

function updateRowTotals(row) {
    const select = row.querySelector(".product-select");
    const selectedProductId = select.value;
    const price = parseFloat(row.querySelector(".price-input").value) || 0;
    const qtyInput = row.querySelector(".quantity-input");
    const discount = parseFloat(row.querySelector(".item-discount-input").value) || 0;
    const stock = parseInt(select.options[select.selectedIndex].dataset.stock) || 0;

    let currentQty = parseInt(qtyInput.value) || 0;

    // Calculate total quantity of this product across all rows
    let totalQtySelected = 0;
    document.querySelectorAll('.item-row').forEach(r => {
        const pid = r.querySelector(".product-select").value;
        if (pid === selectedProductId) {
            const q = parseInt(r.querySelector(".quantity-input").value) || 0;
            totalQtySelected += (r === row ? 0 : q); // exclude current row for now
        }
    });

    const remainingStock = stock - totalQtySelected;

    if (currentQty > remainingStock) {
        alert(`Only ${remainingStock} item(s) left in stock for this product.`);
        currentQty = remainingStock;
        qtyInput.value = currentQty;
    }

    const total = price * currentQty * (1 - discount / 100);
    row.querySelector(".total-value").textContent = total.toFixed(2);

    // Update visible stock info in the current row
    row.querySelector(".stock-info").textContent = remainingStock;

    calculateAllTotals();
}


function removeRow(btn) {
    btn.closest('tr').remove();
    calculateAllTotals();
}

function calculateAllTotals() {
    let subtotal = 0, totalDiscount = 0;
    document.querySelectorAll('.item-row').forEach(row => {
        const price = parseFloat(row.querySelector('.price-input').value) || 0;
        const qty = parseInt(row.querySelector('.quantity-input').value) || 0;
        const discount = parseFloat(row.querySelector('.item-discount-input').value) || 0;

        const itemSubtotal = price * qty;
        subtotal += itemSubtotal;
        totalDiscount += itemSubtotal * (discount / 100);
    });

    const globalDiscount = parseFloat(document.getElementById('globalDiscount').value) || 0;
    const globalDiscountAmount = (subtotal - totalDiscount) * (globalDiscount / 100);
    const grandTotal = subtotal - totalDiscount - globalDiscountAmount;

    document.getElementById('subtotal').textContent = subtotal.toFixed(2);
    document.getElementById('totalDiscount').textContent = (totalDiscount + globalDiscountAmount).toFixed(2);
    document.getElementById('grandTotal').textContent = grandTotal.toFixed(2);
}
