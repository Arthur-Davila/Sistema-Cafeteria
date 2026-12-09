const API = {
    insumos: "/api/insumos",
    alertas: "/api/estoque/alertas/validade",
    cardapio: "/api/cardapio",
    pedidos: "/api/pedidos",
    assinaturas: "/api/assinaturas",
    promocoes: "/api/promocoes"
};

const pageInfo = {
    overview: { title: "Visão geral" },
    insumos: { title: "Insumos" },
    estoque: { title: "Estoque & lotes" },
    rastreio: { title: "Rastreabilidade" },
    assinaturas: { title: "Assinaturas" },
    promocoes: { title: "Promoções" }
};

const state = {
    insumos: [],
    alertas: [],
    menu: [],
    currentOrder: null,
    payment: null,
    cashboxId: null,
    closedCashboxId: null,
    planosAssinatura: [],
    graosAssinatura: [],
    assinaturas: [],
    faixasCepAssinatura: [],
    feriadosAssinatura: [],
    notificacoesAssinatura: [],
    campanhas: [],
    cupons: [],
    promoProducts: [],
    promoCartItems: [],
    promoCartId: null,
    promoCartResult: null,
    promoCartFinalized: false,
    orderPromoResult: null,
    insumoEditandoId: null,
    movimentacaoEditandoId: null,
    historicoLote: []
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
        table.innerHTML = '<tr><td class="table-empty" colspan="6">Nenhum insumo cadastrado. Use “Novo insumo” para começar.</td></tr>';
        return;
    }
    table.innerHTML = state.insumos.map(insumo => {
        const label = insumo.nome || "Insumo sem nome";
        const code = insumo.codigo || (insumo.id ? `ID ${insumo.id}` : "Sem código");
        const ativo = insumo.ativo !== false;
        return `<tr>
            <td><strong>${escapeHtml(label)}</strong><small>${escapeHtml(code)}</small></td>
            <td>${escapeHtml(displayUnit(insumo.unidadeMedida))}</td>
            <td>${formatNumber(insumo.quantidadeEstoque)}</td>
            <td>${formatNumber(insumo.quantidadeMinima)}</td>
            <td><span class="status-pill ${ativo ? "good" : "urgent"}">${ativo ? "Ativo" : "Inativo"}</span></td>
            <td><div class="table-actions">
                <button class="button button-secondary button-compact" type="button" data-insumo-edit="${escapeHtml(insumo.id)}">Editar</button>
                <button class="button button-secondary button-compact" type="button" data-insumo-status="${escapeHtml(insumo.id)}">${ativo ? "Inativar" : "Ativar"}</button>
                ${ativo ? "" : `<button class="button button-secondary button-compact" type="button" data-insumo-delete="${escapeHtml(insumo.id)}">Excluir</button>`}
            </div></td>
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
    state.historicoLote = rows;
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
        <td><div class="table-actions">
            ${row.tipo !== "RECEBIMENTO" ? `
                <button class="button button-secondary button-compact" type="button" data-movement-edit="${escapeHtml(row.id)}">Editar</button>
                <button class="button button-secondary button-compact" type="button" data-movement-delete="${escapeHtml(row.id)}">Excluir</button>
            ` : '<span class="optional">Registro original</span>'}
        </div></td>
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
    const pedidoAberto = (!state.currentOrder || state.currentOrder.status === "AGUARDANDO_PAGAMENTO")
        && !state.payment;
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
                    aria-label="Remover ${escapeHtml(item.nome)}"
                    ${order.status === "AGUARDANDO_PAGAMENTO" && !state.payment ? "" : "disabled"}>×</button>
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
    document.getElementById("order-channel").disabled = Boolean(order);
    document.getElementById("track-order-id").value = order?.id || "";
    renderOrderPromotions();
    renderMenu();
    renderPayment();
    renderTracking();
}

function renderOrderPromotions() {
    const summary = document.getElementById("order-promo-summary");
    const removeButton = document.getElementById("remover-cupom-pedido");
    const form = document.getElementById("pedido-cupom-form");
    const result = state.orderPromoResult;
    const podeAlterar = state.currentOrder?.status === "AGUARDANDO_PAGAMENTO"
        && Boolean(state.currentOrder?.itens?.length) && !state.payment;
    removeButton.hidden = !state.currentOrder?.itens?.length || !podeAlterar;
    form.querySelectorAll("input, button").forEach(control => {
        control.disabled = !podeAlterar;
    });
    if (!result) {
        summary.hidden = true;
        return;
    }
    summary.innerHTML = `<strong>Resumo atualizado</strong><br>
        Subtotal: ${formatMoney(result.subtotal)} · Campanhas: ${formatMoney(result.descontosCampanhas)}<br>
        Cupom${result.cupomAplicado ? ` (${escapeHtml(result.cupomAplicado)})` : ""}: ${formatMoney(result.descontoCupom)}<br>
        <strong>Total com descontos: ${formatMoney(result.total)}</strong>
        ${result.campanhasAplicadas?.length ? `<br>Campanhas aplicadas: ${escapeHtml(result.campanhasAplicadas.join(", "))}` : ""}`;
    summary.hidden = false;
}

async function atualizarPromocoesPedido() {
    const order = state.currentOrder;
    if (!order?.id) throw new Error("Crie um pedido antes de calcular promoções.");
    if (state.payment) return;
    const cpf = document.querySelector("#pedido-cupom-form [name='cpf']").value.trim();
    state.orderPromoResult = await request(
        `${API.pedidos}/${encodeURIComponent(order.id)}/promocoes/cotacao`,
        { method: "POST", body: JSON.stringify({ cpf: cpf || null }) }
    );
    state.currentOrder = await request(`${API.pedidos}/${encodeURIComponent(order.id)}`);
    renderOrder();
    renderPaymentRows(state.currentOrder.total);
}

async function aplicarCupomAoPedido(form) {
    const order = state.currentOrder;
    if (!order?.id) throw new Error("Crie um pedido antes de aplicar um cupom.");
    if (state.payment) throw new Error("Não é possível alterar promoções depois de iniciar o pagamento.");
    const values = formValues(form);
    state.orderPromoResult = await request(
        `${API.pedidos}/${encodeURIComponent(order.id)}/promocoes/cupom`,
        {
            method: "POST",
            body: JSON.stringify({ cpf: values.cpf.trim(), codigo: values.codigo.trim() })
        }
    );
    state.currentOrder = await request(`${API.pedidos}/${encodeURIComponent(order.id)}`);
    renderOrder();
    renderPaymentRows(state.currentOrder.total);
    showToast("Cupom aplicado ao pedido.");
}

async function removerCupomDoPedido() {
    const order = state.currentOrder;
    if (!order?.id) throw new Error("Nenhum pedido carregado.");
    if (state.payment) throw new Error("Não é possível alterar promoções depois de iniciar o pagamento.");
    state.orderPromoResult = await request(
        `${API.pedidos}/${encodeURIComponent(order.id)}/promocoes/cupom`,
        { method: "DELETE" }
    );
    state.currentOrder = await request(`${API.pedidos}/${encodeURIComponent(order.id)}`);
    renderOrder();
    renderPaymentRows(state.currentOrder.total);
    showToast("Cupom removido do pedido.");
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
    const temItens = Boolean(order?.itens?.length);
    const pedidoAberto = order?.status === "AGUARDANDO_PAGAMENTO";
    const totalZero = Number(order?.total) === 0;
    document.getElementById("payment-order-id").textContent = order?.id || "—";
    document.getElementById("payment-total").textContent = formatMoney(order?.total);
    document.getElementById("payment-form").hidden = !temItens || !pedidoAberto || totalZero;
    document.getElementById("confirmar-pedido-gratuito").hidden = !temItens || !pedidoAberto || !totalZero;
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
        ${Number(order.descontoPromocional) > 0
            ? `<p>Subtotal ${formatMoney(order.subtotal)} · Descontos promocionais ${formatMoney(order.descontoPromocional)}</p>`
            : ""}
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
    state.orderPromoResult = null;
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
    if (Number(order.total) > 0 && ["RECEBIDO", "EM_PREPARO", "PRONTO", "ENTREGUE"].includes(order.status)) {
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
    state.orderPromoResult = null;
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

async function confirmarPedidoGratuito() {
    const order = state.currentOrder;
    if (!order?.id || Number(order.total) !== 0 || order.status !== "AGUARDANDO_PAGAMENTO") {
        throw new Error("O pedido não está pronto para confirmação sem cobrança.");
    }
    const result = await request(`${API.pedidos}/${encodeURIComponent(order.id)}/pagamento`, {
        method: "POST",
        body: JSON.stringify([])
    });
    state.currentOrder = result.pedido;
    state.payment = result.pagamento;
    renderOrder();
    const paymentResult = document.getElementById("payment-result");
    paymentResult.textContent = result.mensagem;
    paymentResult.hidden = false;
    showToast(result.mensagem, result.situacao !== "CONFIRMADO");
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

function formatAssinaturaStatus(status) {
    return ({
        PENDENTE_PAGAMENTO: "Pendente de pagamento",
        ATIVA: "Ativa",
        PAUSADA: "Pausada",
        INADIMPLENTE: "Inadimplente",
        SUSPENSA: "Suspensa",
        CANCELADA: "Cancelada"
    })[status] || status || "Desconhecido";
}

function renderAssinaturas() {
    const activePlans = state.planosAssinatura.filter(plan => plan.ativo);
    document.getElementById("stat-planos-assinatura").textContent = activePlans.length;
    document.getElementById("stat-assinaturas").textContent = state.assinaturas.length;
    document.getElementById("stat-assinaturas-ativas").textContent =
        state.assinaturas.filter(subscription => subscription.status === "ATIVA").length;

    const planOptions = activePlans.length
        ? `<option value="">Selecione um plano</option>${activePlans.map(plan =>
            `<option value="${escapeHtml(plan.id)}">${escapeHtml(plan.nome)} · ${formatMoney(plan.valorBase)}</option>`
        ).join("")}`
        : '<option value="">Nenhum plano ativo disponível</option>';
    document.getElementById("assinatura-plano").innerHTML = planOptions;

    const grainOptions = state.graosAssinatura.length
        ? `<option value="">Selecione um grão</option>${state.graosAssinatura.filter(grain => grain.ativo).map(grain =>
            `<option value="${escapeHtml(grain.id)}">${escapeHtml(grain.nome)} · ${escapeHtml(grain.torra)}</option>`
        ).join("")}`
        : '<option value="">Nenhum grão ativo disponível</option>';
    document.getElementById("assinatura-grao").innerHTML = grainOptions;
    document.querySelectorAll(".assinatura-grao-select").forEach(select => {
        select.innerHTML = grainOptions;
    });

    const plansTable = document.getElementById("planos-assinatura-list");
    if (!state.planosAssinatura.length) {
        plansTable.innerHTML = '<tr><td class="table-empty" colspan="6">Nenhum plano cadastrado.</td></tr>';
    } else {
        plansTable.innerHTML = state.planosAssinatura.map(plan => `<tr>
            <td><strong>${escapeHtml(plan.nome)}</strong><small>ID ${escapeHtml(plan.id)}</small></td>
            <td>${escapeHtml(plan.periodicidade)}</td>
            <td>${formatMoney(plan.valorBase)}</td>
            <td>${formatMoney(plan.valorFrete)}</td>
            <td><span class="status-pill ${plan.ativo ? "good" : ""}">${plan.ativo ? "Ativo" : "Inativo"}</span></td>
            <td><div class="table-actions">
                <button class="button button-secondary button-compact" type="button" data-plan-edit="${escapeHtml(plan.id)}">Editar</button>
                <button class="button button-secondary button-compact" type="button"
                    data-plan-action="${plan.ativo ? "desativar" : "ativar"}" data-plan-id="${escapeHtml(plan.id)}">
                    ${plan.ativo ? "Desativar" : "Ativar"}</button>
            </div></td>
        </tr>`).join("");
    }

    const subscriptionsList = document.getElementById("assinaturas-list");
    if (!state.assinaturas.length) {
        subscriptionsList.innerHTML = '<p class="empty-state">Nenhuma assinatura cadastrada.</p>';
        return;
    }
    subscriptionsList.innerHTML = state.assinaturas.map(subscription => {
        const plan = state.planosAssinatura.find(item => String(item.id) === String(subscription.planoId));
        const pauseAction = subscription.status === "ATIVA"
            ? `<label>Retomada prevista<input type="date" min="${new Date().toISOString().slice(0, 10)}"
                data-pause-date="${escapeHtml(subscription.id)}"></label>
                <button class="button button-secondary" type="button" data-assinatura-action="pausar"
                    data-assinatura-id="${escapeHtml(subscription.id)}">Pausar</button>`
            : "";
        const resumeAction = subscription.status === "PAUSADA"
            ? `<button class="button button-secondary" type="button" data-assinatura-action="retomar"
                data-assinatura-id="${escapeHtml(subscription.id)}">Retomar</button>`
            : "";
        const regularizeAction = subscription.status === "SUSPENSA"
            ? `<button class="button button-secondary" type="button" data-assinatura-action="regularizar"
                data-assinatura-id="${escapeHtml(subscription.id)}">Solicitar regularização</button>`
            : "";
        const cancelAction = subscription.status !== "CANCELADA"
            ? `<button class="button button-secondary" type="button" data-assinatura-action="cancelar"
                data-assinatura-id="${escapeHtml(subscription.id)}">Cancelar</button>`
            : "";
        return `<article class="management-card">
            <div class="management-card-head">
                <div><strong>Assinatura #${escapeHtml(subscription.id)} · ${escapeHtml(subscription.clienteId)}</strong>
                    <small>${escapeHtml(plan?.nome || `Plano ${subscription.planoId}`)} · ${escapeHtml(subscription.status)}</small></div>
                <span class="status-pill ${subscription.status === "ATIVA" ? "good" : ""}">${escapeHtml(formatAssinaturaStatus(subscription.status))}</span>
            </div>
            <div class="management-meta">
                <span>CEP ${escapeHtml(subscription.cep)}</span>
                <span>Grão #${escapeHtml(subscription.graoId)}</span>
                <span>${escapeHtml(subscription.torra)} · ${escapeHtml(subscription.moagem)}</span>
                <span>Próxima cobrança: ${formatDate(subscription.proximaCobranca)}</span>
            </div>
            <div class="management-actions">
                <button class="button button-secondary" type="button" data-assinatura-action="cotacao"
                    data-assinatura-id="${escapeHtml(subscription.id)}">Ver cotação</button>
                <button class="button button-secondary" type="button" data-assinatura-action="pedidos"
                    data-assinatura-id="${escapeHtml(subscription.id)}">Ver pedidos recorrentes</button>
                <button class="button button-secondary" type="button" data-assinatura-action="tentativas"
                    data-assinatura-id="${escapeHtml(subscription.id)}">Ver tentativas</button>
                ${pauseAction}${resumeAction}${regularizeAction}${cancelAction}
            </div>
        </article>`;
    }).join("");
}

function renderAssinaturaSupportData() {
    const grainsTable = document.getElementById("graos-assinatura-list");
    grainsTable.innerHTML = state.graosAssinatura.length
        ? state.graosAssinatura.map(grain => `<tr>
            <td><strong>${escapeHtml(grain.nome)}</strong><small>ID ${escapeHtml(grain.id)} · ${grain.ativo ? "Ativo" : "Inativo"}</small></td>
            <td>${escapeHtml(grain.torra)}<small>${escapeHtml((grain.notasSensoriais || []).join(", "))}</small></td>
            <td><input aria-label="Estoque de ${escapeHtml(grain.nome)}" type="number" min="0" step="1"
                value="${escapeHtml(grain.estoqueUnidades)}" data-grain-stock="${escapeHtml(grain.id)}"></td>
            <td><div class="table-actions">
                <button class="button button-secondary button-compact" type="button" data-grain-edit="${escapeHtml(grain.id)}">Editar</button>
                <button class="button button-secondary button-compact" type="button" data-grain-save-stock="${escapeHtml(grain.id)}">Salvar estoque</button>
            </div></td>
        </tr>`).join("")
        : '<tr><td class="table-empty" colspan="4">Nenhum grão cadastrado.</td></tr>';

    const ranges = document.getElementById("faixas-cep-list");
    ranges.innerHTML = state.faixasCepAssinatura.length
        ? state.faixasCepAssinatura.map(range => `<article class="management-card">
            <div class="management-card-head"><div><strong>${escapeHtml(range.regiao)}</strong>
                <small>CEP ${escapeHtml(range.cepInicial)} a ${escapeHtml(range.cepFinal)}</small></div>
                <button class="button button-secondary button-compact" type="button" data-cep-delete="${escapeHtml(range.id)}">Excluir</button></div>
        </article>`).join("")
        : '<p class="empty-state">Nenhuma faixa de CEP cadastrada.</p>';

    const holidays = document.getElementById("feriados-assinatura-list");
    holidays.innerHTML = state.feriadosAssinatura.length
        ? state.feriadosAssinatura.map(holiday => `<article class="management-card">
            <div class="management-card-head"><div><strong>${escapeHtml(holiday.descricao)}</strong>
                <small>${formatDate(holiday.data)} · ${holiday.nacional ? "Nacional" : escapeHtml(holiday.municipio)}</small></div>
                <button class="button button-secondary button-compact" type="button" data-holiday-delete="${escapeHtml(holiday.id)}">Excluir</button></div>
        </article>`).join("")
        : '<p class="empty-state">Nenhum feriado cadastrado.</p>';

    const notifications = document.getElementById("notificacoes-assinatura-list");
    notifications.innerHTML = state.notificacoesAssinatura.length
        ? state.notificacoesAssinatura.map(notification => `<article class="management-card">
            <div class="management-card-head"><div><strong>Assinatura #${escapeHtml(notification.assinaturaId)} · ${escapeHtml(notification.clienteId)}</strong>
                <small>${formatDateTime(notification.criadaEm)}</small></div>
                <button class="button button-secondary button-compact" type="button" data-notification-sent="${escapeHtml(notification.id)}">Marcar enviada</button></div>
            <div class="management-meta"><span>${escapeHtml(notification.mensagem)}</span></div>
        </article>`).join("")
        : '<p class="empty-state">Nenhuma notificação pendente.</p>';
}

function updateSignatureRoast(grainSelect) {
    const grain = state.graosAssinatura.find(item => String(item.id) === String(grainSelect.value));
    if (grain) grainSelect.closest("form").elements.torra.value = grain.torra;
}

function validateSignatureRoast(grainId, roast) {
    const grain = state.graosAssinatura.find(item => String(item.id) === String(grainId));
    if (!grain || !grain.ativo) throw new Error("Selecione um grão ativo.");
    if (grain.torra !== roast) throw new Error("A torra selecionada deve corresponder à torra cadastrada para este grão.");
}

function resetGraoForm() {
    const form = document.getElementById("grao-assinatura-form");
    form.reset();
    form.elements.id.value = "";
    document.getElementById("salvar-grao").textContent = "Cadastrar grão";
}

function editGrao(id) {
    const grain = state.graosAssinatura.find(item => String(item.id) === String(id));
    if (!grain) throw new Error("Grão não encontrado na lista carregada.");
    const form = document.getElementById("grao-assinatura-form");
    form.elements.id.value = grain.id;
    form.elements.nome.value = grain.nome;
    form.elements.torra.value = grain.torra;
    form.elements.notasSensoriais.value = (grain.notasSensoriais || []).join(", ");
    form.elements.estoqueUnidades.value = grain.estoqueUnidades;
    document.getElementById("salvar-grao").textContent = "Salvar alterações";
    form.scrollIntoView({ behavior: "smooth", block: "center" });
}

function updateHolidayMunicipalityField() {
    const form = document.getElementById("feriado-assinatura-form");
    form.elements.municipio.required = !form.elements.nacional.checked;
}

function resetPlanForm() {
    const form = document.getElementById("plano-assinatura-form");
    form.reset();
    form.elements.id.value = "";
    document.getElementById("salvar-plano").textContent = "Cadastrar plano";
    document.getElementById("cancelar-edicao-plano").hidden = true;
}

function editPlan(id) {
    const plan = state.planosAssinatura.find(item => String(item.id) === String(id));
    if (!plan) throw new Error("Plano não encontrado na lista carregada.");
    const form = document.getElementById("plano-assinatura-form");
    form.elements.id.value = plan.id;
    form.elements.nome.value = plan.nome;
    form.elements.periodicidade.value = plan.periodicidade;
    form.elements.valorBase.value = plan.valorBase;
    form.elements.valorFrete.value = plan.valorFrete;
    document.getElementById("salvar-plano").textContent = "Salvar alterações";
    document.getElementById("cancelar-edicao-plano").hidden = false;
    form.scrollIntoView({ behavior: "smooth", block: "center" });
}

async function loadAssinaturas() {
    const [plans, grains, subscriptions, ranges, holidays, notifications] = await Promise.all([
        request(`${API.assinaturas}/planos?incluirInativos=true`),
        request(`${API.assinaturas}/graos`),
        request(API.assinaturas),
        request(`${API.assinaturas}/faixas-cep`),
        request(`${API.assinaturas}/feriados`),
        request(`${API.assinaturas}/notificacoes/pendentes`)
    ]);
    if (![plans, grains, subscriptions, ranges, holidays, notifications].every(Array.isArray)) {
        throw new Error("A API retornou dados inválidos para assinaturas.");
    }
    state.planosAssinatura = plans;
    state.graosAssinatura = grains;
    state.assinaturas = subscriptions;
    state.faixasCepAssinatura = ranges;
    state.feriadosAssinatura = holidays;
    state.notificacoesAssinatura = notifications;
    renderAssinaturas();
    renderAssinaturaSupportData();
}

async function runAssinaturaAction(action, id) {
    const base = `${API.assinaturas}/${encodeURIComponent(id)}`;
    if (action === "cotacao") {
        const quote = await request(`${base}/cotacao`);
        const result = document.getElementById("cotacao-assinatura-result");
        result.innerHTML = `<strong>Cotação da assinatura #${escapeHtml(id)}</strong><br>
            Valor base: ${formatMoney(quote.valorBase)} · Desconto progressivo: ${formatNumber(quote.descontoProgressivoPercentual)}%<br>
            Plano com desconto: ${formatMoney(quote.valorPlanoComDesconto)} · Frete: ${formatMoney(quote.valorFrete)}<br>
            <strong>Total: ${formatMoney(quote.valorTotal)}</strong>`;
        result.hidden = false;
        return;
    }
    if (action === "pedidos" || action === "tentativas") {
        const resource = action === "pedidos" ? "pedidos" : "tentativas-pagamento";
        const records = await request(`${base}/${resource}`);
        if (!Array.isArray(records)) throw new Error("A API retornou um histórico inválido.");
        const result = document.getElementById("assinatura-operacao-result");
        const heading = action === "pedidos" ? "Pedidos recorrentes" : "Tentativas de pagamento";
        const rows = records.length ? records.map(record => action === "pedidos"
            ? `<div class="promo-cart-line"><span><strong>Pedido #${escapeHtml(record.id)}</strong> · cobrança ${formatDate(record.dataFaturamento)} · grão entregue #${escapeHtml(record.graoEntregueId)}${record.graoSubstituido ? " (substituído)" : ""}</span><strong>${formatMoney(record.valorTotal)}</strong></div>`
            : `<div class="promo-cart-line"><span><strong>${record.aprovada ? "Aprovada" : "Recusada"}</strong> · tentativa ${formatDate(record.dataTentativa)} · cobrança ${formatDate(record.dataFaturamento)}</span><strong>${formatMoney(record.valor)}</strong></div>`
        ).join("") : '<p class="empty-state">Nenhum registro encontrado.</p>';
        result.innerHTML = `<strong>${heading} da assinatura #${escapeHtml(id)}</strong>${rows}`;
        result.hidden = false;
        result.scrollIntoView({ behavior: "smooth", block: "nearest" });
        return;
    }
    if (action === "pausar") {
        const dateInput = document.querySelector(`[data-pause-date="${CSS.escape(String(id))}"]`);
        const retomadaPrevista = dateInput?.value;
        if (!retomadaPrevista) throw new Error("Informe a data prevista para retomar a assinatura.");
        await request(`${base}/pausas`, {
            method: "POST",
            body: JSON.stringify({ retomadaPrevista })
        });
    } else if (action === "retomar" || action === "cancelar" || action === "regularizar") {
        if (action === "cancelar" && !window.confirm(`Cancelar a assinatura #${id}?`)) return;
        const route = {
            retomar: "retomada",
            cancelar: "cancelamento",
            regularizar: "regularizacao"
        }[action];
        await request(`${base}/${route}`, { method: "POST" });
    } else {
        throw new Error("Ação de assinatura inválida.");
    }
    await loadAssinaturas();
    showToast(`Assinatura #${id} atualizada.`);
}

