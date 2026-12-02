const API = {
    insumos: "/api/insumos",
    alertas: "/api/estoque/alertas/validade"
};

const pageInfo = {
    overview: { title: "Visão geral" },
    insumos: { title: "Insumos" },
    estoque: { title: "Estoque & lotes" },
    rastreio: { title: "Rastreabilidade" }
};

const state = { insumos: [], alertas: [] };
const toastRegion = document.getElementById("toast-region");

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[character]);
}

function formatNumber(value) {
    if (value === null || value === undefined || value === "") return "—";
    return new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 3 }).format(Number(value));
}

function formatDate(value) {
    if (!value) return "—";
    const date = new Date(`${value}T00:00:00`);
    return Number.isNaN(date.getTime()) ? escapeHtml(value) : new Intl.DateTimeFormat("pt-BR").format(date);
}

function formatDateTime(value) {
    if (!value) return "—";
    const date = new Date(value);
    return Number.isNaN(date.getTime())
        ? escapeHtml(value)
        : new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" }).format(date);
}

function displayUnit(unit) {
    if (!unit) return "—";
    if (typeof unit === "object") return unit.sigla || unit.name || "—";
    const labels = { GRAMA: "g", QUILOGRAMA: "kg", MILILITRO: "ml", LITRO: "L", UNIDADE: "un" };
    return labels[unit] || unit;
}

function showToast(message, isError = false) {
    const toast = document.createElement("div");
    toast.className = `toast${isError ? " error" : ""}`;
    toast.textContent = message;
    toastRegion.append(toast);
    window.setTimeout(() => toast.remove(), 5500);
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body ? { "Content-Type": "application/json" } : {}),
            ...options.headers
        }
    });
    const text = await response.text();
    let body = null;
    if (text) {
        try {
            body = JSON.parse(text);
        } catch {
            body = text;
        }
    }
    if (!response.ok) {
        const message = body && typeof body === "object" && body.erro
            ? body.erro
            : typeof body === "string" && body
                ? body
                : `A requisição falhou (${response.status}).`;
        throw new Error(message);
    }
    return body;
}

async function runAction(button, action) {
    if (button) button.disabled = true;
    try {
        await action();
    } catch (error) {
        console.error(error);
        showToast(error instanceof Error ? error.message : "Não foi possível concluir a operação.", true);
    } finally {
        if (button) button.disabled = false;
    }
}

function showView(name) {
    if (!pageInfo[name]) return;
    document.querySelectorAll(".page-view").forEach(view => {
        const active = view.dataset.page === name;
        view.classList.toggle("active", active);
        view.hidden = !active;
    });
    document.querySelectorAll(".nav-item[data-view]").forEach(button => {
        button.classList.toggle("active", button.dataset.view === name);
    });
    document.getElementById("page-title").textContent = pageInfo[name].title;
}

function openDialog(id) {
    const dialog = document.getElementById(id);
    if (dialog && typeof dialog.showModal === "function") dialog.showModal();
}

function closeDialog(dialog) {
    if (dialog && dialog.open) dialog.close();
}

function showOrderStage(name) {
    const stages = document.querySelectorAll("[data-order-stage]");
    if (![...stages].some(stage => stage.dataset.orderStage === name)) return;

    stages.forEach(stage => {
        const active = stage.dataset.orderStage === name;
        stage.hidden = !active;
        stage.classList.toggle("active", active);
    });
    document.querySelectorAll("[data-order-screen]").forEach(button => {
        const active = button.dataset.orderScreen === name;
        button.classList.toggle("active", active);
        button.setAttribute("aria-pressed", String(active));
        if (active) button.setAttribute("aria-current", "step");
        else button.removeAttribute("aria-current");
    });
    document.querySelectorAll(".phone-content").forEach(content => {
        content.scrollTop = 0;
    });
}

