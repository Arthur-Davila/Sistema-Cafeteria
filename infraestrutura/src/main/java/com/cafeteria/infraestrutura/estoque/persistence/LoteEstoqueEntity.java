package com.cafeteria.infraestrutura.estoque.persistence;

import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.model.LoteEstoque;
import com.cafeteria.estoque.domain.model.MovimentacaoLote;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "lotes_estoque")
public class LoteEstoqueEntity {
    @Id
    @Column(name = "codigo_lote", nullable = false, length = 120)
    private String codigoLote;

    @Column(name = "codigo_insumo", nullable = false, length = 120)
    private String codigoInsumo;

    @Column(name = "nome_insumo", nullable = false, length = 200)
    private String nomeInsumo;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_medida", nullable = false, length = 30)
    private UnidadeMedida unidadeMedida;

    @Column(name = "quantidade_recebida", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidadeRecebida;

    @Column(name = "quantidade_disponivel", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidadeDisponivel;

    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    @Column(name = "data_torra")
    private LocalDate dataTorra;

    @Column(name = "fornecedor_id", nullable = false, length = 120)
    private String fornecedorId;

    @OneToMany(mappedBy = "lote", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<MovimentacaoLoteEntity> historico = new ArrayList<>();

    protected LoteEstoqueEntity() {
    }

    public void atualizar(LoteEstoque lote) {
        codigoLote = lote.getCodigoLote();
        codigoInsumo = lote.getInsumo().getCodigo();
        nomeInsumo = lote.getInsumo().getNome();
        unidadeMedida = lote.getInsumo().getUnidadeMedida();
        quantidadeRecebida = lote.getQuantidadeRecebida();
        quantidadeDisponivel = lote.getQuantidadeDisponivel();
        dataEntrada = lote.getDataEntrada();
        dataValidade = lote.getDataValidade();
        dataTorra = lote.getDataTorra();
        fornecedorId = lote.getFornecedorId();

        Map<UUID, MovimentacaoLoteEntity> existentes = new HashMap<>();
        for (MovimentacaoLoteEntity movimento : historico) {
            existentes.put(movimento.getId(), movimento);
        }
        for (MovimentacaoLote movimento : lote.getHistorico()) {
            MovimentacaoLoteEntity entidade = existentes.remove(movimento.id());
            if (entidade == null) {
                entidade = new MovimentacaoLoteEntity();
                entidade.setLote(this);
                historico.add(entidade);
            }
            entidade.atualizar(movimento);
        }
        historico.removeAll(existentes.values());
    }

    public LoteEstoque paraDominio() {
        Insumo insumo = new Insumo(codigoInsumo, nomeInsumo, unidadeMedida);
        List<MovimentacaoLote> movimentos = new ArrayList<>();
        for (MovimentacaoLoteEntity movimento : historico) {
            movimentos.add(movimento.paraDominio());
        }
        movimentos.sort((primeiro, segundo) -> Long.compare(
                primeiro.sequencia(), segundo.sequencia()));
        return LoteEstoque.restaurar(
                codigoLote, insumo, quantidadeRecebida, quantidadeDisponivel,
                dataEntrada, dataValidade, dataTorra, fornecedorId, movimentos);
    }
}