async function runPlanAction(action, id) {
    const route = `${API.assinaturas}/planos/${encodeURIComponent(id)}`;
    await request(action === "ativar" ? `${route}/ativacao` : route, {
        method: action === "ativar" ? "POST" : "DELETE"
    });
    await loadAssinaturas();
    showToast("Status do plano atualizado.");
}

function renderCampanhas() {
    const container = document.getElementById("campanhas-list");
    if (!state.campanhas.length) {
        container.innerHTML = '<p class="empty-state">Nenhuma campanha cadastrada.</p>';
        return;
    }
    container.innerHTML = state.campanhas.map(campaign => {
        const details = [
            campaign.percentual != null ? `${formatNumber(campaign.percentual)}% de desconto` : null,
            campaign.inicio || campaign.fim ? `${formatDate(campaign.inicio)} a ${formatDate(campaign.fim)}` : null,
            campaign.horaInicio || campaign.horaFim ? `${campaign.horaInicio || "—"} às ${campaign.horaFim || "—"}` : null,
            campaign.produtosElegiveis?.length ? `Produtos: ${campaign.produtosElegiveis.join(", ")}` : null
        ].filter(Boolean);
        const action = campaign.status === "ATIVA" ? "pausa" : campaign.status === "PAUSADA" ? "ativacao" : "";
        return `<article class="management-card">
            <div class="management-card-head">
                <div><strong>${escapeHtml(campaign.nome)}</strong><small>ID ${escapeHtml(campaign.id)} · ${escapeHtml(campaign.tipo)} · ${escapeHtml(campaign.modalidade)}</small></div>
                <span class="status-pill ${campaign.status === "ATIVA" ? "good" : ""}">${escapeHtml(campaign.status)}</span>
            </div>
            <div class="management-meta">${details.length ? details.map(item => `<span>${escapeHtml(item)}</span>`).join("") : "<span>Sem detalhes adicionais</span>"}</div>
            <div class="management-actions">
                ${action ? `<button class="button button-secondary" type="button" data-promo-action="${action}"
                    data-promo-kind="campanhas" data-promo-id="${escapeHtml(campaign.id)}">${action === "pausa" ? "Pausar" : "Ativar"}</button>` : ""}
                ${campaign.status !== "ENCERRADA" ? `<button class="button button-secondary" type="button" data-promo-action="encerramento"
                    data-promo-kind="campanhas" data-promo-id="${escapeHtml(campaign.id)}">Encerrar</button>` : ""}
            </div>
        </article>`;
    }).join("");
}

