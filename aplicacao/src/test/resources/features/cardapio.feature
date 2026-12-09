# language: pt
Funcionalidade: Gestão de Cardápio e Produtos (F12)

  Cenário: Validar nome e preço no cadastro do produto (F12.2, RN1 e RN2)
    Dado que o gerente cadastrou a categoria "Bebidas"
    Quando o gerente tenta cadastrar o produto "" com preço 10
    Então a operação deve ser recusada pela regra "RN1"
    Quando o gerente tenta cadastrar o produto "Este nome de produto ultrapassa o limite permitido de sessenta caracteres" com preço 10
    Então a operação deve ser recusada pela regra "RN1"
    Quando o gerente tenta cadastrar o produto "Café válido" com preço 0
    Então a operação deve ser recusada pela regra "RN2"

  Cenário: Impedir nome duplicado entre produtos ativos (F12.2 e RN1)
    Dado que o gerente cadastrou a categoria "Bebidas"
    E que existe o produto ativo "Latte"
    Quando o gerente tenta cadastrar outro produto ativo chamado "Latte"
    Então a operação deve ser recusada pela regra "RN1"

  Cenário: Permitir reutilizar nome de produto inativo (F12.2 e RN1)
    Dado que o gerente cadastrou a categoria "Bebidas"
    E que existe o produto ativo "Latte"
    Quando o gerente inativa o produto
    E o gerente tenta cadastrar outro produto ativo chamado "Latte"
    Então a operação deve ser aceita
    E o cardápio da categoria deve conter 1 produto ativo

  Cenário: Editar e inativar produto e consultar o cardápio por categoria (F12.3, F12.4 e F12.6)
    Dado que o gerente cadastrou a categoria "Bebidas"
    E que existe o produto ativo "Cappuccino"
    Quando o gerente edita o preço do produto para 12.5
    Então o preço do produto deve ser 12.5
    Quando o gerente inativa o produto
    Então o produto deve permanecer inativo
    Quando o cliente consulta o cardápio dessa categoria
    Então o cardápio da categoria deve conter 0 produto ativo

  Cenário: Não excluir categoria com produtos ativos e informar a contagem (F12.5 e RN3)
    Dado que o gerente cadastrou a categoria "Bebidas"
    E que existe o produto ativo "Latte"
    E que existe o produto ativo "Mocha"
    Quando o gerente tenta excluir a categoria
    Então a operação deve ser recusada pela regra "RN3"
    E a categoria deve informar 2 produtos ativos vinculados

  Cenário: Excluir categoria sem produtos ativos (F12.1 e F12.5)
    Dado que o gerente cadastrou a categoria "Bebidas"
    E que existe o produto inativo "Produto descontinuado"
    Quando o gerente tenta excluir a categoria
    Então a categoria deve ser excluída

  Cenário: Impedir ativação de produto sem ficha técnica (F12.7 e RN4)
    Dado que o gerente cadastrou a categoria "Bebidas"
    E que existe o produto inativo "Café coado"
    Quando o gerente tenta ativar o produto
    Então a operação deve ser recusada pela regra "RN4"
    E o produto deve permanecer inativo

  Cenário: Preservar no pedido o preço praticado no momento da compra (F12.8 e RN5)
    Dado que há um produto disponível para pedido
    Quando o cliente adiciona o produto ao pedido e o preço do cardápio muda
    Então o pedido deve manter o preço anterior do produto
