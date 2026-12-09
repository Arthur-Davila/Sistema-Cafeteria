# Documentação do Sistema Cafeteria

Documentos agrupados por finalidade para facilitar a consulta e a manutenção.

- [Roteiro colaborativo de revisão do projeto](roteiro-revisao.md)
- [Guia simples do código e das funcionalidades](guia-do-codigo.md)

## Requisitos e rastreabilidade

- [F01 — Assinaturas](requisitos/f01-assinaturas.md)
- [F02 — Promoções](requisitos/f02-promocoes.md)
- [F04 — Pedido omnichannel](requisitos/F04-pedido-omnichannel.md)
- [F06 — Gateway de pagamento](requisitos/F06-gateway-pagamento.md)
- [Mapa de histórias F04/F06](requisitos/mapa-historias-F04-F06.md)
- [Análise F12/F15/F19](requisitos/analise-requisitos-f12-f15-f19.md)
- [Rastreabilidade F12/F15/F19](requisitos/rastreabilidade-f12-f15-f19.md)

## Entrega acadêmica

- [Roteiro de revisão colaborativa](roteiro-revisao.md)
- [Organização e funcionalidades](entrega/organizacao-e-funcionalidades.md)
- [Roteiro de apresentação em vídeo](entrega/roteiro-apresentacao.md)
- [Roteiro de apresentação em vídeo](entrega/roteiro-apresentacao.md)

## Arquitetura e material de apoio

- [Linguagem onipresente: pedido e pagamento](dominio/linguagem-onipresente-pedido-pagamento.md)
- [Protótipos](prototipos/README.md)
- [Relatório de validação em runtime](relatorios/runtime-validation-report.md)
- [Registros de uso de IA](ia/README.md)

## Estrutura do código

O repositório usa Maven multimódulo. `dominio-*` separa contextos do domínio; `aplicacao` contém os casos de uso; `infraestrutura` implementa persistência e integrações; `apresentacao-backend` expõe a API e serve o frontend; `frontend` guarda os arquivos da interface. `pai` centraliza configurações Maven compartilhadas. Esses diretórios são módulos de compilação, não cópias de documentação.
