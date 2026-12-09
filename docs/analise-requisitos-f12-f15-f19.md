# Revisão de F12, F15 e F19

## Estado da implementação

As três funcionalidades têm modelos, serviços e endpoints; F12, F15 e F19 também possuem cenários Cucumber no módulo `aplicacao`. Os steps foram ajustados para executar os serviços reais, usando implementações em memória das portas.

Esta cobertura comprova regras de domínio/aplicação, não a integração completa com PostgreSQL/JPA nem o comportamento visual no navegador. A matriz história–regra–código–cenário, incluindo o que continua parcial, está em [rastreabilidade-f12-f15-f19.md](rastreabilidade-f12-f15-f19.md).

## Ajustes feitos nesta revisão

- F12 RN3 agora consulta a quantidade de produtos **ativos** antes de excluir uma categoria, conforme o requisito.
- F19 RN1 agora verifica nome duplicado, ignorando diferenças entre maiúsculas/minúsculas, no cadastro e na edição.
- Os cenários de F12 exercitam RN1–RN5, incluindo congelamento de preço através de `PedidoServico`.
- Os cenários de F15 exercitam saldos inválidos, unidade obrigatória, duplicidade, edição/consulta de saldo, inativação e exclusão protegida.
- Os cenários de F19 exercitam torra obrigatória, nome único, atualização de notas, disponibilidade, proteção por estoque/assinatura ativa e busca por similares.
- A documentação antiga foi alinhada ao workspace: `cafeteria.cml` não está vazio e as features de F12/F15/F19 existem.

## Limitações ainda abertas

1. `GraoAssinatura` e os casos de uso do catálogo ainda pertencem ao módulo/contexto de assinatura. A separação de F19 em agregado próprio requer uma decisão do grupo e migração coordenada.
2. A história F19.1 menciona variedade e origem, atributos ainda ausentes no modelo.
3. Falta comprovar na interface integrada os fluxos de manutenção de produtos, fichas técnicas, insumos e catálogo de grãos.
4. Falta validar os CML com o parser Context Mapper e comparar o modelo com os módulos efetivamente entregues.
5. Os cenários BDD usam portas em memória; ainda é necessário um teste de integração HTTP/JPA para os fluxos selecionados para apresentação.

## Validação executada

Em 2026-12-09, `mvn clean test` terminou com `BUILD SUCCESS`: 240 execuções de teste no reactor completo, incluindo 71 cenários Cucumber executados uma vez. O smoke test HTTP retornou 200 para a página principal, login, `/api/insumos` e `/api/graos`; a navegação de estoque e abertura do formulário de insumo foram inspecionadas sem submissão. Ainda falta validar no browser os formulários e fluxos completos.
