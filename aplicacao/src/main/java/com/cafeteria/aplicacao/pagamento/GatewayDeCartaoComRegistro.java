package com.cafeteria.aplicacao.pagamento;

import com.cafeteria.compartilhado.domain.Dinheiro;

/**
 * Padrão DECORATOR: embrulha qualquer {@link PortaDoGatewayDeCartao} e registra no log cada autorização e estorno,
 * sem alterar o gateway nem quem o usa (auditoria da cobrança, F06).
 */
public class GatewayDeCartaoComRegistro implements PortaDoGatewayDeCartao {

    private static final System.Logger LOG = System.getLogger("pagamento.gateway");

    private final PortaDoGatewayDeCartao interno;

    public GatewayDeCartaoComRegistro(PortaDoGatewayDeCartao interno) {
        this.interno = interno;
    }

    @Override
    public Resposta autorizar(Dinheiro valor, String chaveDeIdempotencia) {
        Resposta resposta = interno.autorizar(valor, chaveDeIdempotencia);
        LOG.log(System.Logger.Level.INFO, "Autorização de {0} (chave {1}): {2}", valor, chaveDeIdempotencia,
                resposta.aprovada() ? "aprovada" : "recusada - " + resposta.motivoDaRecusa());
        return resposta;
    }

    @Override
    public void estornar(String referencia) {
        interno.estornar(referencia);
        LOG.log(System.Logger.Level.INFO, "Estorno da referência {0} enviado ao gateway", referencia);
    }
}
