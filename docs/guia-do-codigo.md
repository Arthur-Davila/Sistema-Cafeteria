# Guia simples do código do Sistema Cafeteria

Este guia explica como o projeto está organizado e como uma ação feita na tela chega ao banco de dados. A ideia é ajudar a encontrar cada parte do código sem exigir que você conheça os termos técnicos de antemão.

## A ideia principal

O sistema está dividido em partes que conversam em sequência:

```text
Pessoa usa a tela
        ↓
Frontend envia uma chamada para a API
        ↓
Controller recebe a chamada
        ↓
Aplicação organiza o caso de uso
        ↓
Domínio confere as regras do negócio
        ↓
Infraestrutura salva ou consulta no PostgreSQL
        ↓
Resposta volta para a tela
```

Exemplo: ao receber uma compra, a tela envia os dados da ordem. O controller chama o serviço de compras. O domínio confere se a ordem pode ser recebida. O caso de uso registra a entrada e publica um evento. Um observador comunica a entrada ao estoque, e a infraestrutura grava os dados no banco. A tela recebe a resposta da API.

## O que significa cada parte

| Nome no projeto | Em palavras simples | O que costuma existir ali |
|---|---|---|
| Domínio (`dominio-*`) | As coisas do negócio e as regras que não podem ser quebradas. | Funcionário, produto, pedido, lote, pagamento, fornecedor e suas regras. |
| Aplicação (`aplicacao`) | As instruções para realizar uma tarefa completa. | Cadastrar funcionário, emitir compra, receber pedido, calcular promoção. |
| Infraestrutura (`infraestrutura`) | A ligação com ferramentas externas e com o banco. | JPA, PostgreSQL, conversores, repositórios concretos e BCrypt. |
| Apresentação (`apresentacao-backend`) | A porta de entrada do sistema. | API HTTP, controllers, configuração do Spring Boot e mensagens de erro. |
| Frontend (`frontend`) | As telas que a pessoa usa no navegador. | HTML, CSS, JavaScript, imagens e testes Playwright. |
| Documentação (`docs`) | Explicações, requisitos, modelos e evidências. | Este guia, regras, protótipos, modelos CML e relatórios. |

### Quatro nomes que aparecem bastante

- **Controller:** recebe uma chamada da tela, confere o formato dos dados e chama o caso de uso correto. Não deve conter toda a regra de negócio.
- **Service / serviço:** executa uma tarefa do sistema e coordena domínio e repositórios. Por exemplo, `OrdemCompraService` controla o fluxo de uma ordem de compra.
- **Repository / repositório:** busca e grava informações. A aplicação conversa com uma interface; a infraestrutura fornece a versão que usa o banco.
- **Entity / entidade:** representa algo importante do negócio e protege suas regras. Por exemplo, um pedido não deve aceitar uma transição de estado inválida.

## Para que serve cada pasta principal

### `apresentacao-backend/` — API e inicialização

É o programa Java que inicia o servidor web. A classe `CafeteriaApplication` inicia o Spring Boot e indica onde procurar controllers, serviços e entidades do banco. O `application.properties` guarda configurações como porta, conexão com PostgreSQL e credenciais iniciais de demonstração.

Os arquivos `*Controller.java` recebem as chamadas HTTP. Exemplos de grupos de rotas:

| Prefixo da API | Para que serve |
|---|---|
| `/api/acesso` e `/api/funcionarios` | Login, senha e funcionários. |
| `/api/fornecedores` e `/api/compras/ordens` | Fornecedores e ordens de compra. |
| `/api/insumos` e `/api/estoque` | Insumos, lotes, consumo, validade e rastreabilidade. |
| `/api/cardapio`, `/api/produtos` e `/api/graos` | Categorias, produtos, ficha técnica e grãos. |
| `/api/pedidos`, `/api/estacoes` e `/api/setores` | Pedidos e organização da produção. |
| `/api/pedidos/{id}/pagamento` e `/api/descontos-em-folha` | Pagamentos, caixa e descontos. |
| `/api/assinaturas` | Planos, assinaturas, preferências e cobranças. |
| `/api/promocoes` e `/api/pedidos/{id}/promocoes` | Campanhas, cupons e descontos em pedidos. |

O backend também configura serviços, carga inicial, tratamento de erros e algumas integrações simuladas. As telas não ficam duplicadas dentro do backend: o Maven copia os arquivos de `frontend/` para o pacote web quando monta a aplicação.

### `frontend/` — telas do navegador

- `index.html`, `styles.css` e `app.js`: tela principal e suas interações.
- `gestao/*.html`, `gestao.js` e `gestao.css`: login, senha, funcionários, fornecedores e compras.
- `images/`: imagens usadas pela interface.
- `e2e/*.spec.js`: verificações que abrem o navegador e percorrem fluxos reais.
- `package.json` e `package-lock.json`: ferramentas JavaScript usadas nos testes de navegador.

Quando um botão precisa salvar algo, o JavaScript chama uma rota `/api/...` do backend. A tela e a API usam a mesma origem quando o backend está rodando.

