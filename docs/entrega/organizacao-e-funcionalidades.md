?# Avaliação dos requisitos da disciplina

## Escopo e limite desta avaliação

Revisão feita em 2026-12-09 usando o documento de requisitos do sistema, o PDF do trabalho em grupo e o estado local do repositório. Esta é uma avaliação de evidências presentes no código e na documentação; não substitui a validação do professor nem confirma que todas as funcionalidades atribuídas ao grupo estão concluídas.

O documento antigo descrevia uma branch diferente e dizia que F12/F15/F19 não tinham cenários BDD e que `cafeteria.cml` estava vazio. Isso não corresponde mais aos arquivos atuais. As informações deste diagnóstico devem ser comparadas com o código da branch que será entregue e revalidadas antes da apresentação.

## Frontend e execução local

A aplicação web executável tem sua fonte em `frontend/`. O Maven a empacota no classpath `static/` do `apresentacao-backend`, que a serve junto à API. Protótipos em `docs/prototipos/` são materiais de referência separados, não são a aplicação integrada.

- Interface principal: `http://localhost:8080/`
- Login: `http://localhost:8080/gestao/login.html`
- Funcionários: `http://localhost:8080/gestao/funcionarios.html`
- Fornecedores: `http://localhost:8080/gestao/fornecedores.html`
- Compras: `http://localhost:8080/gestao/compras.html`
- Troca de senha: `http://localhost:8080/gestao/senha.html`

Na raiz do repositório:

```powershell
docker compose up -d
mvn clean test
mvn -pl apresentacao-backend -am spring-boot:run
```

O frontend e a API usam a mesma origem; não é necessário iniciar servidor Node para abrir a aplicação. O caminho único das telas é `frontend/`; não edite cópias em `src/main/resources/static`.

## Requisitos do trabalho

| Requisito | Evidência atual | Situação / ação |
|---|---|---|
| Aplicação web Java e banco relacional | Spring Boot, PostgreSQL, JPA e módulos Maven | Evidenciado; testar a inicialização integrada antes da apresentação. |
| Funcionalidades completas, não somente leitura | Serviços, APIs e telas em vários contextos | Precisa ser demonstrado história por história e por integrante; ver a cota individual descrita no PDF. |
| Linguagem onipresente | Há glossário/documentação em alguns contextos | Parcial; consolidar termos e evitar nomes divergentes entre modelo, código e telas. |
| Mapa de histórias | Existe mapa para F04/F06 | Parcial; falta mapa/rastreabilidade das histórias de todo o escopo efetivamente assumido. |
| Protótipos de alta fidelidade | Há protótipos estáticos de F04/F06 | Parcial; não são telas integradas nem cobrem os outros contextos atribuídos. |
| Context Mapper / CML | Existem `cafeteria.cml`, `acesso-compras.cml` e `docs/dominio/pedido-pagamento.cml` | Há modelos, mas o CML geral ainda precisa ser validado com Context Mapper e conciliado com a arquitetura realmente entregue. Não há parser Context Mapper instalado neste ambiente. |
| DDD preliminar, estratégico, tático e operacional | Há módulos por domínio, agregados e mapas parciais | Parcial; documentar os quatro níveis de forma explícita e rastreável, não apenas o mapa de contextos. |
| Arquitetura limpa | Separação de domínio, aplicação, infraestrutura e apresentação | Evidenciada em grande parte; rever dependências cruzadas, sobretudo o catálogo de grãos. |
| Quatro ou mais padrões de projeto | Há evidências de Template Method, Observer, Proxy, Decorator e Strategy | Atende em princípio; apontar código, propósito e teste de cada padrão na apresentação. |
| ORM e camada web | JPA, adaptadores e controllers REST | Evidenciados; completar teste de integração da aplicação com PostgreSQL. |
| BDD e automação Cucumber | Um runner JUnit Platform, `.feature` e steps no módulo `aplicacao` | Há 71 cenários executáveis. Os de F12/F15/F19 chamam serviços reais com repositórios em memória; ainda não são testes HTTP/UI. |
| Publicação no GitHub e acesso do professor | Não comprovável apenas pelo checkout local | Verificar visibilidade, branch de entrega e acesso de `@profsauloaraujo` diretamente no GitHub. |
| Uso de IA | Existe instrução/modelo em `docs/ia/` | Incompleto até cada integrante anexar suas conversas reais, arquivos afetados e revisão. Não inventar ou reconstruir conversas ausentes. |