function showAppView(name) {
    const showOrders = name === "orders";
    document.getElementById("orders-app").hidden = !showOrders;
    document.getElementById("stock-app").hidden = showOrders;
    document.querySelectorAll("[data-app-view]").forEach(button => {
        const active = button.dataset.appView === name;
        if (button.classList.contains("app-switch-button")) {
            button.classList.toggle("active", active);
            button.setAttribute("aria-pressed", String(active));
        }
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function renderInsumos() {
    document.getElementById("stat-insumos").textContent = state.insumos.length;
    const table = document.getElementById("insumos-table");
    if (!state.insumos.length) {
        table.innerHTML = '<tr><td class="table-empty" colspan="4">Nenhum insumo cadastrado. Use “Novo insumo” para começar.</td></tr>';
        return;
    }
    table.innerHTML = state.insumos.map(insumo => {
        const label = insumo.nome || "Insumo sem nome";
        const code = insumo.codigo || (insumo.id ? `ID ${insumo.id}` : "Sem código");
        return `<tr>
            <td><strong>${escapeHtml(label)}</strong><small>${escapeHtml(code)}</small></td>
            <td>${escapeHtml(displayUnit(insumo.unidadeMedida))}</td>
            <td>${formatNumber(insumo.quantidadeEstoque)}</td>
            <td>${formatNumber(insumo.quantidadeMinima)}</td>
        </tr>`;
    }).join("");
}

function renderAlertas() {
    document.getElementById("stat-alertas").textContent = state.alertas.length;
    const table = document.getElementById("alerts-table");
    if (!state.alertas.length) {
        table.innerHTML = '<tr><td class="table-empty" colspan="5">Nenhum lote disponível vence dentro deste período.</td></tr>';
        return;
    }
    table.innerHTML = state.alertas.map(alerta => {
        const days = Number(alerta.diasAteVencer);
        const status = days < 0
            ? ["Vencido", "urgent"]
            : days <= 2
                ? [`Vence em ${days} ${days === 1 ? "dia" : "dias"}`, "urgent"]
                : [`Vence em ${days} dias`, ""];
        return `<tr>
            <td><strong>${escapeHtml(alerta.nomeInsumo || alerta.codigoInsumo)}</strong><small>Lote ${escapeHtml(alerta.codigoLote)}</small></td>
            <td>${formatNumber(alerta.quantidadeDisponivel)} ${escapeHtml(displayUnit(alerta.unidadeMedida))}</td>
            <td>${formatDate(alerta.dataValidade)}</td>
            <td>${escapeHtml(alerta.fornecedorId || "—")}</td>
            <td><span class="status-pill ${status[1]}">${escapeHtml(status[0])}</span></td>
        </tr>`;
    }).join("");
}

async function loadInsumos() {
    const insumos = await request(API.insumos);
    if (!Array.isArray(insumos)) throw new Error("A API retornou uma lista de insumos inválida.");
    state.insumos = insumos;
    renderInsumos();
}

async function loadAlertas() {
    const input = document.getElementById("alert-days");
    const days = Number(input.value);
    if (!Number.isInteger(days) || days < 0) throw new Error("Informe um período de alerta válido (dias inteiros, a partir de zero).");
    document.getElementById("stat-days").textContent = days;
    const alertas = await request(`${API.alertas}?dias=${encodeURIComponent(days)}`);
    if (!Array.isArray(alertas)) throw new Error("A API retornou uma lista de alertas inválida.");
    state.alertas = alertas;
    renderAlertas();
}

function formValues(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function optionalValue(value) {
    return value === "" || value === undefined ? null : value;
}

function receivePayload(form) {
    const values = formValues(form);
    return {
        codigoLote: values.codigoLote.trim(),
        codigoInsumo: values.codigoInsumo.trim(),
        nomeInsumo: values.nomeInsumo.trim(),
        unidadeMedida: values.unidadeMedida,
        quantidade: Number(values.quantidade),
        dataEntrada: values.dataEntrada,
        dataValidade: values.dataValidade,
        dataTorra: optionalValue(values.dataTorra),
        fornecedorId: values.fornecedorId.trim(),
        recebidoPor: values.recebidoPor.trim()
    };
}

async function submitReceive(form, dialogId) {
    const lote = await request("/api/estoque/lotes", {
        method: "POST",
        body: JSON.stringify(receivePayload(form))
    });
    form.reset();
    closeDialog(document.getElementById(dialogId));
    showToast(`Lote ${lote?.codigoLote || "recebido"} registrado com sucesso.`);
    await loadAlertas();
}

async function submitConsume(form, dialogId) {
    const values = formValues(form);
    const consumos = await request("/api/estoque/consumos", {
        method: "POST",
        body: JSON.stringify({
            codigoInsumo: values.codigoInsumo.trim(),
            quantidade: Number(values.quantidade),
            pedidoId: values.pedidoId.trim(),
            clienteId: values.clienteId.trim(),
            responsavelId: values.responsavelId.trim()
        })
    });
    if (!Array.isArray(consumos)) throw new Error("A API não retornou os lotes consumidos.");
    const details = consumos.length
        ? consumos.map(item => `Lote ${escapeHtml(item.codigoLote)}: ${formatNumber(item.quantidade)} ${escapeHtml(displayUnit(item.unidadeMedida))}`).join("<br>")
        : "A API não registrou lotes para este consumo.";
    const result = document.getElementById("consume-result");
    if (result) {
        result.innerHTML = `<strong>Consumo registrado seguindo FEFO.</strong><br>${details}`;
        result.hidden = false;
    }
    form.reset();
    closeDialog(document.getElementById(dialogId));
    showToast("Consumo registrado seguindo a ordem FEFO.");
    await loadAlertas();
}

function showHistory(rows, code) {
    document.getElementById("history-code").textContent = `Lote ${code}`;
    const table = document.getElementById("history-table");
    if (!rows.length) {
        table.innerHTML = '<tr><td class="table-empty" colspan="5">Este lote ainda não tem movimentações registradas.</td></tr>';
        return;
    }
    const labels = {
        RECEBIMENTO: "Recebimento", CONSUMO: "Consumo", TORRAGEM: "Torra",
        ABERTURA: "Abertura", PERDA: "Perda", DESCARTE: "Descarte"
    };
    table.innerHTML = rows.map(row => `<tr>
        <td>${formatDateTime(row.ocorridoEm)}</td>
        <td><strong>${escapeHtml(labels[row.tipo] || row.tipo || "Movimentação")}</strong><small>#${escapeHtml(row.sequencia)}</small></td>
        <td>${formatNumber(row.quantidade)}</td>
        <td>${escapeHtml(row.responsavelId || "—")}</td>
        <td>${escapeHtml(row.observacao || row.pedidoId || "—")}</td>
    </tr>`).join("");
}

function showRecall(report) {
    const result = document.getElementById("recall-result");
    const consumos = Array.isArray(report.consumos) ? report.consumos : [];
    result.innerHTML = `<div class="recall-data">
        <dl>
            <div><dt>Lote</dt><dd>${escapeHtml(report.codigoLote)}</dd></div>
            <div><dt>Insumo</dt><dd>${escapeHtml(report.nomeInsumo || report.codigoInsumo)}</dd></div>
            <div><dt>Código do insumo</dt><dd>${escapeHtml(report.codigoInsumo)}</dd></div>
            <div><dt>Fornecedor</dt><dd>${escapeHtml(report.fornecedorId)}</dd></div>
        </dl>
        <h3>${consumos.length} ${consumos.length === 1 ? "consumo associado" : "consumos associados"}</h3>
        ${consumos.length
            ? consumos.map(item => `<div class="result-box"><strong>Pedido ${escapeHtml(item.pedidoId || "—")}</strong><br>Cliente ${escapeHtml(item.clienteId || "—")} · ${formatNumber(item.quantidade)} · ${formatDateTime(item.ocorridoEm)}</div>`).join("")
            : '<p class="empty-state">Nenhum consumo associado a este lote.</p>'}
    </div>`;
}

async function fetchHistory(code) {
    const rows = await request(`/api/estoque/lotes/${encodeURIComponent(code)}/historico`);
    if (!Array.isArray(rows)) throw new Error("A API retornou um histórico inválido.");
    showHistory(rows, code);
}

async function fetchRecall(code) {
    const report = await request(`/api/estoque/recall/${encodeURIComponent(code)}`);
    if (!report || typeof report !== "object") throw new Error("A API retornou um relatório de recall inválido.");
    showRecall(report);
}

function updateMovementFields() {
    const type = document.getElementById("movement-type").value;
    const dateField = document.getElementById("movement-date-field");
    const quantityField = document.getElementById("movement-quantity-field");
    const observationField = document.getElementById("movement-observation-field");
    const dateInput = dateField.querySelector("input");
    const quantityInput = quantityField.querySelector("input");
    const observationInput = observationField.querySelector("input");
    const requiresQuantity = type === "perdas" || type === "descartes";
    const requiresObservation = requiresQuantity;
    dateField.hidden = type !== "torragem";
    quantityField.hidden = !requiresQuantity;
    observationField.hidden = !requiresObservation;
    dateInput.required = type === "torragem";
    quantityInput.required = requiresQuantity;
    observationInput.required = requiresObservation;
}

document.querySelectorAll("[data-view]").forEach(button => {
    button.addEventListener("click", () => showView(button.dataset.view));
});

document.querySelectorAll("[data-app-view]").forEach(button => {
    button.addEventListener("click", () => showAppView(button.dataset.appView));
});

document.querySelectorAll("[data-order-screen]").forEach(button => {
    button.addEventListener("click", () => showOrderStage(button.dataset.orderScreen));
});

document.querySelectorAll("[data-open-dialog]").forEach(button => {
    button.addEventListener("click", () => openDialog(button.dataset.openDialog));
});

document.querySelectorAll("[data-close-dialog]").forEach(button => {
    button.addEventListener("click", () => closeDialog(button.closest("dialog")));
});

document.querySelectorAll("dialog").forEach(dialog => {
    dialog.addEventListener("click", event => {
        if (event.target === dialog) closeDialog(dialog);
    });
});

document.getElementById("refresh-insumos").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        await loadInsumos();
        showToast("Lista de insumos atualizada.");
    });
});

