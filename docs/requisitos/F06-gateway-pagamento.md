# F06 — Gateway de Pagamento, Split e Conciliação de Caixa

**Complexidade:** Alta  ·  **Área:** Financeiro  ·  **Responsável:** Integrante 1

**Título formal:** Gestão de Transações Financeiras, Split de Pagamento e Fechamento de Caixa

## Descrição

Gerencia o pagamento de pedidos, permitindo o uso de múltiplas formas (dinheiro, cartão, pontos de fidelidade) em uma mesma compra (split). O sistema garante a idempotência das transações (evitando cobranças duplas) e realiza a conciliação no fechamento do caixa, apontando quebras financeiras.

## Entidades

`Pagamento`, `Transacao`, `Pedido`, `Caixa`, `MovimentoCaixa`, `ContaFidelidade`

## Regras de negócio

| RN | Regra | Consultas necessárias | Complexidade |
|---|---|---|---|
| RN1 | **Split de pagamento (pagamento múltiplo).** O cliente pode pagar um pedido com mais de uma fonte (ex.: total de R$ 50,00 = R$ 20,00 de saldo de fidelidade + R$ 20,00 no cartão de crédito + R$ 10,00 em dinheiro). O pedido só é liberado quando a soma das transações quitar o valor total. | Saldo de fidelidade do cliente; Status da transação na adquirente de cartão | Alta |
| RN2 | **Controle de idempotência de pagamento.** Se o usuário clicar em "Pagar" duas vezes ou houver falha de rede, o sistema usa um identificador único da transação para garantir que o cartão seja cobrado apenas uma vez, retornando o resultado da primeira tentativa. | Se o ID da transação já foi processado na tabela de pagamentos | Alta |
| RN3 | **Conciliação automática e apuração de quebra de caixa.** No fechamento do caixa, o operador informa o valor físico em gaveta. O sistema soma todas as transações em dinheiro do dia. Se houver divergência, registra uma "quebra de caixa" (positiva ou negativa) e exige justificativa escrita do gerente. | Total de pagamentos em dinheiro no período; Valor informado pelo operador | Alta |
| RN4 | **Estorno automático por falha de estoque.** Se o pagamento for aprovado, mas no momento de reservar o estoque o item esgotar (concorrência), o sistema dispara automaticamente o estorno total no cartão e notifica o cliente. | Status do pagamento; Estoque do item | Média |

## Histórias de usuário

| ID | História | Regras |
|---|---|---|
| F06.1 | **Como** funcionário, **quero** abrir o caixa informando o valor inicial na gaveta, **para** começar o turno com o caixa registrado. | RN3 |
| F06.2 | **Como** cliente, **quero** pagar um pedido combinando saldo de fidelidade, cartão e dinheiro, **para** usar a forma de pagamento que preferir. | RN1 |
| F06.3 | **Como** cliente, **quero** clicar em Pagar mais de uma vez (ou perder a conexão) sem ser cobrado em duplicidade, **para** ter segurança no pagamento. | RN2 |
| F06.4 | **Como** funcionário, **quero** fechar o caixa informando o valor físico em gaveta, **para** conferir o caixa do dia. | RN3 |
| F06.5 | **Como** gerente, **quero** justificar por escrito qualquer quebra de caixa, **para** manter a auditoria financeira. | RN3 |
| F06.6 | **Como** cliente, **quero** receber estorno automático e aviso quando o item esgotar após o pagamento, **para** não perder dinheiro por falha da loja. | RN4 |
| F06.7 | **Como** gerente, **quero** consultar transações e movimentos de caixa por período, **para** acompanhar a movimentação financeira. | RN1, RN3 |

## Onde está no código

| Camada | Classes |
|---|---|
| Domínio (`dominio-pagamento`, `com.cafeteria.pagamento.domain.model`) | `Pagamento` (raiz; RN1, RN2 e RN4), `Transacao`, `FormaDePagamento`, `Caixa` (raiz; RN3), `MovimentoDeCaixa`, `QuebraDeCaixa`, interfaces `PagamentoRepository`, `CaixaRepository` (em `domain.repository`) |
| Aplicação (`com.cafeteria.aplicacao.pagamento`) | `PagamentoServico`, `CaixaServico`; padrão **Strategy** em `EstrategiaDePagamento` com `PagamentoEmDinheiro`, `PagamentoComCartao`, `PagamentoComPontos`; portas `PortaDoGatewayDeCartao` e `PortaDaCarteiraDeFidelidade` (F07) |
| Processos entre contextos | `CheckoutServico`, `CancelamentoServico` (`com.cafeteria.aplicacao.checkout`) |
| Persistência | `PagamentoJpa`, `CaixaJpa` e os repositórios/adaptadores |
| API REST | `PagamentoController` (`/api/pedidos/{id}/pagamento`) e `CaixaController` (`/api/caixas`, `/api/financeiro/*`, consulta por período F06.7) |
| Telas Vaadin (`com.cafeteria.backend.view`) | `NovoPedidoView` (pagamento com split), `CaixaView` (rota `/caixa`), `FinanceiroView` (rota `/financeiro`) |
| Padrões | Strategy (`EstrategiaDePagamento`), Template Method (`EstrategiaDePagamentoBase`), Decorator (`GatewayDeCartaoComRegistro`, `GatewayDeCartaoComNovaTentativa`) |
| Testes | `PagamentoTest`, `CaixaTest`, `CaixaServicoTest`, `ConsultaFinanceiraServicoTest`, `PadroesDeProjetoTest`, `CheckoutServicoTest`; cenários BDD em `aplicacao/src/test/resources/features/pagamento/` |

## Decisões e interpretações

- **Split (RN1).** Cada parcela é uma `Transacao`. O pagamento só fica `QUITADO` quando as transações **aprovadas** cobrem
  exatamente o total; uma parcela maior que o restante é recusada pela regra. Troco em dinheiro **não** é modelado: a parcela
  registrada é o valor efetivamente aplicado ao pedido.
- **Idempotência (RN2).** A tela gera uma chave por tentativa de pagamento e a reenvia em duplo clique/falha de rede. O
  `PagamentoServico` confere a chave **antes** de chamar a adquirente. Depois de uma recusa, a tela deve gerar **chave nova**
  para uma nova tentativa (a mesma chave devolveria a mesma recusa).
- **Conciliação (RN3).** O valor esperado em gaveta é `valor inicial + entradas em dinheiro`. Só pagamentos em dinheiro com
  caixa informado entram. Qualquer diferença vira `QuebraDeCaixa` (positiva = sobra; negativa = falta), pendente até um gerente
  justificar. **Suposição do grupo:** a justificativa precisa de pelo menos 10 caracteres (`Caixa.TAMANHO_MINIMO_DA_JUSTIFICATIVA`).
- **"Só o gerente justifica".** É autorização, e não está no domínio. Aplicar na borda (Proxy de controle de acesso ou
  Spring Security) quando existir login (F14).
- **Estorno (RN4).** `CheckoutServico` estorna tudo e cancela o pedido se o item esgotar entre pagar e confirmar;
  `CancelamentoServico` estorna ao cancelar um pedido pago.
- **Adquirente e fidelidade simuladas.** `GatewayDeCartaoSimulado` aprova até R$ 500,00 e recusa acima disso;
  `CarteiraDeFidelidadeSimulada` dá R$ 50,00 a todo cliente. Trocar pelas versões reais (F07) quando existirem.
