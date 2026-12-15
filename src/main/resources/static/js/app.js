if (document.querySelector("#offering-rows")) {
    const rows = document.querySelector("#offering-rows");
    const add = document.querySelector("#add-offering");
    const prototypeRow = rows.firstElementChild.cloneNode(true);

    function renumberRows() {
        Array.from(rows.children).forEach((row, index) => {
            row.querySelectorAll("select").forEach((select) => {
                select.name = `offerings[${index}].${select.dataset.field}`;
                select.id = `offering-${index}-${select.dataset.field}`;
            });
        });
    }

    add.hidden = false;
    rows.querySelectorAll("[data-remove-offering]").forEach((button) => {
        button.hidden = false;
    });

    add.addEventListener("click", () => {
        const row = prototypeRow.cloneNode(true);
        row.querySelectorAll("select").forEach((select) => {
            select.value = "";
        });
        row.querySelector("[data-remove-offering]").hidden = false;
        rows.append(row);
        renumberRows();
        row.querySelector("select").focus();
    });

    rows.addEventListener("click", (event) => {
        const button = event.target.closest("[data-remove-offering]");
        if (button) {
            const row = button.closest("[data-offering-row]");
            const neighbor = row.nextElementSibling || row.previousElementSibling;
            row.remove();
            renumberRows();
            (neighbor?.querySelector("select") || add).focus();
        }
    });
}

document.querySelectorAll("form[data-confirm]").forEach(form => {
    form.addEventListener("submit", event => {
        if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    });
});

document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(element => {
    if (window.bootstrap) new bootstrap.Tooltip(element);
});

const cv = document.querySelector("#cv");
cv?.addEventListener("change", () => {
    const file = cv.files[0];
    cv.setCustomValidity(file && (!/\.pdf$/i.test(file.name) || file.size > 5 * 1024 * 1024)
        ? "Hãy chọn tệp PDF tối đa 5 MB." : "");
    cv.reportValidity();
});

document.querySelectorAll(".flash-area .toast").forEach(element => {
    if (window.bootstrap) bootstrap.Toast.getOrCreateInstance(element, {delay: 8000}).show();
});

document.querySelectorAll("[data-demo-user]").forEach(button => {
    button.addEventListener("click", () => {
        document.querySelector("#email").value = button.dataset.demoUser + "@tutormatch.vn";
        document.querySelector("#password").value = "password123";
        document.querySelector("#password").form.querySelector("[type=submit]").focus();
    });
});

const teachingMode = document.querySelector("#filters #mode");
if (teachingMode) {
    const city = document.querySelector("#city");
    function updateCityFilter() {
        city.disabled = teachingMode.value !== "IN_PERSON";
    }
    teachingMode.addEventListener("change", updateCityFilter);
    updateCityFilter();
}

const bookingOffering = document.querySelector("#offering");
const savedOffering = document.querySelector("#saved-offering");
if (bookingOffering && savedOffering) {
    savedOffering.form.addEventListener("submit", () => {
        savedOffering.value = bookingOffering.value;
    });
}
