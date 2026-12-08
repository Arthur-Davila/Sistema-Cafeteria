package com.cafeteria.aplicacao.promocoes.service;

import com.cafeteria.aplicacao.promocoes.model.ResultadoCarrinho;
import com.cafeteria.aplicacao.promocoes.port.CampanhaRepository;
import com.cafeteria.aplicacao.promocoes.port.CarrinhoRepository;
import com.cafeteria.aplicacao.promocoes.port.CupomRepository;
import com.cafeteria.aplicacao.promocoes.port.CupomUsoRepository;
import com.cafeteria.aplicacao.promocoes.port.OcupacaoLojaPort;
import com.cafeteria.promocoes.domain.model.Campanha;
import com.cafeteria.promocoes.domain.model.Carrinho;
import com.cafeteria.promocoes.domain.model.Cupom;
import com.cafeteria.promocoes.domain.model.CupomUso;
import com.cafeteria.promocoes.domain.model.ItemCarrinho;
import com.cafeteria.promocoes.domain.model.ModalidadeDesconto;
import com.cafeteria.promocoes.domain.model.TipoCupom;
import com.cafeteria.promocoes.domain.model.TipoPromocao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class PromocaoService {
    private static final BigDecimal CEM = new BigDecimal("100");

    private final CampanhaRepository campanhas;
    private final CupomRepository cupons;
    private final CupomUsoRepository usos;
    private final CarrinhoRepository carrinhos;
    private final OcupacaoLojaPort ocupacao;
    private final Clock clock;

    public PromocaoService(CampanhaRepository campanhas, CupomRepository cupons,
                           CupomUsoRepository usos, CarrinhoRepository carrinhos,
                           OcupacaoLojaPort ocupacao, Clock clock) {
        this.campanhas = Objects.requireNonNull(campanhas, "campanhas");
        this.cupons = Objects.requireNonNull(cupons, "cupons");
        this.usos = Objects.requireNonNull(usos, "usos");
        this.carrinhos = Objects.requireNonNull(carrinhos, "carrinhos");
        this.ocupacao = Objects.requireNonNull(ocupacao, "ocupacao");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Transactional
    public Carrinho criarCarrinho(String id, String cpf) {
        if (carrinhos.buscarPorId(id).isPresent()) throw new IllegalStateException("Carrinho ja existe");
        return carrinhos.salvar(new Carrinho(id, cpf));
    }

    @Transactional
    public Carrinho substituirItens(String carrinhoId, List<ItemCarrinhoRequest> itens) {
        Carrinho carrinho = obterCarrinho(carrinhoId);
        carrinho.limpar();
        for (ItemCarrinhoRequest request : itens) {
            carrinho.adicionar(new ItemCarrinho(
                    request.produtoId(), request.nome(), request.categoria(),
                    request.precoUnitario(), request.quantidade()));
        }
        return carrinhos.salvar(carrinho);
    }

    @Transactional
    public Carrinho sincronizarCarrinhoPedido(String carrinhoId, String cpf, List<ItemCarrinhoRequest> itens) {
        Carrinho carrinho = carrinhos.buscarPorId(carrinhoId)
                .orElseGet(() -> new Carrinho(carrinhoId, cpf));
        if (cpf != null && !cpf.isBlank()) {
            carrinho.atualizarClienteCpf(cpf);
        }
        carrinho.limpar();
        for (ItemCarrinhoRequest item : itens) {
            carrinho.adicionar(new ItemCarrinho(
                    item.produtoId(), item.nome(), item.categoria(), item.precoUnitario(), item.quantidade()));
        }
        return carrinhos.salvar(carrinho);
    }

    @Transactional(readOnly = true)
    public ResultadoCarrinho calcular(String carrinhoId) {
        Carrinho carrinho = obterCarrinho(carrinhoId);
        LocalDate hoje = LocalDate.now(clock);
        LocalTime agora = LocalTime.now(clock);
        return calcularCarrinho(carrinho, hoje, agora);
    }

    @Transactional
    public ResultadoCarrinho aplicarCupom(String carrinhoId, String codigo) {
        Carrinho carrinho = obterCarrinho(carrinhoId);
        Cupom cupom = obterCupomPorCodigo(codigo);
        ResultadoCarrinho calculado = calcularCarrinho(carrinho, LocalDate.now(clock), LocalTime.now(clock));
        validarCupom(cupom, carrinho, calculado.subtotal());
        carrinho.aplicarCupom(cupom.getId());
        carrinhos.salvar(carrinho);
        return calcularCarrinho(carrinho, LocalDate.now(clock), LocalTime.now(clock));
    }

    @Transactional
    public ResultadoCarrinho finalizar(String carrinhoId) {
        Carrinho carrinho = obterCarrinho(carrinhoId);
        ResultadoCarrinho resultado = calcularCarrinho(carrinho, LocalDate.now(clock), LocalTime.now(clock));
        if (carrinho.getCupomId() != null) {
            Cupom cupom = cupons.buscarPorId(carrinho.getCupomId()).orElseThrow();
            validarCupom(cupom, carrinho, resultado.subtotal());
            cupom.registrarUso();
            cupons.salvar(cupom);
            usos.salvar(new CupomUso(cupom.getId(), carrinho.getClienteCpf(), carrinhoId));
        }
        return resultado;
    }

    @Transactional
    public ResultadoCarrinho removerCupom(String carrinhoId) {
        Carrinho carrinho = obterCarrinho(carrinhoId);
        carrinho.removerCupom();
        carrinhos.salvar(carrinho);
        return calcularCarrinho(carrinho, LocalDate.now(clock), LocalTime.now(clock));
    }

    @Transactional(readOnly = true)
    public void validarCupomParaCheckout(String carrinhoId) {
        Carrinho carrinho = obterCarrinho(carrinhoId);
        if (carrinho.getCupomId() == null) return;
        Cupom cupom = cupons.buscarPorId(carrinho.getCupomId())
                .orElseThrow(() -> new IllegalStateException("Cupom do carrinho nao encontrado"));
        BigDecimal subtotal = calcularCarrinho(carrinho, LocalDate.now(clock), LocalTime.now(clock)).subtotal();
        validarCupom(cupom, carrinho, subtotal);
    }

    @Transactional
    public Campanha criarCampanha(String nome, TipoPromocao tipo, ModalidadeDesconto modalidade,
                                  LocalDate inicio, LocalDate fim, BigDecimal percentual,
                                  BigDecimal valorDesconto, java.util.Set<Long> produtosElegiveis,
                                  Long produtoGatilhoId, Long produtoAlvoId,
                                  String categoriaGatilho, String categoriaAlvo,
                                  LocalTime horaInicio, LocalTime horaFim) {
        return campanhas.salvar(new Campanha(nome, tipo, modalidade, inicio, fim, percentual,
                valorDesconto, produtosElegiveis, produtoGatilhoId, produtoAlvoId,
                categoriaGatilho, categoriaAlvo, horaInicio, horaFim));
    }

    @Transactional
    public Campanha ativarCampanha(Long id) {
        Campanha campanha = obterCampanha(id);
        campanha.ativar();
        return campanhas.salvar(campanha);
    }
    @Transactional
    public Campanha pausarCampanha(Long id) {
        Campanha campanha = obterCampanha(id);
        campanha.pausar();
        return campanhas.salvar(campanha);
    }
    @Transactional
    public Campanha encerrarCampanha(Long id) {
        Campanha campanha = obterCampanha(id);
        campanha.encerrar();
        return campanhas.salvar(campanha);
    }
    @Transactional(readOnly = true)
    public List<Campanha> listarCampanhas() { return campanhas.listar(); }

    @Transactional
    public Cupom criarCupom(String codigo, TipoCupom tipo, BigDecimal valor,
                            BigDecimal valorMinimo, LocalDate inicio, LocalDate fim, Integer limiteUsos) {
        if (cupons.buscarPorCodigo(codigo).isPresent()) throw new IllegalStateException("Cupom ja existe");
        return cupons.salvar(new Cupom(codigo, tipo, valor, valorMinimo, inicio, fim, limiteUsos));
    }
    @Transactional
    public Cupom ativarCupom(Long id) {
        Cupom cupom = obterCupom(id);
        cupom.ativar();
        return cupons.salvar(cupom);
    }
    @Transactional
    public Cupom pausarCupom(Long id) {
        Cupom cupom = obterCupom(id);
        cupom.pausar();
        return cupons.salvar(cupom);
    }
    @Transactional
    public Cupom encerrarCupom(Long id) {
        Cupom cupom = obterCupom(id);
        cupom.encerrar();
        return cupons.salvar(cupom);
    }
    @Transactional(readOnly = true)
    public List<Cupom> listarCupons() { return cupons.listar(); }

    @Transactional
    public void atualizarOcupacao(int comandasAbertas, int capacidade) {
        ocupacao.atualizarComandasAbertas(comandasAbertas);
        ocupacao.atualizarCapacidadeDeComandas(capacidade);
    }

    private ResultadoCarrinho calcularCarrinho(Carrinho carrinho, LocalDate hoje, LocalTime agora) {
        List<UnidadeCarrinho> unidades = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (ItemCarrinho item : carrinho.getItens()) {
            BigDecimal preco = item.getPrecoUnitario();
            for (int i = 0; i < item.getQuantidade(); i++) {
                unidades.add(new UnidadeCarrinho(item, preco));
            }
            subtotal = subtotal.add(preco.multiply(new BigDecimal(item.getQuantidade())));
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        Map<UnidadeCarrinho, BigDecimal> descontos = new HashMap<>();
        unidades.forEach(unidade -> descontos.put(unidade, BigDecimal.ZERO));
        List<String> campanhasAplicadas = new ArrayList<>();
        boolean happyHourAplicado = false;

        for (Campanha campanha : campanhas.listar()) {
            if (!campanha.estaAtiva(hoje)) continue;
            if (campanha.getTipo() == TipoPromocao.LEVE_3_PAGUE_2) {
                List<UnidadeCarrinho> elegiveis = unidades.stream()
                        .filter(unidade -> elegivel(campanha, unidade.item()))
                        .sorted(Comparator.comparing(unidade -> unidade.preco()))
                        .toList();
                int gratuitos = elegiveis.size() / 3;
                for (int i = 0; i < gratuitos; i++) {
                    UnidadeCarrinho unidade = elegiveis.get(i);
                    descontos.put(unidade, unidade.preco());
                }
                if (gratuitos > 0) campanhasAplicadas.add(campanha.getNome());
            } else if (campanha.getTipo() == TipoPromocao.COMBO) {
                int gatilhos = (int) unidades.stream().filter(u -> coincideGatilho(campanha, u.item())).count();
                int aplicados = 0;
                for (UnidadeCarrinho unidade : unidades) {
                    if (aplicados >= gatilhos) break;
                    if (coincideAlvo(campanha, unidade.item())) {
                        aplicarDescontoPercentual(campanha, unidade, descontos);
                        aplicados++;
                    }
                }
                if (aplicados > 0) campanhasAplicadas.add(campanha.getNome());
            } else if (campanha.getTipo() == TipoPromocao.PERCENTUAL) {
                int aplicados = 0;
                for (UnidadeCarrinho unidade : unidades) {
                    if (elegivel(campanha, unidade.item())) {
                        aplicarDescontoPercentual(campanha, unidade, descontos);
                        aplicados++;
                    }
                }
                if (aplicados > 0) campanhasAplicadas.add(campanha.getNome());
            } else if (campanha.getTipo() == TipoPromocao.HAPPY_HOUR) {
                boolean horarioValido = campanha.getHoraInicio() != null
                        && campanha.getHoraFim() != null
                        && !agora.isBefore(campanha.getHoraInicio())
                        && !agora.isAfter(campanha.getHoraFim());
                int capacidade = ocupacao.capacidadeDeComandas();
                boolean lojaLivre = capacidade > 0
                        && ocupacao.contarComandasAbertas() * 100.0 / capacidade < 30.0;
                if (horarioValido && lojaLivre) {
                    int aplicados = 0;
                    for (UnidadeCarrinho unidade : unidades) {
                        if (elegivel(campanha, unidade.item())) {
                            aplicarDescontoPercentual(campanha, unidade, descontos);
                            aplicados++;
                        }
                    }
                    if (aplicados > 0) {
                        happyHourAplicado = true;
                        campanhasAplicadas.add(campanha.getNome());
                    }
                }
            }
        }

        BigDecimal descontosCampanhas = BigDecimal.ZERO;
        for (BigDecimal desconto : descontos.values()) {
            descontosCampanhas = descontosCampanhas.add(desconto);
        }
        descontosCampanhas = descontosCampanhas.setScale(2, RoundingMode.HALF_UP);

        BigDecimal descontoCupom = BigDecimal.ZERO;
        String cupomAplicado = null;
        if (carrinho.getCupomId() != null) {
            Cupom cupom = cupons.buscarPorId(carrinho.getCupomId()).orElse(null);
            if (cupom != null) {
                BigDecimal base = subtotal.subtract(descontosCampanhas).max(BigDecimal.ZERO);
                if (cupom.getTipo() == TipoCupom.PERCENTUAL) {
                    descontoCupom = base.multiply(cupom.getValor()).divide(CEM, 2, RoundingMode.HALF_UP);
                } else {
                    descontoCupom = cupom.getValor().min(base);
                }
                cupomAplicado = cupom.getCodigo();
            }
        }
        descontoCupom = descontoCupom.setScale(2, RoundingMode.HALF_UP);

        Map<ItemCarrinho, ItemAgregado> agregados = new HashMap<>();
        for (UnidadeCarrinho unidade : unidades) {
            ItemCarrinho item = unidade.item();
            ItemAgregado agregado = agregados.computeIfAbsent(item,
                    chave -> new ItemAgregado(item.getProdutoId(), item.getNome(),
                            item.getPrecoUnitario(), item.getQuantidade()));
            agregado.desconto = agregado.desconto.add(descontos.get(unidade));
        }
        List<ResultadoCarrinho.ItemResultado> itens = new ArrayList<>();
        for (ItemAgregado agregado : agregados.values()) {
            BigDecimal descontoUnitario = agregado.quantidade == 0 ? BigDecimal.ZERO
                    : agregado.desconto.divide(new BigDecimal(agregado.quantidade), 2, RoundingMode.HALF_UP);
            BigDecimal subtotalItem = agregado.preco.multiply(new BigDecimal(agregado.quantidade));
            BigDecimal totalItem = subtotalItem.subtract(agregado.desconto);
            itens.add(new ResultadoCarrinho.ItemResultado(
                    agregado.produtoId, agregado.nome, agregado.quantidade,
                    agregado.preco, descontoUnitario, subtotalItem, totalItem));
        }

        BigDecimal total = subtotal.subtract(descontosCampanhas).subtract(descontoCupom).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
        return new ResultadoCarrinho(carrinho.getId(), itens, subtotal, descontosCampanhas,
                descontoCupom, total, campanhasAplicadas, cupomAplicado, happyHourAplicado);
    }

    private void aplicarDescontoPercentual(Campanha campanha, UnidadeCarrinho unidade,
                                          Map<UnidadeCarrinho, BigDecimal> descontos) {
        if (campanha.getPercentual() == null) return;
        BigDecimal atual = descontos.get(unidade);
        BigDecimal novoDesconto;
        if (campanha.getModalidade() == ModalidadeDesconto.EXCLUSIVA) {
            BigDecimal candidato = unidade.preco().multiply(campanha.getPercentual()).divide(CEM, 2, RoundingMode.HALF_UP);
            novoDesconto = atual.max(candidato);
        } else {
            BigDecimal restante = unidade.preco().subtract(atual);
            novoDesconto = atual.add(restante.multiply(campanha.getPercentual()).divide(CEM, 2, RoundingMode.HALF_UP));
        }
        descontos.put(unidade, novoDesconto.min(unidade.preco()).setScale(2, RoundingMode.HALF_UP));
    }

    private boolean elegivel(Campanha campanha, ItemCarrinho item) {
        if (!campanha.getProdutosElegiveis().isEmpty()
                && !campanha.getProdutosElegiveis().contains(item.getProdutoId())) return false;
        return campanha.getCategoriaAlvo() == null
                || campanha.getCategoriaAlvo().isBlank()
                || item.getCategoria().equalsIgnoreCase(campanha.getCategoriaAlvo());
    }
    private boolean coincideGatilho(Campanha campanha, ItemCarrinho item) {
        if (campanha.getProdutoGatilhoId() != null) return item.getProdutoId().equals(campanha.getProdutoGatilhoId());
        return campanha.getCategoriaGatilho() != null
                && item.getCategoria().equalsIgnoreCase(campanha.getCategoriaGatilho());
    }
    private boolean coincideAlvo(Campanha campanha, ItemCarrinho item) {
        if (campanha.getProdutoAlvoId() != null) return item.getProdutoId().equals(campanha.getProdutoAlvoId());
        return campanha.getCategoriaAlvo() != null
                && item.getCategoria().equalsIgnoreCase(campanha.getCategoriaAlvo());
    }

    private void validarCupom(Cupom cupom, Carrinho carrinho, BigDecimal subtotal) {
        LocalDate hoje = LocalDate.now(clock);
        if (!cupom.dentroDaValidade(hoje)) throw new IllegalStateException("Cupom expirado, pausado ou ainda nao valido");
        if (!cupom.possuiLimiteDisponivel()) throw new IllegalStateException("Limite global de usos atingido");
        if (!cupom.atendeSubtotal(subtotal)) throw new IllegalArgumentException("Subtotal nao atende o valor minimo do cupom");
        if (carrinho.getClienteCpf() == null || carrinho.getClienteCpf().isBlank()) {
            throw new IllegalArgumentException("CPF obrigatorio para usar cupom");
        }
        if (usos.existeUso(cupom.getId(), carrinho.getClienteCpf())) {
            throw new IllegalStateException("Cupom ja utilizado por este CPF");
        }
    }

    private Carrinho obterCarrinho(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("carrinhoId nao pode ser vazio");
        return carrinhos.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("Carrinho nao encontrado"));
    }
    private Campanha obterCampanha(Long id) {
        return campanhas.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("Campanha nao encontrada"));
    }
    private Cupom obterCupom(Long id) {
        return cupons.buscarPorId(id).orElseThrow(() -> new IllegalArgumentException("Cupom nao encontrado"));
    }
    private Cupom obterCupomPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("codigo nao pode ser vazio");
        return cupons.buscarPorCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Cupom nao encontrado"));
    }

    public record ItemCarrinhoRequest(Long produtoId, String nome, String categoria,
                                      BigDecimal precoUnitario, int quantidade) {
    }

    private record UnidadeCarrinho(ItemCarrinho item, BigDecimal preco) {
    }
    private static class ItemAgregado {
        final Long produtoId;
        final String nome;
        final BigDecimal preco;
        final int quantidade;
        BigDecimal desconto = BigDecimal.ZERO;
        ItemAgregado(Long produtoId, String nome, BigDecimal preco, int quantidade) {
            this.produtoId = produtoId;
            this.nome = nome;
            this.preco = preco;
            this.quantidade = quantidade;
        }
    }
}
