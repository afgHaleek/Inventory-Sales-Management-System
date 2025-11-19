function togglePasswordFields() {
    const toggle = document.getElementById("changePasswordToggle");
    const fields = document.getElementById("passwordFields");
    const inputs = fields.querySelectorAll("input");

    if (toggle.checked) {
        fields.style.display = "block";
        inputs.forEach(input => input.disabled = false);
    } else {
        fields.style.display = "none";
        inputs.forEach(input => {
            input.disabled = true;
            input.value = ""; // clear the field so service can skip password update
        });
    }
}
