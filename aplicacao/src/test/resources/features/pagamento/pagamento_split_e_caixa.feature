# language: pt
Funcionalidade: Pagamento com split, idempotência e fechamento de caixa (F06)
  Para pagar do jeito que preferir sem ser cobrado duas vezes
  Como cliente e como funcionário do caixa
  Quero combinar formas de pagamento e conferir o caixa no fim do dia

  Cenário: Pagar R$ 50 combinando pontos, cartão e dinheiro
    Dado um cliente com 20 reais de saldo de fidelidade
    E um caixa aberto com 100 reais
    E um pedido de 50 reais
    Quando o cliente paga 20 reais com pontos, 20 reais com cartão e 10 reais em dinheiro
    Então o pedido está "RECEBIDO"
    E o pagamento está quitado

  Cenário: Clique duplo no botão Pagar não cobra duas vezes
    Dado um pedido de 20 reais
    Quando o cliente paga 20 reais com cartão usando a chave "clique-1" duas vezes
    Então o cartão foi cobrado 1 vez

  Cenário: Estorno automático quando o item esgota depois do pagamento
    Dado que existe o produto "Croissant" com 1 unidade em estoque
    E um cliente com o carrinho contendo 1 "Croissant"
    E passam 11 minutos
    E outro cliente paga um pedido com 1 "Croissant" no cartão
    Quando o primeiro cliente paga o pedido com cartão
    Então o pedido está "CANCELADO"
    E o valor pago foi estornado

  Cenário: Caixa que bate não gera quebra
    Dado um caixa aberto com 100 reais
    E vendas em dinheiro de 50 reais
    Quando o operador fecha o caixa com 150 reais na gaveta
    Então não há quebra de caixa

  Cenário: Falta na gaveta gera quebra que o gerente precisa justificar
    Dado um caixa aberto com 100 reais
    E vendas em dinheiro de 50 reais
    Quando o operador fecha o caixa com 145 reais na gaveta
    Então a quebra de caixa é de -5 reais e está pendente de justificativa
    Quando o gerente justifica a quebra com "Troco entregue a mais ao cliente da mesa 4"
    Então a quebra está justificada

  Cenário: Sangria retira dinheiro da gaveta sem gerar quebra
    Dado um caixa aberto com 100 reais
    E vendas em dinheiro de 50 reais
    Quando o operador faz uma sangria de 80 reais com o motivo "Levar dinheiro ao cofre"
    E o operador fecha o caixa com 70 reais na gaveta
    Então não há quebra de caixa

  Cenário: Gerente desconta a falta de caixa da folha do operador
    Dado um caixa aberto com 100 reais
    E vendas em dinheiro de 50 reais
    Quando o operador fecha o caixa com 145 reais na gaveta
    E o gerente justifica a quebra com "Troco entregue a mais ao cliente da mesa 4"
    E o gerente desconta 5 reais da folha do operador com o motivo "Falta de caixa por erro de troco"
    Então existe um desconto em folha pendente de 5 reais para o operador do caixa

  Cenário: Falta de caixa não justificada não pode ser descontada da folha
    Dado um caixa aberto com 100 reais
    E vendas em dinheiro de 50 reais
    Quando o operador fecha o caixa com 145 reais na gaveta
    E o gerente tenta descontar 5 reais da folha do operador com o motivo "Falta de caixa por erro de troco"
    Então o desconto em folha é recusado
