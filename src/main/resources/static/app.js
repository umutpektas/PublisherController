let publishers = [];
let stores = [];
let publisherBudgets = {};
let selectedStoreId = null;

document.addEventListener("DOMContentLoaded", () => {
    const dateInput = document.getElementById("listingDate");
    if (dateInput) {
        dateInput.valueAsDate = new Date();
    }

    setupFormHandlers();
    loadAllData();
});

function switchTab(tabName) {
    document.querySelectorAll(".tab-btn").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.tab === tabName);
    });
    document.querySelectorAll(".tab-panel").forEach(panel => {
        panel.classList.toggle("active", panel.id === `tab-${tabName}`);
    });
}

function showToast(message) {
    const toast = document.getElementById("toast");
    if (!toast) return;
    toast.textContent = message;
    toast.classList.add("show");
    clearTimeout(toast._hideTimer);
    toast._hideTimer = setTimeout(() => toast.classList.remove("show"), 3400);
}

function escapeHtml(text) {
    if (text === null || text === undefined) return "";
    return String(text)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

async function extractErrorMessage(response, fallbackMessage) {
    try {
        const contentType = response.headers.get("content-type") || "";
        if (contentType.includes("application/json")) {
            const data = await response.json();
            if (data && (data.message || data.error)) {
                return `${fallbackMessage} (${response.status}: ${data.message || data.error})`;
            }
        } else {
            const text = await response.text();
            if (text && text.length < 160) {
                return `${fallbackMessage} (${response.status}: ${text})`;
            }
        }
    } catch (_) {
        // Ignore parse errors and use status fallback
    }
    return `${fallbackMessage} (HTTP ${response.status})`;
}

async function loadAllData() {
    const refreshBtn = document.getElementById("refreshBtn");
    if (refreshBtn) {
        refreshBtn.disabled = true;
        refreshBtn.textContent = "Refreshing...";
    }

    try {
        const [pubRes, storeRes] = await Promise.all([
            fetch("/api/publishers"),
            fetch("/api/stores")
        ]);

        if (!pubRes.ok) {
            throw new Error(await extractErrorMessage(pubRes, "Failed to load publishers"));
        }
        if (!storeRes.ok) {
            throw new Error(await extractErrorMessage(storeRes, "Failed to load digital stores"));
        }

        const pubData = await pubRes.json();
        const storeData = await storeRes.json();

        publishers = Array.isArray(pubData) ? pubData : [];
        stores = Array.isArray(storeData) ? storeData : [];

        if (selectedStoreId !== null && !stores.some(s => s.id === selectedStoreId)) {
            selectedStoreId = null;
        }

        publisherBudgets = {};
        await Promise.all(
            publishers.map(async (pub) => {
                try {
                    const res = await fetch(`/api/publishers/${pub.id}/total-budget`);
                    publisherBudgets[pub.id] = res.ok ? await res.json() : 0;
                } catch (_) {
                    publisherBudgets[pub.id] = 0;
                }
            })
        );

        populateDropdowns();
        renderKPIs();
        renderStoresAndListings();
        renderHierarchy();
        renderBuildsTable();
    } catch (err) {
        console.error("Failed to load data:", err);
        showToast(err.message || "Error connecting to Spring Boot server.");
    } finally {
        if (refreshBtn) {
            refreshBtn.disabled = false;
            refreshBtn.textContent = "Refresh Data";
        }
    }
}

function getAllGamesFlat() {
    const list = [];
    publishers.forEach(pub => {
        const studios = Array.isArray(pub.studios) ? pub.studios : [];
        studios.forEach(studio => {
            const games = Array.isArray(studio.games) ? studio.games : [];
            games.forEach(game => {
                list.push({
                    ...game,
                    studioName: studio.studioName || "Unknown Studio",
                    publisherName: pub.name || "Unknown Publisher"
                });
            });
        });
    });
    return list;
}

function setSelectHtml(elementId, html) {
    const el = document.getElementById(elementId);
    if (el) {
        el.innerHTML = html;
    }
}

function setTextContent(elementId, value) {
    const el = document.getElementById(elementId);
    if (el) {
        el.textContent = value;
    }
}

function populateDropdowns() {
    setSelectHtml(
        "studioPublisherSelect",
        publishers.length
            ? publishers.map(p => `<option value="${p.id}">#${p.id} - ${escapeHtml(p.name)}</option>`).join("")
            : `<option value="">Create a publisher first</option>`
    );

    const studios = [];
    publishers.forEach(p => {
        const pubStudios = Array.isArray(p.studios) ? p.studios : [];
        pubStudios.forEach(s => studios.push({ ...s, pubName: p.name }));
    });

    setSelectHtml(
        "gameStudioSelect",
        studios.length
            ? studios.map(s => `<option value="${s.id}">${escapeHtml(s.studioName)} (${escapeHtml(s.pubName)})</option>`).join("")
            : `<option value="">Create a studio first</option>`
    );

    const games = getAllGamesFlat();
    const gameOptions = games.length
        ? games.map(g => `<option value="${g.id}">#${g.id} - ${escapeHtml(g.title)} (${escapeHtml(g.studioName)})</option>`).join("")
        : `<option value="">Create a game first</option>`;

    setSelectHtml("listingGameSelect", gameOptions);
    setSelectHtml("buildGameSelect", gameOptions);

    setSelectHtml(
        "listingStoreSelect",
        stores.length
            ? stores.map(s => `<option value="${s.id}">${escapeHtml(s.storeName)} (${escapeHtml(s.platformType)} - ${s.commissionPercent}% cut)</option>`).join("")
            : `<option value="">Create a digital store first</option>`
    );
}

function renderKPIs() {
    const games = getAllGamesFlat();
    let totalListings = 0;
    games.forEach(g => {
        const listings = Array.isArray(g.storeListings) ? g.storeListings : [];
        totalListings += listings.length;
    });

    const totalBudget = Object.values(publisherBudgets).reduce((sum, val) => sum + Number(val || 0), 0);

    setTextContent("kpiPublishers", publishers.length);
    setTextContent("kpiGames", games.length);
    setTextContent("kpiStores", stores.length);
    setTextContent("kpiListings", totalListings);
    setTextContent("kpiBudget", `$${totalBudget.toLocaleString()}`);
}

function toggleStoreFilter(storeId) {
    if (selectedStoreId === storeId) {
        selectedStoreId = null;
    } else {
        selectedStoreId = storeId;
    }
    renderStoresAndListings();
}

function renderStoresAndListings() {
    const storesList = document.getElementById("storesList");
    if (storesList) {
        if (!stores.length) {
            storesList.innerHTML = `<p class="muted">No digital stores registered yet.</p>`;
        } else {
            storesList.innerHTML = stores.map(s => {
                const isSelected = selectedStoreId === s.id;
                const activeClass = isSelected ? " active" : "";
                const tooltip = isSelected
                    ? "Showing games on this store (click again to show all)"
                    : `Click to filter listings by ${escapeHtml(s.storeName)}`;
                return `
                    <div class="store-pill${activeClass}" title="${tooltip}" onclick="toggleStoreFilter(${s.id})">
                        <strong>${escapeHtml(s.storeName)}</strong>
                        <span class="muted"> &bull; ${escapeHtml(s.platformType)} &bull; ${s.commissionPercent}% cut</span>
                    </div>
                `;
            }).join("");
        }
    }

    const tbody = document.getElementById("listingsTableBody");
    if (!tbody) return;

    const searchInput = document.getElementById("listingSearchInput");
    const searchTerm = searchInput ? searchInput.value.trim().toLowerCase() : "";
    const rows = [];

    getAllGamesFlat().forEach(game => {
        const listings = Array.isArray(game.storeListings) ? game.storeListings : [];
        listings.forEach(listing => {
            if (selectedStoreId !== null) {
                const listingStoreId = listing.digitalStore ? listing.digitalStore.id : null;
                if (listingStoreId !== selectedStoreId) {
                    return;
                }
            }

            const storeName = listing.digitalStore ? listing.digitalStore.storeName : "Unknown Store";
            const platform = listing.digitalStore ? listing.digitalStore.platformType : "";

            if (searchTerm) {
                const matchesTitle = (game.title || "").toLowerCase().includes(searchTerm);
                const matchesStore = (storeName || "").toLowerCase().includes(searchTerm);
                if (!matchesTitle && !matchesStore) {
                    return;
                }
            }

            rows.push(`
                <tr>
                    <td>#${listing.id}</td>
                    <td title="${escapeHtml(game.title)}"><strong>${escapeHtml(game.title)}</strong></td>
                    <td title="${escapeHtml(storeName)} (${escapeHtml(platform)})">
                        <span class="badge badge-store">${escapeHtml(storeName)}</span>
                        <span class="muted">${escapeHtml(platform)}</span>
                    </td>
                    <td>$${Number(listing.price || 0).toFixed(2)}</td>
                    <td>${escapeHtml(listing.releaseDate)}</td>
                    <td class="action-cell-td">
                        <div class="action-cell">
                            ${listing.storeUrl ? `<a href="${escapeHtml(listing.storeUrl)}" target="_blank" rel="noopener noreferrer">Store Page</a>` : `<span></span>`}
                            <button type="button" class="btn-delete-x" title="Remove listing" aria-label="Remove listing" onclick="deleteListing(${listing.id})">&times;</button>
                        </div>
                    </td>
                </tr>
            `);
        });
    });

    if (rows.length) {
        tbody.innerHTML = rows.join("");
    } else if (selectedStoreId !== null) {
        const activeStore = stores.find(s => s.id === selectedStoreId);
        const activeStoreName = activeStore ? activeStore.storeName : "this store";
        tbody.innerHTML = `<tr><td colspan="6" class="muted">No matching games listed on ${escapeHtml(activeStoreName)}.</td></tr>`;
    } else if (searchTerm) {
        tbody.innerHTML = `<tr><td colspan="6" class="muted">No listings match "${escapeHtml(searchTerm)}".</td></tr>`;
    } else {
        tbody.innerHTML = `<tr><td colspan="6" class="muted">No active store listings yet.</td></tr>`;
    }
}

function renderHierarchy() {
    const container = document.getElementById("hierarchyContainer");
    if (!container) return;

    if (!publishers.length) {
        container.innerHTML = `<div class="card"><p class="muted">No publishers found. Add one above to get started.</p></div>`;
        return;
    }

    container.innerHTML = publishers.map(pub => {
        const budget = publisherBudgets[pub.id] || 0;
        const studios = Array.isArray(pub.studios) ? pub.studios : [];

        const studiosHtml = studios.map(studio => {
            const games = Array.isArray(studio.games) ? studio.games : [];

            const gamesHtml = games.map(game => {
                const contract = game.contract;
                const contractText = contract
                    ? `Contract <code>${escapeHtml(contract.contractCode)}</code> &bull; Dev Share: ${contract.developerSharePercent}% &bull; Advance: $${Number(contract.advanceBudget || 0).toLocaleString()}`
                    : `<span class="muted">No contract</span>`;

                const storeListings = Array.isArray(game.storeListings) ? game.storeListings : [];
                const storeBadges = storeListings.map(l =>
                    `<span class="badge badge-store">${escapeHtml(l.digitalStore ? l.digitalStore.storeName : "Store")} ($${Number(l.price || 0).toFixed(2)})</span>`
                ).join("");

                return `
                    <div class="game-row">
                        <div>
                            <strong>${escapeHtml(game.title)}</strong>
                            <span class="muted">(${escapeHtml(game.genre)} &bull; ${escapeHtml(game.targetPlatform)})</span>
                            <div style="margin-top:0.35rem; font-size:0.83rem;">${contractText}</div>
                        </div>
                        <div>
                            ${storeBadges || `<span class="muted" style="font-size:0.8rem;">Not listed on stores</span>`}
                        </div>
                    </div>
                `;
            }).join("");

            return `
                <div class="studio-box">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <strong>${escapeHtml(studio.studioName)}</strong>
                        <span class="muted">${escapeHtml(studio.country)} &bull; ${studio.teamSize} Developers</span>
                    </div>
                    ${gamesHtml || `<p class="muted" style="margin-top:0.5rem;">No games registered under this studio.</p>`}
                </div>
            `;
        }).join("");

        return `
            <div class="card">
                <div class="pub-header">
                    <div>
                        <h2 style="margin-bottom:0.15rem;">${escapeHtml(pub.name)}</h2>
                        <span class="muted">${escapeHtml(pub.headquarters)} &bull; <a href="${escapeHtml(pub.website)}" target="_blank" rel="noopener noreferrer">${escapeHtml(pub.website)}</a></span>
                    </div>
                    <div class="pub-actions">
                        <div style="text-align:right;">
                            <span class="kpi-label">Committed Budget</span>
                            <strong style="color:var(--success); font-size:1.2rem;">$${Number(budget).toLocaleString()}</strong>
                        </div>
                        <button type="button" class="btn btn-danger" data-pub-id="${pub.id}" data-pub-name="${escapeHtml(pub.name)}" onclick="handleDeletePublisherClick(this)">Delete Publisher</button>
                    </div>
                </div>
                ${studiosHtml || `<p class="muted">No studios assigned to this publisher yet.</p>`}
            </div>
        `;
    }).join("");
}

function renderBuildsTable() {
    const tbody = document.getElementById("buildsTableBody");
    if (!tbody) return;

    const searchInput = document.getElementById("buildSearchInput");
    const searchTerm = searchInput ? searchInput.value.trim().toLowerCase() : "";
    const rows = [];

    getAllGamesFlat().forEach(game => {
        const builds = Array.isArray(game.builds) ? game.builds : [];
        builds.forEach(build => {
            if (searchTerm) {
                const matchesTitle = (game.title || "").toLowerCase().includes(searchTerm);
                const matchesVersion = (build.versionTag || "").toLowerCase().includes(searchTerm);
                if (!matchesTitle && !matchesVersion) {
                    return;
                }
            }

            const statusClass = `badge-${(build.status || "alpha").toLowerCase()}`;
            rows.push(`
                <tr>
                    <td>#${build.id}</td>
                    <td title="${escapeHtml(game.title)}"><strong>${escapeHtml(game.title)}</strong></td>
                    <td><code>${escapeHtml(build.versionTag)}</code></td>
                    <td><span class="badge ${statusClass}">${escapeHtml(build.status)}</span></td>
                    <td>${build.fileSizeMb} MB</td>
                    <td><button type="button" class="btn btn-danger" onclick="deleteBuild(${build.id})">Delete</button></td>
                </tr>
            `);
        });
    });

    if (rows.length) {
        tbody.innerHTML = rows.join("");
    } else if (searchTerm) {
        tbody.innerHTML = `<tr><td colspan="6" class="muted">No builds match "${escapeHtml(searchTerm)}".</td></tr>`;
    } else {
        tbody.innerHTML = `<tr><td colspan="6" class="muted">No builds uploaded yet.</td></tr>`;
    }
}

function bindForm(formId, asyncSubmitHandler) {
    const form = document.getElementById(formId);
    if (!form) return;

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        const submitBtn = form.querySelector('button[type="submit"]');
        if (submitBtn) submitBtn.disabled = true;

        try {
            await asyncSubmitHandler(form);
        } catch (err) {
            console.error(`Error submitting ${formId}:`, err);
            showToast(err.message || "Request failed. Check server console.");
        } finally {
            if (submitBtn) submitBtn.disabled = false;
        }
    });
}

