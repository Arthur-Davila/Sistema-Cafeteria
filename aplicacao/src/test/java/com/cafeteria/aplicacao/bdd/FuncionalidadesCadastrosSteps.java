package com.cafeteria.aplicacao.bdd;

import com.cafeteria.aplicacao.assinatura.port.AssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.FaixaCepAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.FeriadoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.GatewayPagamentoPort;
import com.cafeteria.aplicacao.assinatura.port.GraoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.NotificacaoAssinaturaPort;
import com.cafeteria.aplicacao.assinatura.port.PedidoRecorrenteRepository;
import com.cafeteria.aplicacao.assinatura.port.PlanoAssinaturaRepository;
import com.cafeteria.aplicacao.assinatura.port.TentativaPagamentoRepository;
import com.cafeteria.aplicacao.assinatura.service.AssinaturaService;
import com.cafeteria.aplicacao.cardapio.service.CardapioService;
import com.cafeteria.aplicacao.pedido.PedidoServico;
import com.cafeteria.aplicacao.pedido.ProdutoDoCardapio;
import com.cafeteria.aplicacao.service.InsumoService;
import com.cafeteria.aplicacao.testes.Cenario;
import com.cafeteria.assinatura.domain.model.Assinatura;
import com.cafeteria.assinatura.domain.model.FaixaCepAssinatura;
import com.cafeteria.assinatura.domain.model.FeriadoAssinatura;
import com.cafeteria.assinatura.domain.model.GraoAssinatura;
import com.cafeteria.assinatura.domain.model.NotificacaoAssinatura;
import com.cafeteria.assinatura.domain.model.MoagemCafe;
import com.cafeteria.assinatura.domain.model.PedidoRecorrente;
import com.cafeteria.assinatura.domain.model.PeriodicidadeAssinatura;
import com.cafeteria.assinatura.domain.model.PlanoAssinatura;
import com.cafeteria.assinatura.domain.model.TentativaPagamento;
import com.cafeteria.assinatura.domain.model.TorraCafe;
import com.cafeteria.cardapio.domain.model.Categoria;
import com.cafeteria.cardapio.domain.model.ItemFichaTecnica;
import com.cafeteria.cardapio.domain.model.Produto;
import com.cafeteria.cardapio.domain.repository.CategoriaRepository;
import com.cafeteria.cardapio.domain.repository.ProdutoRepository;
import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.estoque.domain.model.Insumo;
import com.cafeteria.estoque.domain.model.UnidadeMedida;
import com.cafeteria.estoque.domain.repository.InsumoRepository;
import com.cafeteria.pedido.domain.model.Canal;
import com.cafeteria.pedido.domain.model.Pedido;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FuncionalidadesCadastrosSteps {
    private final MemoryCategorias categorias = new MemoryCategorias();
    private final MemoryProdutos produtos = new MemoryProdutos();
    private final MemoryInsumos insumos = new MemoryInsumos();
    private final MemoryGraos graos = new MemoryGraos();
    private final MemoryAssinaturas assinaturas = new MemoryAssinaturas();

    private CardapioService cardapio;
    private InsumoService insumoService;
    private AssinaturaService assinaturaService;
    private Cenario cenarioPedidos;
    private Categoria categoriaAtual;
    private Produto produtoAtual;
    private Insumo insumoAtual;
    private GraoAssinatura graoAtual;
    private Pedido pedidoComPrecoCongelado;
    private List<GraoAssinatura> graosDisponiveis;
    private List<GraoAssinatura> similaresEncontrados;
    private RuntimeException ultimaExcecao;
    private long sequenciaInsumo = 1;

    @Before
    public void prepararCenario() {
        categorias.limpar();
        produtos.limpar();
        insumos.limpar();
        graos.limpar();
        assinaturas.limpar();
        ultimaExcecao = null;
        sequenciaInsumo = 1;

        cardapio = new CardapioService(produtos, categorias, insumos);
        insumoService = new InsumoService(insumos, produtos);
        assinaturaService = new AssinaturaService(
                new MemoryPlanos(),
                assinaturas,
                graos,
                new MemoryFeriados(),
                new MemoryFaixasCep(),
                new MemoryPedidosRecorrentes(),
                new MemoryTentativas(),
                new MemoryNotificacoes(),
                Optional.<GatewayPagamentoPort>empty(),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
                "",
                "");
        cenarioPedidos = new Cenario();
        categoriaAtual = null;
        produtoAtual = null;
        insumoAtual = null;
        graoAtual = null;
        pedidoComPrecoCongelado = null;
        graosDisponiveis = List.of();
        similaresEncontrados = List.of();
    }

    @Dado("que o gerente cadastrou a categoria {string}")
    public void cadastrarCategoria(String nome) {
        categoriaAtual = cardapio.cadastrarCategoria(nome, "Categoria de teste");
        categoriaAtual = categorias.buscarPorId(categoriaAtual.getId()).orElseThrow();
    }

    @Dado("que existe o produto ativo {string}")
    public void criarProdutoAtivo(String nome) {
        garantirCategoria();
        Insumo ingrediente = criarInsumoValido("Ingrediente " + sequenciaInsumo++, BigDecimal.TEN);
        produtoAtual = cardapio.cadastrarProduto(
                nome,
                "Produto de teste",
                10.0,
                categoriaAtual.getId(),
                5,
                List.of(new ItemFichaTecnica(ingrediente.getId(), 1.0)));
    }

    @Dado("que existe o produto inativo {string}")
    public void criarProdutoInativo(String nome) {
        garantirCategoria();
        produtoAtual = cardapio.cadastrarProduto(
                nome, "Produto de teste", 10.0, categoriaAtual.getId(), 5, List.of());
    }

    @Quando("o gerente tenta cadastrar o produto {string} com preço {double}")
    public void tentarCadastrarProduto(String nome, double preco) {
        executar(() -> cardapio.cadastrarProduto(
                nome, "Produto de teste", preco, garantirCategoria().getId(), 5, List.of()));
    }

    @Quando("o gerente tenta cadastrar outro produto ativo chamado {string}")
    public void tentarCadastrarProdutoDuplicado(String nome) {
        executar(() -> {
            Insumo ingrediente = criarInsumoValido("Ingrediente " + sequenciaInsumo++, BigDecimal.TEN);
            produtoAtual = cardapio.cadastrarProduto(
                    nome,
                    "Produto duplicado",
                    12.0,
                    garantirCategoria().getId(),
                    5,
                    List.of(new ItemFichaTecnica(ingrediente.getId(), 1.0)));
        });
    }

    @Quando("o gerente tenta ativar o produto")
    public void tentarAtivarProduto() {
        executar(() -> produtoAtual = cardapio.ativarProduto(produtoAtual.getId()));
    }

    @Quando("o gerente edita o preço do produto para {double}")
    public void editarPrecoProduto(double preco) {
        produtoAtual = cardapio.editarProduto(
                produtoAtual.getId(),
                produtoAtual.getNome(),
                produtoAtual.getDescricao(),
                preco,
                categoriaAtual.getId(),
                produtoAtual.getTempoPreparoMinutos());
    }

    @Quando("o gerente inativa o produto")
    public void inativarProduto() {
        produtoAtual = cardapio.inativarProduto(produtoAtual.getId());
    }

    @Quando("o gerente tenta excluir a categoria")
    public void tentarExcluirCategoria() {
        executar(() -> cardapio.excluirCategoria(categoriaAtual.getId()));
    }

    @Quando("o cliente consulta o cardápio dessa categoria")
    public void consultarCardapioDaCategoria() {
        assertTrue(cardapio.listarCardapioPorCategoria(categoriaAtual.getId())
                .stream().allMatch(item -> Boolean.TRUE.equals(item.getAtivo())));
    }

    @Então("a operação deve ser recusada pela regra {string}")
    public void operacaoRecusadaPelaRegra(String regra) {
        assertNotNull(ultimaExcecao, "Era esperada uma falha da " + regra);
        assertTrue(
                ultimaExcecao.getMessage().contains(regra),
                "Mensagem não identificou " + regra + ": " + ultimaExcecao.getMessage());
    }

    @Então("a operação deve ser aceita")
    public void operacaoAceita() {
        assertNull(ultimaExcecao);
    }

    @Então("a categoria deve informar {int} produtos ativos vinculados")
    public void categoriaInformaProdutosAtivos(int quantidade) {
        assertNotNull(ultimaExcecao);
        assertTrue(ultimaExcecao.getMessage().contains(quantidade + " produto"));
    }

    @Então("o produto deve permanecer inativo")
    public void produtoPermaneceInativo() {
        assertFalse(Boolean.TRUE.equals(cardapio.buscarProdutoPorId(produtoAtual.getId()).getAtivo()));
    }

    @Então("o preço do produto deve ser {double}")
    public void validarPrecoProduto(double preco) {
        assertEquals(0, Double.compare(preco, produtoAtual.getPreco()));
    }

    @Então("o cardápio da categoria deve conter {int} produto ativo")
    public void validarQuantidadeNoCardapio(int quantidade) {
        assertEquals(quantidade, cardapio.listarCardapioPorCategoria(categoriaAtual.getId()).size());
    }

    @Então("a categoria deve ser excluída")
    public void categoriaExcluida() {
        assertNull(categorias.buscarPorId(categoriaAtual.getId()).orElse(null));
    }

    @Dado("que há um produto disponível para pedido")
    public void produtoDisponivelParaPedido() {
        assertTrue(cenarioPedidos.cardapio.buscar(cenarioPedidos.cappuccino.id()).isPresent());
    }

    @Quando("o cliente adiciona o produto ao pedido e o preço do cardápio muda")
    public void adicionarProdutoEAlterarPreco() {
        pedidoComPrecoCongelado = cenarioPedidos.pedidoServico.iniciar(Canal.APP, null);
        cenarioPedidos.pedidoServico.adicionarItem(
                pedidoComPrecoCongelado.id(), cenarioPedidos.cappuccino.id(), 1);
        cenarioPedidos.cardapio.adicionar(new ProdutoDoCardapio(
                cenarioPedidos.cappuccino.id(),
                cenarioPedidos.cappuccino.nome(),
                Dinheiro.reais(15),
                cenarioPedidos.cappuccino.minutosDePreparo(),
                true,
                cenarioPedidos.cappuccino.promocaoProdutoId(),
                cenarioPedidos.cappuccino.categoria()));
    }

    @Então("o pedido deve manter o preço anterior do produto")
    public void pedidoMantemPrecoAnterior() {
        Pedido pedido = cenarioPedidos.pedidoServico.buscar(pedidoComPrecoCongelado.id());
        assertEquals(Dinheiro.reais(10), pedido.itens().get(0).precoUnitario());
        assertEquals(Dinheiro.reais(15),
                cenarioPedidos.cardapio.buscar(cenarioPedidos.cappuccino.id()).orElseThrow().preco());
    }

    @Quando("o gerente tenta cadastrar um insumo com saldo {double}")
    public void tentarCadastrarInsumoComSaldo(double saldo) {
        executar(() -> insumoService.cadastrar(new Insumo(
                "Insumo de teste",
                UnidadeMedida.UNIDADE,
                BigDecimal.valueOf(saldo),
                BigDecimal.ZERO)));
    }

    @Quando("o gerente tenta cadastrar um insumo sem unidade de medida")
    public void tentarCadastrarInsumoSemUnidade() {
        executar(() -> insumoService.cadastrar(new Insumo(
                "Insumo sem unidade", null, BigDecimal.ZERO, BigDecimal.ZERO)));
    }

    @Quando("o gerente tenta cadastrar um insumo com estoque mínimo negativo")
    public void tentarCadastrarInsumoComMinimoNegativo() {
        executar(() -> insumoService.cadastrar(new Insumo(
                "Insumo com mínimo inválido",
                UnidadeMedida.UNIDADE,
                BigDecimal.ZERO,
                BigDecimal.valueOf(-1))));
    }

    @Dado("que existe o insumo {string} com saldo {double}")
    public void cadastrarInsumo(String nome, double saldo) {
        insumoAtual = insumoService.cadastrar(new Insumo(
                nome, UnidadeMedida.UNIDADE, BigDecimal.valueOf(saldo), BigDecimal.ZERO));
    }

    @Quando("o gerente tenta cadastrar outro insumo chamado {string}")
    public void tentarCadastrarInsumoDuplicado(String nome) {
        executar(() -> insumoService.cadastrar(new Insumo(
                nome, UnidadeMedida.UNIDADE, BigDecimal.ONE, BigDecimal.ZERO)));
    }

    @Quando("o gerente atualiza o saldo do insumo para {double}")
    public void atualizarSaldoInsumo(double saldo) {
        Insumo atualizado = new Insumo(
                insumoAtual.getNome(),
                insumoAtual.getUnidadeMedida(),
                BigDecimal.valueOf(saldo),
                insumoAtual.getQuantidadeMinima());
        insumoAtual = insumoService.atualizar(insumoAtual.getId(), atualizado);
    }

    @Quando("o gerente inativa o insumo")
    public void inativarInsumo() {
        insumoAtual = insumoService.inativar(insumoAtual.getId());
    }

    @Quando("o gerente tenta excluir fisicamente o insumo")
    public void excluirInsumo() {
        executar(() -> insumoService.deletar(insumoAtual.getId()));
    }

    @Dado("que o insumo está vinculado a uma ficha técnica")
    public void vincularInsumoAFichaTecnica() {
        produtos.insumosVinculados.add(insumoAtual.getId());
    }

    @Então("o saldo do insumo deve continuar em {double}")
    public void validarSaldoInsumo(double saldo) {
        assertEquals(
                0,
                BigDecimal.valueOf(saldo).compareTo(
                        insumoService.buscarPorId(insumoAtual.getId()).getQuantidadeEstoque()));
    }

    @Então("o insumo deve ficar inativo")
    public void insumoFicaInativo() {
        assertFalse(insumoService.buscarPorId(insumoAtual.getId()).getAtivo());
    }

    @Então("o insumo deve ser removido")
    public void insumoRemovido() {
        assertTrue(insumos.buscarPorId(insumoAtual.getId()).isEmpty());
    }

    @Dado("que existe o grão {string} de torra {string}, notas {string} e estoque {int}")
    public void criarGrao(String nome, String torra, String notas, int estoque) {
        graoAtual = assinaturaService.cadastrarGrao(
                nome, TorraCafe.valueOf(torra), separarNotas(notas), estoque);
    }

    @Quando("o gerente tenta cadastrar um grão sem torra")
    public void tentarCadastrarGraoSemTorra() {
        executar(() -> assinaturaService.cadastrarGrao(
                "Grão sem torra", null, Set.of("chocolate"), 1));
    }

    @Quando("o gerente tenta cadastrar outro grão chamado {string}")
    public void tentarCadastrarGraoDuplicado(String nome) {
        executar(() -> assinaturaService.cadastrarGrao(
                nome, TorraCafe.MEDIA, Set.of("chocolate"), 1));
    }

    @Quando("o gerente atualiza as notas do grão para {string}")
    public void atualizarNotasGrao(String notas) {
        graoAtual = assinaturaService.atualizarGrao(
                graoAtual.getId(),
                graoAtual.getNome(),
                graoAtual.getTorra(),
                separarNotas(notas),
                graoAtual.getEstoqueUnidades());
    }

    @Quando("o sistema consulta os grãos disponíveis")
    public void consultarGraosDisponiveis() {
        graosDisponiveis = assinaturaService.listarGraosDisponiveis();
    }

    @Quando("o sistema busca grãos similares")
    public void buscarGraosSimilares() {
        similaresEncontrados = assinaturaService.listarGraosSimilares(graoAtual.getId());
    }

    private GraoAssinatura produtosGraoSimilar;

    @Dado("que há um grão similar disponível com torra e nota em comum")
    public void criarGraoSimilar() {
        if (graoAtual == null) {
            graoAtual = assinaturaService.cadastrarGrao(
                    "Grão base", TorraCafe.MEDIA, Set.of("chocolate"), 0);
        }
        produtosGraoSimilar = assinaturaService.cadastrarGrao(
                "Grão similar", graoAtual.getTorra(), graoAtual.getNotasSensoriais(), 5);
        assinaturaService.cadastrarGrao(
                "Grão de outra torra", TorraCafe.ESCURA, graoAtual.getNotasSensoriais(), 5);
        assinaturaService.cadastrarGrao(
                "Grão sem estoque", graoAtual.getTorra(), graoAtual.getNotasSensoriais(), 0);
    }

    @Quando("o gerente tenta excluir o grão com estoque")
    public void tentarExcluirGraoComEstoque() {
        executar(() -> assinaturaService.excluirGrao(graoAtual.getId()));
    }

    @Dado("que o grão está vinculado a uma assinatura ativa")
    public void vincularGraoAAssinaturaAtiva() {
        PlanoAssinatura plano = new PlanoAssinatura(
                "Plano de teste",
                PeriodicidadeAssinatura.MENSAL,
                BigDecimal.valueOf(50),
                BigDecimal.ZERO);
        Assinatura assinatura = new Assinatura(
                "CLIENTE-TESTE",
                plano,
                "01000-000",
                graoAtual.getId(),
                graoAtual.getTorra(),
                MoagemCafe.GRAO,
                LocalDate.of(2026, 1, 1));
        assinatura.registrarPagamentoAprovado(LocalDate.of(2026, 1, 1));
        assinaturas.salvar(assinatura);
    }

    @Quando("o gerente inativa o grão")
    public void inativarGrao() {
        graoAtual = assinaturaService.inativarGrao(graoAtual.getId());
    }

    @Então("o grão deve ficar inativo")
    public void graoFicaInativo() {
        assertFalse(assinaturaService.listarGraos().stream()
                .filter(grao -> Objects.equals(grao.getId(), graoAtual.getId()))
                .findFirst().orElseThrow().isAtivo());
    }

    @Então("a lista de grãos similares deve conter somente o grão elegível")
    public void validarGraosSimilares() {
        assertEquals(List.of(produtosGraoSimilar), similaresEncontrados);
    }

    @Então("o grão deve aparecer entre os disponíveis")
    public void validarGraoDisponivel() {
        assertTrue(graosDisponiveis.contains(graoAtual));
    }

    @Então("as notas sensoriais do grão devem ser atualizadas")
    public void notasSensoriaisAtualizadas() {
        assertEquals(Set.of("caramelo", "floral"), graoAtual.getNotasSensoriais());
    }

    private Categoria garantirCategoria() {
        if (categoriaAtual == null) {
            cadastrarCategoria("Bebidas");
        }
        return categoriaAtual;
    }

    private Insumo criarInsumoValido(String nome, BigDecimal saldo) {
        return insumos.salvar(new Insumo(nome, UnidadeMedida.UNIDADE, saldo, BigDecimal.ZERO));
    }

    private static Set<String> separarNotas(String notas) {
        Set<String> resultado = new LinkedHashSet<>();
        for (String nota : notas.split(",")) {
            resultado.add(nota.trim());
        }
        return resultado;
    }

    private void executar(Runnable acao) {
        ultimaExcecao = null;
        try {
            acao.run();
        } catch (RuntimeException e) {
            ultimaExcecao = e;
        }
    }

    private static void definirId(Object entidade, Long id) {
        try {
            Field campo = entidade.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidade, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Não foi possível atribuir ID ao objeto de teste.", e);
        }
    }

    private static final class MemoryCategorias implements CategoriaRepository {
        private final Map<Long, Categoria> dados = new LinkedHashMap<>();
        private final AtomicLong ids = new AtomicLong();

        @Override public boolean existePorNome(String nome) {
            return dados.values().stream().anyMatch(c -> c.getNome().equalsIgnoreCase(nome));
        }
        @Override public Optional<Categoria> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }
        @Override public List<Categoria> listarTodas() { return List.copyOf(dados.values()); }
        @Override public Categoria salvar(Categoria categoria) {
            if (categoria.getId() == null) definirId(categoria, ids.incrementAndGet());
            dados.put(categoria.getId(), categoria);
            return categoria;
        }
        @Override public void excluir(Categoria categoria) { dados.remove(categoria.getId()); }
        private void limpar() { dados.clear(); ids.set(0); }
    }

    private static final class MemoryProdutos implements ProdutoRepository {
        private final Map<Long, Produto> dados = new LinkedHashMap<>();
        private final Set<Long> insumosVinculados = new LinkedHashSet<>();
        private final AtomicLong ids = new AtomicLong();

        @Override public boolean existeNomeAtivo(String nome) {
            return dados.values().stream()
                    .anyMatch(p -> Boolean.TRUE.equals(p.getAtivo()) && p.getNome().equalsIgnoreCase(nome));
        }
        @Override public boolean existeOutroNomeAtivo(String nome, Long id) {
            return dados.values().stream()
                    .anyMatch(p -> Boolean.TRUE.equals(p.getAtivo())
                            && !Objects.equals(p.getId(), id)
                            && p.getNome().equalsIgnoreCase(nome));
        }
        @Override public long contarPorCategoria(Long categoriaId) {
            return dados.values().stream().filter(p -> Objects.equals(p.getCategoria().getId(), categoriaId)).count();
        }
        @Override public long contarAtivosPorCategoria(Long categoriaId) {
            return dados.values().stream()
                    .filter(p -> Boolean.TRUE.equals(p.getAtivo()))
                    .filter(p -> Objects.equals(p.getCategoria().getId(), categoriaId))
                    .count();
        }
        @Override public List<Produto> listarAtivosPorCategoria(Long categoriaId) {
            return dados.values().stream()
                    .filter(p -> Boolean.TRUE.equals(p.getAtivo()))
                    .filter(p -> Objects.equals(p.getCategoria().getId(), categoriaId))
                    .toList();
        }
        @Override public List<Produto> listarAtivos() {
            return dados.values().stream().filter(p -> Boolean.TRUE.equals(p.getAtivo())).toList();
        }
        @Override public List<Produto> listarTodos() { return List.copyOf(dados.values()); }
        @Override public Optional<Produto> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }
        @Override public Produto salvar(Produto produto) {
            if (produto.getId() == null) definirId(produto, ids.incrementAndGet());
            dados.put(produto.getId(), produto);
            return produto;
        }
        @Override public boolean existeInsumoEmFichaTecnica(Long insumoId) {
            return insumosVinculados.contains(insumoId) || dados.values().stream()
                    .flatMap(p -> p.getFichaTecnica().stream())
                    .anyMatch(item -> Objects.equals(item.getInsumoId(), insumoId));
        }
        private void limpar() {
            dados.clear();
            insumosVinculados.clear();
            ids.set(0);
        }
    }

    private static final class MemoryInsumos implements InsumoRepository {
        private final Map<Long, Insumo> dados = new LinkedHashMap<>();
        private final AtomicLong ids = new AtomicLong();

        @Override public boolean existePorNome(String nome) {
            return dados.values().stream().anyMatch(i -> i.getNome().equalsIgnoreCase(nome));
        }
        @Override public Optional<Insumo> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }
        @Override public List<Insumo> listarTodos() { return List.copyOf(dados.values()); }
        @Override public Insumo salvar(Insumo insumo) {
            if (insumo.getId() == null) definirId(insumo, ids.incrementAndGet());
            dados.put(insumo.getId(), insumo);
            return insumo;
        }
        @Override public void excluir(Insumo insumo) { dados.remove(insumo.getId()); }
        private void limpar() { dados.clear(); ids.set(0); }
    }

    private static final class MemoryGraos implements GraoAssinaturaRepository {
        private final Map<Long, GraoAssinatura> dados = new LinkedHashMap<>();
        private final AtomicLong ids = new AtomicLong();

        @Override public Optional<GraoAssinatura> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }
        @Override public List<GraoAssinatura> listar() { return List.copyOf(dados.values()); }
        @Override public List<GraoAssinatura> buscarDisponiveisPorTorra(TorraCafe torra) {
            return dados.values().stream()
                    .filter(g -> g.getTorra() == torra && g.getEstoqueUnidades() > 0)
                    .toList();
        }
        @Override public GraoAssinatura salvar(GraoAssinatura grao) {
            if (grao.getId() == null) definirId(grao, ids.incrementAndGet());
            dados.put(grao.getId(), grao);
            return grao;
        }
        @Override public void excluir(Long id) { dados.remove(id); }
        private void limpar() { dados.clear(); ids.set(0); }
    }

    private static final class MemoryPlanos implements PlanoAssinaturaRepository {
        @Override public List<PlanoAssinatura> listar() { return List.of(); }
        @Override public Optional<PlanoAssinatura> buscarPorId(Long id) { return Optional.empty(); }
        @Override public Optional<PlanoAssinatura> buscarPorNome(String nome) { return Optional.empty(); }
        @Override public PlanoAssinatura salvar(PlanoAssinatura plano) { return plano; }
    }

    private static final class MemoryAssinaturas implements AssinaturaRepository {
        private final List<Assinatura> dados = new ArrayList<>();
        @Override public Optional<Assinatura> buscarPorId(Long id) { return Optional.empty(); }
        @Override public boolean existeClienteComAssinaturaEmAndamento(String clienteId) { return false; }
        @Override public List<Assinatura> listar() { return List.copyOf(dados); }
        @Override public List<Assinatura> buscarProcessaveis() { return List.of(); }
        @Override public List<Assinatura> buscarPausadas() { return List.of(); }
        @Override public Assinatura salvar(Assinatura assinatura) { dados.add(assinatura); return assinatura; }
        private void limpar() { dados.clear(); }
    }

    private static final class MemoryFeriados implements FeriadoAssinaturaRepository {
        @Override public List<FeriadoAssinatura> listar() { return List.of(); }
        @Override public boolean existeNaData(LocalDate data) { return false; }
        @Override public Optional<FeriadoAssinatura> buscarPorId(Long id) { return Optional.empty(); }
        @Override public FeriadoAssinatura salvar(FeriadoAssinatura feriado) { return feriado; }
        @Override public void excluir(Long id) { }
    }

    private static final class MemoryFaixasCep implements FaixaCepAssinaturaRepository {
        @Override public List<FaixaCepAssinatura> listar() { return List.of(); }
        @Override public Optional<FaixaCepAssinatura> buscarPorId(Long id) { return Optional.empty(); }
        @Override public FaixaCepAssinatura salvar(FaixaCepAssinatura faixa) { return faixa; }
        @Override public void excluir(Long id) { }
    }

    private static final class MemoryPedidosRecorrentes implements PedidoRecorrenteRepository {
        @Override public boolean existeParaCiclo(Long assinaturaId, LocalDate dataFaturamento) { return false; }
        @Override public List<PedidoRecorrente> listarPorAssinatura(Long assinaturaId) { return List.of(); }
        @Override public PedidoRecorrente salvar(PedidoRecorrente pedido) { return pedido; }
    }

    private static final class MemoryTentativas implements TentativaPagamentoRepository {
        @Override public List<TentativaPagamento> listarPorAssinatura(Long assinaturaId) { return List.of(); }
        @Override public TentativaPagamento salvar(TentativaPagamento tentativa) { return tentativa; }
    }

    private static final class MemoryNotificacoes implements NotificacaoAssinaturaPort {
        @Override public void enfileirar(Long assinaturaId, String clienteId, String mensagem, Instant criadaEm) { }
        @Override public List<NotificacaoAssinatura> listarPendentes() { return List.of(); }
        @Override public void marcarEnviada(Long notificacaoId) { }
    }
}
