const API = {
    insumos: "/api/insumos",
    alertas: "/api/estoque/alertas/validade",
    cardapio: "/api/cardapio",
    pedidos: "/api/pedidos"
};

const pageInfo = {
    overview: { title: "Visão geral" },
    insumos: { title: "Insumos" },
    estoque: { title: "Estoque & lotes" },
    rastreio: { title: "Rastreabilidade" }
};

const state = {
    insumos: [],
    alertas: [],
    menu: [],
    currentOrder: null,
    payment: null,
    cashboxId: null,
    closedCashboxId: null
};
const toastRegion = document.getElementById("toast-region");
const orderToastRegion = document.getElementById("order-toast-region");
const DEMO_OPERATOR_ID = "00000000-0000-0000-0000-0000000000f1";
const DEMO_MANAGER_ID = "00000000-0000-0000-0000-0000000000a1";
const DEMO_CLIENT_ID = "00000000-0000-0000-0000-0000000000c1";

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[character]);
}

function formatNumber(value) {
    if (value === null || value === undefined || value === "") return "—";
    return new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 3 }).format(Number(value));
}

function formatMoney(value) {
    return new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" }).format(Number(value || 0));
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
    const region = document.getElementById("orders-app").hidden ? toastRegion : orderToastRegion;
    region.append(toast);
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
    const kioskMode = name === "kiosk";
    const leavingKiosk = !kioskMode && document.body.classList.contains("kiosk-mode");
    const showOrders = name === "orders" || kioskMode;
    const orderChannel = document.getElementById("order-channel");

    if (kioskMode && !document.body.classList.contains("kiosk-mode")) {
        orderChannel.dataset.previousChannel = orderChannel.value;
        orderChannel.value = "TOTEM";
        if (state.currentOrder && state.currentOrder.status !== "AGUARDANDO_PAGAMENTO") {
            state.currentOrder = null;
            state.payment = null;
            document.getElementById("payment-result").hidden = true;
        }
    } else if (leavingKiosk) {
        orderChannel.value = orderChannel.dataset.previousChannel || "BALCAO";
        delete orderChannel.dataset.previousChannel;
    }

    document.body.classList.toggle("kiosk-mode", kioskMode);
    document.getElementById("orders-app").hidden = !showOrders;
    document.getElementById("stock-app").hidden = showOrders;
    document.getElementById("order-channel-field").hidden = kioskMode;
    document.getElementById("order-client-field").hidden = kioskMode;
    document.querySelector("[data-kiosk-exit]").hidden = !kioskMode;
    document.querySelector('.app-switcher-actions [data-app-view="orders"]:not([data-kiosk-exit])').hidden = kioskMode;
    document.querySelector('.app-switcher-actions [data-app-view="kiosk"]').hidden = kioskMode;
    document.querySelector('.app-switcher-actions [data-app-view="stock"]').hidden = kioskMode;
    document.getElementById("order-heading").textContent = kioskMode
        ? "Faça seu pedido no totem"
        : "Um bom café, do seu jeito.";
    document.getElementById("order-subheading").textContent = kioskMode
        ? "Toque nos produtos para adicionar à sacola e siga para o pagamento."
        : "Faça um pedido, pague e acompanhe o preparo.";

    document.querySelectorAll("[data-app-view]").forEach(button => {
        const active = button.dataset.appView === name;
        if (button.classList.contains("app-switch-button")) {
            button.classList.toggle("active", active);
            button.setAttribute("aria-pressed", String(active));
        }
    });
    if (kioskMode) showOrderStage("home");
    renderOrder();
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

function renderMenu() {
    const menu = document.getElementById("order-menu");
    if (!state.menu.length) {
        menu.innerHTML = '<p class="empty-state">Nenhum produto disponível no cardápio.</p>';
        return;
    }
    const pedidoAberto = !state.currentOrder || state.currentOrder.status === "AGUARDANDO_PAGAMENTO";
    menu.innerHTML = state.menu.map(product => `<article class="order-menu-card">
        <div class="order-menu-icon" aria-hidden="true">${product.estacao === "BAR" ? "☕" : "🥐"}</div>
        <div class="order-menu-info">
            <strong>${escapeHtml(product.nome)}</strong>
            <small>${escapeHtml(product.estacao)} · ${formatNumber(product.minutosDePreparo)} min</small>
            <b>${formatMoney(product.preco)}</b>
        </div>
        <button class="add-button" type="button" data-add-product="${escapeHtml(product.id)}"
                aria-label="Adicionar ${escapeHtml(product.nome)}" ${pedidoAberto ? "" : "disabled"}>+</button>
    </article>`).join("");
}

function renderOrder() {
    const order = state.currentOrder;
    const items = order?.itens || [];
    const itemMarkup = items.length
        ? items.map(item => `<div class="order-cart-item">
            <div><strong>${formatNumber(item.quantidade)}× ${escapeHtml(item.nome)}</strong>
                <small>${escapeHtml(item.estacao || "")}</small></div>
            <b>${formatMoney(item.subtotal)}</b>
            <button type="button" class="remove-order-item" data-remove-product="${escapeHtml(item.produtoId)}"
                    aria-label="Remover ${escapeHtml(item.nome)}" ${order.status === "AGUARDANDO_PAGAMENTO" ? "" : "disabled"}>×</button>
        </div>`).join("")
        : '<p class="empty-state">Adicione um produto para começar.</p>';

    document.getElementById("home-cart-items").innerHTML = itemMarkup;
    document.getElementById("cart-detail").innerHTML = items.length
        ? itemMarkup
        : '<p class="empty-state">Ainda não há itens no pedido.</p>';
    document.getElementById("home-cart-total").textContent = formatMoney(order?.total);
    document.getElementById("detail-cart-total").textContent = formatMoney(order?.total);
    document.getElementById("order-id-label").textContent = order
        ? `Pedido ${order.id} · ${order.status}`
        : "Nenhum pedido em andamento.";
    document.getElementById("review-order").disabled = !items.length;
    document.getElementById("go-to-payment").disabled = !items.length || order.status !== "AGUARDANDO_PAGAMENTO";
    document.getElementById("order-channel").disabled = document.body.classList.contains("kiosk-mode") || Boolean(order);
    document.getElementById("track-order-id").value = order?.id || "";
    renderMenu();
    renderPayment();
    renderTracking();
}

function renderPaymentRows(amount = state.payment?.valorRestante ?? state.currentOrder?.total ?? 0) {
    const rows = document.getElementById("payment-rows");
    rows.innerHTML = "";
    addPaymentRow("CARTAO_CREDITO", amount);
}

function newIdempotencyKey() {
    return window.crypto && typeof window.crypto.randomUUID === "function"
        ? window.crypto.randomUUID()
        : `${Date.now()}-${Math.random().toString(36).slice(2)}`;
}

function addPaymentRow(forma = "CARTAO_CREDITO", amount = 0) {
    const row = document.createElement("div");
    row.className = "payment-row";
    row.dataset.idempotencyKey = newIdempotencyKey();
    row.innerHTML = `<label>Forma
        <select name="forma" required>
            <option value="CARTAO_CREDITO">Cartão</option>
            <option value="DINHEIRO">Dinheiro</option>
            <option value="PONTOS_FIDELIDADE">Pontos de fidelidade</option>
        </select>
    </label>
    <label>Valor (R$)
        <input name="valor" type="number" min="0.01" step="0.01" required>
    </label>
    <button class="remove-order-item" type="button" data-remove-payment aria-label="Remover forma de pagamento">×</button>`;
    row.querySelector('[name="forma"]').value = forma;
    row.querySelector('[name="valor"]').value = Number(amount).toFixed(2);
    document.getElementById("payment-rows").append(row);
}

function renderPayment() {
    const order = state.currentOrder;
    document.getElementById("payment-order-id").textContent = order?.id || "—";
    document.getElementById("payment-total").textContent = formatMoney(order?.total);
    document.getElementById("payment-form").hidden = !order?.itens?.length || order.status !== "AGUARDANDO_PAGAMENTO";
    document.getElementById("cashbox-status").textContent = state.cashboxId
        ? `Caixa aberto: ${state.cashboxId}`
        : "Abra um caixa para registrar pagamentos em dinheiro.";
    document.getElementById("cashbox-open-form").hidden = Boolean(state.cashboxId);
    document.getElementById("cashbox-close-form").hidden = !state.cashboxId;
}

function statusLabel(status) {
    return ({
        AGUARDANDO_PAGAMENTO: "Aguardando pagamento",
        RECEBIDO: "Recebido",
        EM_PREPARO: "Em preparo",
        PRONTO: "Pronto",
        ENTREGUE: "Entregue",
        CANCELADO: "Cancelado"
    })[status] || status || "Desconhecido";
}

function renderTracking() {
    const order = state.currentOrder;
    const detail = document.getElementById("tracking-detail");
    const actions = document.getElementById("order-actions");
    if (!order) {
        detail.innerHTML = '<p class="empty-state">Crie um pedido ou informe seu ID para acompanhar.</p>';
        actions.innerHTML = "";
        return;
    }
    const history = (order.historico || []).map(entry => `<li>
        <span class="timeline-dot">•</span><div><strong>${escapeHtml(statusLabel(entry.status))}</strong>
        <small>${formatDateTime(entry.em)}${entry.observacao ? ` · ${escapeHtml(entry.observacao)}` : ""}</small></div>
    </li>`).join("");
    detail.innerHTML = `<div class="tracking-order-summary">
        <div><span class="status-pill good">${escapeHtml(statusLabel(order.status))}</span>
            <strong>${formatMoney(order.total)}</strong></div>
        <p>Pedido ${escapeHtml(order.id)} · ${escapeHtml(order.canal)}</p>
        <p>${order.emFilaDeEspera ? "Na fila de espera" : `Previsão: ${formatNumber(order.minutosEstimados)} min`}</p>
        ${state.payment ? `<p>Pagamento: ${escapeHtml(state.payment.status)} · ${formatMoney(state.payment.valorAprovado)} pago</p>` : ""}
        ${order.cancelamentoPendenteDeAprovacao ? '<p class="order-warning">Cancelamento aguardando aprovação do gerente.</p>' : ""}
        <h3>Itens</h3>
        ${(order.itens || []).map(item => `<p>${formatNumber(item.quantidade)}× ${escapeHtml(item.nome)} — ${formatMoney(item.subtotal)}</p>`).join("")}
        <h3>Histórico</h3><ol class="order-history">${history || '<li class="empty-state">Sem histórico.</li>'}</ol>
    </div>`;

    const buttons = [];
    if (order.status === "AGUARDANDO_PAGAMENTO") buttons.push(["cancelar", "Cancelar pedido", "button-secondary"]);
    if (order.status === "RECEBIDO") {
        buttons.push(["iniciar-preparo", "Iniciar preparo", "button-primary"], ["cancelar", "Solicitar cancelamento", "button-secondary"]);
    }
    if (order.status === "EM_PREPARO") {
        buttons.push(["pronto", "Marcar como pronto", "button-primary"], ["cancelar", "Solicitar cancelamento", "button-secondary"]);
    }
    if (order.status === "PRONTO") buttons.push(["entregar", "Marcar como entregue", "button-primary"]);
    if (order.cancelamentoPendenteDeAprovacao) {
        buttons.push(["aprovar-cancelamento", "Aprovar cancelamento", "button-primary"], ["negar-cancelamento", "Negar cancelamento", "button-secondary"]);
    }
    actions.innerHTML = buttons.map(([action, label, style]) =>
        `<button class="button ${style}" type="button" data-order-action="${action}">${label}</button>`).join("");
}

async function loadMenu() {
    const products = await request(API.cardapio);
    if (!Array.isArray(products)) throw new Error("A API retornou um cardápio inválido.");
    state.menu = products;
    renderMenu();
}

async function createOrderIfNeeded() {
    if (state.currentOrder) return state.currentOrder;
    const clientId = document.getElementById("order-client-id").value.trim();
    state.currentOrder = await request(API.pedidos, {
        method: "POST",
        body: JSON.stringify({
            canal: document.getElementById("order-channel").value,
            clienteId: clientId || DEMO_CLIENT_ID
        })
    });
    document.getElementById("payment-client-id").value = clientId || DEMO_CLIENT_ID;
    renderOrder();
    return state.currentOrder;
}

async function addProduct(productId) {
    const order = await createOrderIfNeeded();
    if (order.status !== "AGUARDANDO_PAGAMENTO") throw new Error("Este pedido já não aceita novos itens.");
    state.currentOrder = await request(`${API.pedidos}/${encodeURIComponent(order.id)}/itens`, {
        method: "POST",
        body: JSON.stringify({ produtoId: productId, quantidade: 1 })
    });
    renderOrder();
    showToast("Produto adicionado ao pedido.");
}

async function refreshCurrentOrder() {
    if (!state.currentOrder) throw new Error("Informe o ID do pedido para acompanhar.");
    state.currentOrder = await request(`${API.pedidos}/${encodeURIComponent(state.currentOrder.id)}`);
    renderOrder();
}

async function searchOrder(orderId) {
    const order = await request(`${API.pedidos}/${encodeURIComponent(orderId)}`);
    state.currentOrder = order;
    state.payment = null;
    if (["RECEBIDO", "EM_PREPARO", "PRONTO", "ENTREGUE"].includes(order.status)) {
        state.payment = await request(`${API.pedidos}/${encodeURIComponent(order.id)}/pagamento`);
    }
    renderOrder();
}

async function removeOrderProduct(productId) {
    const order = state.currentOrder;
    if (!order || order.status !== "AGUARDANDO_PAGAMENTO") throw new Error("O pedido não pode mais ser alterado.");
    state.currentOrder = await request(`${API.pedidos}/${encodeURIComponent(order.id)}/itens/${encodeURIComponent(productId)}`, {
        method: "DELETE"
    });
    renderOrder();
}

async function submitPayment(form) {
    const order = state.currentOrder;
    if (!order || !order.itens?.length || order.status !== "AGUARDANDO_PAGAMENTO") {
        throw new Error("Adicione itens a um pedido em aberto antes de pagar.");
    }
    const clientId = document.getElementById("payment-client-id").value.trim();
    const parcelas = [...document.querySelectorAll(".payment-row")].map(row => {
        const forma = row.querySelector('[name="forma"]').value;
        const parcela = {
            forma,
            valor: Number(row.querySelector('[name="valor"]').value),
            chaveDeIdempotencia: row.dataset.idempotencyKey,
            clienteId: forma === "PONTOS_FIDELIDADE" ? clientId : null,
            caixaId: forma === "DINHEIRO" ? state.cashboxId : null
        };
        if (forma === "DINHEIRO" && !state.cashboxId) {
            throw new Error("Abra um caixa antes de receber pagamento em dinheiro.");
        }
        return parcela;
    });
    const result = await request(`${API.pedidos}/${encodeURIComponent(order.id)}/pagamento`, {
        method: "POST",
        body: JSON.stringify(parcelas)
    });
    state.currentOrder = result.pedido;
    state.payment = result.pagamento;
    renderOrder();
    const paymentResult = document.getElementById("payment-result");
    paymentResult.textContent = result.mensagem;
    paymentResult.hidden = false;
    if (result.pagamento?.valorRestante > 0) renderPaymentRows(result.pagamento.valorRestante);
    showToast(result.mensagem, result.situacao === "TRANSACAO_RECUSADA");
}

async function performOrderAction(action) {
    const order = state.currentOrder;
    if (!order) throw new Error("Nenhum pedido carregado.");
    const routes = {
        "iniciar-preparo": `/${order.id}/iniciar-preparo`,
        pronto: `/${order.id}/pronto`,
        entregar: `/${order.id}/entregar`,
        cancelar: `/${order.id}/cancelamento`,
        "aprovar-cancelamento": `/${order.id}/cancelamento/aprovar`,
        "negar-cancelamento": `/${order.id}/cancelamento/negar`
    };
    const path = routes[action];
    if (!path) throw new Error("Ação de pedido inválida.");
    state.currentOrder = await request(`${API.pedidos}${path}`, {
        method: "POST",
        ...(action === "aprovar-cancelamento"
            ? { body: JSON.stringify({ gerenteId: DEMO_MANAGER_ID }) }
            : {})
    });
    renderOrder();
    showToast(`Pedido atualizado: ${statusLabel(state.currentOrder.status)}.`);
}

async function openCashbox(form) {
    const amount = Number(document.getElementById("cashbox-opening-amount").value);
    const caixa = await request("/api/caixas", {
        method: "POST",
        body: JSON.stringify({ operadorId: DEMO_OPERATOR_ID, valorInicial: amount })
    });
    state.cashboxId = caixa.id;
    renderPayment();
    showToast(`Caixa aberto: ${caixa.id}.`);
    form.reset();
}

async function loadCashbox() {
    const caixa = await request(`/api/caixas/aberto?operadorId=${encodeURIComponent(DEMO_OPERATOR_ID)}`);
    state.cashboxId = caixa?.id || null;
    renderPayment();
}

async function closeCashbox(form) {
    if (!state.cashboxId) throw new Error("Não há caixa aberto nesta sessão.");
    const amount = Number(document.getElementById("cashbox-counted-amount").value);
    const caixa = await request(`/api/caixas/${encodeURIComponent(state.cashboxId)}/fechamento`, {
        method: "POST",
        body: JSON.stringify({ valorContado: amount })
    });
    state.closedCashboxId = caixa.id;
    state.cashboxId = null;
    renderPayment();
    document.getElementById("cashbox-status").textContent = `Caixa fechado. Diferença: ${formatMoney(caixa.quebra)}.`;
    if (caixa.pendenteDeJustificativa) {
        document.getElementById("cashbox-justify-form").hidden = false;
    }
    form.reset();
}

async function justifyCashbox(form) {
    const caixaId = state.closedCashboxId;
    if (!caixaId) throw new Error("O ID do caixa fechado não está disponível nesta sessão.");
    const texto = document.getElementById("cashbox-justification").value.trim();
    const caixa = await request(`/api/caixas/${encodeURIComponent(caixaId)}/quebra/justificativa`, {
        method: "POST",
        body: JSON.stringify({ gerenteId: DEMO_MANAGER_ID, texto })
    });
    document.getElementById("cashbox-status").textContent = `Justificativa registrada para o caixa ${caixa.id}.`;
    document.getElementById("cashbox-justify-form").hidden = true;
    state.closedCashboxId = null;
    form.reset();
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

document.getElementById("refresh-menu").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        await loadMenu();
        showToast("Cardápio atualizado.");
    });
});