O Apêndice B fecha a cota da equipe em **6 funcionalidades de alta complexidade, 3 médias e 6 baixas**: três integrantes com duas altas cada e três integrantes com uma média e duas baixas cada. A branch não contém uma matriz atual que associe cada funcionalidade a um integrante e à sua cota; confirme a distribuição oficial com a equipe antes de apresentá-la como comprovada.

## Estado funcional observado

| Funcionalidade | Estado nesta avaliação |
|---|---|
| F01 Assinaturas | Há serviços, APIs e telas para vários fluxos. Cobranças não têm gateway configurado; notificações ficam pendentes na outbox e não são enviadas por e-mail/SMS. Conferir os relatos de interface e demonstrar cada história atribuída. |
| F02 Promoções | Há modelos, serviços e APIs para campanhas, cupons e carrinhos; conferir os fluxos de interface e erros registrados pelo grupo. |
| F03 Estoque por lote / FEFO | Há lotes, movimentações, consumo FEFO, alertas e recall. Revalidar edição/exclusão de movimentações e formulários antes da demonstração. |
| F04 Pedido omnichannel | Há serviços, APIs, cenários e protótipos; o mapa registra itens ainda não incluídos na interface, como cadastro/consulta de estações e fila completa. |
| F05 Rastreabilidade | Não há evidência suficiente nesta revisão de fluxo completo de fazenda, blend e QR; também não foi identificado stub de geração de QR Code. |
| F06 Pagamento e caixa | Há serviços, APIs, cenários e protótipos; algumas telas de consulta/financeiro não estão no protótipo integrado. |
| F07 Fidelidade | Implementação parcial; critérios de evolução dos tiers ainda precisam ser acordados/documentados. |
| F08 Comandas POS | Não há evidência suficiente de fluxo completo e integrado de comanda/mesa. |
| F09 Contas a pagar e receber | O documento de integrante registra integração provisória para contas atrasadas e afirma que F09 ainda não existe. |
| F10 Compras | Há APIs, telas, BDD e integração de recebimento com estoque. Demonstrar o fluxo completo de criar, emitir e receber. |
| F11 Previsão de demanda | Não há evidência suficiente de implementação completa da previsão especificada; também não foi identificado stub de previsão do tempo. |
| F12 Cardápio e produtos | Há domínio, serviço, API e cenários BDD exercitando as regras RN1–RN5; falta validação ponta a ponta da interface e do fluxo de ficha técnica. |
| F13 Clientes | Não há evidência suficiente de cadastro completo, endereços e integração com pedidos. |
| F14 Funcionários | Há login, CRUD, perfis, inativação/reativação e troca de senha; validar fluxo visual e controle de acesso. |
| F15 Insumos | Há serviço, API, interface e cenários BDD para cadastro, saldo, edição, inativação e exclusão protegida. Estoque mínimo é validado no código, mas não aparece como regra independente no requisito consolidado. |
| F16 Fornecedores | Há CRUD, validação de CNPJ, inativação e cenários; demonstrar a proteção contra exclusão vinculada a compras. |
| F17 Mesas | Não há evidência suficiente de cadastro e estados de ocupação completos. |
| F18 Avaliações | Não há evidência suficiente de avaliação vinculada a pedido entregue, edição e consulta. |
| F19 Catálogo de grãos | Há API e serviços de listar, editar, disponibilizar, inativar e buscar similares; ainda está acoplado a `GraoAssinatura` no contexto de assinatura. O modelo atual também não registra variedade e origem, citadas na história F19.1. |

“Não há evidência suficiente” não significa que a classe definitivamente inexiste; significa que a conclusão depende de uma auditoria e rastreabilidade que ainda não foram produzidas.

## Integrações simuladas para a apresentação

| Integração | Evidência encontrada | Limite da demonstração |
|---|---|---|
| F06 — Adquirente de cartão | `GatewayDeCartaoSimulado` aprova até R$ 500,00 e recusa acima disso, sem chamada externa. | É uma autorização simulada; não há cobrança real. |
| F01 — E-mail | Os avisos de assinatura são persistidos como notificações pendentes na outbox. | Não há envio de e-mail/SMS; marcar como enviada não entrega uma mensagem. |
| F05 — QR Code | Nenhum stub ou fluxo de geração foi identificado. | Não há resposta de QR simulada para demonstrar. |
| F11 — Previsão do tempo | Nenhum stub ou fluxo de previsão do tempo foi identificado. | Não há resposta de previsão simulada para demonstrar. |

