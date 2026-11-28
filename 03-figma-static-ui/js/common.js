const CommonUI = {
    formatVND(amount) {
        return new Intl.NumberFormat("vi-VN", {
            style: "currency",
            currency: "VND",
        }).format(Number(amount) || 0);
    },

    showToast(message) {
        const toast = document.createElement("div");
        toast.textContent = message;
        toast.style.cssText =
            "position:fixed;right:20px;bottom:20px;background:#111827;color:#fff;padding:10px 16px;border-radius:8px;font-size:14px;z-index:1000;";
        document.body.appendChild(toast);
        setTimeout(() => toast.remove(), 2200);
    },

    switchSection(sectionId, activeBtn) {
        document.querySelectorAll("[data-section]").forEach((sec) => {
            sec.classList.toggle("is-hidden", sec.dataset.section !== sectionId);
        });

        document.querySelectorAll(".nav-btn").forEach((btn) => {
            btn.classList.remove("is-active");
        });

        if (activeBtn) {
            activeBtn.classList.add("is-active");
        }
    },

    filterTable(inputElement, tbodyId) {
        const keyword = (inputElement.value || "").trim().toLowerCase();
        const rows = document.querySelectorAll(`#${tbodyId} tr`);

        rows.forEach((row) => {
            const rowText = row.textContent.toLowerCase();
            row.classList.toggle("is-hidden", !rowText.includes(keyword));
        });
    },
};