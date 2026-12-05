package com.cafeteria.compras.domain.model;

/**
 * Contato de um fornecedor. Precisa de nome e de pelo menos um meio de contato.
 */
public record Contato(String nome, String email, String telefone) {

    public Contato {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("nome do contato e obrigatorio");
        }
        nome = nome.trim();
        email = vazioParaNulo(email);
        telefone = vazioParaNulo(telefone);
        if (email == null && telefone == null) {
            throw new IllegalArgumentException("contato precisa de e-mail ou telefone");
        }
        if (email != null && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("e-mail do contato invalido: " + email);
        }
        if (telefone != null && telefone.replaceAll("\\D", "").length() < 8) {
            throw new IllegalArgumentException("telefone do contato invalido: " + telefone);
        }
    }

    private static String vazioParaNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
