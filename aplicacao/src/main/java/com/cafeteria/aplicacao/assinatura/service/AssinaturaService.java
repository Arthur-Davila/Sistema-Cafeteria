package com.cafeteria.aplicacao.assinatura.service;

import com.cafeteria.aplicacao.assinatura.exception.IntegracaoPagamentoIndisponivelException;
import com.cafeteria.aplicacao.assinatura.exception.RecursoAssinaturaNaoEncontradoException;
import com.cafeteria.aplicacao.assinatura.model.CotacaoAssinatura;
import com.cafeteria.aplicacao.assinatura.port.AssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.FaixaCepAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.FeriadoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.GatewayPagamentoPort;
import com.cafeteria.aplicacao.assinatura.port.GraoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.NotificacaoAssinaturaPort;
import com.cafeteria.aplicacao.assinatura.port.PedidoRecorrenteRepository;
import com.cafeteria.aplicacao.assinatura.port.PlanoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.TentativaPagamentoRepository;
import com.cafeteria.assinatura.domain.model.Assinatura;
import com.cafeteria.assinatura.domain.model.FaixaCepAssinatura;
import com.cafeteria.assinatura.domain.model.FeriadoAssinatura;
import com.cafeteria.assinatura.domain.model.GraoAssinatura;
import com.cafeteria.assinatura.domain.model.MoagemCafe;
import com.cafeteria.assinatura.domain.model.PedidoRecorrente;
import com.cafeteria.assinatura.domain.model.PeriodicidadeAssinatura;
import com.cafeteria.assinatura.domain.model.PlanoAssinatura;
import com.cafeteria.assinatura.domain.model.StatusAssinatura;
import com.cafeteria.assinatura.domain.model.TentativaPagamento;
import com.cafeteria.assinatura.domain.model.TorraCafe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class AssinaturaService {
    private static final BigDecimal CEM = new BigDecimal("100");
    private static final BigDecimal DESCONTO_SUBSTITUICAO = new BigDecimal("0.10");

    private final PlanoAssinaturaRepository planos;
    private final AssinaturaRepository assinaturas;
    private final GraoAssinaturaRepository graos;
    private final FeriadoAssinaturaRepository feriados;
    private final FaixaCepAssinaturaRepository faixasCep;
    private final PedidoRecorrenteRepository pedidos;
    private final TentativaPagamentoRepository tentativas;
    private final NotificacaoAssinaturaPort notificacoes;
    private final Optional<GatewayPagamentoPort> gatewayPagamento;
    private final Clock clock;
    private final String regiaoCafeteria;
    private final String municipioCafeteria;

    public AssinaturaService(
            PlanoAssinaturaRepository planos,
            AssinaturaRepository assinaturas,
            GraoAssinaturaRepository graos,
            FeriadoAssinaturaRepository feriados,
            FaixaCepAssinaturaRepository faixasCep,
            PedidoRecorrenteRepository pedidos,
            TentativaPagamentoRepository tentativas,
            NotificacaoAssinaturaPort notificacoes,
            Optional<GatewayPagamentoPort> gatewayPagamento,
            Clock clock,
            @Value("${cafeteria.regiao:}") String regiaoCafeteria,
            @Value("${cafeteria.municipio:}") String municipioCafeteria) {
        this.planos = Objects.requireNonNull(planos, "planos");
        this.assinaturas = Objects.requireNonNull(assinaturas, "assinaturas");
        this.graos = Objects.requireNonNull(graos, "graos");
        this.feriados = Objects.requireNonNull(feriados, "feriados");
        this.faixasCep = Objects.requireNonNull(faixasCep, "faixasCep");
        this.pedidos = Objects.requireNonNull(pedidos, "pedidos");
        this.tentativas = Objects.requireNonNull(tentativas, "tentativas");
        this.notificacoes = Objects.requireNonNull(notificacoes, "notificacoes");
        this.gatewayPagamento = Objects.requireNonNull(gatewayPagamento, "gatewayPagamento");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.regiaoCafeteria = regiaoCafeteria == null ? "" : regiaoCafeteria.trim();
        this.municipioCafeteria = municipioCafeteria == null ? "" : municipioCafeteria.trim();
    }

    @Transactional(readOnly = true)
    public List<PlanoAssinatura> listarPlanos() {
        return planos.listar();
    }

    @Transactional(readOnly = true)
    public List<PlanoAssinatura> listarPlanosAtivos() {
        return planos.listar().stream()
                .filter(Objects::nonNull)
                .filter(plano -> plano.isAtivo())
                .toList();
    }

    @Transactional
    public PlanoAssinatura criarPlano(
            String nome, PeriodicidadeAssinatura periodicidade, BigDecimal valorBase, BigDecimal valorFrete) {
        String nomeNormalizado = exigirTexto(nome, "nome");
        if (planos.buscarPorNome(nomeNormalizado).isPresent()) {
            throw new IllegalStateException("Ja existe um plano com esse nome");
        }
        return planos.salvar(new PlanoAssinatura(nomeNormalizado, periodicidade, valorBase, valorFrete));
    }

    @Transactional
    public PlanoAssinatura atualizarPlano(
            Long id, String nome, PeriodicidadeAssinatura periodicidade, BigDecimal valorBase, BigDecimal valorFrete) {
        String nomeNormalizado = exigirTexto(nome, "nome");
        PlanoAssinatura plano = obterPlano(id);
        if (planos.buscarPorNome(nomeNormalizado).filter(outro -> !Objects.equals(outro.getId(), id)).isPresent()) {
            throw new IllegalStateException("Ja existe um plano com esse nome");
        }
        plano.atualizar(nomeNormalizado, periodicidade, valorBase, valorFrete);
        return planos.salvar(plano);
    }

    @Transactional
    public void desativarPlano(Long id) {
        PlanoAssinatura plano = obterPlano(id);
        plano.desativar();
        planos.salvar(plano);
    }

    @Transactional
    public void ativarPlano(Long id) {
        PlanoAssinatura plano = obterPlano(id);
        plano.ativar();
        planos.salvar(plano);
    }

    @Transactional(readOnly = true)
    public List<GraoAssinatura> listarGraos() {
        return graos.listar();
    }

    @Transactional(readOnly = true)
    public List<GraoAssinatura> listarGraosDisponiveis() {
        return graos.listar().stream()
                .filter(Objects::nonNull)
                .filter(grao -> grao.isAtivo())
                .filter(grao -> grao.getEstoqueUnidades() > 0)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GraoAssinatura> listarGraosSimilares(Long graoId) {
        GraoAssinatura original = obterGrao(graoId);
        Set<String> notasOriginais = original.getNotasSensoriais();
        return graos.buscarDisponiveisPorTorra(original.getTorra()).stream()
                .filter(Objects::nonNull)
                .filter(grao -> grao.isAtivo())
                .filter(grao -> !Objects.equals(grao.getId(), original.getId()))
                .filter(grao -> grao.getEstoqueUnidades() > 0)
                .filter(grao -> intersecao(notasOriginais, grao.getNotasSensoriais()) > 0)
                .toList();
    }

    @Transactional
    public GraoAssinatura cadastrarGrao(
            String nome, TorraCafe torra, Set<String> notasSensoriais, int estoqueUnidades) {
        validarNomeGraoUnico(nome, null);
        return graos.salvar(new GraoAssinatura(nome, torra, notasSensoriais, estoqueUnidades));
    }

    @Transactional
    public GraoAssinatura atualizarGrao(
            Long id, String nome, TorraCafe torra, Set<String> notasSensoriais, int estoqueUnidades) {
        GraoAssinatura grao = obterGrao(id);
        validarNomeGraoUnico(nome, id);
        grao.atualizar(nome, torra, notasSensoriais, estoqueUnidades);
        return graos.salvar(grao);
    }

    private void validarNomeGraoUnico(String nome, Long idIgnorado) {
        String nomeNormalizado = exigirTexto(nome, "nome");
        boolean duplicado = graos.listar().stream()
                .filter(Objects::nonNull)
                .filter(grao -> !Objects.equals(grao.getId(), idIgnorado))
                .anyMatch(grao -> grao.getNome().equalsIgnoreCase(nomeNormalizado));
        if (duplicado) {
            throw new IllegalStateException("RN1: Ja existe um grao com esse nome.");
        }
    }

    @Transactional
    public GraoAssinatura atualizarEstoqueGrao(Long id, int estoqueUnidades) {
        GraoAssinatura grao = obterGrao(id);
        grao.atualizarEstoque(estoqueUnidades);
        return graos.salvar(grao);
    }

    @Transactional
    public GraoAssinatura inativarGrao(Long id) {
        GraoAssinatura grao = obterGrao(id);
        grao.desativar();
        return graos.salvar(grao);
    }

    @Transactional
    public GraoAssinatura ativarGrao(Long id) {
        GraoAssinatura grao = obterGrao(id);
        grao.ativar();
        return graos.salvar(grao);
    }

    @Transactional
    public void excluirGrao(Long id) {
        GraoAssinatura grao = obterGrao(id);
        if (grao.getEstoqueUnidades() > 0) {
            throw new IllegalStateException(
                    "RN2: Grao com lotes ou estoque nao pode ser excluido, apenas inativado.");
        }
        boolean usadoEmAssinaturaAtiva = assinaturas.listar().stream()
                .filter(Objects::nonNull)
                .filter(assinatura -> assinatura.getStatus() == StatusAssinatura.ATIVA
                        || assinatura.getStatus() == StatusAssinatura.INADIMPLENTE)
                .anyMatch(assinatura -> Objects.equals(assinatura.getGraoId(), id));
        if (usadoEmAssinaturaAtiva) {
            throw new IllegalStateException(
                    "RN2: Grao presente em assinaturas ativas nao pode ser excluido.");
        }
        graos.excluir(id);
    }

    @Transactional
    public FeriadoAssinatura cadastrarFeriado(
            LocalDate data, String descricao, boolean nacional, String municipio) {
        if (data == null) {
            throw new IllegalArgumentException("data nao pode ser nula");
        }
        if (feriados.existeNaData(data)) {
            throw new IllegalStateException("Ja existe um feriado cadastrado nessa data");
        }
        return feriados.salvar(new FeriadoAssinatura(data, descricao, nacional, municipio));
    }

    @Transactional(readOnly = true)
    public List<FeriadoAssinatura> listarFeriados() {
        return feriados.listar();
    }

    @Transactional
    public void excluirFeriado(Long id) {
        obterFeriado(id);
        feriados.excluir(id);
    }

    @Transactional
    public FaixaCepAssinatura cadastrarFaixaCep(String inicio, String fim, String regiao) {
        FaixaCepAssinatura nova = new FaixaCepAssinatura(inicio, fim, regiao);
        for (FaixaCepAssinatura existente : faixasCep.listar()) {
            if (existente.getCepInicial().compareTo(nova.getCepFinal()) <= 0
                    && nova.getCepInicial().compareTo(existente.getCepFinal()) <= 0) {
                throw new IllegalStateException("A faixa de CEP sobrepoe outra faixa cadastrada");
            }
        }
        return faixasCep.salvar(nova);
    }

    @Transactional(readOnly = true)
    public List<FaixaCepAssinatura> listarFaixasCep() {
        return faixasCep.listar();
    }

    @Transactional
    public void excluirFaixaCep(Long id) {
        if (faixasCep.buscarPorId(id).isEmpty()) {
            throw new RecursoAssinaturaNaoEncontradoException("Faixa de CEP");
        }
        faixasCep.excluir(id);
    }

    @Transactional
    public Assinatura contratar(
            String clienteId,
            Long planoId,
            String cep,
            Long graoId,
            TorraCafe torra,
            MoagemCafe moagem) {
        String clienteValidado = exigirTexto(clienteId, "clienteId");
        if (assinaturas.existeClienteComAssinaturaEmAndamento(clienteValidado)) {
            throw new IllegalStateException(
                    "Cliente ja possui uma assinatura ativa ou pendente; altere a assinatura existente");
        }
        PlanoAssinatura plano = obterPlano(planoId);
        if (!plano.isAtivo()) {
            throw new IllegalStateException("Plano inativo nao pode ser contratado");
        }
        GraoAssinatura grao = obterGrao(graoId);
        if (!grao.isAtivo() || grao.getTorra() != torra) {
            throw new IllegalArgumentException("O grao escolhido deve estar ativo e ter a torra selecionada");
        }
        LocalDate hoje = LocalDate.now(clock);
        Assinatura assinatura = assinaturas.salvar(new Assinatura(
                clienteValidado, plano, cep, graoId, torra, moagem, hoje));
        gatewayPagamento.ifPresent(gateway -> processarCobranca(assinatura, hoje, gateway));
        return assinatura;
    }

    @Transactional(readOnly = true)
    public List<Assinatura> listarAssinaturas() {
        return assinaturas.listar();
    }

    @Transactional(readOnly = true)
    public Assinatura obterAssinatura(Long id) {
        return obterAssinaturaObrigatoria(id);
    }

    @Transactional(readOnly = true)
    public CotacaoAssinatura cotar(Long assinaturaId) {
        Assinatura assinatura = obterAssinaturaObrigatoria(assinaturaId);
        if (assinatura.getStatus() == StatusAssinatura.SUSPENSA
                || assinatura.getStatus() == StatusAssinatura.CANCELADA) {
            throw new IllegalStateException("A assinatura nao possui beneficios ativos");
        }
        return cotar(assinatura, LocalDate.now(clock), false);
    }

    @Transactional
    public Assinatura alterarPreferencias(
            Long assinaturaId, String cep, Long graoId, TorraCafe torra, MoagemCafe moagem) {
        Assinatura assinatura = obterAssinaturaObrigatoria(assinaturaId);
        if (assinatura.getStatus() != StatusAssinatura.ATIVA) {
            throw new IllegalStateException("Somente uma assinatura ativa pode alterar preferencias");
        }
        LocalDate limite = assinatura.getProximaCobranca().minusDays(5);
        if (LocalDate.now(clock).isAfter(limite)) {
            throw new IllegalStateException(
                    "O prazo para alterar preferencias deste ciclo encerrou; a alteracao vale para o proximo ciclo");
        }
        GraoAssinatura grao = obterGrao(graoId);
        if (!grao.isAtivo() || grao.getTorra() != torra) {
            throw new IllegalArgumentException("O grao escolhido deve estar ativo e ter a torra selecionada");
        }
        assinatura.alterarPreferencias(cep, graoId, torra, moagem);
        return assinaturas.salvar(assinatura);
    }

    @Transactional
    public Assinatura pausar(Long assinaturaId, LocalDate retomadaPrevista) {
        Assinatura assinatura = obterAssinaturaObrigatoria(assinaturaId);
        assinatura.pausar(LocalDate.now(clock), retomadaPrevista);
        return assinaturas.salvar(assinatura);
    }

    @Transactional
    public Assinatura retomar(Long assinaturaId) {
        Assinatura assinatura = obterAssinaturaObrigatoria(assinaturaId);
        assinatura.retomar(LocalDate.now(clock));
        return assinaturas.salvar(assinatura);
    }

    @Transactional
    public Assinatura cancelar(Long assinaturaId) {
        Assinatura assinatura = obterAssinaturaObrigatoria(assinaturaId);
        assinatura.cancelar();
        return assinaturas.salvar(assinatura);
    }

    @Transactional
    public Assinatura regularizar(Long assinaturaId) {
        GatewayPagamentoPort gateway = gatewayPagamento.orElseThrow(IntegracaoPagamentoIndisponivelException::new);
        Assinatura assinatura = obterAssinaturaObrigatoria(assinaturaId);
        if (assinaturas.existeClienteComAssinaturaEmAndamento(assinatura.getClienteId())) {
            throw new IllegalStateException(
                    "Cliente possui outra assinatura ativa ou pendente; regularize essa assinatura primeiro");
        }
        LocalDate hoje = LocalDate.now(clock);
        assinatura.solicitarRegularizacao(hoje);
        assinaturas.salvar(assinatura);
        processarCobranca(assinatura, hoje, gateway);
        return assinatura;
    }

    @Transactional(readOnly = true)
    public List<PedidoRecorrente> listarPedidos(Long assinaturaId) {
        obterAssinaturaObrigatoria(assinaturaId);
        return pedidos.listarPorAssinatura(assinaturaId);
    }

    @Transactional(readOnly = true)
    public List<TentativaPagamento> listarTentativas(Long assinaturaId) {
        obterAssinaturaObrigatoria(assinaturaId);
        return tentativas.listarPorAssinatura(assinaturaId);
    }

    @Transactional(readOnly = true)
    public List<com.cafeteria.assinatura.domain.model.NotificacaoAssinatura> listarNotificacoesPendentes() {
        return notificacoes.listarPendentes();
    }

    @Transactional
    public void marcarNotificacaoEnviada(Long notificacaoId) {
        notificacoes.marcarEnviada(notificacaoId);
    }

    @Transactional
    public List<PedidoRecorrente> processarCobrancas() {
        GatewayPagamentoPort gateway = gatewayPagamento.orElseThrow(IntegracaoPagamentoIndisponivelException::new);
        LocalDate hoje = LocalDate.now(clock);
        retomarPausasVencidas(hoje);
        List<PedidoRecorrente> gerados = new ArrayList<>();
        for (Assinatura assinatura : assinaturas.buscarProcessaveis()) {
            if (deveProcessar(assinatura, hoje)) {
                PedidoRecorrente pedido = processarCobranca(assinatura, hoje, gateway);
                if (pedido != null) {
                    gerados.add(pedido);
                }
            }
        }
        return List.copyOf(gerados);
    }

    private PedidoRecorrente processarCobranca(
            Assinatura assinatura, LocalDate hoje, GatewayPagamentoPort gateway) {
        LocalDate dataGeracao = ultimoDiaUtilAte(assinatura.getProximaCobranca());
        if (pedidos.existeParaCiclo(assinatura.getId(), assinatura.getProximaCobranca())) {
            return null;
        }

        GraoAssinatura original = obterGrao(assinatura.getGraoId());
        GraoAssinatura selecionado = escolherGrao(original);
        boolean substituido = !Objects.equals(original.getId(), selecionado.getId());
        CotacaoAssinatura cotacao = cotar(assinatura, dataGeracao, substituido);
        String referencia = "ASS-" + assinatura.getId() + "-"
                + assinatura.getProximaCobranca() + "-" + hoje;
        GatewayPagamentoPort.Resultado resultado = Objects.requireNonNull(
                gateway.cobrar(assinatura.getClienteId(), referencia, cotacao.valorTotal()),
                "gateway de pagamento retornou resultado nulo");

        tentativas.salvar(new TentativaPagamento(
                assinatura.getId(),
                assinatura.getProximaCobranca(),
                hoje,
                cotacao.valorTotal(),
                resultado == GatewayPagamentoPort.Resultado.APROVADO));
        if (resultado == GatewayPagamentoPort.Resultado.RECUSADO) {
            assinatura.registrarFalha(hoje);
            assinaturas.salvar(assinatura);
            return null;
        }

        selecionado.consumirUnidade();
        graos.salvar(selecionado);
        PedidoRecorrente pedido = pedidos.salvar(new PedidoRecorrente(
                assinatura.getId(),
                assinatura.getClienteId(),
                assinatura.getProximaCobranca(),
                dataGeracao,
                original.getId(),
                selecionado.getId(),
                cotacao.descontoProgressivoPercentual(),
                substituido,
                cotacao.valorPlanoComDesconto(),
                cotacao.valorFrete(),
                cotacao.valorTotal()));
        assinatura.registrarPagamentoAprovado(dataGeracao);
        assinaturas.salvar(assinatura);
        if (substituido) {
            notificacoes.enfileirar(
                    assinatura.getId(),
                    assinatura.getClienteId(),
                    "O grao " + original.getNome() + " foi substituido por " + selecionado.getNome()
                            + "; desconto de 10% aplicado ao item.",
                    clock.instant());
        }
        return pedido;
    }

    private void retomarPausasVencidas(LocalDate hoje) {
        for (Assinatura assinatura : assinaturas.buscarPausadas()) {
            List<com.cafeteria.assinatura.domain.model.PeriodoPausa> pausas = assinatura.getPausas();
            if (!pausas.isEmpty()
                    && !pausas.get(pausas.size() - 1).getRetomadaPrevista().isAfter(hoje)) {
                assinatura.retomar(hoje);
                assinaturas.salvar(assinatura);
            }
        }
    }

    private boolean deveProcessar(Assinatura assinatura, LocalDate hoje) {
        if (assinatura.getStatus() == StatusAssinatura.INADIMPLENTE) {
            return assinatura.getUltimaTentativa() != null
                    && assinatura.getUltimaTentativa().isBefore(hoje);
        }
        return !ultimoDiaUtilAte(assinatura.getProximaCobranca()).isAfter(hoje);
    }

    private CotacaoAssinatura cotar(Assinatura assinatura, LocalDate data, boolean substituicao) {
        boolean estaAtiva = assinatura.getStatus() == StatusAssinatura.ATIVA
                || assinatura.getStatus() == StatusAssinatura.INADIMPLENTE;
        long mesesAtivos = estaAtiva ? assinatura.mesesAtivosAte(data) : 0;
        int descontoPercentual = (int) Math.min(20, (mesesAtivos / 3) * 5);
        BigDecimal valorPlano = assinatura.getValorBaseContratado()
                .multiply(CEM.subtract(BigDecimal.valueOf(descontoPercentual)))
                .divide(CEM, 2, RoundingMode.HALF_UP);
        if (substituicao) {
            valorPlano = valorPlano.multiply(BigDecimal.ONE.subtract(DESCONTO_SUBSTITUICAO))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal frete = calcularFrete(assinatura);
        return new CotacaoAssinatura(
                assinatura.getValorBaseContratado(),
                descontoPercentual,
                valorPlano,
                frete,
                valorPlano.add(frete).setScale(2, RoundingMode.HALF_UP));
    }

    private BigDecimal calcularFrete(Assinatura assinatura) {
        if (assinatura.getPeriodicidadeContratada() == PeriodicidadeAssinatura.ANUAL) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        String regiaoCliente = faixasCep.listar().stream()
                .filter(Objects::nonNull)
                .filter(faixa -> faixa.contem(assinatura.getCep()))
                .map(faixa -> faixa.getRegiao())
                .findFirst()
                .orElse("");
        if (!regiaoCafeteria.isBlank() && regiaoCliente.equalsIgnoreCase(regiaoCafeteria)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return assinatura.getValorFreteContratado();
    }

    private GraoAssinatura escolherGrao(GraoAssinatura original) {
        if (original.getEstoqueUnidades() > 0) {
            return original;
        }
        Set<String> notasOriginais = original.getNotasSensoriais();
        return graos.buscarDisponiveisPorTorra(original.getTorra()).stream()
                .filter(Objects::nonNull)
                .filter(grao -> !Objects.equals(grao.getId(), original.getId()))
                .map(grao -> new GraoSimilaridade(grao, intersecao(notasOriginais, grao.getNotasSensoriais())))
                .filter(similaridade -> similaridade.notasComuns() > 0)
                .sorted((primeira, segunda) -> {
                    int porNotas = Integer.compare(
                            segunda.notasComuns(),
                            primeira.notasComuns());
                    if (porNotas != 0) {
                        return porNotas;
                    }
                    return primeira.grao().getNome()
                            .compareToIgnoreCase(segunda.grao().getNome());
                })
                .map(similaridade -> similaridade.grao())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Nao ha grao substituto disponivel com a mesma torra e notas similares"));
    }

    private static int intersecao(Set<String> primeiro, Set<String> segundo) {
        return (int) primeiro.stream().filter(segundo::contains).count();
    }

    private LocalDate ultimoDiaUtilAte(LocalDate data) {
        LocalDate candidato = data;
        while (candidato.getDayOfWeek() == DayOfWeek.SATURDAY
                || candidato.getDayOfWeek() == DayOfWeek.SUNDAY
                || ehFeriadoDaCafeteria(candidato)) {
            candidato = candidato.minusDays(1);
        }
        return candidato;
    }

    private boolean ehFeriadoDaCafeteria(LocalDate data) {
        return feriados.listar().stream()
                .filter(feriado -> feriado.getData().equals(data))
                .anyMatch(feriado -> feriado.isNacional()
                        || (!municipioCafeteria.isBlank()
                        && feriado.getMunicipio().toLowerCase(Locale.ROOT)
                        .equals(municipioCafeteria.toLowerCase(Locale.ROOT))));
    }

    private PlanoAssinatura obterPlano(Long id) {
        return planos.buscarPorId(Objects.requireNonNull(id, "planoId"))
                .orElseThrow(() -> new RecursoAssinaturaNaoEncontradoException("Plano de assinatura"));
    }

    private GraoAssinatura obterGrao(Long id) {
        return graos.buscarPorId(Objects.requireNonNull(id, "graoId"))
                .orElseThrow(() -> new RecursoAssinaturaNaoEncontradoException("Grao"));
    }

    private FeriadoAssinatura obterFeriado(Long id) {
        return feriados.buscarPorId(Objects.requireNonNull(id, "feriadoId"))
                .orElseThrow(() -> new RecursoAssinaturaNaoEncontradoException("Feriado"));
    }

    private Assinatura obterAssinaturaObrigatoria(Long id) {
        return assinaturas.buscarPorId(Objects.requireNonNull(id, "assinaturaId"))
                .orElseThrow(() -> new RecursoAssinaturaNaoEncontradoException("Assinatura"));
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }

    private record GraoSimilaridade(GraoAssinatura grao, int notasComuns) {
    }
}
