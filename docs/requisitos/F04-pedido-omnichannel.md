# F04 — Pedido Omnichannel e Controle de Capacidade (KDS)

**Complexidade:** Alta  ·  **Área:** Vendas / Operação  ·  **Responsável:** Integrante 1

**Título formal:** Gestão de Pedidos Omnichannel e Roteamento de Produção

## Descrição

Permite que clientes façam pedidos por múltiplos canais (app, totem, balcão), vejam o cardápio com a disponibilidade de estoque em tempo real e realizem o pagamento. O sistema calcula o tempo de preparo e roteia os itens para as filas de produção (Bar ou Cozinha). O status do pedido é atualizado em tempo real: Recebido, Em Preparo, Pronto, Entregue ou Cancelado.

## Entidades

`Pedido`, `ItemPedido`, `Produto`, `Estoque`, `EstacaoProducao`, `FilaProducao`, `Cliente`, `Pagamento`, `HistoricoStatus`

## Regras de negócio

| RN | Regra | Consultas necessárias | Complexidade |
|---|---|---|---|
| RN1 | **Roteamento inteligente de fila por capacidade.** Ao confirmar o pagamento, os itens do pedido são alocados nas filas de produção (ex.: café vai para a estação do Bar, pão de queijo para a Cozinha). O tempo estimado de espera é a soma dos tempos de preparo dos itens já na fila. Se a fila de uma estação passar de 15 minutos de espera, o pedido vai para uma "fila de espera" e o cliente é notificado do novo prazo. | Fila de produção atual da estação; Tempo médio de preparo de cada produto; Status da estação (Ativa/Lotada) | Alta |
| RN2 | **Reserva síncrona de estoque (prevenção de overselling).** Quando um item entra no carrinho, o sistema reserva a quantidade em estoque por 10 minutos. Se dois clientes tentarem comprar o último croissant ao mesmo tempo, o primeiro que finalizar o pagamento garante o item; o segundo é notificado da indisponibilidade e o item sai do carrinho. | Estoque atual e reservado do produto; Data/hora de expiração da reserva | Alta |
| RN3 | **Cancelamento com estorno e devolução de estoque.** O cliente pode cancelar sem custos apenas se o status for RECEBIDO. Com o pedido EM PREPARO, o cancelamento exige aprovação do gerente. Ao cancelar, o valor pago é estornado e os itens voltam ao estoque disponível. | Status atual do pedido; Valor pago no gateway de pagamento; Itens do pedido (para devolver ao estoque) | Média |

## Histórias de usuário

| ID | História | Regras |
|---|---|---|
| F04.1 | **Como** cliente, **quero** fazer pedidos pelo app, pelo totem ou no balcão, **para** pedir pelo canal mais conveniente. | RN2 |
| F04.2 | **Como** cliente, **quero** ver no cardápio apenas o que está disponível em tempo real, **para** não pedir um item esgotado. | RN2 |
| F04.3 | **Como** cliente, **quero** ver o tempo estimado de preparo ao pagar, **para** saber quando meu pedido ficará pronto. | RN1 |
| F04.4 | **Como** gerente, **quero** cadastrar as estações de produção e definir quais produtos vão para cada uma, **para** organizar o fluxo de preparo. | RN1 |
| F04.5 | **Como** funcionário, **quero** ver a fila de produção da minha estação, **para** preparar os pedidos na ordem certa. | RN1 |
| F04.6 | **Como** funcionário, **quero** atualizar o status do pedido (Em Preparo, Pronto, Entregue), **para** manter o cliente informado. | — |
| F04.7 | **Como** cliente, **quero** acompanhar o status do meu pedido em tempo real, **para** saber quando retirar. | — |
| F04.8 | **Como** cliente, **quero** cancelar meu pedido enquanto ele estiver apenas recebido e ser estornado, **para** não pagar por algo que não quero mais. | RN3 |
| F04.9 | **Como** gerente, **quero** aprovar ou negar o cancelamento de pedidos em preparo, **para** evitar desperdício de insumos. | RN3 |

## Onde está no código

