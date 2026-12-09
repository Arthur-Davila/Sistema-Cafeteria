# Rastreabilidade de F12, F15 e F19

Esta matriz liga as histórias do documento consolidado às regras, serviços e cenários presentes no workspace. “Coberto” refere-se a regra exercitada no serviço com portas em memória; não significa teste HTTP, JPA ou navegador.

## F12 — Cardápio e produtos

| História | RN | Implementação principal | Cenário | Evidência / lacuna |
|---|---|---|---|---|
| F12.1 Categorias | RN3 | `CardapioService`, `ProdutoController` | `cardapio.feature`: excluir categoria vazia e bloquear categoria com produto ativo | Coberto no serviço; falta demonstração web integrada. |
| F12.2 Cadastrar produto | RN1, RN2 | `CardapioService`, `Produto` | `cardapio.feature`: nome obrigatório, limite, preço positivo e nome ativo duplicado | Coberto no serviço. |
| F12.3 Editar produto/preço | RN1, RN2 | `CardapioService.editarProduto` | `cardapio.feature`: editar preço | Parcial: falta cenário de edição dos demais campos e conflito de nome em atualização. |
| F12.4 Inativar produto | — | `CardapioService.inativarProduto` | `cardapio.feature`: inativar e confirmar ausência do cardápio ativo | Coberto no serviço. |
| F12.5 Excluir categoria | RN3 | `CardapioService.excluirCategoria` | `cardapio.feature`: bloquear com contagem de ativos e permitir sem ativos | Coberto no serviço; a contagem foi alinhada para considerar somente ativos. |
| F12.6 Consultar por categoria | — | `CardapioService.listarCardapioPorCategoria` | `cardapio.feature`: consulta após inativação | Coberto no serviço; falta provar a navegação no frontend. |
| F12.7 Ativar produto | RN4 | `CardapioService.ativarProduto`, `Produto.ativar` | `cardapio.feature`: recusar produto sem ficha | Parcial: falta testar insumo inexistente/inativo e o formulário completo de ficha técnica. |
| F12.8 Congelar preço no pedido | RN5 | `PedidoServico.adicionarItem`, `ItemPedido` | `cardapio.feature`: adicionar ao pedido e alterar preço do catálogo | Coberto pelo serviço de pedido; o item mantém o preço anterior. |

## F15 — Insumos

| História | RN | Implementação principal | Cenário | Evidência / lacuna |
|---|---|---|---|---|
| F15.1 Cadastrar insumo | RN1, RN2 | `InsumoService.cadastrar`, `Insumo` | `insumos.feature`: saldo/mínimo negativos, unidade obrigatória e nome duplicado | Coberto no serviço/domínio. |
| F15.2 Editar insumo | RN2 | `InsumoService.atualizar`, `Insumo.atualizarDados` | `insumos.feature`: atualizar saldo | Parcial: falta comprovar edição de nome e unidade. |
| F15.3 Inativar ou excluir | RN3 | `InsumoService.inativar`, `InsumoService.deletar` | `insumos.feature`: saldo positivo, ficha técnica e exclusão sem vínculo | Coberto com repositórios em memória. |
| F15.4 Consultar saldo | — | `InsumoService.buscarPorId` | `insumos.feature`: consultar após atualizar saldo | Coberto no serviço; falta validar tabela/filtro na interface. |

## F19 — Catálogo de grãos

| História | RN | Implementação principal | Cenário | Evidência / lacuna |
|---|---|---|---|---|
| F19.1 Cadastrar grão | RN1 | `AssinaturaService.cadastrarGrao`, `GraoAssinatura` | `graos.feature`: torra obrigatória e nome duplicado | Nome único e torra são exercitados. A entidade não tem variedade nem origem, citadas na história; falta decidir e implementar esses campos. |
| F19.2 Editar notas | RN1 | `AssinaturaService.atualizarGrao` | `graos.feature`: editar notas sensoriais | Coberto no serviço. |
| F19.3 Inativar grão em uso | RN2 | `AssinaturaService.inativarGrao`, `excluirGrao` | `graos.feature`: bloquear exclusão por estoque ou assinatura ativa e permitir inativação | Coberto no serviço. |
| F19.4 Ver disponíveis | — | `AssinaturaService.listarGraosDisponiveis` | `graos.feature`: grão ativo com estoque aparece na consulta | Parcial: falta afirmar explicitamente que inativos/sem estoque são excluídos. |
| F19.5 Sugerir similar | RN3 | `AssinaturaService.listarGraosSimilares` | `graos.feature`: exigir torra igual, nota comum e estoque | Coberto no serviço com alternativas inelegíveis no repositório de teste. |

## Arquivos de implementação e teste

- Cardápio: `aplicacao/src/main/java/com/cafeteria/aplicacao/cardapio/service/CardapioService.java`, domínio em `dominio-cardapio/`, API em `apresentacao-backend/src/main/java/com/cafeteria/backend/controller/ProdutoController.java`.
- Insumos: `aplicacao/src/main/java/com/cafeteria/aplicacao/service/InsumoService.java`, domínio em `dominio-estoque/`, API em `apresentacao-backend/src/main/java/com/cafeteria/backend/controller/InsumoController.java`.
- Grãos: `aplicacao/src/main/java/com/cafeteria/aplicacao/assinatura/service/AssinaturaService.java`, domínio em `dominio-assinatura/`, API em `apresentacao-backend/src/main/java/com/cafeteria/backend/controller/GraoController.java`.
- Steps: `aplicacao/src/test/java/com/cafeteria/aplicacao/bdd/FuncionalidadesCadastrosSteps.java`.
- Features: `aplicacao/src/test/resources/features/cardapio.feature`, `insumos.feature` e `graos.feature`.

## Pendências antes de declarar conformidade

1. Migrar os testes de portas em memória para testes HTTP/JPA nos principais fluxos apresentados.
2. Decidir com o grupo se F19 terá agregado próprio, e alinhar modelo, repositório e integração com F01.
3. Implementar ou retirar formalmente variedade/origem de F19.1 com aprovação do grupo/professor.
4. Adicionar cenários de insumo inativo/inexistente na ficha técnica e de edição completa de insumos/produtos.
5. Ligar cada cenário ao protótipo/tela executável e revisar a história com a pessoa responsável pelo requisito.
