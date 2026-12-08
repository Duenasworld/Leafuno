async function loadInventory() {
    const status = document.getElementById("inventory-status");

    try {
        const response = await fetch("/plant");
        if (!response.ok) {
            throw new Error("HTTP " + response.status);
        }

        const plants = await response.json();
        status.textContent = `Pflanzen im Bestand: ${plants.length}`;

        const list = document.getElementById("plant-list");

        for (const plant of plants) {
            const item = document.createElement("li");
            item.textContent = plant.personalName;
            list.append(item);
        }

    } catch {
        status.textContent = "Der Bestand konnte nicht geladen werden.";
    }
}

loadInventory();