document.getElementById("refresh-alerts").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        await loadAlertas();
        showToast("Alertas de validade atualizados.");
    });
});

document.getElementById("insumo-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        await request(API.insumos, {
            method: "POST",
            body: JSON.stringify({
                nome: values.nome.trim(),
                unidadeMedida: values.unidadeMedida,
                quantidadeEstoque: Number(values.quantidadeEstoque),
                quantidadeMinima: Number(values.quantidadeMinima)
            })
        });
        form.reset();
        closeDialog(document.getElementById("insumo-dialog"));
        await loadInsumos();
        showToast("Insumo cadastrado com sucesso.");
    });
});

document.getElementById("receive-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitReceive(form, ""));
});

document.getElementById("quick-receive-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitReceive(form, "receive-dialog"));
});

document.getElementById("consume-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitConsume(form, ""));
});

document.getElementById("quick-consume-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitConsume(form, "consume-dialog"));
});

document.getElementById("trace-form").addEventListener("submit", event => {
    event.preventDefault();
    const code = document.getElementById("trace-code").value.trim();
    runAction(event.submitter, async () => {
        await fetchHistory(code);
        showToast(`Histórico do lote ${code} carregado.`);
    });
});

document.getElementById("recall-button").addEventListener("click", event => {
    const code = document.getElementById("trace-code").value.trim();
    if (!code) {
        document.getElementById("trace-code").focus();
        showToast("Informe o código do lote para consultar o recall.", true);
        return;
    }
    runAction(event.currentTarget, async () => {
        await fetchRecall(code);
        showToast(`Relatório de recall do lote ${code} carregado.`);
    });
});

