# language: pt
Funcionalidade: Catálogo de Grãos de Café (F19)

  Cenário: Exigir torra (F19.1 e RN1)
    Quando o gerente tenta cadastrar um grão sem torra
    Então a operação deve ser recusada pela regra "torra"

  Cenário: Impedir cadastro com nome de grão duplicado (F19.1 e RN1)
    Dado que existe o grão "Catuaí" de torra "MEDIA", notas "chocolate" e estoque 10
    Quando o gerente tenta cadastrar outro grão chamado "catuaí"
    Então a operação deve ser recusada pela regra "RN1"

  Cenário: Atualizar notas sensoriais do grão (F19.2)
    Dado que existe o grão "Bourbon" de torra "MEDIA", notas "chocolate" e estoque 3
    Quando o gerente atualiza as notas do grão para "caramelo,floral"
    Então as notas sensoriais do grão devem ser atualizadas

  Cenário: Consultar apenas grãos ativos com estoque (F19.4)
    Dado que existe o grão "Mundo Novo" de torra "CLARA", notas "cítrico" e estoque 4
    Quando o sistema consulta os grãos disponíveis
    Então o grão deve aparecer entre os disponíveis

  Cenário: Inativar grão em uso e impedir exclusão física (F19.3 e RN2)
    Dado que existe o grão "Catuaí" de torra "MEDIA", notas "chocolate" e estoque 10
    Quando o gerente tenta excluir o grão com estoque
    Então a operação deve ser recusada pela regra "RN2"
    Quando o gerente inativa o grão
    Então o grão deve ficar inativo

  Cenário: Impedir exclusão de grão usado por assinatura ativa (F19.3 e RN2)
    Dado que existe o grão "Bourbon" de torra "MEDIA", notas "caramelo" e estoque 0
    E que o grão está vinculado a uma assinatura ativa
    Quando o gerente tenta excluir o grão com estoque
    Então a operação deve ser recusada pela regra "RN2"

  Cenário: Sugerir somente grão similar elegível (F19.5 e RN3)
    Dado que existe o grão "Catuaí" de torra "MEDIA", notas "chocolate" e estoque 0
    E que há um grão similar disponível com torra e nota em comum
    Quando o sistema busca grãos similares
    Então a lista de grãos similares deve conter somente o grão elegível
