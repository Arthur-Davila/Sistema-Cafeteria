// Funcoes comuns das telas de gestao (integrante 6).
const Gestao = (() => {
    const CHAVE = "cafeteria.sessao";

    function sessao() {
        try { return JSON.parse(sessionStorage.getItem(CHAVE)); } catch (e) { return null; }
    }
    function guardarSessao(dados) {
        try { sessionStorage.setItem(CHAVE, JSON.stringify(dados)); } catch (e) { /* sem armazenamento */ }
    }
    function sair() {
        try { sessionStorage.removeItem(CHAVE); } catch (e) { /* ignora */ }
        location.href = "login.html";
    }

    // Chama a API e devolve o JSON. Erros viram excecao com a mensagem do servidor.
    async function api(metodo, url, corpo) {
        const cabecalhos = { "Content-Type": "application/json" };
        const s = sessao();
        if (s) cabecalhos["X-Matricula"] = s.matricula;
        const resposta = await fetch(url, {
            method: metodo, headers: cabecalhos,
            body: corpo === undefined ? undefined : JSON.stringify(corpo)
        });
        const texto = await resposta.text();
        const dados = texto ? JSON.parse(texto) : null;
        if (!resposta.ok) {
            throw new Error((dados && (dados.erro || dados.message)) || "Erro " + resposta.status);
        }
        return dados;
    }

    function avisar(mensagem, tipo = "ok") {
        const el = document.createElement("div");
        el.className = "aviso " + tipo;
        el.textContent = mensagem;
        (document.querySelector("dialog[open]") || document.body).appendChild(el);
        setTimeout(() => el.remove(), tipo === "erro" ? 5000 : 3000);
    }

    // Executa uma acao e mostra o resultado (ou o erro) em um aviso.
    async function tentar(acao, mensagemOk) {
        try {
            const r = await acao();
            if (mensagemOk) avisar(mensagemOk);
            return r;
        } catch (e) {
            avisar(e.message, "erro");
            throw e;
        }
    }

    // Monta o menu lateral e confere o login. somenteGerente: tela de cadastros.
    function iniciar(paginaAtiva, somenteGerente) {
        const s = sessao();
        if (!s) { location.href = "login.html"; return null; }
        const links = [
            ["funcionarios.html", "Funcionários"],
            ["fornecedores.html", "Fornecedores"],
            ["compras.html", "Compras"],
            ["senha.html", "Trocar senha"]
        ];
        const menu = document.createElement("nav");
        menu.className = "menu";
        menu.innerHTML = `<div class="marca">☕ Cafeteria</div>` +
            links.map(([href, nome]) => `<a href="${href}" class="${href === paginaAtiva ? "ativo" : ""}">${nome}</a>`).join("") +
            `<div class="rodape"><strong>${escapar(s.nome)}</strong>${s.perfil === "GERENTE" ? "Gerente" : "Funcionário"} · ${escapar(s.matricula)}<br><button type="button" id="sair">Sair</button></div>`;
        document.querySelector(".layout").prepend(menu);
        document.getElementById("sair").onclick = sair;
        if (somenteGerente && s.perfil !== "GERENTE") {
            document.querySelector("main").innerHTML =
                `<div class="cartao restrito"><h2>Acesso restrito</h2>Esta tela é só para gerentes.</div>`;
            return null;
        }
        return s;
    }

    function escapar(texto) {
        return String(texto ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
    }

    function dinheiro(valor) {
        return Number(valor || 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
    }

    function data(valor) {
        if (!valor) return "—";
        const d = new Date(valor.length === 10 ? valor + "T12:00:00" : valor);
        return d.toLocaleDateString("pt-BR");
    }

    return { sessao, guardarSessao, sair, api, avisar, tentar, iniciar, escapar, dinheiro, data };
})();
