package com.cafeteria.compras.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * F16 - Gestao de Fornecedores (cadastro base). Agregado raiz.
 *
 * <ul>
 *   <li>RN1 CNPJ unico e valido: a validade e garantida pelo objeto {@link Cnpj};
 *       a unicidade, pelo caso de uso (consulta ao banco).</li>
 *   <li>RN2 Fornecedor com ordens de compra so pode ser inativado: verificada no caso de uso.</li>
 * </ul>
 * O prazo de entrega e usado pelo ponto de pedido do estoque (F03 RN3).
 */
public class Fornecedor {

    public static final int MAXIMO_CONTATOS = 5;

    private final String id;
    private final Cnpj cnpj;
    private String razaoSocial;
    private int prazoEntregaDias;
    private final List<Contato> contatos;
    private boolean ativo;

    private Fornecedor(String id, Cnpj cnpj, String razaoSocial, int prazoEntregaDias,
                       List<Contato> contatos, boolean ativo) {
        this.id = exigirTexto(id, "id");
        this.cnpj = Objects.requireNonNull(cnpj, "CNPJ e obrigatorio");
        this.razaoSocial = exigirTexto(razaoSocial, "razao social");
        this.prazoEntregaDias = validarPrazo(prazoEntregaDias);
        this.contatos = new ArrayList<>();
        definirContatos(contatos);
        this.ativo = ativo;
    }

    public static Fornecedor cadastrar(Cnpj cnpj, String razaoSocial, int prazoEntregaDias,
                                       List<Contato> contatos) {
        return new Fornecedor(UUID.randomUUID().toString(), cnpj, razaoSocial,
                prazoEntregaDias, contatos, true);
    }

    public static Fornecedor restaurar(String id, Cnpj cnpj, String razaoSocial, int prazoEntregaDias,
                                       List<Contato> contatos, boolean ativo) {
        return new Fornecedor(id, cnpj, razaoSocial, prazoEntregaDias, contatos, ativo);
    }

    /** F16.2 - Editar os contatos. */
    public void atualizarContatos(List<Contato> novosContatos) {
        definirContatos(novosContatos);
    }

    public void atualizarDados(String novaRazaoSocial, int novoPrazoEntregaDias) {
        this.razaoSocial = exigirTexto(novaRazaoSocial, "razao social");
        this.prazoEntregaDias = validarPrazo(novoPrazoEntregaDias);
    }

    /** F16.3 - Deixar de comprar sem perder o historico. */
    public void inativar() {
        if (!ativo) {
            throw new IllegalStateException("fornecedor ja esta inativo");
        }
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }

    private void definirContatos(List<Contato> novosContatos) {
        List<Contato> lista = novosContatos == null ? List.of() : novosContatos;
        if (lista.isEmpty()) {
            throw new IllegalArgumentException("fornecedor precisa de pelo menos um contato");
        }
        if (lista.size() > MAXIMO_CONTATOS) {
            throw new IllegalArgumentException(
                    "fornecedor pode ter no maximo " + MAXIMO_CONTATOS + " contatos");
        }
        contatos.clear();
        contatos.addAll(lista);
    }

    private static int validarPrazo(int dias) {
        if (dias < 0 || dias > 365) {
            throw new IllegalArgumentException("prazo de entrega deve ficar entre 0 e 365 dias");
        }
        return dias;
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }

    public String getId() {
        return id;
    }

    public Cnpj getCnpj() {
        return cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public int getPrazoEntregaDias() {
        return prazoEntregaDias;
    }

    public List<Contato> getContatos() {
        return List.copyOf(contatos);
    }

    public boolean isAtivo() {
        return ativo;
    }
}
