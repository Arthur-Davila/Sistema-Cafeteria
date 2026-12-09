package com.cafeteria.backend.assinatura;

import com.cafeteria.aplicacao.assinatura.model.CotacaoAssinatura;
import com.cafeteria.aplicacao.assinatura.service.AssinaturaService;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/assinaturas")
public class AssinaturaController {
    private final AssinaturaService service;

    public AssinaturaController(AssinaturaService service) {
        this.service = service;
    }

    @GetMapping("/planos")
    public List<PlanoAssinatura> listarPlanos(
            @RequestParam(defaultValue = "false") boolean incluirInativos) {
        return incluirInativos ? service.listarPlanos() : service.listarPlanosAtivos();
    }

    @PostMapping("/planos")
    @ResponseStatus(HttpStatus.CREATED)
    public PlanoAssinatura criarPlano(@RequestBody PlanoRequest request) {
        return service.criarPlano(
                request.nome(), request.periodicidade(), request.valorBase(), request.valorFrete());
    }

    @PutMapping("/planos/{id}")
    public PlanoAssinatura atualizarPlano(@PathVariable Long id, @RequestBody PlanoRequest request) {
        return service.atualizarPlano(
                id, request.nome(), request.periodicidade(), request.valorBase(), request.valorFrete());
    }

    @DeleteMapping("/planos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarPlano(@PathVariable Long id) {
        service.desativarPlano(id);
    }

    @PostMapping("/planos/{id}/ativacao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ativarPlano(@PathVariable Long id) {
        service.ativarPlano(id);
    }

    @GetMapping("/graos")
    public List<GraoAssinatura> listarGraos() {
        return service.listarGraos();
    }

    @PostMapping("/graos")
    @ResponseStatus(HttpStatus.CREATED)
    public GraoAssinatura cadastrarGrao(@RequestBody GraoRequest request) {
        return service.cadastrarGrao(
                request.nome(), request.torra(), request.notasSensoriais(), request.estoqueUnidades());
    }

    @PutMapping("/graos/{id}")
    public GraoAssinatura atualizarGrao(@PathVariable Long id, @RequestBody GraoRequest request) {
        return service.atualizarGrao(
                id, request.nome(), request.torra(), request.notasSensoriais(), request.estoqueUnidades());
    }

    @PatchMapping("/graos/{id}/estoque")
    public GraoAssinatura atualizarEstoque(
            @PathVariable Long id, @RequestBody EstoqueGraoRequest request) {
        return service.atualizarEstoqueGrao(id, request.estoqueUnidades());
    }

    @GetMapping("/graos/disponiveis")
    public List<GraoAssinatura> listarGraosDisponiveis() {
        return service.listarGraosDisponiveis();
    }

    @GetMapping("/graos/{id}/similares")
    public List<GraoAssinatura> listarGraosSimilares(@PathVariable Long id) {
        return service.listarGraosSimilares(id);
    }

    @PatchMapping("/graos/{id}/inativar")
    public GraoAssinatura inativarGrao(@PathVariable Long id) {
        return service.inativarGrao(id);
    }

    @PatchMapping("/graos/{id}/ativar")
    public GraoAssinatura ativarGrao(@PathVariable Long id) {
        return service.ativarGrao(id);
    }

    @DeleteMapping("/graos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirGrao(@PathVariable Long id) {
        service.excluirGrao(id);
    }

    @GetMapping("/feriados")
    public List<FeriadoAssinatura> listarFeriados() {
        return service.listarFeriados();
    }

    @PostMapping("/feriados")
    @ResponseStatus(HttpStatus.CREATED)
    public FeriadoAssinatura cadastrarFeriado(@RequestBody FeriadoRequest request) {
        return service.cadastrarFeriado(
                request.data(), request.descricao(), request.nacional(), request.municipio());
    }

    @DeleteMapping("/feriados/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirFeriado(@PathVariable Long id) {
        service.excluirFeriado(id);
    }

    @GetMapping("/faixas-cep")
    public List<FaixaCepAssinatura> listarFaixasCep() {
        return service.listarFaixasCep();
    }

    @PostMapping("/faixas-cep")
    @ResponseStatus(HttpStatus.CREATED)
    public FaixaCepAssinatura cadastrarFaixaCep(@RequestBody FaixaCepRequest request) {
        return service.cadastrarFaixaCep(request.cepInicial(), request.cepFinal(), request.regiao());
    }

