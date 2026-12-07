package com.cafeteria.compartilhado.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

/** Objeto de valor imutável para quantias em reais, sempre com 2 casas decimais. */
public record Dinheiro(BigDecimal valor) implements Comparable<Dinheiro> {

    public static final Dinheiro ZERO = new Dinheiro(BigDecimal.ZERO);

    public Dinheiro {
        Objects.requireNonNull(valor, "O valor em dinheiro é obrigatório.");
        valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    public static Dinheiro reais(long reais) {
        return new Dinheiro(BigDecimal.valueOf(reais));
    }

    /** Aceita ponto como separador decimal, por exemplo "12.50". */
    public static Dinheiro de(String texto) {
        return new Dinheiro(new BigDecimal(texto));
    }

    public Dinheiro somar(Dinheiro outro) {
        return new Dinheiro(valor.add(outro.valor));
    }

    public Dinheiro subtrair(Dinheiro outro) {
        return new Dinheiro(valor.subtract(outro.valor));
    }

    public Dinheiro multiplicar(int fator) {
        return new Dinheiro(valor.multiply(BigDecimal.valueOf(fator)));
    }

    public boolean ehZero() {
        return valor.signum() == 0;
    }

    public boolean ehPositivo() {
        return valor.signum() > 0;
    }

    public boolean ehNegativo() {
        return valor.signum() < 0;
    }

    public boolean ehMaiorQue(Dinheiro outro) {
        return compareTo(outro) > 0;
    }

    @Override
    public int compareTo(Dinheiro outro) {
        return valor.compareTo(outro.valor);
    }

    @Override
    public String toString() {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", valor);
    }
}