document.getElementById("order-menu").addEventListener("click", event => {
    const button = event.target.closest("[data-add-product]");
    if (!button) return;
    runAction(button, () => addProduct(button.dataset.addProduct));
});

document.getElementById("home-cart-items").addEventListener("click", event => {
    const button = event.target.closest("[data-remove-product]");
    if (button) runAction(button, () => removeOrderProduct(button.dataset.removeProduct));
});

document.getElementById("cart-detail").addEventListener("click", event => {
    const button = event.target.closest("[data-remove-product]");
    if (button) runAction(button, () => removeOrderProduct(button.dataset.removeProduct));
});

document.getElementById("review-order").addEventListener("click", () => {
    if (!state.currentOrder?.itens?.length) {
        showToast("Adicione pelo menos um produto ao pedido.", true);
        return;
    }
    showOrderStage("customize");
});

document.getElementById("go-to-payment").addEventListener("click", () => {
    renderPaymentRows();
    showOrderStage("checkout");
});

document.getElementById("add-payment-row").addEventListener("click", () => {
    addPaymentRow("DINHEIRO", 0);
});

document.getElementById("payment-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitPayment(form));
});

document.getElementById("cashbox-open-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => openCashbox(form));
});

document.getElementById("cashbox-close-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => closeCashbox(form));
});

document.getElementById("cashbox-justify-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => justifyCashbox(form));
});

document.getElementById("track-form").addEventListener("submit", event => {
    event.preventDefault();
    const orderId = document.getElementById("track-order-id").value.trim();
    runAction(event.submitter, async () => {
        await searchOrder(orderId);
        showToast("Pedido carregado.");
    });
});

document.getElementById("refresh-order").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        await refreshCurrentOrder();
        showToast("Pedido atualizado.");
    });
});

document.getElementById("order-actions").addEventListener("click", event => {
    const button = event.target.closest("[data-order-action]");
    if (button) runAction(button, () => performOrderAction(button.dataset.orderAction));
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
renderPaymentRows();
renderOrder();
runAction(null, loadMenu);
runAction(null, loadCashbox);
runAction(null, loadInsumos);
runAction(null, loadAlertas);