Portanto, não descreva os quatro como mocks funcionais: no estado atual, somente o adquirente de cartão tem um simulador identificado. Os demais limites devem ser apresentados com transparência.

Para contextualizar o escopo do vídeo, a branch contém implementação identificada para F01, F02, F03, F04, F06, F10, F12, F14, F15, F16 e F19. F05, F07, F08, F09, F11, F13, F17 e F18 estão parciais ou sem evidência suficiente de fluxo completo. Esse recorte é baseado no estado do código e não substitui a matriz oficial de atribuição e cotas da equipe.

## BDD e testes

Os cenários de F12/F15/F19 estão em:

- `aplicacao/src/test/resources/features/cardapio.feature`
- `aplicacao/src/test/resources/features/insumos.feature`
- `aplicacao/src/test/resources/features/graos.feature`

Os steps chamam `CardapioService`, `InsumoService`, `AssinaturaService` e, para preço congelado, `PedidoServico`. As portas são substituídas por repositórios em memória; portanto, esses testes comprovam regras de aplicação, mas não validam serialização HTTP, JPA ou navegador.

Na validação limpa, `mvn clean test` terminou com **BUILD SUCCESS: 240 execuções de teste no reactor, incluindo 71 cenários Cucumber executados uma vez**, sem falhas. Um smoke test HTTP retornou 200 para `/`, `/gestao/login.html`, `/api/insumos` e `/api/graos`. A revisão visual confirmou a navegação Estoque → Insumos/Estoque & lotes/Rastreabilidade e a abertura do formulário de novo insumo, sem enviar alterações. Isso não valida todos os formulários nem os fluxos completos no browser.

## Rastreabilidade e pendências de F12/F15/F19

A matriz detalhada de história, RN, código, cenário e lacunas está em [rastreabilidade-f12-f15-f19.md](../requisitos/rastreabilidade-f12-f15-f19.md). Os principais pontos restantes são:

1. F12: provar ficha técnica com insumo inexistente/inativo, verificar o fluxo completo da interface e cobrir edição além do preço.
2. F15: incluir teste de edição dos demais campos e revalidar o mínimo de estoque na documentação e interface.
3. F19: decidir se haverá agregado independente; incluir variedade e origem na implementação ou obter confirmação do grupo sobre ajuste do escopo.
4. Fazer teste de API/UI com banco real nos fluxos apresentados.
5. Revisar os relatos de interface registrados pelo grupo — busca, movimentações, assinatura, cobranças, feriados, ativação, carrinho e login — em sessão manual; nem todos foram retestados nesta avaliação.

## Duplicações e alinhamento de arquitetura

- A interface executável agora tem fonte única em `frontend/`; o Maven copia seus recursos para `static/` no artefato do backend. `docs/prototipos/painel-gerente-legado.html` foi preservado apenas como referência histórica e não é empacotado nem servido.
- F19 possui rotas em `/api/graos` e também em `/api/assinaturas/graos`; manter ambas sem uma política de compatibilidade cria duplicação de API.
- `GraoAssinatura` reside no módulo de domínio de assinatura e serve ao catálogo F19. Isso é um acoplamento de contexto, não apenas duplicação de arquivo; uma migração exige decisão do grupo e atualização dos adaptadores e dados.
- `cafeteria.cml` agora contém um mapa geral e inclui CatalogoGraos, mas declara `TO_BE`; o modelo não foi validado por parser e não deve ser apresentado como descrição comprovada do estado implantado.

## Entrega acadêmica — próximos passos

1. Fechar a matriz da equipe: integrante, funcionalidades, complexidade/cota, histórias e evidência demonstrável.
2. Completar e revisar o mapa de histórias e a linguagem onipresente para o escopo assumido.
3. Validar todos os arquivos CML e registrar o modelo nos níveis DDD requeridos.
4. Preparar protótipos para os fluxos que serão entregues e distingui-los das telas executáveis.
5. Cada integrante deve salvar a própria interação real com IA, indicar alterações aceitas/descartadas e validações executadas.
6. Confirmar no GitHub a branch final, publicação dos artefatos e acesso do professor.
7. Repetir `mvn clean test` na branch de entrega e ensaiar no browser os fluxos web apresentados; o smoke test feito nesta revisão foi somente HTTP GET.