function renderCupons() {
    const container = document.getElementById("cupons-list");
    if (!state.cupons.length) {
        container.innerHTML = '<p class="empty-state">Nenhum cupom cadastrado.</p>';
        return;
    }
    container.innerHTML = state.cupons.map(coupon => {
        const action = coupon.ativo ? "pausa" : "ativacao";
        return `<article class="management-card">
            <div class="management-card-head">
                <div><strong>${escapeHtml(coupon.codigo)}</strong><small>ID ${escapeHtml(coupon.id)} · ${escapeHtml(coupon.tipo)} · ${formatNumber(coupon.valor)}${coupon.tipo === "PERCENTUAL" ? "%" : ""}</small></div>
                <span class="status-pill ${coupon.ativo ? "good" : ""}">${coupon.ativo ? "Ativo" : "Inativo"}</span>
            </div>
            <div class="management-meta">
                <span>Subtotal mínimo: ${formatMoney(coupon.valorMinimo)}</span>
                <span>Usos: ${formatNumber(coupon.usos)}${coupon.limiteUsos ? ` / ${formatNumber(coupon.limiteUsos)}` : ""}</span>
                <span>Validade: ${formatDate(coupon.inicio)} a ${formatDate(coupon.fim)}</span>
            </div>
            <div class="management-actions">
                <button class="button button-secondary" type="button" data-promo-action="${action}"
                    data-promo-kind="cupons" data-promo-id="${escapeHtml(coupon.id)}">${coupon.ativo ? "Pausar" : "Ativar"}</button>
                ${coupon.ativo ? `<button class="button button-secondary" type="button" data-promo-action="encerramento"
                    data-promo-kind="cupons" data-promo-id="${escapeHtml(coupon.id)}">Encerrar</button>` : ""}
            </div>
        </article>`;
    }).join("");
}

