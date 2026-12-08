package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.time.Instant;
import java.util.Objects;

/**
 * Ordem de desconto, na folha do operador do caixa, de uma falta de dinheiro apurada no fechamento (F06, RN5).
 * O gerente decide o desconto depois de justificar a quebra, e nunca por mais do que a falta. O sistema só registra a
 * ordem e o seu andamento; o desconto de fato é feito pela folha de pagamento (fora deste sistema).
 */
public class DescontoEmFolha {

    public static final int TAMANHO_MINIMO_DO_MOTIVO = Caixa.TAMANHO_MINIMO_DA_JUSTIFICATIVA;

    private final DescontoId id;
    private final CaixaId caixaId;
    private final FuncionarioId operadorId;
    private final Dinheiro valor;
    private final String motivo;
    private final FuncionarioId decididoPor;
    private final Instant criadoEm;
    private StatusDoDesconto status;
    private Instant atualizadoEm;
    private String motivoDoCancelamento;

    private DescontoEmFolha(DescontoId id, CaixaId caixaId, FuncionarioId operadorId, Dinheiro valor, String motivo,
                            FuncionarioId decididoPor, Instant criadoEm, StatusDoDesconto status,
                            Instant atualizadoEm, String motivoDoCancelamento) {
        this.id = Objects.requireNonNull(id);
        this.caixaId = Objects.requireNonNull(caixaId);
        this.operadorId = Objects.requireNonNull(operadorId);
        this.valor = Objects.requireNonNull(valor);
        this.motivo = Objects.requireNonNull(motivo);
        this.decididoPor = Objects.requireNonNull(decididoPor);
        this.criadoEm = Objects.requireNonNull(criadoEm);
        this.status = Objects.requireNonNull(status);
        this.atualizadoEm = atualizadoEm;
        this.motivoDoCancelamento = motivoDoCancelamento;
    }

    /** Cria a ordem de desconto da falta de um caixa fechado e com a quebra já justificada. */
    public static DescontoEmFolha registrar(Caixa caixa, Dinheiro valor, FuncionarioId gerente, String motivo,
                                            Instant agora) {
        Objects.requireNonNull(gerente, "O gerente é obrigatório.");
        if (caixa.status() != StatusDoCaixa.FECHADO) {
            throw new RegraDeNegocioException("O caixa ainda está aberto: feche o caixa antes de descontar a quebra.");
        }
        QuebraDeCaixa quebra = caixa.quebra()
                .orElseThrow(() -> new RegraDeNegocioException("Este caixa fechou sem quebra: não há o que descontar."));
        if (!quebra.ehFalta()) {
            throw new RegraDeNegocioException("A quebra foi uma sobra de dinheiro: só falta pode ser descontada.");
        }
        if (quebra.pendente()) {
            throw new RegraDeNegocioException("Justifique a quebra de caixa antes de decidir o desconto em folha.");
        }
        if (gerente.equals(caixa.operadorId())) {
            throw new RegraDeNegocioException("O gerente não pode decidir o desconto da própria quebra de caixa.");
        }
        if (valor == null || !valor.ehPositivo()) {
            throw new RegraDeNegocioException("O valor do desconto deve ser maior que zero.");
        }
        if (valor.ehMaiorQue(quebra.valorDaFalta())) {
            throw new RegraDeNegocioException("O desconto (" + valor + ") não pode ser maior que a falta apurada ("
                    + quebra.valorDaFalta() + ").");
        }
        String texto = motivo == null ? "" : motivo.trim();
        if (texto.length() < TAMANHO_MINIMO_DO_MOTIVO) {
            throw new RegraDeNegocioException("O motivo do desconto deve ter pelo menos "
                    + TAMANHO_MINIMO_DO_MOTIVO + " caracteres.");
        }
        return new DescontoEmFolha(DescontoId.novo(), caixa.id(), caixa.operadorId(), valor, texto, gerente, agora,
                StatusDoDesconto.PENDENTE, null, null);
    }

    public static DescontoEmFolha reconstituir(DescontoId id, CaixaId caixaId, FuncionarioId operadorId,
                                               Dinheiro valor, String motivo, FuncionarioId decididoPor,
                                               Instant criadoEm, StatusDoDesconto status, Instant atualizadoEm,
                                               String motivoDoCancelamento) {
        return new DescontoEmFolha(id, caixaId, operadorId, valor, motivo, decididoPor, criadoEm, status,
                atualizadoEm, motivoDoCancelamento);
    }

    /** A folha de pagamento já descontou o valor do operador. */
    public void aplicar(Instant agora) {
        exigirPendente();
        this.status = StatusDoDesconto.APLICADO;
        this.atualizadoEm = agora;
    }

    /** O gerente reverte a ordem antes de ela ser aplicada na folha. */
    public void cancelar(FuncionarioId gerente, String motivoDoCancelamento, Instant agora) {
        Objects.requireNonNull(gerente, "O gerente é obrigatório.");
        exigirPendente();
        String texto = motivoDoCancelamento == null ? "" : motivoDoCancelamento.trim();
        if (texto.length() < TAMANHO_MINIMO_DO_MOTIVO) {
            throw new RegraDeNegocioException("O motivo do cancelamento deve ter pelo menos "
                    + TAMANHO_MINIMO_DO_MOTIVO + " caracteres.");
        }
        this.status = StatusDoDesconto.CANCELADO;
        this.atualizadoEm = agora;
        this.motivoDoCancelamento = texto;
    }

    private void exigirPendente() {
        if (status != StatusDoDesconto.PENDENTE) {
            throw new RegraDeNegocioException("O desconto já está " + status + " e não pode mais ser alterado.");
        }
    }

    public DescontoId id() { return id; }
    public CaixaId caixaId() { return caixaId; }
    public FuncionarioId operadorId() { return operadorId; }
    public Dinheiro valor() { return valor; }
    public String motivo() { return motivo; }
    public FuncionarioId decididoPor() { return decididoPor; }
    public Instant criadoEm() { return criadoEm; }
    public StatusDoDesconto status() { return status; }
    public Instant atualizadoEm() { return atualizadoEm; }
    public String motivoDoCancelamento() { return motivoDoCancelamento; }
}
