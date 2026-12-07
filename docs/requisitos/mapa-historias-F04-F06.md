# Mapa da história do usuário: parte 1 (F04 e F06)

O mapa segue a jornada de ponta a ponta. A linha de cima (**atividades**) é o que as pessoas fazem; abaixo de cada
atividade estão as **histórias**, da mais essencial (topo) para a menos essencial (base). As linhas horizontais dividem as
entregas (releases).

Atores: **Cliente**, **Funcionário** (bar/cozinha/caixa) e **Gerente**.

| | **1. Pedir** | **2. Pagar** | **3. Preparar** | **4. Acompanhar e cancelar** | **5. Operar o caixa** | **6. Controlar** |
|---|---|---|---|---|---|---|
| **Ator** | Cliente | Cliente | Funcionário | Cliente / Gerente | Funcionário / Gerente | Gerente |
| **Release 1: caminho essencial** | **F04.1** Pedir pelo app, totem ou balcão | **F06.2** Pagar combinando pontos, cartão e dinheiro | **F04.6** Atualizar o status (Em preparo, Pronto, Entregue) | **F04.8** Cancelar enquanto RECEBIDO, com estorno | **F06.1** Abrir o caixa com o valor inicial | **F04.9** Aprovar ou negar cancelamento em preparo |
| **Release 2: regras que protegem o negócio** | **F04.2** Ver só o que está disponível (reserva de 10 min) | **F06.3** Clicar em Pagar duas vezes sem cobrança duplicada | **F04.5** Ver a fila da minha estação | **F04.7** Acompanhar o status do pedido | **F06.4** Fechar o caixa com o valor contado | **F06.5** Justificar a quebra por escrito |
| **Release 3: refinamentos** | **F04.3** Ver o tempo estimado ao pagar | **F06.6** Estorno automático e aviso se o item esgotar | **F04.4** Cadastrar estações e definir produtos de cada uma | | | **F06.7** Consultar transações e movimentos por período |

## Situação de cada história nesta entrega

| História | Regra | API REST | Interface integrada | Observação |
|---|---|---|---|---|
| F04.1 | RN2 | `POST /api/pedidos`, `/itens` | Não incluída | Canal enviado pela API. |
| F04.2 | RN2 | `POST /itens` recusa item sem estoque | Não incluída | Recusa ao adicionar; cardápio simulado. |
| F04.3 | RN1 | `GET /api/pedidos/{id}` | Não incluída | Prazo = espera da estação + preparo. |
| F04.4 | RN1 | `POST /api/estacoes` | Não incluída | Roteamento por tipo BAR/COZINHA. |
| F04.5 | RN1 | `GET /api/estacoes/{id}/fila` | Não incluída | Fila e ocupação de cada estação. |
| F04.6 | — | `/iniciar-preparo`, `/pronto`, `/entregar` | Não incluída | |
| F04.7 | — | `GET /api/pedidos/{id}` | Não incluída | Observer notifica a cada mudança (hoje no log). |
| F04.8 | RN3 | `POST /cancelamento` | Não incluída | Estorna e devolve o estoque. |
| F04.9 | RN3 | `/cancelamento/aprovar`, `/negar` | Não incluída | Gerente fixo, sem login. |
| F06.1 | RN3 | `POST /api/caixas` | Não incluída | |
| F06.2 | RN1 | `POST /api/pedidos/{id}/pagamento` | Não incluída | Soma das formas deve fechar o total. |
| F06.3 | RN2 | mesma chamada | Não incluída | Mesma chave de idempotência devolve o 1º resultado. |
| F06.4 | RN3 | `POST /api/caixas/{id}/fechamento` | Não incluída | |
| F06.5 | RN3 | `/quebra/justificativa` | Não incluída | Mínimo de 10 caracteres (suposição). |
| F06.6 | RN4 | na mesma chamada de pagamento | Não incluída | Estorno total automático. |
| F06.7 | RN1, RN3 | `GET /api/financeiro/*` | Não incluída | Período [de, até). |
