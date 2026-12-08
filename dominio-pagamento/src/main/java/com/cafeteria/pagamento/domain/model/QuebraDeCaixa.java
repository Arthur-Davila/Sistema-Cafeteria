package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.FuncionarioId;
import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

import com.cafeteria.compartilhado.domain.Dinheiro;

import java.math.BigDecimal;

/**
 * Divergência apurada no fechamento do caixa. Positiva = sobra, negativa = falta.
 * Fica pendente até um gerente registrar a justificativa escrita.
 */
public record QuebraDeCaixa(BigDecimal diferenca, String justificativa, FuncionarioId justificadaPor) {

    public QuebraDeCaixa {
        if (diferenca == null || diferenca.signum() == 0) {
            throw new RegraDeNegocioException("Só existe quebra de caixa quando há diferença.");
        }
    }

    public boolean ehFalta() {
        return diferenca.signum() < 0;
    }

    /** Quanto faltou na gaveta (valor positivo). Só faz sentido quando é falta. */
    public Dinheiro valorDaFalta() {
        return new Dinheiro(diferenca.negate().max(BigDecimal.ZERO));
    }

    public boolean pendente() {
        return justificativa == null;
    }

    public QuebraDeCaixa justificar(FuncionarioId gerente, String texto) {
        return new QuebraDeCaixa(diferenca, texto, gerente);
    }
}
