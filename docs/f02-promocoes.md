# F02 - Motor de Promoções e Otimização de Carrinho

## Implementação

A F02 foi implementada como API REST no módulo `dominio-promocoes`, seguindo a separação em domínio,
aplicação e infraestrutura do projeto.

## Funcionalidades

- Cadastro, ativação, pausa e encerramento de campanhas.
- Promoção Leve 3, Pague 2 por grupos de três itens elegíveis.
- Combos com produto ou categoria gatilho e alvo.
- Promoções percentuais ou de valor fixo.
- Happy Hour de 20% em bebidas entre 15h e 17h com ocupação inferior a 30%.
- Cadastro e controle de cupons percentuais ou de valor fixo.
- Validação de validade, subtotal mínimo, limite global e uso por CPF.
- Cálculo detalhado do carrinho com subtotal, descontos e total.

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
