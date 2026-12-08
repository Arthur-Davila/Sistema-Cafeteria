package com.cafeteria.assinatura.domain.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "assinaturas")
public class Assinatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String clienteId;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "plano_id", nullable = false)
    private PlanoAssinatura plano;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusAssinatura status;

    @Column(name = "cliente_ativo_id", unique = true, length = 120)
    private String clienteAtivoId;

    @Column(nullable = false, length = 8)
    private String cep;

    @Column(name = "grao_id", nullable = false)
    private Long graoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TorraCafe torra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MoagemCafe moagem;

    @Column(nullable = false)
    private LocalDate dataInicio;

    @Column(nullable = false)
    private boolean pagamentoInicialConfirmado;

    @Column(nullable = false)
    private LocalDate proximaCobranca;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorBaseContratado;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorFreteContratado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PeriodicidadeAssinatura periodicidadeContratada;

    @Column(nullable = false)
    private int tentativasFalhas;

    private LocalDate ultimaTentativa;

    @ElementCollection
    @CollectionTable(name = "pausas_assinatura", joinColumns = @JoinColumn(name = "assinatura_id"))
    @OrderColumn(name = "ordem")
    private List<PeriodoPausa> pausas = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "suspensoes_assinatura", joinColumns = @JoinColumn(name = "assinatura_id"))
    @OrderColumn(name = "ordem")
    private List<PeriodoSuspensao> suspensoes = new ArrayList<>();

    protected Assinatura() {
    }

    public Assinatura(
            String clienteId,
            PlanoAssinatura plano,
            String cep,
            Long graoId,
            TorraCafe torra,
            MoagemCafe moagem,
            LocalDate dataInicio) {
        this.clienteId = PlanoAssinatura.exigirTexto(clienteId, "clienteId");
        this.plano = PlanoAssinatura.exigirNaoNulo(plano, "plano");
        this.cep = normalizarCep(cep);
        this.graoId = PlanoAssinatura.exigirNaoNulo(graoId, "graoId");
        this.torra = PlanoAssinatura.exigirNaoNulo(torra, "torra");
        this.moagem = PlanoAssinatura.exigirNaoNulo(moagem, "moagem");
        this.dataInicio = PlanoAssinatura.exigirNaoNulo(dataInicio, "dataInicio");
        this.proximaCobranca = dataInicio;
        this.valorBaseContratado = plano.getValorBase();
        this.valorFreteContratado = plano.getValorFrete();
        this.periodicidadeContratada = plano.getPeriodicidade();
        alterarStatus(StatusAssinatura.PENDENTE_PAGAMENTO);
    }

    public void alterarPreferencias(String cep, Long graoId, TorraCafe torra, MoagemCafe moagem) {
        this.cep = normalizarCep(cep);
        this.graoId = PlanoAssinatura.exigirNaoNulo(graoId, "graoId");
        this.torra = PlanoAssinatura.exigirNaoNulo(torra, "torra");
        this.moagem = PlanoAssinatura.exigirNaoNulo(moagem, "moagem");
    }

    public void pausar(LocalDate hoje, LocalDate retomadaPrevista) {
        if (status != StatusAssinatura.ATIVA) {
            throw new IllegalStateException("Somente uma assinatura ativa pode ser pausada");
        }
        long pausasNoAno = pausas.stream().filter(pausa -> pausa.getInicio().getYear() == hoje.getYear()).count();
        if (pausasNoAno >= 3) {
            throw new IllegalStateException("A assinatura pode ser pausada no maximo 3 vezes por ano");
        }
        if (retomadaPrevista == null || !retomadaPrevista.isAfter(hoje)
                || retomadaPrevista.isAfter(hoje.plusDays(90))) {
            throw new IllegalArgumentException("A retomada deve ocorrer em ate 90 dias");
        }
        pausas.add(new PeriodoPausa(hoje, retomadaPrevista));
        alterarStatus(StatusAssinatura.PAUSADA);
    }

    public void retomar(LocalDate hoje) {
        if (status != StatusAssinatura.PAUSADA) {
            throw new IllegalStateException("Somente uma assinatura pausada pode ser retomada");
        }
        PeriodoPausa pausa = pausas.get(pausas.size() - 1);
        pausa.retomar(hoje);
        proximaCobranca = periodicidadeContratada == PeriodicidadeAssinatura.MENSAL
                ? hoje.plusMonths(1)
                : hoje.plusYears(1);
        tentativasFalhas = 0;
        ultimaTentativa = null;
        alterarStatus(StatusAssinatura.ATIVA);
    }

    public void cancelar() {
        if (status == StatusAssinatura.CANCELADA) {
            throw new IllegalStateException("A assinatura ja esta cancelada");
        }
        alterarStatus(StatusAssinatura.CANCELADA);
    }

    public void registrarFalha(LocalDate hoje) {
        if (ultimaTentativa == null || !hoje.equals(ultimaTentativa.plusDays(1))) {
            tentativasFalhas = 0;
        }
        tentativasFalhas++;
        ultimaTentativa = hoje;
        if (tentativasFalhas >= 3) {
            suspensoes.add(new PeriodoSuspensao(hoje));
            alterarStatus(StatusAssinatura.SUSPENSA);
        } else {
            alterarStatus(StatusAssinatura.INADIMPLENTE);
        }
    }

    public void registrarPagamentoAprovado(LocalDate dataGeracao) {
        if (!pagamentoInicialConfirmado) {
            dataInicio = PlanoAssinatura.exigirNaoNulo(dataGeracao, "dataGeracao");
            pagamentoInicialConfirmado = true;
        }
        tentativasFalhas = 0;
        ultimaTentativa = null;
        proximaCobranca = periodicidadeContratada == PeriodicidadeAssinatura.MENSAL
                ? dataGeracao.plusMonths(1)
                : dataGeracao.plusYears(1);
        alterarStatus(StatusAssinatura.ATIVA);
    }

    public void solicitarRegularizacao(LocalDate hoje) {
        if (status != StatusAssinatura.SUSPENSA) {
            throw new IllegalStateException("Somente uma assinatura suspensa pode ser regularizada");
        }
        proximaCobranca = PlanoAssinatura.exigirNaoNulo(hoje, "hoje");
        suspensoes.get(suspensoes.size() - 1).regularizar(hoje);
        tentativasFalhas = 0;
        ultimaTentativa = null;
        alterarStatus(StatusAssinatura.PENDENTE_PAGAMENTO);
    }

    public long mesesAtivosAte(LocalDate data) {
        long diasPausados = 0;
        for (PeriodoPausa pausa : pausas) {
            LocalDate fim = pausa.getRetomadaReal() == null ? data : pausa.getRetomadaReal();
            if (fim.isAfter(data)) {
                fim = data;
            }
            if (fim.isAfter(pausa.getInicio())) {
                diasPausados += java.time.temporal.ChronoUnit.DAYS.between(pausa.getInicio(), fim);
            }
        }
        for (PeriodoSuspensao suspensao : suspensoes) {
            LocalDate fim = suspensao.getFim() == null ? data : suspensao.getFim();
            if (fim.isAfter(data)) {
                fim = data;
            }
            if (fim.isAfter(suspensao.getInicio())) {
                diasPausados += java.time.temporal.ChronoUnit.DAYS.between(suspensao.getInicio(), fim);
            }
        }
        LocalDate inicioAjustado = dataInicio.plusDays(diasPausados);
        long mesesCompletos = (long) (data.getYear() - inicioAjustado.getYear()) * 12
                + data.getMonthValue() - inicioAjustado.getMonthValue();
        while (mesesCompletos > 0 && inicioAjustado.plusMonths(mesesCompletos).isAfter(data)) {
            mesesCompletos--;
        }
        return Math.max(0, mesesCompletos);
    }

    private void alterarStatus(StatusAssinatura novoStatus) {
        status = novoStatus;
        clienteAtivoId = switch (novoStatus) {
            case PENDENTE_PAGAMENTO, ATIVA, INADIMPLENTE -> clienteId;
            default -> null;
        };
    }

    private static String normalizarCep(String cep) {
        if (cep == null) {
            throw new IllegalArgumentException("cep nao pode ser nulo");
        }
        String normalizado = cep.replace("-", "").replace(" ", "");
        if (!normalizado.matches("\\d{8}")) {
            throw new IllegalArgumentException("cep deve conter 8 digitos");
        }
        return normalizado;
    }

    public Long getId() {
        return id;
    }

    public String getClienteId() {
        return clienteId;
    }

    public PlanoAssinatura getPlano() {
        return plano;
    }

    public StatusAssinatura getStatus() {
        return status;
    }

    public String getCep() {
        return cep;
    }

    public Long getGraoId() {
        return graoId;
    }

    public TorraCafe getTorra() {
        return torra;
    }

    public MoagemCafe getMoagem() {
        return moagem;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getProximaCobranca() {
        return proximaCobranca;
    }

    public BigDecimal getValorBaseContratado() {
        return valorBaseContratado;
    }

    public BigDecimal getValorFreteContratado() {
        return valorFreteContratado;
    }

    public PeriodicidadeAssinatura getPeriodicidadeContratada() {
        return periodicidadeContratada;
    }

    public int getTentativasFalhas() {
        return tentativasFalhas;
    }

    public LocalDate getUltimaTentativa() {
        return ultimaTentativa;
    }

    public List<PeriodoPausa> getPausas() {
        return List.copyOf(pausas);
    }
}