function setupFormHandlers() {
    bindForm("createStoreForm", async (form) => {
        const payload = {
            storeName: document.getElementById("storeName").value.trim(),
            platformType: document.getElementById("platformType").value,
            commissionPercent: parseFloat(document.getElementById("commissionPercent").value)
        };
        const res = await fetch("/api/stores", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not add digital store"));
        }
        form.reset();
        showToast("Digital store added.");
        await loadAllData();
    });

    bindForm("createListingForm", async (form) => {
        const gameId = document.getElementById("listingGameSelect").value;
        const storeId = document.getElementById("listingStoreSelect").value;
        if (!gameId || !storeId) {
            showToast("Please select both a game and a digital store.");
            return;
        }

        const numericGameId = Number(gameId);
        const numericStoreId = Number(storeId);
        const selectedGame = getAllGamesFlat().find(g => Number(g.id) === numericGameId);
        if (selectedGame && Array.isArray(selectedGame.storeListings)) {
            const alreadyListed = selectedGame.storeListings.some(
                l => l.digitalStore && Number(l.digitalStore.id) === numericStoreId
            );
            if (alreadyListed) {
                const storeObj = stores.find(s => Number(s.id) === numericStoreId);
                const storeLabel = storeObj ? storeObj.storeName : "this store";
                showToast(`"${selectedGame.title}" is already listed on ${storeLabel}.`);
                return;
            }
        }

        const payload = {
            price: parseFloat(document.getElementById("listingPrice").value),
            releaseDate: document.getElementById("listingDate").value,
            storeUrl: document.getElementById("listingUrl").value.trim()
        };
        const res = await fetch(`/api/games/${gameId}/stores/${storeId}/listings`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not publish listing"));
        }
        form.reset();
        const dateInput = document.getElementById("listingDate");
        if (dateInput) dateInput.valueAsDate = new Date();
        showToast("Game published to store.");
        await loadAllData();
    });

    bindForm("createPublisherForm", async (form) => {
        const payload = {
            name: document.getElementById("pubName").value.trim(),
            headquarters: document.getElementById("pubHq").value.trim(),
            website: document.getElementById("pubWebsite").value.trim()
        };
        const res = await fetch("/api/publishers", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not add publisher"));
        }
        form.reset();
        showToast("Publisher added.");
        await loadAllData();
    });

    bindForm("createStudioForm", async (form) => {
        const publisherId = document.getElementById("studioPublisherSelect").value;
        if (!publisherId) {
            showToast("Create a publisher first.");
            return;
        }
        const payload = {
            studioName: document.getElementById("studioName").value.trim(),
            country: document.getElementById("studioCountry").value.trim(),
            teamSize: parseInt(document.getElementById("studioSize").value, 10)
        };
        const res = await fetch(`/api/publishers/${publisherId}/studios`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not add developer studio"));
        }
        form.reset();
        showToast("Developer studio added.");
        await loadAllData();
    });

    bindForm("createGameForm", async (form) => {
        const studioId = document.getElementById("gameStudioSelect").value;
        if (!studioId) {
            showToast("Create a developer studio first.");
            return;
        }
        const payload = {
            title: document.getElementById("gameTitle").value.trim(),
            genre: document.getElementById("gameGenre").value.trim(),
            targetPlatform: document.getElementById("gamePlatform").value.trim(),
            contract: {
                contractCode: document.getElementById("contractCode").value.trim(),
                developerSharePercent: parseFloat(document.getElementById("devShare").value),
                advanceBudget: parseFloat(document.getElementById("advanceBudget").value),
                exclusive: document.getElementById("contractExclusive").checked
            }
        };
        const res = await fetch(`/api/studios/${studioId}/games`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not create game and contract"));
        }
        form.reset();
        const exclusiveBox = document.getElementById("contractExclusive");
        if (exclusiveBox) exclusiveBox.checked = true;
        showToast("Game and contract created.");
        await loadAllData();
    });

    bindForm("createBuildForm", async (form) => {
        const gameId = document.getElementById("buildGameSelect").value;
        if (!gameId) {
            showToast("Create a game first.");
            return;
        }
        const payload = {
            versionTag: document.getElementById("buildVersion").value.trim(),
            status: document.getElementById("buildStatus").value,
            fileSizeMb: parseFloat(document.getElementById("buildSize").value),
            changelog: document.getElementById("buildChangelog").value.trim()
        };
        const res = await fetch(`/api/games/${gameId}/builds`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not submit build"));
        }
        form.reset();
        showToast("Build submitted.");
        await loadAllData();
    });
}