function renderPromoProducts() {
    const select = document.getElementById("promo-product-select");
    select.innerHTML = state.promoProducts.length
        ? `<option value="">Selecione um produto</option>${state.promoProducts.map(product =>
            `<option value="${escapeHtml(product.id)}">ID ${escapeHtml(product.id)} · ${escapeHtml(product.nome)} · ${formatMoney(product.preco)}</option>`
        ).join("")}`
        : '<option value="">Nenhum produto ativo no cardápio</option>';
}

function renderPromoCartItems() {
    const container = document.getElementById("promo-cart-items");
    if (!state.promoCartItems.length) {
        container.className = "span-2 empty-state";
        container.textContent = "Adicione produtos para calcular os descontos.";
        return;
    }
    container.className = "span-2";
    container.innerHTML = state.promoCartItems.map(item => `<div class="promo-cart-line">
        <span><strong>${formatNumber(item.quantidade)}× ${escapeHtml(item.nome)}</strong> · ${formatMoney(item.precoUnitario)} cada</span>
        <button class="remove-order-item" type="button" data-remove-promo-product="${escapeHtml(item.produtoId)}" aria-label="Remover ${escapeHtml(item.nome)}">×</button>
    </div>`).join("");
}

function renderPromoCartResult(result) {
    state.promoCartResult = result;
    const container = document.getElementById("promo-cart-result");
    const items = Array.isArray(result.itens) ? result.itens : [];
    container.innerHTML = `<strong>Resumo do carrinho ${escapeHtml(result.carrinhoId)}</strong><br>
        Subtotal: ${formatMoney(result.subtotal)} · Descontos de campanhas: ${formatMoney(result.descontosCampanhas)}<br>
        Desconto de cupom${result.cupomAplicado ? ` (${escapeHtml(result.cupomAplicado)})` : ""}: ${formatMoney(result.descontoCupom)}<br>
        <strong>Total: ${formatMoney(result.total)}</strong>
        ${result.campanhasAplicadas?.length ? `<br>Campanhas aplicadas: ${escapeHtml(result.campanhasAplicadas.join(", "))}` : ""}
        ${items.length ? `<div class="promo-cart-breakdown">${items.map(item =>
            `<div class="promo-cart-line"><span>${formatNumber(item.quantidade)}× ${escapeHtml(item.nome)} · desconto ${formatMoney(item.descontoUnitario)} por unidade</span><strong>${formatMoney(item.total)}</strong></div>`
        ).join("")}</div>` : ""}`;
    container.hidden = false;
    document.getElementById("finalizar-carrinho").disabled =
        !result.cupomAplicado || state.promoCartFinalized;
}

