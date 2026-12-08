package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Raiz do agregado Caixa (F06). Esperado em gaveta = valor inicial + entradas em dinheiro do dia
 * + suprimentos - sangrias.
 * No fechamento, qualquer diferença vira uma quebra de caixa que exige justificativa de um gerente (RN3).
 */
public class Caixa {

    /** Tamanho mínimo da justificativa escrita (suposição do grupo: evita justificativas vazias como "ok"). */
    public static final int TAMANHO_MINIMO_DA_JUSTIFICATIVA = 10;

    private final CaixaId id;
    private final FuncionarioId operadorId;
    private final Dinheiro valorInicial;
    private final Instant abertoEm;
    private Instant fechadoEm;
    private StatusDoCaixa status;
    /** Tamanho mínimo do motivo de uma sangria ou suprimento. */
    public static final int TAMANHO_MINIMO_DO_MOTIVO_DO_AJUSTE = 5;

    private final List<MovimentoDeCaixa> movimentos;
    private final List<AjusteDeCaixa> ajustes;
    private Dinheiro valorInformado;
    private QuebraDeCaixa quebra;

    private Caixa(CaixaId id, FuncionarioId operadorId, Dinheiro valorInicial, Instant abertoEm, Instant fechadoEm,
                  StatusDoCaixa status, List<MovimentoDeCaixa> movimentos, List<AjusteDeCaixa> ajustes,
                  Dinheiro valorInformado, QuebraDeCaixa quebra) {
        this.id = Objects.requireNonNull(id);
        this.operadorId = Objects.requireNonNull(operadorId, "O operador é obrigatório.");
        this.valorInicial = Objects.requireNonNull(valorInicial, "O valor inicial é obrigatório.");
        if (valorInicial.ehNegativo()) {
            throw new RegraDeNegocioException("O valor inicial do caixa não pode ser negativo.");
        }
        this.abertoEm = Objects.requireNonNull(abertoEm);
        this.fechadoEm = fechadoEm;
        this.status = Objects.requireNonNull(status);
        this.movimentos = new ArrayList<>(movimentos);
        this.ajustes = new ArrayList<>(ajustes);
        this.valorInformado = valorInformado;
        this.quebra = quebra;
    }

    public static Caixa abrir(FuncionarioId operadorId, Dinheiro valorInicial, Instant agora) {
        return new Caixa(CaixaId.novo(), operadorId, valorInicial, agora, null, StatusDoCaixa.ABERTO, List.of(),
                List.of(), null, null);
    }

    public static Caixa reconstituir(CaixaId id, FuncionarioId operadorId, Dinheiro valorInicial, Instant abertoEm,
                                     Instant fechadoEm, StatusDoCaixa status, List<MovimentoDeCaixa> movimentos,
                                     List<AjusteDeCaixa> ajustes, Dinheiro valorInformado, QuebraDeCaixa quebra) {
        return new Caixa(id, operadorId, valorInicial, abertoEm, fechadoEm, status, movimentos, ajustes,
                valorInformado, quebra);
    }

    public void registrarEntradaEmDinheiro(PedidoId pedidoId, Dinheiro valor, Instant agora) {
        exigirAberto();
        if (!valor.ehPositivo()) {
            throw new RegraDeNegocioException("A entrada em dinheiro deve ser maior que zero.");
        }
        movimentos.add(new MovimentoDeCaixa(pedidoId, valor, agora));
    }

    public Dinheiro totalEmDinheiro() {
        return movimentos.stream().map(MovimentoDeCaixa::valor).reduce(Dinheiro.ZERO, Dinheiro::somar);
    }

    public Dinheiro totalDeSangrias() {
        return totalDeAjustes(TipoDeAjuste.SANGRIA);
    }

    public Dinheiro totalDeSuprimentos() {
        return totalDeAjustes(TipoDeAjuste.SUPRIMENTO);
    }

    public Dinheiro valorEsperadoEmGaveta() {
        return valorInicial.somar(totalEmDinheiro()).somar(totalDeSuprimentos()).subtrair(totalDeSangrias());
    }

