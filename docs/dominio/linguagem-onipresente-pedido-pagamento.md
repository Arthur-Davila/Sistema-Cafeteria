# Linguagem onipresente (escopo atual) — contextos Pedido e Pagamento

Termos que o código, os testes BDD, as telas e a conversa com o professor devem usar **do mesmo jeito**. Este arquivo cobre
os contextos `pedido` (F04) e `pagamento` (F06). Cada responsável pode criar um arquivo igual para o seu contexto.

## Contexto Pedido (F04)

| Termo | Significado | Nome no código |
|---|---|---|
| **Pedido** | Solicitação de compra feita por um Cliente, com itens, canal e status. | `Pedido` |
| **Item de Pedido** | Produto escolhido, com quantidade e uma "foto" do nome, preço e tempo de preparo no momento da compra. | `ItemPedido` |
| **Canal** | Por onde o pedido foi feito: App, Totem ou Balcão. | `Canal` |
| **Status do Pedido** | Aguardando pagamento → Recebido → Em preparo → Pronto → Entregue; ou Cancelado. | `StatusPedido` |
| **Setor de Produção** | Área produtiva cadastrada pelo gerente (Bar, Cozinha, Confeitaria...). Cada produto é produzido por um setor. | `SetorDeProducao` |
| **Vínculo produto-setor** | Informação de qual setor produz o produto. | `ProdutoSetorRepository` |
| **Estação de Produção** | Posto de trabalho de um setor (Bar 1, Bar 2, Forno) com sua própria fila. | `EstacaoDeProducao` |
| **Código do pedido** | 8 primeiros caracteres do identificador, usado pelo cliente para acompanhar o pedido. | `Pedido.codigo()` |
| **Fila de Produção** | Pedidos esperando/sendo preparados em uma estação. | `EstacaoDeProducao.fila()` |
| **Espera da estação** | Soma dos tempos de preparo dos pedidos na fila da estação (minutos). | `minutosDeEspera()` |
| **Estação lotada** | Espera acima de 15 minutos. | `lotada()` |
| **Fila de Espera** | Onde ficam os pedidos Recebidos quando a estação está lotada, até liberar. | `Pedido.emFilaDeEspera()` |
| **Roteamento** | Decidir, a partir do setor de cada item, para qual estação ele vai e estimar o prazo. | `RoteadorDeProducao` |
| **Reserva de Estoque** | Separação temporária (10 min) do item colocado no carrinho. | `ReservaDeEstoque` |
| **Cancelamento pendente** | Pedido em preparo cujo cancelamento aguarda aprovação do Gerente. | `cancelamentoPendenteDeAprovacao()` |

## Contexto Pagamento (F06)

| Termo | Significado | Nome no código |
|---|---|---|
| **Pagamento** | Quitação de um pedido, feita por uma ou mais transações. | `Pagamento` |
| **Transação** | Uma parcela do pagamento (ex.: R$ 20,00 no cartão). | `Transacao` |
| **Forma de Pagamento** | Dinheiro, Cartão de crédito ou Pontos de fidelidade. | `FormaDePagamento` |
| **Split** | Pagar um mesmo pedido com mais de uma forma de pagamento. | `Pagamento.registrarTransacao` |
| **Chave de Idempotência** | Identificador da tentativa; repetir a chave não cobra de novo. | `Transacao.chaveDeIdempotencia()` |
| **Estorno** | Devolução do valor pago (falta de estoque, cancelamento). | `Pagamento.estornarTudo()` |
| **Caixa** | Gaveta de um Funcionário no turno: valor inicial + entradas em dinheiro. | `Caixa` |
| **Conciliação** | Comparar o valor esperado em gaveta com o contado no fechamento. | `Caixa.fechar` |
| **Quebra de Caixa** | Diferença entre o esperado e o contado (sobra ou falta), que o Gerente justifica. | `QuebraDeCaixa` |
| **Sangria** | Retirada de dinheiro da gaveta para o cofre durante o turno. | `Caixa.registrarSangria` |
| **Suprimento** | Dinheiro colocado na gaveta durante o turno (troco). | `Caixa.registrarSuprimento` |
| **Desconto em Folha** | Ordem do Gerente para descontar do operador a falta de caixa; pendente, aplicado ou cancelado. | `DescontoEmFolha` |

## Termos a evitar

| Evite | Use | Motivo |
|---|---|---|
| Comanda (para pedido do app/totem) | **Pedido** | "Comanda" é a conta aberta de uma mesa (F08). A relação entre Comanda e Pedido ainda precisa ser definida com o Integrante 5. |
| Barista, Atendente (como perfil de usuário) | **Funcionário** | São cargos; o sistema só diferencia Funcionário e Gerente. |
| Pagamento "duplicado" | **Transação repetida** | O sistema não duplica: a chave de idempotência devolve a transação original. |
| Fila cheia | **Estação lotada** | Termo único. |
| Tipo de estação (BAR/COZINHA) | **Setor de Produção** | O setor é cadastrado, não fixo no código. |

## Perguntas em aberto

1. Qual a relação entre **Comanda** (F08) e **Pedido** (F04)? Os itens de uma comanda viram um pedido?
2. O **status `AGUARDANDO_PAGAMENTO`** (carrinho) fica ou o carrinho deve ser outro conceito?
3. Quem marca o **Delivery como entregue** e quem confirma a retirada no Totem?