async function loadPromocoes() {
    const [campaigns, coupons, products] = await Promise.all([
        request(`${API.promocoes}/campanhas`),
        request(`${API.promocoes}/cupons`),
        request("/api/produtos/cardapio")
    ]);
    if (!Array.isArray(campaigns) || !Array.isArray(coupons) || !Array.isArray(products)) {
        throw new Error("A API retornou dados inválidos para promoções.");
    }
    state.campanhas = campaigns;
    state.cupons = coupons;
    state.promoProducts = products;
    renderCampanhas();
    renderCupons();
    renderPromoProducts();
}

async function runPromoStatusAction(kind, action, id) {
    const route = `${API.promocoes}/${kind}/${encodeURIComponent(id)}/${action}`;
    await request(route, { method: "POST" });
    await loadPromocoes();
    showToast(`${kind === "campanhas" ? "Campanha" : "Cupom"} atualizado.`);
}

function updateCampaignFields() {
    const form = document.getElementById("campanha-form");
    const type = form.elements.tipo.value;
    form.elements.percentual.required = type !== "LEVE_3_PAGUE_2";
}

function optionalNumber(value) {
    return value === "" || value === undefined ? null : Number(value);
}

async function submitCampaign(form) {
    const values = formValues(form);
    const type = values.tipo;
    const hasTrigger = values.produtoGatilhoId || values.categoriaGatilho?.trim();
    const hasTarget = values.produtoAlvoId || values.categoriaAlvo?.trim();
    if (type === "COMBO" && (!hasTrigger || !hasTarget)) {
        throw new Error("Informe um produto ou uma categoria para o gatilho e para o alvo do combo.");
    }
    if (type === "HAPPY_HOUR" && (!values.horaInicio || !values.horaFim)) {
        throw new Error("Informe o horário inicial e final do happy hour.");
    }
    const eligibleProducts = values.produtosElegiveis
        .split(",").map(value => value.trim()).filter(Boolean).map(Number);
    if (eligibleProducts.some(id => !Number.isInteger(id) || id <= 0)) {
        throw new Error("Os IDs de produtos elegíveis devem ser números inteiros positivos separados por vírgula.");
    }
    await request(`${API.promocoes}/campanhas`, {
        method: "POST",
        body: JSON.stringify({
            nome: values.nome.trim(),
            tipo,
            modalidade: values.modalidade,
            inicio: optionalValue(values.inicio),
            fim: optionalValue(values.fim),
            percentual: optionalNumber(values.percentual),
            valorDesconto: null,
            produtosElegiveis: eligibleProducts,
            produtoGatilhoId: optionalNumber(values.produtoGatilhoId),
            produtoAlvoId: optionalNumber(values.produtoAlvoId),
            categoriaGatilho: optionalValue(values.categoriaGatilho?.trim()),
            categoriaAlvo: optionalValue(values.categoriaAlvo?.trim()),
            horaInicio: optionalValue(values.horaInicio),
            horaFim: optionalValue(values.horaFim)
        })
    });
    form.reset();
    updateCampaignFields();
    await loadPromocoes();
    showToast("Campanha criada com sucesso.");
}

