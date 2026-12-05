# language: pt
Funcionalidade: Gestão de fornecedores (F16)
  Como gerente, quero manter o cadastro de fornecedores com CNPJ e contatos,
  para ter a quem comprar os insumos.

  Cenário: Cadastrar fornecedor com CNPJ válido (F16.1)
    Quando o gerente cadastra o fornecedor "Café do Sul" com CNPJ "11.222.333/0001-81" e o contato "Marta" "marta@cafedosul.com"
    Então o fornecedor "Café do Sul" deve estar ativo com CNPJ "11.222.333/0001-81"

  Cenário: Recusar CNPJ inválido (RN1)
    Quando o gerente cadastra o fornecedor "Laticínios Serra" com CNPJ "11.222.333/0001-82" e o contato "João" "joao@serra.com"
    Então a operação deve ser recusada com a mensagem "CNPJ invalido"

  Cenário: Recusar CNPJ já cadastrado (RN1)
    Dado que existe o fornecedor "Café do Sul" com CNPJ "11.222.333/0001-81"
    Quando o gerente cadastra o fornecedor "Outro Nome" com CNPJ "11222333000181" e o contato "Pedro" "pedro@outro.com"
    Então a operação deve ser recusada com a mensagem "ja existe fornecedor com o CNPJ 11.222.333/0001-81"

  Cenário: Exigir pelo menos um contato
    Quando o gerente cadastra o fornecedor "Sem Contato" com CNPJ "11.444.777/0001-61" sem contatos
    Então a operação deve ser recusada com a mensagem "fornecedor precisa de pelo menos um contato"

  Cenário: Editar os contatos (F16.2)
    Dado que existe o fornecedor "Café do Sul" com CNPJ "11.222.333/0001-81"
    Quando o gerente troca os contatos de "Café do Sul" pelo contato "Rita" "rita@cafedosul.com"
    Então o contato principal de "Café do Sul" deve ser "Rita"

  Esquema do Cenário: Buscar por nome ou CNPJ (F16.4)
    Dado que existe o fornecedor "Café do Sul" com CNPJ "11.222.333/0001-81"
    E que existe o fornecedor "Laticínios Serra" com CNPJ "11.444.777/0001-61"
    Quando o gerente busca fornecedores por "<termo>"
    Então deve encontrar apenas "<encontrado>"

    Exemplos:
      | termo      | encontrado       |
      | café       | Café do Sul      |
      | SERRA      | Laticínios Serra |
      | 11.444.777 | Laticínios Serra |

  Cenário: Fornecedor sem ordens de compra pode ser excluído
    Dado que existe o fornecedor "Café do Sul" com CNPJ "11.222.333/0001-81"
    Quando o gerente exclui o fornecedor "Café do Sul"
    Então o fornecedor "Café do Sul" não deve mais existir

  Cenário: Fornecedor com ordem de compra só pode ser inativado (RN2, F16.3)
    Dado que existe o fornecedor "Café do Sul" com CNPJ "11.222.333/0001-81"
    E que existe uma ordem de compra para "Café do Sul"
    Quando o gerente exclui o fornecedor "Café do Sul"
    Então a operação deve ser recusada com a mensagem "fornecedor com ordens de compra ou contas vinculadas so pode ser inativado"
    Quando o gerente inativa o fornecedor "Café do Sul"
    Então o fornecedor "Café do Sul" deve estar inativo
