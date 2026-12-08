# language: pt
Funcionalidade: Gestão de compras de insumos (F10)
  Como gerente, quero emitir ordens de compra e registrar o recebimento,
  para repor o estoque com controle de lote e validade.

  Contexto:
    Dado que hoje é "2026-12-07"
    E que existe o fornecedor ativo "Café do Sul"

  Cenário: Criar e emitir uma ordem de compra (F10.1)
    Quando o gerente cria uma ordem para "Café do Sul" com 5000 GRAMA de "Café em grão" a R$ 0,08
    E o gerente emite a ordem
    Então a ordem deve estar "EMITIDA"
    E o valor total da ordem deve ser R$ 400,00

  Cenário: Ordem sem itens não pode ser emitida
    Quando o gerente cria uma ordem sem itens para "Café do Sul"
    E o gerente emite a ordem
    Então a operação deve ser recusada com a mensagem "ordem de compra sem itens nao pode ser emitida"

  Cenário: Não comprar de fornecedor inativo (RN2, F10.3)
    Dado que o fornecedor "Café do Sul" foi inativado
    Quando o gerente cria uma ordem para "Café do Sul" com 5000 GRAMA de "Café em grão" a R$ 0,08
    Então a operação deve ser recusada com a mensagem "fornecedor Café do Sul esta inativo"

  Cenário: Não emitir para fornecedor com conta atrasada (RN2, F10.3)
    Dado que o gerente criou uma ordem para "Café do Sul" com 5000 GRAMA de "Café em grão" a R$ 0,08
    E que "Café do Sul" tem conta a pagar atrasada
    Quando o gerente emite a ordem
    Então a operação deve ser recusada com a mensagem "fornecedor Café do Sul tem conta a pagar atrasada"

  Cenário: Receber a compra dá entrada no estoque com lote e validade (RN1, F10.4)
    Dado que o gerente criou e emitiu uma ordem para "Café do Sul" com 5000 GRAMA de "Café em grão" a R$ 0,08
    Quando o gerente recebe a ordem com o lote "NF-123" de "Café em grão" vencendo em "2027-03-01"
    Então a ordem deve estar "RECEBIDA"
    E o estoque deve ter o lote "NF-123" de "Café em grão" com 5000 disponíveis e validade "2027-03-01"
    E o lote "NF-123" deve estar ligado ao fornecedor "Café do Sul"

  Cenário: Lote sem código recebe um código gerado pelo sistema
    Dado que o gerente criou e emitiu uma ordem para "Café do Sul" com 12 LITRO de "Leite integral" a R$ 5,50
    Quando o gerente recebe a ordem sem código de lote para "Leite integral" vencendo em "2026-12-20"
    Então o estoque deve ter 1 lote de "Leite integral" com código começando por "OC-"

  Cenário: Recebimento exige a validade de cada lote
    Dado que o gerente criou e emitiu uma ordem para "Café do Sul" com 12 LITRO de "Leite integral" a R$ 5,50
    Quando o gerente recebe a ordem sem informar validade
    Então a operação deve ser recusada com a mensagem "informe a validade do lote do insumo Leite integral"
    E a ordem deve estar "EMITIDA"
    E o estoque não deve ter lotes de "Leite integral"

  Cenário: Não aceitar mercadoria vencida
    Dado que o gerente criou e emitiu uma ordem para "Café do Sul" com 12 LITRO de "Leite integral" a R$ 5,50
    Quando o gerente recebe a ordem com o lote "NF-9" de "Leite integral" vencendo em "2026-12-01"
    Então a operação deve ser recusada com a mensagem "o lote do insumo Leite integral chegou vencido"

  Cenário: Rascunho não pode ser recebido antes de emitido (F10.5)
    Dado que o gerente criou uma ordem para "Café do Sul" com 5000 GRAMA de "Café em grão" a R$ 0,08
    Quando o gerente recebe a ordem com o lote "NF-1" de "Café em grão" vencendo em "2027-03-01"
    Então a operação deve ser recusada com a mensagem "nao e possivel receber: a ordem esta RASCUNHO (precisa estar EMITIDA)"

  Cenário: O estoque gera rascunho automático e o gerente aprova (F10.2)
    Quando o estoque pede reposição de 3000 GRAMA de "Café em grão" ao fornecedor "Café do Sul"
    E o estoque pede reposição de 3000 GRAMA de "Café em grão" ao fornecedor "Café do Sul"
    Então deve existir 1 rascunho automático
    Quando o gerente emite a ordem
    Então a ordem deve estar "EMITIDA"