async function submitCoupon(form) {
    const values = formValues(form);
    await request(`${API.promocoes}/cupons`, {
        method: "POST",
        body: JSON.stringify({
            codigo: values.codigo.trim(),
            tipo: values.tipo,
            valor: Number(values.valor),
            valorMinimo: Number(values.valorMinimo),
            inicio: optionalValue(values.inicio),
            fim: optionalValue(values.fim),
            limiteUsos: optionalNumber(values.limiteUsos)
        })
    });
    form.reset();
    await loadPromocoes();
    showToast("Cupom cadastrado com sucesso.");
}

async function submitPromoCart(form) {
    if (!state.promoCartItems.length) throw new Error("Adicione pelo menos um produto ao carrinho.");
    const values = formValues(form);
    const requestedId = values.id.trim();
    if (!state.promoCartId) {
        const cartId = await request(`${API.promocoes}/carrinhos`, {
            method: "POST",
            body: JSON.stringify({ id: requestedId, cpf: values.cpf.trim() || null })
        });
        state.promoCartId = typeof cartId === "string" ? cartId : requestedId;
    } else if (requestedId !== state.promoCartId) {
        throw new Error("Este carrinho já foi criado. Use “Novo carrinho” para iniciar outro.");
    }
    const result = await request(`${API.promocoes}/carrinhos/${encodeURIComponent(state.promoCartId)}/itens`, {
        method: "POST",
        body: JSON.stringify({ itens: state.promoCartItems })
    });
    state.promoCartFinalized = false;
    renderPromoCartResult(result);
    showToast("Carrinho calculado com as campanhas vigentes.");
}

function addPromoCartItem() {
    const productId = Number(document.getElementById("promo-product-select").value);
    const quantity = Number(document.getElementById("promo-product-quantity").value);
    const product = state.promoProducts.find(item => Number(item.id) === productId);
    if (!product) throw new Error("Selecione um produto ativo do cardápio.");
    if (!Number.isInteger(quantity) || quantity <= 0) throw new Error("A quantidade deve ser um inteiro positivo.");
    const category = product.categoria?.nome || product.categoria || "geral";
    const existing = state.promoCartItems.find(item => Number(item.produtoId) === productId);
    if (existing) existing.quantidade += quantity;
    else state.promoCartItems.push({
        produtoId: productId,
        nome: product.nome,
        categoria: String(category),
        precoUnitario: Number(product.preco),
        quantidade
    });
    renderPromoCartItems();
}

function resetPromoCart() {
    state.promoCartItems = [];
    state.promoCartId = null;
    state.promoCartResult = null;
    state.promoCartFinalized = false;
    document.getElementById("carrinho-form").reset();
    document.getElementById("promo-cart-id").value = newIdempotencyKey();
    document.getElementById("promo-cart-result").hidden = true;
    document.getElementById("finalizar-carrinho").disabled = true;
    renderPromoCartItems();
}

document.querySelectorAll("[data-view]").forEach(button => {
    button.addEventListener("click", () => {
        const view = button.dataset.view;
        showView(view);
        if (view === "assinaturas") runAction(null, loadAssinaturas);
        if (view === "promocoes") runAction(null, loadPromocoes);
    });
});

document.querySelectorAll("[data-app-view]").forEach(button => {
    button.addEventListener("click", () => showAppView(button.dataset.appView));
});

document.querySelectorAll("[data-order-screen]").forEach(button => {
    button.addEventListener("click", () => {
        if (button.dataset.orderScreen === "checkout" && state.currentOrder?.itens?.length) {
            runAction(button, async () => {
                await atualizarPromocoesPedido();
                renderPaymentRows();
                showOrderStage("checkout");
            });
            return;
        }
        showOrderStage(button.dataset.orderScreen);
    });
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

document.getElementById("go-to-payment").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        await atualizarPromocoesPedido();
        renderPaymentRows();
        showOrderStage("checkout");
    });
});

document.getElementById("pedido-cupom-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => aplicarCupomAoPedido(form));
});

document.getElementById("remover-cupom-pedido").addEventListener("click", event => {
    runAction(event.currentTarget, removerCupomDoPedido);
});

document.getElementById("add-payment-row").addEventListener("click", () => {
    addPaymentRow("DINHEIRO", 0);
});

document.getElementById("payment-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitPayment(form));
});

