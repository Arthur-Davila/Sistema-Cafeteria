# language: pt
Funcionalidade: Gestão de funcionários e acesso ao sistema (F14)
  Como gerente, quero cadastrar funcionários com matrícula, nome, perfil e senha,
  para dar acesso ao sistema à equipe e saber quem fez cada operação.

  Cenário: Cadastrar funcionário com dados válidos (F14.1)
    Quando o gerente cadastra o funcionário "F001" de nome "Ana Souza" com perfil "FUNCIONARIO" e senha "cafe2026!"
    Então o funcionário "F001" deve estar ativo com perfil "FUNCIONARIO"
    E a senha do funcionário "F001" não deve ficar guardada em texto puro

  Cenário: Não permitir matrícula repetida (RN1)
    Dado que existe o funcionário "F001" com perfil "FUNCIONARIO" e senha "cafe2026!"
    Quando o gerente cadastra o funcionário "F001" de nome "Bruno Lima" com perfil "GERENTE" e senha "outra-senha1"
    Então a operação deve ser recusada com a mensagem "ja existe funcionario com a matricula F001"

  Cenário: Exigir perfil de acesso (RN2)
    Quando o gerente cadastra o funcionário "F002" de nome "Caio Melo" sem perfil e com senha "cafe2026!"
    Então a operação deve ser recusada com a mensagem "perfil de acesso e obrigatorio"

  Cenário: Recusar senha curta (RN3)
    Quando o gerente cadastra o funcionário "F003" de nome "Duda Reis" com perfil "FUNCIONARIO" e senha "123"
    Então a operação deve ser recusada com a mensagem "senha deve ter pelo menos 8 caracteres"

  Esquema do Cenário: Entrar no sistema com matrícula e senha (F14.4)
    Dado que existe o funcionário "F001" com perfil "FUNCIONARIO" e senha "cafe2026!"
    Quando "<matricula>" tenta entrar com a senha "<senha>"
    Então o login deve ser <resultado>

    Exemplos:
      | matricula | senha      | resultado |
      | F001      | cafe2026!  | aceito    |
      | f001      | cafe2026!  | aceito    |
      | F001      | errada-123 | recusado  |
      | F999      | cafe2026!  | recusado  |

  Cenário: Funcionário inativado não consegue mais entrar (F14.3)
    Dado que existe o funcionário "F001" com perfil "FUNCIONARIO" e senha "cafe2026!"
    Quando o gerente inativa o funcionário "F001"
    E "F001" tenta entrar com a senha "cafe2026!"
    Então o login deve ser recusado

  Cenário: O sistema não pode ficar sem gerente ativo
    Dado que existe o funcionário "G001" com perfil "GERENTE" e senha "gerente-123"
    Quando o gerente inativa o funcionário "G001"
    Então a operação deve ser recusada com a mensagem "o sistema precisa de pelo menos um gerente ativo"

  Cenário: Alterar o perfil de acesso (F14.2)
    Dado que existe o funcionário "F001" com perfil "FUNCIONARIO" e senha "cafe2026!"
    Quando o gerente altera o perfil de "F001" para "GERENTE"
    Então o funcionário "F001" deve estar ativo com perfil "GERENTE"

  Cenário: Trocar a própria senha (F14.5)
    Dado que existe o funcionário "F001" com perfil "FUNCIONARIO" e senha "cafe2026!"
    Quando "F001" troca a senha "cafe2026!" pela senha "nova-senha-99"
    E "F001" tenta entrar com a senha "nova-senha-99"
    Então o login deve ser aceito
