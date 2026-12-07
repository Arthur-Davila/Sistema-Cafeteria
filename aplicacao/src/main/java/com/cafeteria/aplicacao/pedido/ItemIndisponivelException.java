package com.cafeteria.aplicacao.pedido;

import com.cafeteria.compartilhado.domain.RegraDeNegocioException;

/** O item esgotou entre a montagem do pedido e a confirmação do pagamento. */
public class ItemIndisponivelException extends RegraDeNegocioException {

    private final String nomeProduto;

    public ItemIndisponivelException(String nomeProduto) {
        super("O item \"" + nomeProduto + "\" não está mais disponível.");
        this.nomeProduto = nomeProduto;
    }

    public String nomeProduto() {
        return nomeProduto;
    }
}
