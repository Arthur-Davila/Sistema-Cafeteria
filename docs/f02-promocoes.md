# F02 - Motor de Promoções e Otimização de Carrinho

## Implementação

A F02 foi implementada como API REST no módulo `dominio-promocoes`, seguindo a separação em domínio,
aplicação e infraestrutura do projeto.

## Interface web

Na interface principal, abra **Estoque** e escolha **Promoções** na navegação lateral. A tela administra campanhas e cupons usando os produtos ativos de `/api/produtos/cardapio`.

O cardápio do cliente também usa esses produtos ativos. A API de pedidos fornece IDs UUID estáveis e mantém o ID numérico do catálogo para aplicar campanhas por produto. Ao abrir o pagamento, as campanhas vigentes são calculadas automaticamente; o cliente pode informar CPF e cupom. O desconto é refletido no total do pedido e no valor cobrado. O uso do cupom só é contabilizado quando o pagamento é confirmado.

A área administrativa ainda permite simular carrinhos sem criar pedido. Essa simulação é separada da compra real.

Como o estoque do fluxo de pedidos continua simulado, cada produto ativo recebe 100 unidades iniciais nesse adaptador. A estação de preparo é inferida pelo nome da categoria: bebidas, cafés, chás e sucos vão para o bar; as demais categorias vão para a cozinha.

## Funcionalidades

- Cadastro, ativação, pausa e encerramento de campanhas.
- Promoção Leve 3, Pague 2 por grupos de três itens elegíveis.
- Combos com produto ou categoria gatilho e alvo.
- Promoções percentuais ou de valor fixo.
- Happy Hour de 20% em bebidas entre 15h e 17h com ocupação inferior a 30%.
- Cadastro e controle de cupons percentuais ou de valor fixo.
- Validação de validade, subtotal mínimo, limite global e uso por CPF.
- Cálculo detalhado do carrinho com subtotal, descontos e total.
- Aplicação automática das campanhas F02 ao pedido real e registro do cupom após pagamento confirmado.

## Ocupação da loja

Como F08 ainda não está implementada, a ocupação é mantida por uma porta em memória atualizada pela API.
A capacidade padrão é configurada em `cafeteria.loja.capacidade-comandas` e pode ser enviada em
`PATCH /api/promocoes/ocupacao`.

Exemplo:

```json
{
  "comandasAbertas": 5,
  "capacidade": 20
}
```