document.getElementById("confirmar-pedido-gratuito").addEventListener("click", event => {
    runAction(event.currentTarget, confirmarPedidoGratuito);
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
    button.addEventListener("click", () => {
        if (button.dataset.openDialog === "insumo-dialog") {
            state.insumoEditandoId = null;
            document.getElementById("insumo-dialog-title").textContent = "Novo insumo";
            document.getElementById("insumo-form").reset();
        }
        openDialog(button.dataset.openDialog);
    });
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
        const editando = state.insumoEditandoId !== null;
        await request(editando ? `${API.insumos}/${state.insumoEditandoId}` : API.insumos, {
            method: editando ? "PUT" : "POST",
            body: JSON.stringify({
                nome: values.nome.trim(),
                unidadeMedida: values.unidadeMedida,
                quantidadeEstoque: Number(values.quantidadeEstoque),
                quantidadeMinima: Number(values.quantidadeMinima)
            })
        });
        form.reset();
        state.insumoEditandoId = null;
        document.getElementById("insumo-dialog-title").textContent = "Novo insumo";
        closeDialog(document.getElementById("insumo-dialog"));
        await loadInsumos();
        showToast(editando ? "Insumo atualizado com sucesso." : "Insumo cadastrado com sucesso.");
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

document.addEventListener("click", event => {
    const editInsumo = event.target.closest("[data-insumo-edit]");
    if (editInsumo) {
        const insumo = state.insumos.find(item => String(item.id) === editInsumo.dataset.insumoEdit);
        if (!insumo) return;
        state.insumoEditandoId = insumo.id;
        const form = document.getElementById("insumo-form");
        form.elements.nome.value = insumo.nome || "";
        form.elements.unidadeMedida.value = insumo.unidadeMedida || "QUILOGRAMA";
        form.elements.quantidadeEstoque.value = insumo.quantidadeEstoque ?? 0;
        form.elements.quantidadeMinima.value = insumo.quantidadeMinima ?? 0;
        document.getElementById("insumo-dialog-title").textContent = "Editar insumo";
        openDialog("insumo-dialog");
        return;
    }

    const statusInsumo = event.target.closest("[data-insumo-status]");
    if (statusInsumo) {
        const id = statusInsumo.dataset.insumoStatus;
        const insumo = state.insumos.find(item => String(item.id) === id);
        if (!insumo) return;
        runAction(statusInsumo, async () => {
            await request(`${API.insumos}/${encodeURIComponent(id)}/${insumo.ativo === false ? "ativar" : "inativar"}`, {
                method: "PATCH"
            });
            await loadInsumos();
            showToast(insumo.ativo === false ? "Insumo ativado." : "Insumo inativado.");
        });
        return;
    }

    const deleteInsumo = event.target.closest("[data-insumo-delete]");
    if (deleteInsumo) {
        const id = deleteInsumo.dataset.insumoDelete;
        if (!window.confirm("Excluir este insumo? A operação só será permitida sem estoque e sem uso em ficha técnica.")) return;
        runAction(deleteInsumo, async () => {
            await request(`${API.insumos}/${encodeURIComponent(id)}`, { method: "DELETE" });
            await loadInsumos();
            showToast("Insumo excluído.");
        });
    }

    const editMovement = event.target.closest("[data-movement-edit]");
    if (editMovement) {
        const movimento = state.historicoLote.find(item => String(item.id) === editMovement.dataset.movementEdit);
        if (!movimento) return;
        state.movimentacaoEditandoId = movimento.id;
        const form = document.getElementById("movement-edit-form");
        form.elements.quantidade.value = movimento.quantidade ?? "";
        form.elements.responsavelId.value = movimento.responsavelId || "";
        form.elements.observacao.value =
            movimento.tipo === "TORRAGEM" ? "" : (movimento.observacao || "");
        const isTorra = movimento.tipo === "TORRAGEM";
        const requiresQuantity = ["PERDA", "DESCARTE", "CONSUMO"].includes(movimento.tipo);
        document.getElementById("movement-edit-quantity-field").hidden = !requiresQuantity;
        document.getElementById("movement-edit-date-field").hidden = !isTorra;
        form.elements.quantidade.required = requiresQuantity;
        form.elements.dataTorra.required = isTorra;
        if (isTorra && movimento.observacao) form.elements.dataTorra.value = movimento.observacao;
        openDialog("movement-edit-dialog");
        return;
    }

    const deleteMovement = event.target.closest("[data-movement-delete]");
    if (deleteMovement) {
        const code = document.getElementById("trace-code").value.trim();
        const movementId = deleteMovement.dataset.movementDelete;
        if (!code || !window.confirm("Excluir esta movimentação? O saldo do lote será ajustado automaticamente quando aplicável.")) return;
        runAction(deleteMovement, async () => {
            await request(`/api/estoque/lotes/${encodeURIComponent(code)}/movimentacoes/${encodeURIComponent(movementId)}`, {
                method: "DELETE"
            });
            await fetchHistory(code);
            await loadAlertas();
            showToast("Movimentação excluída.");
        });
    }
});

document.getElementById("movement-edit-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    const code = document.getElementById("trace-code").value.trim();
    if (!code || !state.movimentacaoEditandoId) return;
    const values = formValues(form);
    runAction(form.querySelector('[type="submit"]'), async () => {
        await request(`/api/estoque/lotes/${encodeURIComponent(code)}/movimentacoes/${encodeURIComponent(state.movimentacaoEditandoId)}`, {
            method: "PUT",
            body: JSON.stringify({
                quantidade: values.quantidade ? Number(values.quantidade) : null,
                dataTorra: optionalValue(values.dataTorra),
                responsavelId: values.responsavelId.trim(),
                observacao: optionalValue(values.observacao?.trim())
            })
        });
        closeDialog(document.getElementById("movement-edit-dialog"));
        state.movimentacaoEditandoId = null;
        form.reset();
        await fetchHistory(code);
        await loadAlertas();
        showToast("Movimentação atualizada.");
    });
});

document.getElementById("refresh-assinaturas").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        await loadAssinaturas();
        showToast("Dados de assinaturas atualizados.");
    });
});

document.getElementById("plano-assinatura-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        const editing = Boolean(values.id);
        await request(editing
            ? `${API.assinaturas}/planos/${encodeURIComponent(values.id)}`
            : `${API.assinaturas}/planos`, {
            method: editing ? "PUT" : "POST",
            body: JSON.stringify({
                nome: values.nome.trim(),
                periodicidade: values.periodicidade,
                valorBase: Number(values.valorBase),
                valorFrete: Number(values.valorFrete)
            })
        });
        resetPlanForm();
        await loadAssinaturas();
        showToast(editing ? "Plano atualizado." : "Plano cadastrado com sucesso.");
    });
});

document.getElementById("grao-assinatura-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        const notasSensoriais = values.notasSensoriais.split(",").map(note => note.trim()).filter(Boolean);
        if (!notasSensoriais.length) throw new Error("Informe pelo menos uma nota sensorial.");
        const editing = Boolean(values.id);
        const payload = {
            nome: values.nome.trim(),
            torra: values.torra,
            notasSensoriais,
            estoqueUnidades: Number(values.estoqueUnidades)
        };
        await request(editing
            ? `${API.assinaturas}/graos/${encodeURIComponent(values.id)}`
            : `${API.assinaturas}/graos`, {
            method: editing ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        resetGraoForm();
        await loadAssinaturas();
        showToast(editing ? "Grão atualizado." : "Grão cadastrado com sucesso.");
    });
});

document.getElementById("graos-assinatura-list").addEventListener("click", event => {
    const editButton = event.target.closest("[data-grain-edit]");
    if (editButton) {
        runAction(editButton, () => editGrao(editButton.dataset.grainEdit));
        return;
    }
    const stockButton = event.target.closest("[data-grain-save-stock]");
    if (!stockButton) return;
    runAction(stockButton, async () => {
        const id = stockButton.dataset.grainSaveStock;
        const input = document.querySelector(`[data-grain-stock="${CSS.escape(id)}"]`);
        const estoqueUnidades = Number(input?.value);
        if (!Number.isInteger(estoqueUnidades) || estoqueUnidades < 0) {
            throw new Error("O estoque deve ser um número inteiro igual ou maior que zero.");
        }
        await request(`${API.assinaturas}/graos/${encodeURIComponent(id)}/estoque`, {
            method: "PATCH",
            body: JSON.stringify({ estoqueUnidades })
        });
        await loadAssinaturas();
        showToast("Estoque do grão atualizado.");
    });
});

document.getElementById("faixa-cep-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        await request(`${API.assinaturas}/faixas-cep`, {
            method: "POST",
            body: JSON.stringify({
                cepInicial: values.cepInicial.trim(),
                cepFinal: values.cepFinal.trim(),
                regiao: values.regiao.trim()
            })
        });
        form.reset();
        await loadAssinaturas();
        showToast("Faixa de CEP cadastrada.");
    });
});

document.getElementById("faixas-cep-list").addEventListener("click", event => {
    const button = event.target.closest("[data-cep-delete]");
    if (!button) return;
    runAction(button, async () => {
        await request(`${API.assinaturas}/faixas-cep/${encodeURIComponent(button.dataset.cepDelete)}`, {
            method: "DELETE"
        });
        await loadAssinaturas();
        showToast("Faixa de CEP removida.");
    });
});

document.getElementById("feriado-assinatura-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        const nacional = form.elements.nacional.checked;
        await request(`${API.assinaturas}/feriados`, {
            method: "POST",
            body: JSON.stringify({
                data: values.data,
                descricao: values.descricao.trim(),
                nacional,
                municipio: nacional ? "" : values.municipio.trim()
            })
        });
        form.reset();
        updateHolidayMunicipalityField();
        await loadAssinaturas();
        showToast("Feriado cadastrado.");
    });
});

document.getElementById("feriado-assinatura-form").elements.nacional.addEventListener("change", updateHolidayMunicipalityField);

