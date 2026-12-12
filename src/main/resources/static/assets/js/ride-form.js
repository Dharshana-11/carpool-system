document.addEventListener("DOMContentLoaded", function () {
  var MAX_STOPS = 10;
  var list = document.getElementById("stops-list");
  var addBtn = document.getElementById("add-stop");

  function refreshStops() {
    var rows = list.querySelectorAll(".stop-row");
    rows.forEach(function (row, i) {
      row.querySelector(".stop-number").textContent = i + 1;
      var input = row.querySelector("input");
      input.name = "stops[" + i + "]";
      input.setAttribute("aria-label", "Intermediate stop " + (i + 1));
    });
    addBtn.disabled = rows.length >= MAX_STOPS;
  }

  if (list && addBtn) {
    addBtn.addEventListener("click", function () {
      var row = document.createElement("div");
      row.className = "stop-row";

      var num = document.createElement("span");
      num.className = "stop-number";

      var input = document.createElement("input");
      input.type = "text";
      input.maxLength = 150;
      input.className = "form-control";
      input.placeholder = "Stop name";

      var remove = document.createElement("button");
      remove.type = "button";
      remove.className = "btn btn-outline btn-small remove-stop";
      remove.textContent = "Remove";

      row.appendChild(num);
      row.appendChild(input);
      row.appendChild(remove);
      list.appendChild(row);
      refreshStops();
      input.focus();
    });

    // One listener handles Remove buttons for both server-rendered and new rows
    list.addEventListener("click", function (e) {
      if (e.target.classList.contains("remove-stop")) {
        e.target.closest(".stop-row").remove();
        refreshStops();
      }
    });

    refreshStops();
  }

  // Vehicle capacity hint and seat limit
  var vehicle = document.getElementById("vehicleId");
  var seats = document.getElementById("totalSeats");
  var hint = document.getElementById("capacity-hint");

  function updateCapacity() {
    if (!vehicle || !seats || !hint) {
      return;
    }
    var opt = vehicle.options[vehicle.selectedIndex];
    var cap = opt ? opt.getAttribute("data-capacity") : null;
    if (cap) {
      seats.max = cap;
      hint.textContent = "This vehicle seats up to " + cap + ".";
    } else {
      seats.removeAttribute("max");
      hint.textContent = "";
    }
  }
  if (vehicle) {
    vehicle.addEventListener("change", updateCapacity);
    updateCapacity();
  }

  // Block past dates in the date picker (the server checks again)
  var dateInput = document.getElementById("departureDate");
  if (dateInput) {
    var now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    dateInput.min = now.toISOString().slice(0, 10);
  }
});
