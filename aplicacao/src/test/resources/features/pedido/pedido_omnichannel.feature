# language: pt
Funcionalidade: Pedido omnichannel e controle de capacidade (F04)
  Para pedir pelo canal mais conveniente sem comprar o que já acabou
  Como cliente
  Quero montar meu pedido, ser avisado do prazo e poder cancelá-lo

  Contexto:
    Dado que a cafeteria tem as estações "Bar" e "Cozinha"

  Cenário: O último item fica reservado para quem o colocou no carrinho primeiro
    Dado que existe o produto "Croissant" com 1 unidade em estoque
    E um cliente com o carrinho contendo 1 "Croissant"
    Quando outro cliente tenta adicionar 1 "Croissant" ao carrinho
    Então o segundo cliente é informado de que o item está indisponível

  Cenário: A reserva do carrinho expira depois de 10 minutos
    Dado que existe o produto "Croissant" com 1 unidade em estoque
    E um cliente com o carrinho contendo 1 "Croissant"
    Quando passam 11 minutos
    E outro cliente adiciona 1 "Croissant" ao carrinho
    Então o carrinho do segundo cliente contém 1 "Croissant"

  Cenário: Estação lotada envia o pedido para a fila de espera
    Dado que a estação "Bar" tem 16 minutos de espera
    E um pedido pago com 1 "Cappuccino"
    Então o pedido está na fila de espera com prazo de 19 minutos
    E o cliente foi avisado do novo prazo de 19 minutos

  Cenário: Estação com fila curta recebe o pedido sem espera
    Dado que a estação "Bar" tem 5 minutos de espera
    E um pedido pago com 1 "Cappuccino"
    Então o pedido não está na fila de espera e tem prazo de 8 minutos

  Cenário: Cancelamento sem custos de um pedido recém-recebido
    Dado um pedido pago com 1 "Cappuccino"
    Quando o cliente cancela o pedido
    Então o pedido está "CANCELADO"
    E o valor pago foi estornado

  Cenário: Cancelamento de pedido em preparo exige aprovação do gerente
    Dado um pedido pago com 1 "Cappuccino"
    E o preparo do pedido foi iniciado
    Quando o cliente cancela o pedido
    Então o pedido continua "EM_PREPARO" aguardando aprovação
    Quando o gerente aprova o cancelamento
    Então o pedido está "CANCELADO"
    E o valor pago foi estornado

  Cenário: O pedido vai para a estação do setor cadastrado para o produto
    Dado que o gerente cadastrou o setor "Confeitaria" com a estação "Forno de bolos"
    E o produto "Croissant" foi vinculado ao setor "Confeitaria"
    Quando um cliente paga um pedido com 1 "Croissant"
    Então o pedido entrou na fila da estação "Forno de bolos"
    E a estação "Cozinha" está sem fila

  Cenário: Produto sem setor de produção não pode ser pedido
    Dado que existe o produto novo "Torta" sem setor de produção
    Quando um cliente tenta adicionar 1 "Torta" ao pedido
    Então o cliente é informado de que o produto ainda não tem setor de produção

  Cenário: O cliente acompanha o status do pedido pelo código
    Dado um pedido pago com 1 "Cappuccino"
    Quando o cliente consulta o pedido pelo código
    Então o acompanhamento mostra o status "RECEBIDO"
    Quando o preparo do pedido foi iniciado
    E o cliente consulta o pedido pelo código
    Então o acompanhamento mostra o status "EM_PREPARO"