### `aplicacao/` — tarefas do sistema

Aqui ficam os serviços que juntam os passos de uma tarefa, as interfaces de repositório e as integrações entre contextos. Também ficam cenários Cucumber em `src/test/resources/features/`, que descrevem exemplos de regras em linguagem próxima do negócio.

Exemplos: `PedidoServico` conduz o fluxo de pedidos; `PagamentoServico` coordena pagamentos; `EstoqueService` executa movimentações; `OrdemCompraService` controla ordens; `AssinaturaService` administra assinaturas.

Um serviço não é a regra por si só: normalmente ele chama os objetos do domínio, que decidem se a ação é permitida.

### `dominio-*` — os assuntos do negócio

Cada pasta é um módulo Maven para um assunto. O prefixo ajuda a localizar a funcionalidade:

| Módulo | Assunto e principais exemplos |
|---|---|
| `dominio-acesso` | Funcionários, matrícula, perfil e autenticação. |
| `dominio-assinatura` | Planos, ciclo da assinatura, pausa, cobrança e preferências de café. O catálogo de grãos atual também está ligado a este módulo. |
| `dominio-cardapio` | Categorias, produtos e ficha técnica. |
| `dominio-compartilhado` | Tipos de valor usados por mais de um assunto, como dinheiro e identificadores. |
| `dominio-compras` | Fornecedores, CNPJ, itens e estados da ordem de compra. |
| `dominio-estoque` | Insumos, lotes, validade, consumo e movimentações. |
| `dominio-pagamento` | Pagamentos, transações, caixa e descontos em folha. |
| `dominio-pedido` | Pedido, etapas de produção, setores, estações e reserva de estoque. |
| `dominio-promocoes` | Campanhas, cupons, carrinho e tipos de desconto. |

Regra prática: se a pergunta for “o que é um fornecedor?” ou “quando um pedido pode ser cancelado?”, comece pelo domínio relacionado. Se for “qual é a sequência para receber uma compra?”, comece pelo serviço na aplicação.

### `infraestrutura/` — gravação no banco e adaptações

Esta pasta implementa a comunicação com PostgreSQL usando Spring Data JPA. Classes `Entity` representam tabelas; interfaces `SpringData...Repository` fazem consultas; classes `...RepositoryAdapter` convertem entre os objetos do domínio e os dados persistidos.

Ela também contém BCrypt para não guardar senhas em texto aberto, o adaptador que conecta o recebimento de compra ao estoque e integrações simuladas ou provisórias. `ContasAtrasadasProvisorio`, por exemplo, é uma resposta temporária para uma funcionalidade financeira ainda não integrada.

#### Integrações externas na demonstração

| Funcionalidade | Estado no código | O que dizer na apresentação |
|---|---|---|
| F06 — Adquirente de cartão | `GatewayDeCartaoSimulado` responde sem chamar um serviço externo: aprova até R$ 500,00 e recusa valores acima desse limite. | O pagamento é uma simulação; não há cobrança real. |
| F01 — E-mail de notificação | Não há envio de e-mail. As notificações de assinatura ficam pendentes na outbox; marcá-las como enviadas não dispara uma mensagem. | Mostre a notificação pendente, se necessário, e deixe claro que o envio não está integrado. |
| F05 — QR Code | Não foi identificada uma implementação ou um stub de geração de QR Code. | Não apresente a geração de QR Code como fluxo funcional ou simulado. |
| F11 — Previsão do tempo | Não foi identificada uma implementação ou um stub de previsão do tempo. | Não apresente uma previsão como resposta simulada do sistema. |

Esses fluxos não dependem de APIs externas para iniciar o sistema. Isso não significa que todos tenham mocks: somente o adquirente de cartão tem um simulador identificado no backend.

### `pai/` e POMs Maven

`pom.xml` na raiz lista todos os módulos que o Maven compila juntos. `pai/pom.xml` centraliza versões e configurações compartilhadas. Cada módulo tem seu próprio `pom.xml` para declarar do que depende.

## Funcionalidades que dá para localizar no código

| Funcionalidade | Onde começar a leitura |
|---|---|
| F01 — Assinaturas | `dominio-assinatura`, `aplicacao/.../assinatura`, `AssinaturaController` e `infraestrutura/.../assinatura`. |
| F02 — Promoções | `dominio-promocoes`, `aplicacao/.../promocoes` e `PromocaoController`. |
| F03 — Estoque por lote | `dominio-estoque`, `EstoqueService` e `EstoqueController`. |
| F15 — Cadastro de insumos | `dominio-estoque`, `InsumoService` e `InsumoController`. |
| F04 — Pedidos e produção | `dominio-pedido`, `PedidoServico`, `PedidoController`, `EstacaoController` e `SetorController`. |
| F06 — Pagamento e caixa | `dominio-pagamento`, serviços de pagamento e caixa, controllers correspondentes e adaptadores JPA. |
| F10/F16 — Compras e fornecedores | `dominio-compras`, `OrdemCompraService`, `FornecedorService`, controllers e observadores de recebimento. |
| F12 — Cardápio | `dominio-cardapio`, `CardapioService`, `ProdutoController` e `CardapioController`. |
| F14 — Funcionários e acesso | `dominio-acesso`, `FuncionarioService`, `AcessoController` e `FuncionarioController`. |
| F19 — Grãos | `GraoAssinatura` e serviços/controladores do catálogo de grãos. O catálogo está acoplado ao contexto de assinatura no código atual. |