| Camada | Classes |
|---|---|
| Domínio (`dominio-pedido`, pacote `com.cafeteria.pedido.domain.model`) | `Pedido` (raiz; RN3), `ItemPedido`, `StatusPedido`, `Canal`, `EstacaoDeProducao` e `RoteadorDeProducao` (RN1), `ReservaDeEstoque` e `PoliticaDeReserva` (RN2), interfaces `PedidoRepository`, `EstacaoRepository`, `ReservaRepository` (em `domain.repository`) |
| Aplicação (`aplicacao`, `com.cafeteria.aplicacao.pedido`) | `PedidoServico`, `EstacaoServico`, portas `PortaDeCardapio` (F12), `PortaDeEstoque` (F03), `PortaDeNotificacao`; padrão Observer em `PublicadorDeStatusDePedido` + `ObservadorDePedido` + `NotificadorDeStatus` |
| Processos entre contextos (`com.cafeteria.aplicacao.checkout`) | `CheckoutServico` (paga e confirma o pedido), `CancelamentoServico` (cancela e estorna) |
| Persistência (`infraestrutura`, `com.cafeteria.infraestrutura.persistence.pedido`) | `PedidoJpa`, `EstacaoJpa`, `ReservaJpa` e os repositórios/adaptadores |
| API REST (`apresentacao-backend`, `com.cafeteria.backend.controller`) | `PedidoController` (`/api/pedidos`), `EstacaoController` (`/api/estacoes`, fila por estação em `/api/estacoes/{id}/fila`) — documentados no Swagger |
| Interface (`apresentacao-backend/src/main/resources/static/`) | Cardápio, pedidos, pagamento e acompanhamento; modo Totem em autoatendimento com canal travado em Totem |
| Padrões | Observer (`PublicadorDeStatusDePedido`), Proxy de cache (`CardapioComCache`); mapa de histórias em `mapa-historias-F04-F06.md` |
| Testes | `PedidoTest`, `RoteadorDeProducaoTest`, `PoliticaDeReservaTest`, `EstacaoDeProducaoTest`, `PedidoServicoTest`, `CheckoutServicoTest`; cenários BDD em `aplicacao/src/test/resources/features/pedido/` |

## Decisões e interpretações

- **Status `AGUARDANDO_PAGAMENTO`.** O texto lista Recebido, Em Preparo, Pronto, Entregue e Cancelado, mas a RN2 reserva estoque
  no carrinho, antes de pagar. Criamos `AGUARDANDO_PAGAMENTO` para o carrinho. **Confirmar com o grupo.**
- **Quando uma estação está "lotada" (RN1).** Interpretamos "a fila passar de 15 minutos" como a espera **atual** da estação
  (soma dos tempos de preparo dos pedidos na fila) ser **maior que 15** *antes* de receber o novo pedido. Exatamente 15 ainda
  aceita. O prazo informado ao cliente é `espera atual + tempo do pedido na estação` (maior valor entre as estações usadas).
- **Fila de espera.** O pedido fica `RECEBIDO` com `emFilaDeEspera = true` e não pode iniciar preparo. Quando outro pedido
  é marcado como pronto, `PedidoServico.reprocessarFilaDeEspera()` tenta alocar os pedidos em espera, por ordem de chegada.
- **Reserva (RN2).** Vale 10 minutos. O 2º cliente que tenta reservar o último item é recusado *na hora de adicionar ao
  carrinho* (não só no pagamento). Se a reserva expirar antes de pagar, o sistema tenta reservar de novo; se o item acabou,
  o checkout estorna tudo (RN4 do F06).
- **Cancelamento (RN3).** Pedido ainda não pago ou `RECEBIDO` cancela na hora; `EM_PREPARO` fica **pendente** até um gerente
  aprovar ou negar. `PRONTO`/`ENTREGUE` não cancelam. Ao cancelar, as reservas são liberadas, o pedido sai das filas, os itens
  voltam ao estoque (`PortaDeEstoque.devolverPorCancelamento`) e o pagamento é estornado (`CancelamentoServico`).
- **Contratos com outros integrantes.** `PortaDeCardapio` (F12) e `PortaDeEstoque` (F03) estão **simuladas** em
  `apresentacao-backend/.../backend/simulado`. Quando o F12/F03 existirem, basta implementar a porta e trocar o `@Bean`
  em `ConfiguracaoDeServicos`.
