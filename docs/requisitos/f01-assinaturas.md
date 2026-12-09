# F01 — Clube de Assinatura de Café

A funcionalidade está disponível na API REST sob `/api/assinaturas`. Os clientes são identificados pelo `clienteId` fornecido na requisição; autenticação e cadastro de clientes não fazem parte do sistema atual.

## Interface web

Na interface principal, abra **Estoque** e escolha **Assinaturas** na navegação lateral. A tela permite cadastrar e editar planos e grãos, ajustar estoque, manter faixas de CEP e feriados, contratar e administrar assinaturas, consultar cotações e históricos, e acompanhar notificações pendentes.

O processamento de cobranças depende de um gateway configurado. Marcar uma notificação como enviada não dispara e-mail ou SMS; faça isso somente depois que a integração de entrega confirmar o envio.

## Operação

- Planos: `GET/POST /planos`, `PUT/DELETE /planos/{id}`, `POST /planos/{id}/ativacao`. A exclusão desativa o plano; `GET /planos?incluirInativos=true` inclui planos inativos.
- Grãos e estoque: `GET/POST /graos`, `PUT /graos/{id}`, `PATCH /graos/{id}/estoque`.
- Assinaturas: `POST /api/assinaturas`, `GET /api/assinaturas`, `GET /{id}`.
- Preferências e cotação: `PUT /{id}/preferencias`, `GET /{id}/cotacao`.
- Pausar, retomar, cancelar e regularizar: `POST /{id}/pausas`, `POST /{id}/retomada`, `POST /{id}/cancelamento`, `POST /{id}/regularizacao`.
- Pedidos e cobranças: `GET /{id}/pedidos`, `GET /{id}/tentativas-pagamento`, `POST /cobrancas/processar`.
- Feriados e regiões de CEP: `GET/POST /feriados`, `DELETE /feriados/{id}`, `GET/POST /faixas-cep`, `DELETE /faixas-cep/{id}`.
- Notificações de substituição: `GET /notificacoes/pendentes`, `POST /notificacoes/{id}/enviada` após o consumidor concluir a entrega.

Os caminhos acima são relativos a `/api/assinaturas`. Mensalidades dão 5% de desconto a cada três meses completos ativos, até 20%; planos anuais têm frete grátis e planos mensais têm frete grátis quando a faixa do CEP corresponde à região da cafeteria. Configure `CAFETERIA_REGIAO` e `CAFETERIA_MUNICIPIO` para aplicar essas regras e feriados municipais.

Preferências podem ser alteradas até cinco dias antes da próxima cobrança. Cada pausa deve prever retomada em até 90 dias, com no máximo três pausas iniciadas por ano. O sistema tenta cobrar em três dias consecutivos; após três recusas, suspende a assinatura até a regularização. A cobrança agendada é antecipada para o último dia útil anterior quando cai em fim de semana ou feriado cadastrado. A próxima data é calculada a partir do dia de geração do pedido.

Quando o grão está sem estoque, a substituição procura outro grão ativo com a mesma torra e ao menos uma nota sensorial em comum. Cada pedido consome uma unidade do grão escolhido. O pedido aplica 10% de desconto ao valor do plano substituído, além do desconto progressivo, e grava uma notificação pendente na outbox.

## Integrações

Não há provedor de pagamentos configurado no projeto. Sem uma implementação Spring de `GatewayPagamentoPort`, novas assinaturas ficam `PENDENTE_PAGAMENTO` e `POST /cobrancas/processar` retorna `503`; cobranças não são simuladas. Para habilitar o processamento automático, implemente esse port e configure `ASSINATURA_COBRANCAS_AUTOMATICAS=true`. A referência de cobrança é estável por assinatura, ciclo e dia da tentativa para permitir idempotência no provedor sem impedir as novas tentativas.

As notificações são persistidas como eventos pendentes; não há envio por e-mail/SMS. Uma integração de entrega deve consumir essa outbox.