    @DeleteMapping("/faixas-cep/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirFaixaCep(@PathVariable Long id) {
        service.excluirFaixaCep(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public AssinaturaView contratar(@RequestBody ContratarRequest request) {
        return AssinaturaView.de(service.contratar(
                request.clienteId(),
                request.planoId(),
                request.cep(),
                request.graoId(),
                request.torra(),
                request.moagem()));
    }

    @GetMapping
    public List<AssinaturaView> listarAssinaturas() {
        return service.listarAssinaturas().stream().map(AssinaturaView::de).toList();
    }

    @GetMapping("/{id}")
    public AssinaturaView obterAssinatura(@PathVariable Long id) {
        return AssinaturaView.de(service.obterAssinatura(id));
    }

    @GetMapping("/{id}/cotacao")
    public CotacaoAssinatura cotar(@PathVariable Long id) {
        return service.cotar(id);
    }

    @PutMapping("/{id}/preferencias")
    public AssinaturaView alterarPreferencias(
            @PathVariable Long id, @RequestBody PreferenciasRequest request) {
        return AssinaturaView.de(service.alterarPreferencias(
                id, request.cep(), request.graoId(), request.torra(), request.moagem()));
    }

    @PostMapping("/{id}/pausas")
    public AssinaturaView pausar(@PathVariable Long id, @RequestBody PausaRequest request) {
        return AssinaturaView.de(service.pausar(id, request.retomadaPrevista()));
    }

    @PostMapping("/{id}/retomada")
    public AssinaturaView retomar(@PathVariable Long id) {
        return AssinaturaView.de(service.retomar(id));
    }

    @PostMapping("/{id}/cancelamento")
    public AssinaturaView cancelar(@PathVariable Long id) {
        return AssinaturaView.de(service.cancelar(id));
    }

    @PostMapping("/{id}/regularizacao")
    public AssinaturaView regularizar(@PathVariable Long id) {
        return AssinaturaView.de(service.regularizar(id));
    }

    @GetMapping("/{id}/pedidos")
    public List<PedidoRecorrente> listarPedidos(@PathVariable Long id) {
        return service.listarPedidos(id);
    }

    @GetMapping("/{id}/tentativas-pagamento")
    public List<TentativaPagamento> listarTentativas(@PathVariable Long id) {
        return service.listarTentativas(id);
    }

    @GetMapping("/notificacoes/pendentes")
    public List<com.cafeteria.assinatura.domain.model.NotificacaoAssinatura> listarNotificacoesPendentes() {
        return service.listarNotificacoesPendentes();
    }

    @PostMapping("/notificacoes/{id}/enviada")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarNotificacaoEnviada(@PathVariable Long id) {
        service.marcarNotificacaoEnviada(id);
    }

    @PostMapping("/cobrancas/processar")
    public List<PedidoRecorrente> processarCobrancas() {
        return service.processarCobrancas();
    }

    public record PlanoRequest(
            String nome, PeriodicidadeAssinatura periodicidade, BigDecimal valorBase, BigDecimal valorFrete) {
    }

    public record GraoRequest(String nome, TorraCafe torra, Set<String> notasSensoriais, int estoqueUnidades) {
    }

    public record EstoqueGraoRequest(int estoqueUnidades) {
    }

    public record FeriadoRequest(LocalDate data, String descricao, boolean nacional, String municipio) {
    }

    public record FaixaCepRequest(String cepInicial, String cepFinal, String regiao) {
    }

    public record ContratarRequest(
            String clienteId, Long planoId, String cep, Long graoId, TorraCafe torra, MoagemCafe moagem) {
    }

    public record PreferenciasRequest(String cep, Long graoId, TorraCafe torra, MoagemCafe moagem) {
    }

    public record PausaRequest(LocalDate retomadaPrevista) {
    }

    public record AssinaturaView(
            Long id,
            String clienteId,
            Long planoId,
            StatusAssinatura status,
            String cep,
            Long graoId,
            TorraCafe torra,
            MoagemCafe moagem,
            LocalDate dataInicio,
            LocalDate proximaCobranca) {
        static AssinaturaView de(Assinatura assinatura) {
            return new AssinaturaView(
                    assinatura.getId(),
                    assinatura.getClienteId(),
                    assinatura.getPlano().getId(),
                    assinatura.getStatus(),
                    assinatura.getCep(),
                    assinatura.getGraoId(),
                    assinatura.getTorra(),
                    assinatura.getMoagem(),
                    assinatura.getDataInicio(),
                    assinatura.getProximaCobranca());
        }
    }
}
