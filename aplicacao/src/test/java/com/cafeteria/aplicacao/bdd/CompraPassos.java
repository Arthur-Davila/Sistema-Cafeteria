package com.cafeteria.aplicacao.bdd;

import com.cafeteria.aplicacao.bdd.suporte.Mundo;
import com.cafeteria.aplicacao.compras.service.CadastrarFornecedorComando;
import com.cafeteria.aplicacao.compras.service.ItemOrdemCompraComando;
import com.cafeteria.compras.domain.model.Contato;
import com.cafeteria.compras.domain.model.Fornecedor;
import com.cafeteria.compras.domain.model.OrdemCompra;
import com.cafeteria.compras.domain.model.OrigemOrdemCompra;
import com.cafeteria.compras.domain.model.RecebimentoItem;
import com.cafeteria.compras.domain.model.StatusOrdemCompra;
import com.cafeteria.estoque.domain.model.LoteEstoque;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Passos do F10 - Gestao de Compras de Insumos. */
public class CompraPassos {

    private static final String GERENTE = "G001";

    private String ordemId;

    private Mundo mundo() {
        return Mundo.atual();
    }

    private Fornecedor fornecedor(String razaoSocial) {
        return mundo().fornecedores.buscarPorRazaoSocial(razaoSocial).orElseThrow();
    }

    private OrdemCompra ordem() {
        return mundo().ordemCompraService.obter(ordemId);
    }

