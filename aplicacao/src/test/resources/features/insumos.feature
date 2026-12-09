# language: pt
Funcionalidade: Gestão de Insumos (F15)

  Cenário: Recusar saldo negativo ou unidade ausente (F15.1 e RN1/RN2)
    Quando o gerente tenta cadastrar um insumo com saldo -5
    Então a operação deve ser recusada pela regra "RN1"
    Quando o gerente tenta cadastrar um insumo sem unidade de medida
    Então a operação deve ser recusada pela regra "RN2"

  Cenário: Recusar estoque mínimo negativo (RN1)
    Quando o gerente tenta cadastrar um insumo com estoque mínimo negativo
    Então a operação deve ser recusada pela regra "RN1"

  Cenário: Impedir cadastro com nome duplicado (F15.1 e RN2)
    Dado que existe o insumo "Café Torrado" com saldo 500
    Quando o gerente tenta cadastrar outro insumo chamado "Café Torrado"
    Então a operação deve ser recusada pela regra "RN2"

  Cenário: Editar e consultar o saldo do insumo (F15.2 e F15.4)
    Dado que existe o insumo "Leite Integral" com saldo 10
    Quando o gerente atualiza o saldo do insumo para 25
    Então o saldo do insumo deve continuar em 25

  Cenário: Inativar insumo com saldo sem perder o histórico (F15.3 e RN3)
    Dado que existe o insumo "Canela em Pó" com saldo 100
    Quando o gerente tenta excluir fisicamente o insumo
    Então a operação deve ser recusada pela regra "RN3"
    Quando o gerente inativa o insumo
    Então o insumo deve ficar inativo
    E o saldo do insumo deve continuar em 100

  Cenário: Impedir exclusão de insumo associado a uma ficha técnica (F15.3 e RN3)
    Dado que existe o insumo "Cacau" com saldo 0
    E que o insumo está vinculado a uma ficha técnica
    Quando o gerente tenta excluir fisicamente o insumo
    Então a operação deve ser recusada pela regra "RN3"

  Cenário: Permitir exclusão física de insumo sem saldo ou vínculos (F15.3)
    Dado que existe o insumo "Açúcar de teste" com saldo 0
    Quando o gerente tenta excluir fisicamente o insumo
    Então o insumo deve ser removido
