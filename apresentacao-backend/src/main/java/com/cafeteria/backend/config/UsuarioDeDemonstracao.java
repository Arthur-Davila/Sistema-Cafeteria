package com.cafeteria.backend.config;

import com.cafeteria.compartilhado.domain.ClienteId;
import com.cafeteria.compartilhado.domain.FuncionarioId;

import java.util.UUID;

/**
 * Identidades fixas para as telas, ENQUANTO não existe login (outro integrante). Quando o login existir, estas
 * constantes saem e as telas passam a usar o usuário autenticado.
 */
public final class UsuarioDeDemonstracao {

    public static final ClienteId CLIENTE = new ClienteId(UUID.fromString("00000000-0000-0000-0000-0000000000c1"));
    public static final FuncionarioId FUNCIONARIO = new FuncionarioId(UUID.fromString("00000000-0000-0000-0000-0000000000f1"));
    public static final FuncionarioId GERENTE = new FuncionarioId(UUID.fromString("00000000-0000-0000-0000-0000000000a1"));

    private UsuarioDeDemonstracao() {
    }
}
