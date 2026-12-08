package com.cafeteria.acesso.domain.model;

/**
 * F14 - Gestao de Funcionarios. Agregado raiz do contexto de Acesso.
 *
 * <ul>
 *   <li>RN1 Matricula unica: verificada no caso de uso (precisa consultar o banco).</li>
 *   <li>RN2 Perfil de acesso obrigatorio.</li>
 *   <li>RN3 Senha obrigatoria, com tamanho minimo, guardada criptografada.</li>
 * </ul>
 */
public class Funcionario {

    public static final int TAMANHO_MINIMO_SENHA = 8;
    public static final int TAMANHO_MAXIMO_NOME = 100;

    private final Matricula matricula;
    private String nome;
    private PerfilAcesso perfil;
    private String senhaCodificada;
    private boolean ativo;

    private Funcionario(Matricula matricula, String nome, PerfilAcesso perfil,
                        String senhaCodificada, boolean ativo) {
        this.matricula = exigirNaoNulo(matricula, "matricula");
        this.nome = validarNome(nome);
        this.perfil = exigirNaoNulo(perfil, "perfil de acesso");
        this.senhaCodificada = exigirTexto(senhaCodificada, "senha");
        this.ativo = ativo;
    }

    /** Cadastro de um novo funcionario, ja com a senha criptografada. */
    public static Funcionario cadastrar(Matricula matricula, String nome, PerfilAcesso perfil,
                                        String senhaPura, CodificadorSenha codificador) {
        validarSenha(senhaPura);
        exigirNaoNulo(codificador, "codificador");
        return new Funcionario(matricula, nome, perfil, codificador.codificar(senhaPura), true);
    }

    /** Reconstrucao a partir do banco (a senha ja vem criptografada). */
    public static Funcionario restaurar(Matricula matricula, String nome, PerfilAcesso perfil,
                                        String senhaCodificada, boolean ativo) {
        return new Funcionario(matricula, nome, perfil, senhaCodificada, ativo);
    }

    /** F14.4 - Login: so funcionario ativo com a senha certa entra. */
    public boolean autenticar(String senhaPura, CodificadorSenha codificador) {
        if (!ativo || senhaPura == null) {
            return false;
        }
        return codificador.confere(senhaPura, senhaCodificada);
    }

    /** F14.5 - O proprio funcionario troca a senha informando a atual. */
    public void alterarSenha(String senhaAtual, String novaSenha, CodificadorSenha codificador) {
        if (!autenticar(senhaAtual, codificador)) {
            throw new CredenciaisInvalidasException();
        }
        validarSenha(novaSenha);
        if (codificador.confere(novaSenha, senhaCodificada)) {
            throw new IllegalArgumentException("a nova senha deve ser diferente da atual");
        }
        this.senhaCodificada = codificador.codificar(novaSenha);
    }

    /** F14.2 - O gerente altera o perfil de acesso. */
    public void alterarPerfil(PerfilAcesso novoPerfil) {
        this.perfil = exigirNaoNulo(novoPerfil, "perfil de acesso");
    }

    public void alterarNome(String novoNome) {
        this.nome = validarNome(novoNome);
    }

    /** F14.3 - Funcionario desligado e inativado, sem perder o historico. */
    public void inativar() {
        if (!ativo) {
            throw new IllegalStateException("funcionario " + matricula + " ja esta inativo");
        }
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }

    public boolean isGerente() {
        return perfil == PerfilAcesso.GERENTE;
    }

    public static void validarSenha(String senhaPura) {
        if (senhaPura == null || senhaPura.isBlank()) {
            throw new IllegalArgumentException("senha e obrigatoria");
        }
        if (senhaPura.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalArgumentException(
                    "senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres");
        }
    }

    private static String validarNome(String nome) {
        String valor = exigirTexto(nome, "nome");
        if (valor.length() > TAMANHO_MAXIMO_NOME) {
            throw new IllegalArgumentException(
                    "nome deve ter no maximo " + TAMANHO_MAXIMO_NOME + " caracteres");
        }
        return valor;
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " nao pode ser vazio");
        }
        return valor.trim();
    }

    private static <T> T exigirNaoNulo(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " e obrigatorio");
        }
        return valor;
    }

    public Matricula getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    public PerfilAcesso getPerfil() {
        return perfil;
    }

    public String getSenhaCodificada() {
        return senhaCodificada;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