    /** Retirada de dinheiro da gaveta para o cofre. Não pode passar do que deveria haver na gaveta. */
    public void registrarSangria(Dinheiro valor, String motivo, FuncionarioId responsavel, Instant agora) {
        exigirAberto();
        validarAjuste(valor, motivo, responsavel);
        if (valor.ehMaiorQue(valorEsperadoEmGaveta())) {
            throw new RegraDeNegocioException("A sangria (" + valor + ") não pode ser maior que o dinheiro esperado na gaveta ("
                    + valorEsperadoEmGaveta() + ").");
        }
        ajustes.add(new AjusteDeCaixa(TipoDeAjuste.SANGRIA, valor, motivo.trim(), responsavel, agora));
    }

    /** Dinheiro colocado na gaveta durante o turno (por exemplo, moedas para troco). */
    public void registrarSuprimento(Dinheiro valor, String motivo, FuncionarioId responsavel, Instant agora) {
        exigirAberto();
        validarAjuste(valor, motivo, responsavel);
        ajustes.add(new AjusteDeCaixa(TipoDeAjuste.SUPRIMENTO, valor, motivo.trim(), responsavel, agora));
    }

    private void validarAjuste(Dinheiro valor, String motivo, FuncionarioId responsavel) {
        Objects.requireNonNull(responsavel, "O responsável é obrigatório.");
        if (valor == null || !valor.ehPositivo()) {
            throw new RegraDeNegocioException("O valor deve ser maior que zero.");
        }
        if (motivo == null || motivo.trim().length() < TAMANHO_MINIMO_DO_MOTIVO_DO_AJUSTE) {
            throw new RegraDeNegocioException("Informe o motivo (pelo menos " + TAMANHO_MINIMO_DO_MOTIVO_DO_AJUSTE
                    + " caracteres).");
        }
    }

    private Dinheiro totalDeAjustes(TipoDeAjuste tipo) {
        return ajustes.stream().filter(a -> a.tipo() == tipo).map(AjusteDeCaixa::valor)
                .reduce(Dinheiro.ZERO, Dinheiro::somar);
    }

    /** Fecha o caixa com o valor contado na gaveta. Se houver diferença, cria uma quebra pendente. */
    public void fechar(Dinheiro informado, Instant agora) {
        exigirAberto();
        if (informado == null || informado.ehNegativo()) {
            throw new RegraDeNegocioException("Informe o valor contado na gaveta.");
        }
        this.valorInformado = informado;
        this.fechadoEm = agora;
        this.status = StatusDoCaixa.FECHADO;
        Dinheiro diferenca = informado.subtrair(valorEsperadoEmGaveta());
        if (!diferenca.ehZero()) {
            this.quebra = new QuebraDeCaixa(diferenca.valor(), null, null);
        }
    }

    public void justificarQuebra(FuncionarioId gerente, String justificativa) {
        if (status != StatusDoCaixa.FECHADO || quebra == null) {
            throw new RegraDeNegocioException("Não há quebra de caixa para justificar.");
        }
        if (!quebra.pendente()) {
            throw new RegraDeNegocioException("A quebra de caixa já foi justificada.");
        }
        Objects.requireNonNull(gerente, "O gerente é obrigatório.");
        if (justificativa == null || justificativa.trim().length() < TAMANHO_MINIMO_DA_JUSTIFICATIVA) {
            throw new RegraDeNegocioException("A justificativa deve ter pelo menos "
                    + TAMANHO_MINIMO_DA_JUSTIFICATIVA + " caracteres.");
        }
        quebra = quebra.justificar(gerente, justificativa.trim());
    }

    public boolean pendenteDeJustificativa() {
        return quebra != null && quebra.pendente();
    }

    private void exigirAberto() {
        if (status != StatusDoCaixa.ABERTO) {
            throw new RegraDeNegocioException("O caixa está fechado.");
        }
    }

    public CaixaId id() { return id; }
    public FuncionarioId operadorId() { return operadorId; }
    public Dinheiro valorInicial() { return valorInicial; }
    public Instant abertoEm() { return abertoEm; }
    public Instant fechadoEm() { return fechadoEm; }
    public StatusDoCaixa status() { return status; }
    public Dinheiro valorInformado() { return valorInformado; }
    public Optional<QuebraDeCaixa> quebra() { return Optional.ofNullable(quebra); }
    public List<MovimentoDeCaixa> movimentos() { return Collections.unmodifiableList(movimentos); }
    public List<AjusteDeCaixa> ajustes() { return Collections.unmodifiableList(ajustes); }
}
