package com.cafeteria.pedido.domain.model;

import com.cafeteria.compartilhado.domain.PedidoId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Estação de produção (um posto de trabalho de um setor: Bar 1, Bar 2, Cozinha...) e sua fila. O tempo de espera da estação é a soma dos tempos de
 * preparo dos pedidos que estão na fila (RN1 do F04).
 */
public class EstacaoDeProducao {

    /** Acima disso, a estação é considerada lotada e novos pedidos vão para a fila de espera. */
    public static final int LIMITE_DE_ESPERA_EM_MINUTOS = 15;

    public record EntradaNaFila(PedidoId pedidoId, int minutos, Instant entrouEm) {
    }

    private final EstacaoId id;
    private String nome;
    private final SetorId setorId;
    private boolean ativa;
    private final List<EntradaNaFila> fila;

    private EstacaoDeProducao(EstacaoId id, String nome, SetorId setorId, boolean ativa, List<EntradaNaFila> fila) {
        this.id = Objects.requireNonNull(id);
        this.nome = validarNome(nome);
        this.setorId = Objects.requireNonNull(setorId, "O setor da estação é obrigatório.");
        this.ativa = ativa;
        this.fila = new ArrayList<>(fila);
    }

    public static EstacaoDeProducao nova(String nome, SetorId setorId) {
        return new EstacaoDeProducao(EstacaoId.novo(), nome, setorId, true, List.of());
    }

    public static EstacaoDeProducao reconstituir(EstacaoId id, String nome, SetorId setorId, boolean ativa,
                                                 List<EntradaNaFila> fila) {
        return new EstacaoDeProducao(id, nome, setorId, ativa, fila);
    }

    public void enfileirar(PedidoId pedidoId, int minutos, Instant agora) {
        if (!ativa) {
            throw new RegraDeNegocioException("A estação " + nome + " está inativa.");
        }
        if (minutos < 1) {
            throw new RegraDeNegocioException("O tempo de preparo na fila deve ser de pelo menos 1 minuto.");
        }
        if (fila.stream().anyMatch(e -> e.pedidoId().equals(pedidoId))) {
            throw new RegraDeNegocioException("O pedido já está na fila da estação " + nome + ".");
        }
        fila.add(new EntradaNaFila(pedidoId, minutos, agora));
    }

    /** @return true se o pedido estava na fila. */
    public boolean remover(PedidoId pedidoId) {
        return fila.removeIf(e -> e.pedidoId().equals(pedidoId));
    }

    public int minutosDeEspera() {
        return fila.stream().mapToInt(EntradaNaFila::minutos).sum();
    }

    public boolean lotada() {
        return minutosDeEspera() > LIMITE_DE_ESPERA_EM_MINUTOS;
    }

    public void ativar() { this.ativa = true; }

    public void desativar() { this.ativa = false; }

    public void renomear(String novoNome) { this.nome = validarNome(novoNome); }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("O nome da estação é obrigatório.");
        }
        return nome.trim();
    }

    public EstacaoId id() { return id; }
    public String nome() { return nome; }
    public SetorId setorId() { return setorId; }
    public boolean ativa() { return ativa; }
    public List<EntradaNaFila> fila() { return Collections.unmodifiableList(fila); }
}
