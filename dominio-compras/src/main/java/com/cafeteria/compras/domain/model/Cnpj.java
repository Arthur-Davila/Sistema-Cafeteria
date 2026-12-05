package com.cafeteria.compras.domain.model;

/**
 * F16 RN1 - CNPJ valido. Objeto de valor: guarda so os 14 digitos
 * e confere os dois digitos verificadores antes de aceitar.
 */
public record Cnpj(String numero) {

    private static final int[] PESOS_PRIMEIRO = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_SEGUNDO = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    public Cnpj {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("CNPJ e obrigatorio");
        }
        numero = numero.replaceAll("\\D", "");
        if (!valido(numero)) {
            throw new IllegalArgumentException("CNPJ invalido");
        }
    }

    public static boolean valido(String digitos) {
        if (digitos == null || !digitos.matches("\\d{14}")) {
            return false;
        }
        if (digitos.chars().distinct().count() == 1) {
            return false; // 00000000000000, 11111111111111...
        }
        int primeiro = calcularDigito(digitos, PESOS_PRIMEIRO);
        int segundo = calcularDigito(digitos, PESOS_SEGUNDO);
        return primeiro == digitos.charAt(12) - '0' && segundo == digitos.charAt(13) - '0';
    }

    private static int calcularDigito(String digitos, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (digitos.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    /** 12.345.678/0001-95 */
    public String formatado() {
        return numero.substring(0, 2) + "." + numero.substring(2, 5) + "." + numero.substring(5, 8)
                + "/" + numero.substring(8, 12) + "-" + numero.substring(12);
    }

    @Override
    public String toString() {
        return formatado();
    }
}
