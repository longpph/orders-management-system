(() => {
    "use strict";

    const TOAST_STORAGE_KEY = "oms_success_toast";

    const modal = document.getElementById("editOrderModal");
    const modalOrderIdSpan = document.getElementById("modalOrderId");
    const editOrderIdInput = document.getElementById("editOrderIdInput");
    const editOrderForm = document.getElementById("editOrderForm");
    const productTypeSelect = document.getElementById("editProductTypeId");
    const productSelect = document.getElementById("editProductId");
    const purchaseDateInput = document.getElementById("editPurchaseDate");
    const quantityInput = document.getElementById("editQuantity");
    const closeModalBtn = document.getElementById("closeModalBtn");
    const cancelModalBtn = document.getElementById("cancelModalBtn");
    const submitEditBtn = document.getElementById("submitEditBtn");
    const generalErrorBox = document.getElementById("modalGeneralError");
    const previewBox = document.getElementById("editTotalPreview");
    const previewValue = document.getElementById("editTotalPreviewValue");
    const toastBanner = document.getElementById("toastBanner");
    const toastBannerText = document.getElementById("toastBannerText");

    const errorFields = {
        productTypeId: {
            input: productTypeSelect,
            errorEl: document.getElementById("error-productTypeId")
        },
        productId: {
            input: productSelect,
            errorEl: document.getElementById("error-productId")
        },
        purchaseDate: {
            input: purchaseDateInput,
            errorEl: document.getElementById("error-purchaseDate")
        },
        quantity: {
            input: quantityInput,
            errorEl: document.getElementById("error-quantity")
        }
    };

    let currentProductsCache = [];
    let lastTriggerElement = null;

    function getCsrfHeaders() {
        const tokenMeta = document.querySelector('meta[name="_csrf"]');
        const headerMeta = document.querySelector('meta[name="_csrf_header"]');
        if (tokenMeta && headerMeta) {
            return { [headerMeta.content]: tokenMeta.content };
        }
        return {};
    }

    function showToastIfPresent() {
        const message = sessionStorage.getItem(TOAST_STORAGE_KEY);
        if (message && toastBanner && toastBannerText) {
            toastBannerText.textContent = message;
            toastBanner.hidden = false;
            sessionStorage.removeItem(TOAST_STORAGE_KEY);
            window.setTimeout(() => {
                toastBanner.hidden = true;
            }, 4500);
        }
    }

    function isoToVnDate(isoDate) {
        if (!isoDate || !/^\d{4}-\d{2}-\d{2}$/.test(isoDate)) {
            return "";
        }
        const [year, month, day] = isoDate.split("-");
        return `${day}/${month}/${year}`;
    }

    function vnToIsoDate(vnDate) {
        if (!vnDate || !/^\d{2}\/\d{2}\/\d{4}$/.test(vnDate.trim())) {
            return "";
        }
        const [day, month, year] = vnDate.trim().split("/");
        return `${year}-${month}-${day}`;
    }

    function initCalendarProxies() {
        document.querySelectorAll("[data-proxy-for]").forEach((button) => {
            const targetId = button.dataset.proxyFor;
            const textInput = document.getElementById(targetId);
            const dateProxy = document.querySelector(`.native-date-proxy[data-target="${targetId}"]`);
            if (!textInput || !dateProxy) {
                return;
            }

            button.addEventListener("click", () => {
                const iso = vnToIsoDate(textInput.value);
                if (iso) {
                    dateProxy.value = iso;
                }
                if (typeof dateProxy.showPicker === "function") {
                    dateProxy.showPicker();
                } else {
                    dateProxy.focus();
                    dateProxy.click();
                }
            });

            dateProxy.addEventListener("change", () => {
                if (dateProxy.value) {
                    textInput.value = isoToVnDate(dateProxy.value);
                    textInput.dispatchEvent(new Event("input", { bubbles: true }));
                }
            });
        });
    }

    function clearModalErrors() {
        generalErrorBox.hidden = true;
        generalErrorBox.textContent = "";
        Object.values(errorFields).forEach(({ input, errorEl }) => {
            if (input) {
                input.classList.remove("input--error");
            }
            if (errorEl) {
                errorEl.hidden = true;
                errorEl.textContent = "";
            }
        });
    }

    function showFieldErrors(fieldErrors, fallbackMessage) {
        clearModalErrors();
        let firstInvalidInput = null;
        if (fieldErrors && typeof fieldErrors === "object") {
            Object.entries(fieldErrors).forEach(([field, message]) => {
                const target = errorFields[field];
                if (target) {
                    target.input.classList.add("input--error");
                    target.errorEl.textContent = message;
                    target.errorEl.hidden = false;
                    if (!firstInvalidInput) {
                        firstInvalidInput = target.input;
                    }
                }
            });
        }
        if (firstInvalidInput) {
            firstInvalidInput.focus();
        } else if (fallbackMessage) {
            generalErrorBox.textContent = fallbackMessage;
            generalErrorBox.hidden = false;
        }
    }

    function formatUsd(amount) {
        if (!Number.isFinite(amount)) {
            return "0 USD";
        }
        const isWhole = Math.abs(amount - Math.round(amount)) < 0.0001;
        return amount.toLocaleString("en-US", {
            minimumFractionDigits: isWhole ? 0 : 2,
            maximumFractionDigits: 2
        }) + " USD";
    }

    function updateTotalPreview() {
        const selectedProductId = Number(productSelect.value);
        const qtyRaw = quantityInput.value.trim();
        const product = currentProductsCache.find((p) => p.id === selectedProductId);

        if (!product || !/^[1-9]\d*$/.test(qtyRaw)) {
            previewBox.hidden = true;
            return;
        }
        const total = Number(product.price) * Number(qtyRaw);
        previewValue.textContent = formatUsd(total);
        previewBox.hidden = false;
    }

    async function loadProductsByType(productTypeId, selectedProductId = null) {
        productSelect.disabled = true;
        productSelect.innerHTML = '<option value="">-- Đang tải sản phẩm... --</option>';
        currentProductsCache = [];

        if (!productTypeId) {
            productSelect.innerHTML = '<option value="">-- Chọn loại sản phẩm trước --</option>';
            productSelect.disabled = false;
            updateTotalPreview();
            return;
        }

        try {
            const response = await fetch(`/api/v1/products?productTypeId=${encodeURIComponent(productTypeId)}`, {
                headers: { Accept: "application/json" }
            });
            if (!response.ok) {
                throw new Error("Không thể tải danh sách sản phẩm.");
            }
            const products = await response.json();
            currentProductsCache = products;

            if (!Array.isArray(products) || products.length === 0) {
                productSelect.innerHTML = '<option value="">-- Không có sản phẩm thuộc loại này --</option>';
            } else {
                productSelect.innerHTML = "";
                products.forEach((product) => {
                    const option = document.createElement("option");
                    option.value = String(product.id);
                    option.textContent = `${product.name} (${formatUsd(Number(product.price))})`;
                    if (selectedProductId !== null && Number(selectedProductId) === Number(product.id)) {
                        option.selected = true;
                    }
                    productSelect.appendChild(option);
                });
            }
        } catch (err) {
            productSelect.innerHTML = '<option value="">-- Lỗi tải sản phẩm --</option>';
            generalErrorBox.textContent = err.message || "Không thể tải danh sách sản phẩm.";
            generalErrorBox.hidden = false;
        } finally {
            productSelect.disabled = false;
            updateTotalPreview();
        }
    }

    async function openEditModal(orderId, triggerEl) {
        lastTriggerElement = triggerEl || null;
        clearModalErrors();
        editOrderIdInput.value = String(orderId);
        modalOrderIdSpan.textContent = String(orderId);
        purchaseDateInput.value = "";
        quantityInput.value = "";
        previewBox.hidden = true;
        modal.hidden = false;
        document.body.style.overflow = "hidden";

        try {
            const response = await fetch(`/api/v1/orders/${encodeURIComponent(orderId)}`, {
                headers: { Accept: "application/json" }
            });
            if (!response.ok) {
                const errBody = await response.json().catch(() => null);
                throw new Error(errBody?.message || "Không thể tải thông tin đơn hàng.");
            }
            const order = await response.json();
            productTypeSelect.value = String(order.productTypeId);
            purchaseDateInput.value = order.purchaseDate || "";
            quantityInput.value = order.quantity != null ? String(order.quantity) : "";
            await loadProductsByType(order.productTypeId, order.productId);
            productTypeSelect.focus();
        } catch (err) {
            generalErrorBox.textContent = err.message || "Đã xảy ra lỗi khi tải thông tin đơn hàng.";
            generalErrorBox.hidden = false;
        }
    }

    function closeEditModal() {
        modal.hidden = true;
        document.body.style.overflow = "";
        clearModalErrors();
        if (lastTriggerElement && typeof lastTriggerElement.focus === "function") {
            lastTriggerElement.focus();
        }
    }

    async function handleEditSubmit(event) {
        event.preventDefault();
        clearModalErrors();

        const orderId = editOrderIdInput.value;
        const payload = {
            productTypeId: productTypeSelect.value ? Number(productTypeSelect.value) : null,
            productId: productSelect.value ? Number(productSelect.value) : null,
            purchaseDate: purchaseDateInput.value.trim(),
            quantity: quantityInput.value.trim()
        };

        submitEditBtn.disabled = true;
        submitEditBtn.textContent = "Đang lưu...";

        try {
            const response = await fetch(`/api/v1/orders/${encodeURIComponent(orderId)}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    Accept: "application/json",
                    ...getCsrfHeaders()
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                const errBody = await response.json().catch(() => null);
                showFieldErrors(
                    errBody?.fieldErrors,
                    errBody?.message || "Cập nhật đơn hàng thất bại. Vui lòng kiểm tra lại thông tin."
                );
                return;
            }

            sessionStorage.setItem(TOAST_STORAGE_KEY, `Cập nhật đơn hàng mã số ${orderId} thành công.`);
            closeEditModal();
            window.location.reload();
        } catch (err) {
            generalErrorBox.textContent = "Không thể kết nối đến máy chủ. Vui lòng thử lại.";
            generalErrorBox.hidden = false;
        } finally {
            submitEditBtn.disabled = false;
            submitEditBtn.textContent = "Sửa";
        }
    }

    document.addEventListener("DOMContentLoaded", () => {
        showToastIfPresent();
        initCalendarProxies();

        document.querySelectorAll(".btn-edit").forEach((button) => {
            button.addEventListener("click", () => {
                const orderId = button.dataset.orderId;
                if (orderId) {
                    openEditModal(orderId, button);
                }
            });
        });

        productTypeSelect.addEventListener("change", () => {
            loadProductsByType(productTypeSelect.value);
        });

        productSelect.addEventListener("change", updateTotalPreview);
        quantityInput.addEventListener("input", updateTotalPreview);

        editOrderForm.addEventListener("submit", handleEditSubmit);
        closeModalBtn.addEventListener("click", closeEditModal);
        cancelModalBtn.addEventListener("click", closeEditModal);

        modal.addEventListener("click", (event) => {
            if (event.target === modal) {
                closeEditModal();
            }
        });

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && !modal.hidden) {
                closeEditModal();
            }
        });
    });
})();