function handleDeletePublisherClick(buttonEl) {
    const publisherId = buttonEl.getAttribute("data-pub-id");
    const publisherName = buttonEl.getAttribute("data-pub-name") || "Publisher";
    deletePublisher(publisherId, publisherName);
}

async function deletePublisher(publisherId, publisherName) {
    if (!confirm(`Delete publisher "${publisherName}" and all of its studios, games, and listings?`)) {
        return;
    }
    try {
        const res = await fetch(`/api/publishers/${publisherId}`, { method: "DELETE" });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not delete publisher"));
        }
        showToast(`Publisher "${publisherName}" deleted.`);
        await loadAllData();
    } catch (err) {
        console.error("Delete publisher failed:", err);
        showToast(err.message || "Could not delete publisher.");
    }
}

async function deleteListing(listingId) {
    try {
        const res = await fetch(`/api/listings/${listingId}`, { method: "DELETE" });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not remove listing"));
        }
        showToast(`Listing #${listingId} removed.`);
        await loadAllData();
    } catch (err) {
        console.error("Delete listing failed:", err);
        showToast(err.message || "Could not remove listing.");
    }
}

async function deleteBuild(buildId) {
    try {
        const res = await fetch(`/api/builds/${buildId}`, { method: "DELETE" });
        if (!res.ok) {
            throw new Error(await extractErrorMessage(res, "Could not delete build"));
        }
        showToast(`Build #${buildId} deleted.`);
        await loadAllData();
    } catch (err) {
        console.error("Delete build failed:", err);
        showToast(err.message || "Could not delete build.");
    }
}