document.getElementById("movement-type").addEventListener("change", updateMovementFields);

document.getElementById("movement-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    const code = document.getElementById("trace-code").value.trim();
    if (!code) {
        document.getElementById("trace-code").focus();
        showToast("Informe o código do lote antes de registrar a movimentação.", true);
        return;
    }
    const values = formValues(form);
    const type = values.tipo;
    const payload = {
        quantidade: values.quantidade ? Number(values.quantidade) : null,
        dataTorra: optionalValue(values.dataTorra),
        responsavelId: values.responsavelId.trim(),
        observacao: optionalValue(values.observacao?.trim())
    };
    runAction(form.querySelector('[type="submit"]'), async () => {
        await request(`/api/estoque/lotes/${encodeURIComponent(code)}/${type}`, {
            method: "POST",
            body: JSON.stringify(payload)
        });
        form.reset();
        updateMovementFields();
        await fetchHistory(code);
        await loadAlertas();
        showToast("Movimentação registrada no histórico do lote.");
    });
});

document.getElementById("today-label").textContent = new Intl.DateTimeFormat("pt-BR", {
    weekday: "short", day: "2-digit", month: "short", year: "numeric"
}).format(new Date());

updateMovementFields();
runAction(null, loadInsumos);
runAction(null, loadAlertas);
