# Parte 1: F04 (Pedido omnichannel e KDS) e F06 (Pagamento, split e caixa)

Integrante 1. Este documento descreve só o que esta entrega acrescenta ao repositório.

## Requisitos do professor × esta entrega

| Requisito | Onde está |
|---|---|
| 2 funcionalidades de complexidade alta, completas | F04 e F06 (gravam dados, com regras de negócio) |
| Linguagem onipresente | `docs/dominio/linguagem-onipresente-pedido-pagamento.md` |
| Mapa da história do usuário | `docs/requisitos/mapa-historias-F04-F06.md` |
| Protótipos de alta fidelidade | `docs/prototipos/` (HTML e PNG) |
| CML (Context Mapper) | `docs/dominio/pedido-pagamento.cml` (não validado na ferramenta) |
| Cenários BDD + Cucumber | `aplicacao/src/test/resources/features/` (11 cenários) e `.../bdd/Passos.java` |
| DDD e arquitetura limpa | módulos `dominio-*` (Java puro), `aplicacao`, `infraestrutura`, `apresentacao-backend` |
| 4 ou mais padrões | **Strategy**, **Observer**, **Template Method**, **Decorator** e **Proxy** (ver abaixo) |
| Persistência objeto-relacional | `infraestrutura/.../persistence/pedido` e `.../pagamento` (JPA) |
| Apresentação web | telas **Vaadin** em `apresentacao-backend/.../view` e API REST com Swagger |
| IA | registrar a conversa em `docs/ia/` (modelo em `_modelo.md`) |

## Padrões de projeto da parte 1

| Padrão | Classes |
|---|---|
| Strategy | `EstrategiaDePagamento` com `PagamentoEmDinheiro`, `PagamentoComCartao`, `PagamentoComPontos` |
| Template Method | `EstrategiaDePagamentoBase` (`cobrar` e `estornar` são finais; as subclasses implementam `autorizar` e `desfazer`) |
| Decorator | `GatewayDeCartaoComRegistro` e `GatewayDeCartaoComNovaTentativa` embrulham `PortaDoGatewayDeCartao` |
| Proxy (cache) | `CardapioComCache` na frente de `PortaDeCardapio` |
| Observer | `PublicadorDeStatusDePedido`, `ObservadorDePedido`, `NotificadorDeStatus` |

## O que foi acrescentado (e só isso)

| Módulo | Novo / alterado |
|---|---|
| `dominio-compartilhado` (novo) | `Dinheiro`, identificadores tipados, `RegraDeNegocioException` |
| `dominio-pedido` (novo) | `Pedido`, `EstacaoDeProducao`, `RoteadorDeProducao`, `ReservaDeEstoque`, `PoliticaDeReserva` + repositórios (interfaces) |
| `dominio-pagamento` (novo) | `Pagamento`, `Transacao`, `Caixa`, `QuebraDeCaixa` + repositórios (interfaces) |
| `aplicacao` | serviços e portas de pedido, pagamento, caixa, checkout, cancelamento e consulta financeira; os cinco padrões; testes JUnit e BDD |
| `infraestrutura` | `persistence/pedido` e `persistence/pagamento`: entidades JPA separadas do domínio e adaptadores |
| `apresentacao-backend` | controllers REST (+ Swagger), **telas Vaadin**, tratador de erros, `ConfiguracaoDeServicos`, adaptadores simulados |
| poms | novos módulos; `vaadin-bom` (24.9.0) e `cucumber-bom` no `pai`; Vaadin no `apresentacao-backend`; a `aplicacao` **deixou de depender** da `infraestrutura` |

Nada do estoque, do cardápio nem do `InsumoController` foi alterado.

## Como rodar

1. `docker compose up -d` (PostgreSQL).
2. `mvn clean verify` com JDK 17.
3. `mvn -pl apresentacao-backend spring-boot:run`. Na primeira vez o Vaadin baixa o Node (precisa de internet).
4. Telas em `http://localhost:8080/` (`/pedido`, `/fila`, `/caixa`, `/financeiro`) e Swagger em `/swagger-ui.html`.

## Decisões que o grupo precisa confirmar

1. Cardápio, estoque e fidelidade são **simulados** em `apresentacao-backend/.../simulado`. Quando os colegas entregarem,
   basta implementar a porta correspondente e trocar o `@Bean`.
2. F04.4: o produto é roteado à estação pelo **tipo** (BAR/COZINHA) informado pelo cardápio, não por um cadastro
   produto-por-estação. O cadastro de estações existe só na API REST.
3. Não há login: as telas usam cliente, funcionário e gerente fixos (`UsuarioDeDemonstracao`). "Só o gerente aprova ou
   justifica" ainda não é garantido.
4. Justificativa de quebra: mínimo de 10 caracteres (suposição nossa).
5. As telas Vaadin ficam no módulo `apresentacao-backend`, junto da API REST, para usar a mesma configuração de serviços.
   Se o grupo preferir outro módulo ou outra tecnologia, as views são a única parte a mudar.

## O que foi verificado e o que não foi

- Verificado: compilação em Java 17 de domínio, aplicação, controllers, configuração e telas (contra stubs de Spring e de
  Vaadin escritos por mim) e **87 testes unitários** de domínio e aplicação passando.
- **Não executado**: `mvn verify`, a subida do Spring, o Hibernate/H2 (testes de persistência), os cenários Cucumber, o
  Vaadin real (as telas nunca foram abertas num navegador) e as chamadas HTTP. A versão `24.9.0` do Vaadin foi escolhida por
  existir e usar Java 17 / Spring Boot 3; confirme que ela resolve com o Spring Boot 3.5.7 ao rodar o `mvn`.