    /** "Café em grão" -> "CAFE-EM-GRAO": o codigo do insumo no contexto de Estoque. */
    private static String codigo(String nomeInsumo) {
        return Normalizer.normalize(nomeInsumo, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toUpperCase().replaceAll("[^A-Z0-9]+", "-");
    }

    private static BigDecimal reais(String valor) {
        return new BigDecimal(valor.replace(".", "").replace(",", "."));
    }

    // ---------- Dado ----------

    @Dado("que hoje é {string}")
    public void hoje(String data) {
        mundo().relogio.definirHoje(LocalDate.parse(data));
    }

    @Dado("que existe o fornecedor ativo {string}")
    public void existeFornecedorAtivo(String razaoSocial) {
        mundo().fornecedorService.cadastrar(new CadastrarFornecedorComando("11.222.333/0001-81", razaoSocial, 5,
                List.of(new Contato("Marta", "marta@cafedosul.com", "(81) 99999-0000"))));
    }

    @Dado("que o fornecedor {string} foi inativado")
    public void fornecedorInativado(String razaoSocial) {
        mundo().fornecedorService.inativar(fornecedor(razaoSocial).getId());
    }

    @Dado("que {string} tem conta a pagar atrasada")
    public void contaAtrasada(String razaoSocial) {
        mundo().contasAtrasadas.marcarAtrasado(fornecedor(razaoSocial).getId());
    }

    @Dado("^que o gerente criou uma ordem para \"([^\"]*)\" com (\\d+) (\\w+) de \"([^\"]*)\" a R\\$ ([\\d.,]+)$")
    public void criouOrdem(String razaoSocial, int quantidade, String unidade, String insumo, String preco) {
        criaOrdem(razaoSocial, quantidade, unidade, insumo, preco);
        assertNull(mundo().erro, () -> "falhou ao criar a ordem: " + mundo().erro.getMessage());
    }

    @Dado("^que o gerente criou e emitiu uma ordem para \"([^\"]*)\" com (\\d+) (\\w+) de \"([^\"]*)\" a R\\$ ([\\d.,]+)$")
    public void criouEEmitiu(String razaoSocial, int quantidade, String unidade, String insumo, String preco) {
        criouOrdem(razaoSocial, quantidade, unidade, insumo, preco);
        mundo().ordemCompraService.emitir(ordemId);
    }

    // ---------- Quando ----------

    @Quando("^o gerente cria uma ordem para \"([^\"]*)\" com (\\d+) (\\w+) de \"([^\"]*)\" a R\\$ ([\\d.,]+)$")
    public void criaOrdem(String razaoSocial, int quantidade, String unidade, String insumo, String preco) {
        ItemOrdemCompraComando item = new ItemOrdemCompraComando(
                codigo(insumo), insumo, unidade, BigDecimal.valueOf(quantidade), reais(preco));
        mundo().tentar(() -> ordemId = mundo().ordemCompraService
                .criarRascunho(fornecedor(razaoSocial).getId(), List.of(item), GERENTE).getId());
    }

    @Quando("o gerente cria uma ordem sem itens para {string}")
    public void criaOrdemVazia(String razaoSocial) {
        ordemId = mundo().ordemCompraService.criarRascunho(fornecedor(razaoSocial).getId(), List.of(), GERENTE).getId();
    }

    @Quando("o gerente emite a ordem")
    public void emite() {
        mundo().tentar(() -> mundo().ordemCompraService.emitir(ordemId));
    }

    @Quando("o gerente recebe a ordem com o lote {string} de {string} vencendo em {string}")
    public void recebe(String lote, String insumo, String validade) {
        receber(List.of(new RecebimentoItem(codigo(insumo), lote, LocalDate.parse(validade))));
    }

    @Quando("o gerente recebe a ordem sem código de lote para {string} vencendo em {string}")
    public void recebeSemLote(String insumo, String validade) {
        receber(List.of(new RecebimentoItem(codigo(insumo), "", LocalDate.parse(validade))));
    }

    @Quando("o gerente recebe a ordem sem informar validade")
    public void recebeSemValidade() {
        receber(List.of());
    }

    @Quando("^o estoque pede reposição de (\\d+) (\\w+) de \"([^\"]*)\" ao fornecedor \"([^\"]*)\"$")
    public void estoquePedeReposicao(int quantidade, String unidade, String insumo, String razaoSocial) {
        mundo().ordemCompraService.gerarRascunhoAutomatico(fornecedor(razaoSocial).getId(),
                        codigo(insumo), insumo, unidade, BigDecimal.valueOf(quantidade))
                .ifPresent(ordem -> ordemId = ordem.getId());
    }

    private void receber(List<RecebimentoItem> recebimentos) {
        mundo().tentar(() -> mundo().ordemCompraService.receber(ordemId, recebimentos, GERENTE));
    }

    // ---------- Entao ----------

    @Entao("a ordem deve estar {string}")
    public void ordemDeveEstar(String status) {
        assertEquals(StatusOrdemCompra.valueOf(status), ordem().getStatus());
    }

    @Entao("^o valor total da ordem deve ser R\\$ ([\\d.,]+)$")
    public void valorTotal(String valor) {
        assertEquals(0, reais(valor).compareTo(ordem().getValorTotal()));
    }

    @Entao("o estoque deve ter o lote {string} de {string} com {int} disponíveis e validade {string}")
    public void estoqueTemLote(String codigoLote, String insumo, int quantidade, String validade) {
        LoteEstoque lote = mundo().lotes.buscarPorCodigo(codigoLote).orElseThrow(
                () -> new AssertionError("lote " + codigoLote + " nao entrou no estoque"));
        assertEquals(insumo, lote.getInsumo().getNome());
        assertEquals(0, BigDecimal.valueOf(quantidade).compareTo(lote.getQuantidadeDisponivel()));
        assertEquals(LocalDate.parse(validade), lote.getDataValidade());
    }

    @Entao("o lote {string} deve estar ligado ao fornecedor {string}")
    public void loteDoFornecedor(String codigoLote, String razaoSocial) {
        assertEquals(fornecedor(razaoSocial).getId(),
                mundo().lotes.buscarPorCodigo(codigoLote).orElseThrow().getFornecedorId());
    }

    @Entao("o estoque deve ter {int} lote de {string} com código começando por {string}")
    public void loteComCodigoGerado(int quantidade, String insumo, String prefixo) {
        assertNull(mundo().erro, () -> "a operacao falhou: " + mundo().erro.getMessage());
        List<LoteEstoque> lotes = mundo().lotes.buscarPorCodigoInsumo(codigo(insumo));
        assertEquals(quantidade, lotes.size());
        assertTrue(lotes.get(0).getCodigoLote().startsWith(prefixo), lotes.get(0).getCodigoLote());
    }

    @Entao("o estoque não deve ter lotes de {string}")
    public void semLotes(String insumo) {
        assertTrue(mundo().lotes.buscarPorCodigoInsumo(codigo(insumo)).isEmpty());
    }

    @Entao("deve existir {int} rascunho automático")
    public void rascunhosAutomaticos(int quantidade) {
        long total = mundo().ordemCompraService.listar(StatusOrdemCompra.RASCUNHO).stream()
                .filter(o -> o.getOrigem() == OrigemOrdemCompra.AUTOMATICA).count();
        assertEquals(quantidade, total);
    }
}