A avaliação do projeto não encontrou evidência suficiente de fluxos completos para F05, F08, F11, F13, F17 e F18. F07 aparece como parcial. F09 ainda usa uma implementação provisória para consultar contas atrasadas. Isso não quer dizer que não existam classes relacionadas; quer dizer que o fluxo pedido não está comprovado como completo. O [diagnóstico de funcionalidades](entrega/organizacao-e-funcionalidades.md) descreve essas lacunas.

## Escopo para apresentar e cotas da equipe

O Apêndice B fecha a cota da equipe em **6 funcionalidades de alta complexidade, 3 médias e 6 baixas**: três integrantes com duas altas cada e três integrantes com uma média e duas baixas cada.

Como a branch não contém uma matriz atual que associe cada funcionalidade a um integrante e à sua cota, a classificação abaixo é apenas um recorte de evidências do código, não uma confirmação da distribuição acadêmica:

- **Implementação identificada no repositório:** F01, F02, F03, F04, F06, F10, F12, F14, F15, F16 e F19. Isso não prova que todos os fluxos estejam completos ou validados ponta a ponta.
- **Complementares, parciais ou sem evidência suficiente de fluxo completo:** F05, F07, F08, F09, F11, F13, F17 e F18.

Antes de gravar, confirme com a equipe que esse recorte corresponde ao escopo principal efetivamente entregue e ajuste a fala se a matriz oficial de cotas indicar outra divisão.

Encontrar classes não prova que todas as histórias estão completas. O relatório de runtime registra que o fluxo E2E de pedido ficou bloqueado quando os produtos do cardápio não estavam ligados a setores de produção; pagamento e acompanhamento não foram validados nesse fluxo. Consulte o [relatório de validação](relatorios/runtime-validation-report.md) antes de preparar uma demonstração.

## O que há em `docs/`

| Pasta ou arquivo | Conteúdo |
|---|---|
| `docs/README.md` | Índice dos documentos. |
| `docs/roteiro-revisao.md` | Plano para revisar o projeto arquivo por arquivo. |
| `docs/requisitos/` | Regras, histórias, análise e rastreabilidade de funcionalidades. |
| `docs/entrega/organizacao-e-funcionalidades.md` | Avaliação do escopo, evidências e pendências da entrega. |
| `docs/entrega/roteiro-apresentacao.md` | Sugestão de fala e preparação para apresentar o sistema. |
| `docs/dominio/linguagem-onipresente-pedido-pagamento.md` | Vocabulário de pedidos e pagamentos. |
| `docs/dominio/pedido-pagamento.cml` | Modelo detalhado de pedido e pagamento. |
| `docs/ia/` | Modelo e instruções para registrar o uso de IA. |
| `docs/prototipos/` | Telas de referência em HTML/CSS e imagens; não são a interface executada pelo backend. |
| `docs/relatorios/` | Evidências de testes e validações executadas. |

Os três modelos CML têm escopos diferentes, por isso foram mantidos: `cafeteria.cml` dá a visão geral dos contextos; `acesso-compras.cml` detalha acesso, fornecedores e compras; `docs/dominio/pedido-pagamento.cml` detalha pedido e pagamento. Os modelos estão marcados como rascunhos (`TO_BE`) ou não têm validação registrada. Eles ajudam a conversar sobre o desenho, mas não são usados para iniciar a aplicação.

## Como abrir o sistema

1. Inicie o PostgreSQL local: `docker compose up -d` na raiz.
2. Inicie o servidor: `mvn -pl apresentacao-backend -am spring-boot:run` na raiz.
3. Abra `http://localhost:8080/` no navegador.
4. Para as telas de gestão, use `/gestao/login.html`, `/gestao/funcionarios.html`, `/gestao/fornecedores.html` e `/gestao/compras.html`.
5. Para investigar a API, abra `/swagger-ui.html` no mesmo endereço.

## Caminho de leitura para aprender o código

1. Abra `apresentacao-backend/src/main/java/com/cafeteria/backend/CafeteriaApplication.java` e veja como o servidor começa.
2. Escolha uma funcionalidade simples, como insumos, e encontre o controller em `apresentacao-backend`.
3. Siga a chamada até o serviço em `aplicacao`.
4. Veja qual regra o serviço pede ao domínio.
5. Siga o repositório até o adaptador em `infraestrutura`.
6. Por fim, encontre a tela e a chamada JavaScript em `frontend`.

Esse percurso mostra uma funcionalidade completa sem precisar ler centenas de arquivos de uma vez. O próximo passo desta revisão é escolher a primeira funcionalidade e seguir esse caminho juntos.
