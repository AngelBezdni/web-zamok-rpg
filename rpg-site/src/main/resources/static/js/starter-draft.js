(function () {
    const form = document.getElementById("starterDraft");
    if (!form) {
        return;
    }
    const picked = [];
    const count = document.getElementById("starterCount");
    const submit = document.getElementById("starterSubmit");
    const holder = document.getElementById("starterPicked");

    function refresh() {
        count.textContent = "Выбрано " + picked.length + " из 5";
        submit.disabled = picked.length !== 5;
        holder.innerHTML = "";
        picked.forEach(function (id) {
            const input = document.createElement("input");
            input.type = "hidden";
            input.name = "catalogIds";
            input.value = id;
            holder.appendChild(input);
        });
        document.querySelectorAll(".starter-card").forEach(function (card) {
            const on = picked.indexOf(card.getAttribute("data-id")) >= 0;
            card.classList.toggle("picked", on);
        });
    }

    document.querySelectorAll(".starter-card").forEach(function (card) {
        card.addEventListener("click", function () {
            const id = card.getAttribute("data-id");
            const back = card.querySelector(".starter-back");
            const face = card.querySelector(".starter-face");
            back.hidden = true;
            face.hidden = false;
            card.classList.add("revealed");
            const index = picked.indexOf(id);
            if (index >= 0) {
                picked.splice(index, 1);
            } else if (picked.length < 5) {
                picked.push(id);
            }
            refresh();
        });
    });

    form.addEventListener("submit", function (event) {
        if (picked.length !== 5) {
            event.preventDefault();
        }
    });

    refresh();
})();