document.getElementById("feriados-assinatura-list").addEventListener("click", event => {
    const button = event.target.closest("[data-holiday-delete]");
    if (!button) return;
    runAction(button, async () => {
        await request(`${API.assinaturas}/feriados/${encodeURIComponent(button.dataset.holidayDelete)}`, {
            method: "DELETE"
        });
        await loadAssinaturas();
        showToast("Feriado removido.");
    });
});

document.getElementById("notificacoes-assinatura-list").addEventListener("click", event => {
    const button = event.target.closest("[data-notification-sent]");
    if (!button) return;
    runAction(button, async () => {
        await request(`${API.assinaturas}/notificacoes/${encodeURIComponent(button.dataset.notificationSent)}/enviada`, {
            method: "POST"
        });
        await loadAssinaturas();
        showToast("Notificação marcada como enviada.");
    });
});

document.getElementById("processar-cobrancas").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        const orders = await request(`${API.assinaturas}/cobrancas/processar`, { method: "POST" });
        if (!Array.isArray(orders)) throw new Error("A API retornou uma lista de cobranças inválida.");
        const result = document.getElementById("cobrancas-result");
        result.innerHTML = `<strong>Processamento concluído.</strong><br>${orders.length} cobrança(s) processada(s).`;
        result.hidden = false;
        await loadAssinaturas();
        showToast("Cobranças agendadas processadas.");
    });
});

document.getElementById("planos-assinatura-list").addEventListener("click", event => {
    const editButton = event.target.closest("[data-plan-edit]");
    if (editButton) {
        runAction(editButton, () => editPlan(editButton.dataset.planEdit));
        return;
    }
    const button = event.target.closest("[data-plan-action]");
    if (button) runAction(button, () => runPlanAction(button.dataset.planAction, button.dataset.planId));
});

document.getElementById("cancelar-edicao-plano").addEventListener("click", resetPlanForm);

document.getElementById("contratar-assinatura-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        validateSignatureRoast(values.graoId, values.torra);
        await request(API.assinaturas, {
            method: "POST",
            body: JSON.stringify({
                clienteId: values.clienteId.trim(),
                planoId: Number(values.planoId),
                cep: values.cep.trim(),
                graoId: Number(values.graoId),
                torra: values.torra,
                moagem: values.moagem
            })
        });
        form.reset();
        await loadAssinaturas();
        showToast("Solicitação de assinatura registrada.");
    });
});

document.getElementById("assinaturas-list").addEventListener("click", event => {
    const button = event.target.closest("[data-assinatura-action]");
    if (button) {
        runAction(button, () => runAssinaturaAction(
            button.dataset.assinaturaAction, button.dataset.assinaturaId
        ));
    }
});

document.getElementById("preferencias-assinatura-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        validateSignatureRoast(values.graoId, values.torra);
        await request(`${API.assinaturas}/${encodeURIComponent(values.id)}/preferencias`, {
            method: "PUT",
            body: JSON.stringify({
                cep: values.cep.trim(),
                graoId: Number(values.graoId),
                torra: values.torra,
                moagem: values.moagem
            })
        });
        await loadAssinaturas();
        showToast("Preferências da assinatura atualizadas.");
    });
});

document.getElementById("assinatura-grao").addEventListener("change", event => {
    updateSignatureRoast(event.currentTarget);
});

document.querySelectorAll(".assinatura-grao-select").forEach(select => {
    select.addEventListener("change", () => updateSignatureRoast(select));
});

document.getElementById("refresh-promocoes").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        await loadPromocoes();
        showToast("Campanhas, cupons e produtos atualizados.");
    });
});

document.getElementById("campanha-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitCampaign(form));
});

document.getElementById("campanha-form").elements.tipo.addEventListener("change", updateCampaignFields);

document.getElementById("cupom-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitCoupon(form));
});

document.getElementById("campanhas-list").addEventListener("click", event => {
    const button = event.target.closest("[data-promo-action]");
    if (button) runAction(button, () => runPromoStatusAction(
        button.dataset.promoKind, button.dataset.promoAction, button.dataset.promoId
    ));
});

document.getElementById("cupons-list").addEventListener("click", event => {
    const button = event.target.closest("[data-promo-action]");
    if (button) runAction(button, () => runPromoStatusAction(
        button.dataset.promoKind, button.dataset.promoAction, button.dataset.promoId
    ));
});

document.getElementById("ocupacao-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        const values = formValues(form);
        await request(`${API.promocoes}/ocupacao`, {
            method: "PATCH",
            body: JSON.stringify({
                comandasAbertas: Number(values.comandasAbertas),
                capacidade: Number(values.capacidade)
            })
        });
        showToast("Ocupação da loja atualizada.");
    });
});

document.getElementById("add-promo-product").addEventListener("click", event => {
    runAction(event.currentTarget, addPromoCartItem);
});

document.getElementById("promo-cart-items").addEventListener("click", event => {
    const button = event.target.closest("[data-remove-promo-product]");
    if (!button) return;
    state.promoCartItems = state.promoCartItems.filter(
        item => String(item.produtoId) !== button.dataset.removePromoProduct
    );
    renderPromoCartItems();
});

document.getElementById("carrinho-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), () => submitPromoCart(form));
});

document.getElementById("cupom-aplicar-form").addEventListener("submit", event => {
    event.preventDefault();
    const form = event.currentTarget;
    runAction(form.querySelector('[type="submit"]'), async () => {
        if (!state.promoCartId) throw new Error("Calcule o carrinho antes de aplicar um cupom.");
        const values = formValues(form);
        const result = await request(`${API.promocoes}/carrinhos/${encodeURIComponent(state.promoCartId)}/cupom`, {
            method: "POST",
            body: JSON.stringify({ codigo: values.codigo.trim() })
        });
        state.promoCartFinalized = false;
        renderPromoCartResult(result);
        showToast(`Cupom ${values.codigo.trim()} aplicado.`);
    });
});

document.getElementById("finalizar-carrinho").addEventListener("click", event => {
    runAction(event.currentTarget, async () => {
        if (!state.promoCartId || !state.promoCartResult?.cupomAplicado) {
            throw new Error("Aplique um cupom válido antes de confirmar seu uso.");
        }
        const result = await request(`${API.promocoes}/carrinhos/${encodeURIComponent(state.promoCartId)}/finalizacao`, {
            method: "POST"
        });
        state.promoCartFinalized = true;
        renderPromoCartResult(result);
        showToast("Uso do cupom registrado. Nenhum pedido ou pagamento foi criado.");
    });
});

document.getElementById("novo-promo-carrinho").addEventListener("click", resetPromoCart);

document.getElementById("today-label").textContent = new Intl.DateTimeFormat("pt-BR", {
    weekday: "short", day: "2-digit", month: "short", year: "numeric"
}).format(new Date());

updateMovementFields();
updateCampaignFields();
updateHolidayMunicipalityField();
resetPromoCart();
renderPaymentRows();
renderOrder();
runAction(null, loadMenu);
runAction(null, loadCashbox);
runAction(null, loadInsumos);
runAction(null, loadAlertas);
