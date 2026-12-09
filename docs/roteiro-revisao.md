# Roteiro de revisão do projeto

Este arquivo organiza uma revisão colaborativa, um arquivo por vez. Ele não autoriza excluir nem reescrever arquivos: cada mudança será feita depois que o responsável pelo projeto decidir o que manter, retirar, juntar ou corrigir.

## Como vamos revisar

Para cada arquivo:

1. Abrir o arquivo e resumir para que serve.
2. Listar o conteúdo atual e apontar repetições, informações desatualizadas, lacunas e links relacionados.
3. Propor uma ação: **manter**, **corrigir**, **juntar**, **mover** ou **retirar**.
4. Esperar a decisão do responsável antes de alterar ou excluir conteúdo.
5. Aplicar a decisão, conferir links e marcar o item como concluído.

## Ficha de decisão por arquivo

Copie esta ficha para a conversa do arquivo em revisão:

```text
Arquivo:
Para que serve:
O que contém hoje:
Problemas ou duplicações encontrados:
Arquivos relacionados:
Proposta:
Decisão: manter | corrigir | juntar | mover | retirar
Alterações autorizadas:
Status: aguardando decisão | aprovado | revisado
```

## Inventário e ordem de revisão

### 1. Orientação e execução

| Ordem | Arquivo | O que contém | Próximo passo |
|---|---|---|---|
| 1 | `README.md` | Visão geral, módulos, execução, testes e links principais. | Conferir se os comandos e links correspondem ao estado atual. |
| 2 | `docs/README.md` | Índice da documentação e resumo da arquitetura. | Conferir se lista todos os documentos que devem ser entregues. |
| 3 | `docs/relatorios/runtime-validation-report.md` | Resultados e limites da última validação de runtime. | Separar resultados históricos dos que precisam ser repetidos. |

### 2. Documentação de entrega — revisar primeiro

| Ordem | Arquivo | O que contém | Próximo passo |
|---|---|---|---|
| 4 | `docs/guia-do-codigo.md` | Explica em linguagem simples os módulos, o caminho de uma chamada, as funcionalidades e como começar a leitura. | Conferir cada caminho de classe e marcar o primeiro fluxo que vamos estudar. |
| 5 | `docs/entrega/organizacao-e-funcionalidades.md` | Escopo, execução, avaliação funcional, BDD, rastreabilidade e pendências acadêmicas. | Identificar pontos repetidos nos documentos de requisitos e nos relatórios. |
| 6 | `docs/entrega/roteiro-apresentacao.md` | Preparação, falas, telas, duração sugerida e limites para apresentação em vídeo. | Validar cada demonstração no sistema antes de tratar o roteiro como definitivo. |

### Arquivo para começar

Começaremos por `docs/guia-do-codigo.md`, que explica como a tela, a API, a aplicação, o domínio e o banco trabalham juntos. Depois vamos escolher uma funcionalidade e percorrer os arquivos dela na ordem do fluxo.

### 3. Requisitos e rastreabilidade

| Arquivo | O que contém | Próximo passo |
|---|---|---|
| `docs/requisitos/F04-pedido-omnichannel.md` | Regras e histórias de pedido omnichannel. | Comparar as regras com código e telas. |
| `docs/requisitos/F06-gateway-pagamento.md` | Regras e histórias de pagamento, split e caixa. | Separar o que é real, simulado e ainda não validado. |
| `docs/requisitos/mapa-historias-F04-F06.md` | Mapa de histórias das funcionalidades F04 e F06. | Conferir cobertura e referências aos cenários. |
| `docs/requisitos/f01-assinaturas.md` | Escopo documentado da funcionalidade de assinaturas. | Conferir regras implementadas e simulações. |
| `docs/requisitos/f02-promocoes.md` | Escopo documentado do motor de promoções. | Conferir regras implementadas e lacunas. |
| `docs/requisitos/analise-requisitos-f12-f15-f19.md` | Análise de cobertura das funcionalidades F12, F15 e F19. | Manter conclusões ligadas a evidências atuais. |
| `docs/requisitos/rastreabilidade-f12-f15-f19.md` | Relação entre histórias, regras, código, cenários e lacunas de F12, F15 e F19. | Validar caminhos e identificadores no código atual. |

### 4. Arquitetura, modelos e apoio

| Arquivo ou grupo | O que contém | Próximo passo |
|---|---|---|
| `docs/dominio/linguagem-onipresente-pedido-pagamento.md` | Vocabulário compartilhado de pedidos e pagamentos. | Conferir nomes com o domínio atual. |
| `cafeteria.cml` | Visão geral dos contextos do sistema. | Revisar limites e relações dos contextos. |
| `acesso-compras.cml` | Modelo detalhado de acesso, fornecedores e compras. | Conferir os nomes com o código atual. |
| `docs/dominio/pedido-pagamento.cml` | Modelo detalhado de pedido e pagamento. | Conferir os nomes com o código atual. |
| `docs/prototipos/README.md` e arquivos em `docs/prototipos/` | Índice e protótipos visuais HTML/CSS/imagens. | Decidir quais são referências e quais devem ficar destacados como protótipos. |
| `docs/ia/README.md` e `docs/ia/_modelo.md` | Instruções e modelo para registrar uso de IA. | Conferir se a equipe precisa preencher registros adicionais. |

### 5. Código e configuração — depois dos documentos

O projeto contém módulos Maven de domínio, aplicação, infraestrutura, backend e frontend. Vamos revisar código por módulo, sem tentar decidir remoções em lote:

1. `dominio-*`: entidades, regras e contratos de cada contexto.
2. `aplicacao`: casos de uso e portas.
3. `infraestrutura`: persistência e adaptadores.
4. `apresentacao-backend`: controllers, configuração e tratamento de erros.
5. `frontend`: telas, estilos, scripts e testes de navegador.
6. Raiz do projeto: POMs, Docker, Git e configuração de IDE.

Em cada módulo, primeiro levantamos arquivos e responsabilidades; depois revisamos cada arquivo com a ficha acima. Arquivos gerados, como `target/` e `node_modules/`, não entram na revisão do código-fonte.

## Progresso

- [ ] Inventário confirmado pelo responsável.
- [ ] Orientação e execução revisadas.
- [ ] Documentação de entrega revisada.
- [ ] Requisitos e rastreabilidade revisados.
- [ ] Arquitetura e modelos revisados.
- [ ] Código e configuração revisados por módulo.
