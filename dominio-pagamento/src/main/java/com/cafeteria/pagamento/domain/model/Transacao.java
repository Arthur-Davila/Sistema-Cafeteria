package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.time.Instant;
import java.util.Objects;

/**
 * Uma parcela do pagamento (ex.: R$ 20,00 no cartão). A chave de idempotência identifica a tentativa:
 * repetir a mesma chave nunca gera uma segunda cobrança (RN2 do F06).
 */
public class Transacao {

    private final TransacaoId id;
    private final FormaDePagamento forma;
    private final Dinheiro valor;
    private StatusDaTransacao status;
    private final String chaveDeIdempotencia;
    private final String referenciaExterna; // id na adquirente, quando existir
    private final ClienteId clienteId;      // usado no pagamento com pontos
    private final Instant criadaEm;

    private Transacao(TransacaoId id, FormaDePagamento forma, Dinheiro valor, StatusDaTransacao status,
                      String chaveDeIdempotencia, String referenciaExterna, ClienteId clienteId, Instant criadaEm) {
        this.id = Objects.requireNonNull(id);
        this.forma = Objects.requireNonNull(forma, "A forma de pagamento é obrigatória.");
        this.valor = Objects.requireNonNull(valor, "O valor é obrigatório.");
        if (!valor.ehPositivo()) {
            throw new RegraDeNegocioException("O valor da transação deve ser maior que zero.");
        }
        this.status = Objects.requireNonNull(status);
        if (chaveDeIdempotencia == null || chaveDeIdempotencia.isBlank()) {
            throw new RegraDeNegocioException("A chave de idempotência é obrigatória.");
        }
        this.chaveDeIdempotencia = chaveDeIdempotencia;
        this.referenciaExterna = referenciaExterna;
        this.clienteId = clienteId;
        this.criadaEm = Objects.requireNonNull(criadaEm);
    }

    public static Transacao aprovada(FormaDePagamento forma, Dinheiro valor, String chave, String referenciaExterna,
                                     ClienteId clienteId, Instant agora) {
        return new Transacao(TransacaoId.novo(), forma, valor, StatusDaTransacao.APROVADA, chave, referenciaExterna,
                clienteId, agora);
    }

    public static Transacao recusada(FormaDePagamento forma, Dinheiro valor, String chave, ClienteId clienteId,
                                     Instant agora) {
        return new Transacao(TransacaoId.novo(), forma, valor, StatusDaTransacao.RECUSADA, chave, null,
                clienteId, agora);
    }

    public static Transacao reconstituir(TransacaoId id, FormaDePagamento forma, Dinheiro valor,
                                         StatusDaTransacao status, String chave, String referenciaExterna,
                                         ClienteId clienteId, Instant criadaEm) {
        return new Transacao(id, forma, valor, status, chave, referenciaExterna, clienteId, criadaEm);
    }

    void estornar() {
        if (status != StatusDaTransacao.APROVADA) {
            throw new RegraDeNegocioException("Só é possível estornar uma transação aprovada.");
        }
        status = StatusDaTransacao.ESTORNADA;
    }

    public boolean aprovada() { return status == StatusDaTransacao.APROVADA; }

    public TransacaoId id() { return id; }
    public FormaDePagamento forma() { return forma; }
    public Dinheiro valor() { return valor; }
    public StatusDaTransacao status() { return status; }
    public String chaveDeIdempotencia() { return chaveDeIdempotencia; }
    public String referenciaExterna() { return referenciaExterna; }
    public ClienteId clienteId() { return clienteId; }
    public Instant criadaEm() { return criadaEm; }
}
