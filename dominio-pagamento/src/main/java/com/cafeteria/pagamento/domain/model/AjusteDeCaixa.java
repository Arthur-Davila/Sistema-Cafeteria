package com.cafeteria.pagamento.domain.model;

import com.cafeteria.compartilhado.domain.Dinheiro;
import com.cafeteria.compartilhado.domain.FuncionarioId;

import java.time.Instant;

/** Sangria ou suprimento feito durante o turno. Entra na conta do valor esperado em gaveta. */
public record AjusteDeCaixa(TipoDeAjuste tipo, Dinheiro valor, String motivo, FuncionarioId responsavel, Instant em) {
}
