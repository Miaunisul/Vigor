# Plano de Testes — VIGOR

## 1. Objetivo

Definir a estratégia de testes do VIGOR — Sistema de Gestão de Academia, para verificar se as funcionalidades implementadas atendem aos requisitos funcionais, às regras de negócio e aos requisitos de qualidade estabelecidos para a A3 de Gestão e Qualidade de Software da UNISUL.

## 2. Escopo dos testes

Os testes contemplam as funcionalidades RF01 a RF10 previstas para a entrega. A existência da implementação não significa aprovação do caso. A situação de cada cenário deve refletir sua execução e as evidências específicas disponíveis. O CA13, registro de atividades por interface, está fora do escopo; os dados do histórico são disponibilizados por procedimento técnico documentado.

### 2.1. Cadastro de membros

- Cadastro com dados válidos.
- Validação de campos obrigatórios.
- Rejeição de CPF inválido.
- Rejeição de CPF duplicado.
- Verificação de persistência dos registros válidos.

### 2.2. Consulta de membros

- Listagem de membros cadastrados.
- Consulta sem resultados.
- Verificação da consistência das informações apresentadas.

### 2.3. Atualização e exclusão

- Atualização de dados válidos.
- Rejeição de alterações inválidas.
- Verificação da integridade dos registros relacionados durante a exclusão.

### 2.4. Treinos

- Cadastro de treinos válidos e associação a membro existente.
- Consulta de treinos, conferindo tipo, descrição, duração, data de início e membro associado (CT10).
- Rejeição de associação a membro inexistente.

### 2.5. Pagamentos

- Registro de pagamentos recebidos, com atribuição automática de `PAGO` pela aplicação.
- Validação de membro, valor e data.
- Verificação de que o status enviado pelo cliente não substitui o valor definido pela aplicação.
- Rejeição de status inválido na validação interna do registro.
- Persistência e leitura dos dados no PostgreSQL.
- Listagem geral ordenada por data decrescente e identificador decrescente no desempate.
- Consulta por membro, sem apresentar pagamentos de outros membros.
- Mensagens para conjuntos sem pagamentos e referências inválidas.
- Persistência dos pagamentos após reinício da aplicação.

### 2.6. Histórico de atividades

- Consulta do histórico de atividades.
- Preparação técnica de dados de atividades válidos e vinculados a membro e funcionário existentes.

### 2.7. Funcionários

- Preparação técnica de funcionários previamente cadastrados, com login único e senha protegida por hash.
- Teste de login com credenciais válidas.
- Rejeição de credenciais inválidas.
- Verificação do armazenamento da senha por hash apropriado.

### 2.8. Requisitos não funcionais

- Verificação da restrição de acesso e do armazenamento de senhas por hash (RNF01).
- Registro do ambiente, volume de dados e tempos observados nas consultas, sem presumir limite numérico (RNF02).
- Avaliação de usabilidade dos fluxos principais (RNF03).
- Verificação de persistência, validações e integridade dos relacionamentos (RNF04).
- Revisão da separação de responsabilidades e registro da análise estática e do quality gate adotado (RNF05).
- Verificação da execução Maven e na integração contínua e do relatório JaCoCo, incluindo o limite configurado de 75% de cobertura de instruções (RNF06).

## 3. Casos de teste funcionais

Os casos descrevem procedimentos e resultados esperados. A situação de cada caso deve distinguir execução integral, verificação parcial e planejamento. Testes automatizados de componentes e verificações manuais podem cobrir partes diferentes de um mesmo caso. Uma execução global bem-sucedida não aprova automaticamente todos os cenários. Os dados devem ser fictícios, e cada condição inválida deve ser verificada separadamente.

As referências E02 e E03 correspondem ao [relatório E02](relatorio-e02.md) e ao [relatório E03](relatorio-e03.md). Os identificadores EV pertencem ao [histórico de evidências](evidencias.md). Os resultados permanecem associados às versões e aos ambientes em que foram obtidos.

### CT01 — Cadastro válido e dados automáticos

- **Status:** Percurso verificado na E02, com cadastro válido, geração de ID/data e consulta do membro, conforme E02-UI02 e testes relacionados no relatório.
- **RF/CA:** RF02; CA01, CA24.
- **Pré-condições:** Funcionário autenticado; CPF válido ainda não cadastrado; dados obrigatórios disponíveis.
- **Passos:** Abrir o cadastro, informar nome, CPF, telefone e endereço válidos, solicitar o cadastro e consultar o membro criado.
- **Resultado esperado:** O membro é salvo e confirmado, recebe ID único e data de cadastro automaticamente, e os dados são apresentados na consulta.

### CT02 — Campos obrigatórios do membro

- **Status:** Parcialmente verificado nos testes relacionados na E02. Nem todas as combinações de campos ausentes, vazios e somente com espaços foram comprovadas.
- **RF/CA:** RF02; CA02.
- **Pré-condições:** Funcionário autenticado; dados válidos, exceto o campo sob avaliação.
- **Passos:** Repetir o cadastro deixando, em execuções separadas, cada campo (nome, CPF, telefone e endereço) ausente, vazio e composto apenas por espaços.
- **Resultado esperado:** Cada tentativa informa o dado a corrigir e não persiste o membro.

### CT03 — CPF inválido

- **Status:** Parcialmente verificado nos testes de CPF relacionados na E02 e no percurso E02-UI02. A cobertura deve ser interpretada por variante e camada, sem inferir execução integral pela contagem global.
- **RF/CA:** RF02; CA03, CA26.
- **Pré-condições:** Funcionário autenticado; demais dados do membro válidos.
- **Passos:** Com os demais dados válidos, solicitar um cadastro separado para cada entrada inválida da seção 9.1. Conferir a indicação de erro no CPF e verificar que nenhum membro foi criado em cada tentativa.
- **Resultado esperado:** O sistema rejeita cada CPF inválido, informa que o campo precisa ser corrigido e não grava o membro.

### CT04 — CPF duplicado e normalizado

- **Status:** Parcialmente verificado nos testes de normalização e duplicidade relacionados na E02. A execução integral de todas as variantes e bases independentes deve respeitar as evidências específicas.
- **RF/CA:** RF02; CA04, CA26.
- **Pré-condições:** Funcionário autenticado; existe membro cadastrado com CPF válido.
- **Passos:** 1. Com `52998224725` já cadastrado, tentar cadastrar outro membro com `52998224725` e, separadamente, com `529.982.247-25`. Conferir os registros após cada tentativa. 2. Para os cenários positivos da seção 9.1, usar bases de teste independentes nas quais esse CPF ainda não exista. Cadastrar uma vez com a forma sem pontuação e, na outra base, com a forma pontuada. Conferir o CPF gravado.
- **Resultado esperado:** As tentativas duplicadas informam que o CPF já está cadastrado, não criam outro membro e preservam o registro original. Em cada cenário positivo, o cadastro é aceito e o valor gravado é `52998224725`.

### CT05 — Consulta de membros cadastrados

- **Status:** Consulta e detalhes conferidos na E02, conforme E02-UI03 e testes automatizados relacionados no relatório.
- **RF/CA:** RF03; CA05.
- **Pré-condições:** Funcionário autenticado; existem membros cadastrados com dados conhecidos.
- **Passos:** Acessar a listagem e conferir os registros retornados.
- **Resultado esperado:** A listagem apresenta os registros existentes com suas informações cadastrais correspondentes.

### CT06 — Consulta de membros sem resultados

- **Status:** Parcialmente verificado por testes de estado vazio relacionados na E02. A avaliação visual com base inteira sem membros e sessão autenticada não foi executada nessa revisão.
- **RF/CA:** RF03; CA06.
- **Pré-condições:** Funcionário autenticado; não existem membros cadastrados no conjunto consultado.
- **Passos:** Acessar a listagem de membros.
- **Resultado esperado:** O sistema informa que não existem membros cadastrados.

### CT07 — Atualização válida, CPF próprio e rejeição de dados inválidos

- **Status:** Parcialmente verificado nos testes de atualização/CPF e em E02-UI03. Atualização válida, manutenção do CPF próprio e preservação de ID/data foram conferidas; nem todas as combinações de entradas inválidas estão comprovadas.
- **RF/CA:** RF04; CA07, CA17, CA18, CA24, CA26. **Regras:** RN01, RN02, RN03, RN04 e RN05.
- **Pré-condições:** Funcionário autenticado; existem pelo menos dois membros cadastrados, cada um com CPF válido diferente. O membro-alvo e o segundo membro são identificados para os cenários; há também um CPF válido ainda não utilizado por nenhum cadastro.
- **Passos:** 1. Atualizar o membro-alvo com dados válidos e um novo CPF válido e inédito, ainda não utilizado por qualquer outro membro; consultar o registro. 2. Em execução separada, manter o CPF próprio do membro-alvo e atualizar os demais dados válidos. 3. Em execuções separadas, repetir para atualização as variações de campo ausente, vazio e composto apenas por espaços descritas no CT02, para cada campo obrigatório (nome, CPF, telefone e endereço). 4. Em execuções separadas, repetir para atualização os casos de CPF inválido do CT03, incluindo quantidade incorreta de dígitos, dígitos verificadores incorretos e sequência de dígitos iguais; considerar CPF com e sem pontuação. 5. Tentar atualizar o membro-alvo com o CPF válido pertencente ao segundo membro, incluindo representação com pontuação diferente para verificar a comparação normalizada. Consultar o membro-alvo após cada tentativa.
- **Resultado esperado:** A atualização com CPF válido inédito é aceita; manter o CPF próprio também é permitido, sem falsa duplicidade. Campos obrigatórios inválidos e CPFs inválidos, inclusive com dígitos verificadores incorretos, são rejeitados. O CPF de outro membro é rejeitado mesmo quando informado com formatação diferente. Cada tentativa rejeitada informa o problema e preserva os dados anteriores. ID e data de cadastro permanecem inalterados.

### CT08 — Exclusão de membro sem vínculos e bloqueio por vínculos

- **Status:** Parcialmente verificado na E02. Testes automatizados exercitam exclusão sem vínculos e bloqueio pelos vínculos existentes; a revisão complementa bloqueio por pagamento pelo HTTP e por treino em E02-UI09.
- **RF/CA:** RF05; CA08, CA19.
- **Pré-condições:** Funcionário autenticado; existe um membro sem vínculos e membros de teste com treino, pagamento ou atividade vinculados (um tipo de vínculo por cenário).
- **Passos:** 1. Excluir o membro sem vínculos e consultar a listagem. 2. Para cada tipo de vínculo, solicitar separadamente a exclusão do membro correspondente e consultar o membro e seus registros.
- **Resultado esperado:** O membro sem vínculos é excluído e a operação é confirmada. Cada exclusão com vínculo é bloqueada, o motivo é informado e o membro e os registros vinculados são preservados.

### CT09 — Cadastro de treino válido e rejeição de dados inválidos

- **Status:** Parcialmente verificado nos testes de treinos relacionados na E02 e no cadastro E02-UI04. Preservar os limites das variantes e camadas registradas.
- **RF/CA:** RF06; CA09, CA10, CA21.
- **Pré-condições:** Funcionário autenticado; existe membro válido; também há referência que não corresponde a membro cadastrado para o cenário inválido.
- **Passos:** Cadastrar treino válido. Em execuções separadas, tentar gravar sem cada dado obrigatório preenchido pelo usuário (membro, tipo, descrição, duração e data de início); o ID não é informado pelo usuário, pois é gerado automaticamente. Testar também tipo/descrição vazios ou só com espaços, duração ausente, não inteira, zero ou negativa, data ausente/inválida e membro inexistente. Nos casos em que a validação da interface prevê bloquear o envio, verificar esse bloqueio; para os demais casos, exercitar a rejeição na validação do servidor pelo mecanismo de teste disponível.
- **Resultado esperado:** O treino válido é associado ao membro e recebe ID único automaticamente. Entradas inválidas são bloqueadas pela interface quando esse comportamento estiver previsto; em todos os casos, devem ser rejeitadas e não persistidas, com indicação dos dados que precisam ser corrigidos.

### CT10 — Consulta de treinos por membro

- **Status:** Parcialmente verificado em E02-UI04, M09, EV25 e EV29. A execução PostgreSQL registrada em EV29 complementa a pendência histórica de EV25. A tela de detalhes do treino não foi aberta na avaliação visual E02.
- **RF/CA:** RF07; CA20.
- **Pré-condições:** Funcionário autenticado; existe um membro com um treino previamente cadastrado (por CT09 ou preparação de dados), e os valores armazenados de tipo, descrição, duração em minutos, data de início e membro associado são conhecidos para comparação. Para verificar a consulta sem resultados, existe também outro membro sem treinos.
- **Passos:** Selecionar um membro com treino e comparar cada detalhe apresentado com os valores armazenados: tipo, descrição, duração, data de início e membro associado. Repetir para outro membro com treinos e conferir que nenhum registro do primeiro aparece. Em execução separada, consultar um membro sem treinos. Confirmar que busca e paginação mantêm o membro selecionado.
- **Resultado esperado:** A consulta apresenta somente os treinos associados ao membro consultado, e tipo, descrição, duração, data de início e membro de cada treino apresentado correspondem aos valores efetivamente armazenados. Para o membro sem treinos, o sistema informa que não há treinos cadastrados.

### CT11 — Registro de pagamento válido

- **Status:** Parcialmente verificado em EV21–EV24 e na E02. O fluxo HTTP autenticado, o registro válido e a atribuição de PAGO apesar de status enviado pelo cliente foram exercitados. Preservar os limites das demais variantes previstas.
- **RF/CA:** RF08; CA11.
- **Regras:** RN10, RN11, RN12 e RN13.
- **Pré-condições:** Membro existente; valor positivo com no máximo 10 dígitos inteiros e duas casas decimais; data válida. Para a verificação completa pela interface, funcionário autenticado.
- **Passos:** Registrar o pagamento informando membro, valor e data, sem enviar status. Conferir a confirmação e consultar o registro armazenado, comparando membro, valor, data, identificador e status. Em teste separado do controller, enviar um status diferente e verificar que ele não substitui a atribuição automática.
- **Resultado esperado:** O pagamento recebe ID único e status `PAGO`, mantém os dados válidos informados e a operação é confirmada. A ausência do status na solicitação é aceita. Um status enviado pelo cliente não altera o valor definido pela aplicação.
- **Limite:** A leitura após gravação não comprova persistência após reinício; essa verificação pertence ao CT21.

### CT12 — Rejeição de pagamento inválido ou sem membro existente

- **Status:** Parcialmente verificado em EV23 e na E02. Os testes HTTP integrados complementaram oito variantes inválidas de valor/data e cenários de referência de membro. A execução integral de todas as variantes pela interface não está declarada.
- **RF/CA:** RF08; CA12, CA27.
- **Regras:** RN10, RN11, RN12, RN13 e RN21.
- **Pré-condições:** Demais dados válidos para cada tentativa; membro existente para os cenários de valor e data.
- **Passos:** Em execuções separadas, tentar registrar sem membro, com membro inexistente, valor ausente, não numérico, zero, negativo, com mais de 10 dígitos inteiros ou mais de duas casas decimais e data ausente ou inválida. Exercitar a validação do servidor mesmo quando o navegador impedir o envio. Separadamente, testar diretamente a validação interna de um registro com status nulo, vazio ou diferente de `PAGO`.
- **Resultado esperado:** Cada entrada inválida é rejeitada sem persistência. No fluxo web, os erros identificam os dados a corrigir e preservam os dados válidos do formulário. Na validação interna, status inválido impede a persistência.
- **Distinção:** Não enviar status no formulário é permitido, pois a aplicação o preenche. Enviar status pelo cliente não deve substituir `PAGO`, conforme CT11.

### CT13 — Consulta do histórico com atividades

- **Status:** Parcialmente verificado nos testes de histórico, em E02-UI06, M09, EV25 e EV29. A execução PostgreSQL registrada em EV29 complementa a pendência histórica de EV25; preservar os limites das verificações individuais do CT.
- **RF/CA:** RF09; CA14. **Regras:** RN14, RN15, RN16 e RN17.
- **Pré-condições:** Funcionário autenticado; dados de atividades e cadastros de membros e funcionários disponibilizados por procedimentos técnicos documentados; atividades associadas a membros distintos.
- **Passos:** 1. Conferir cada registro de atividade disponibilizado: verificar identificador presente e único; presença do membro, atividade, data, tempo de execução e funcionário responsável; nome da atividade não vazio nem composto apenas por espaços; data válida; tempo de execução inteiro positivo em minutos. 2. Conferir que as referências de cada atividade correspondem a membro e funcionário existentes nos dados disponibilizados, sem pressupor nome físico de atributo ou coluna. 3. Consultar o histórico de cada membro selecionado e comparar os resultados com os registros armazenados, incluindo atividade, data e tempo de execução.
- **Resultado esperado:** Cada atividade possui identificador único e todos os dados obrigatórios; atividade e data respeitam as regras; o tempo é inteiro positivo em minutos; cada referência corresponde a membro e funcionário existentes. A consulta apresenta somente as atividades do membro selecionado e seus dados apresentados correspondem aos valores armazenados.

### CT14 — Consulta do histórico sem atividades

- **Status:** Ausência de atividades e isolamento entre membros verificados em E02-UI07, com complementação dos testes de histórico e da execução PostgreSQL registrada em EV29.
- **RF/CA:** RF09; CA22.
- **Pré-condições:** Funcionário autenticado; existe membro sem atividades carregadas.
- **Passos:** Consultar o histórico desse membro.
- **Resultado esperado:** O sistema informa a ausência de atividades para o membro consultado.

### CT22 — Seleção e validação da referência de membro em treinos e histórico

- **Status:** Verificações focadas de controller, serviço e renderização registradas em M09/EV25, complementadas pela execução PostgreSQL de EV29. A pendência histórica de execução por ausência de `DB_PASSWORD` não representa a situação posterior registrada em EV29.
- **RF/CA:** RF07, RF09; CA30.
- **Pré-condições:** Existem dois membros distintos, registros de treino e de histórico associados a pelo menos um deles e um membro sem registros. Para a verificação no banco, usar PostgreSQL real.
- **Passos:** Para cada consulta, enviar a referência ausente, em formato inválido, zero ou negativa e positiva sem membro correspondente. Confirmar a mensagem específica, a preservação dos filtros e que nenhum registro é apresentado. Depois consultar cada membro existente com registros e o membro existente sem registros, comparando os IDs e associações com o banco.
- **Resultado esperado:** Ausência de seleção, formato inválido, membro inexistente, membro existente sem registros e membro existente com registros são estados distintos. Só a consulta de membro existente executa a busca; ela retorna exclusivamente registros associados ao membro selecionado.
- **Testes relacionados:** `TreinoControllerTest`, `TreinoTemplateRenderingTest`, `TreinoServiceTest`, `TreinoPostgresIntegrationTest`, `AtividadeTemplateRenderingTest`, `HistoricoAtividadeServiceTest` e `HistoricoAtividadePostgresIntegrationTest`.

### CT15 — Login válido e proteção por hash da senha

- **Status:** Parcialmente verificado na E02. Testes de dados obrigatórios, BCrypt, login normalizado/único e autenticação foram registrados; E02-UI01 confirma o login válido. A aprovação integral depende da comprovação de todos os passos administrativos e de conferência dos dados previstos neste CT.
- **RF/CA:** RF01; CA15. **Regras:** RN18, RN19 e RN20. **RNF:** RNF01.
- **Pré-condições:** Ambiente de teste isolado; disponíveis valores fictícios para preparar um funcionário e uma senha de teste. O mecanismo de codificação e verificação de senhas deve estar implementado para executar as verificações de hash.
- **Passos:** 1. Preparar tecnicamente um funcionário de teste com identificador, nome, cargo, login e uma senha fictícia, sem criar uma tela de cadastro. 2. Conferir nos funcionários disponibilizados que os identificadores são únicos e que nome, cargo e login estão preenchidos e não contêm somente espaços; comparar a quantidade de funcionários com a quantidade de logins distintos após normalização equivalente a `lower(btrim(login))`, conforme o índice único do banco. 3. Em ambiente controlado, consultar o valor armazenado no campo de senha do funcionário de teste, sem registrar o valor nem credenciais nas evidências. 4. Verificar que o valor armazenado não é igual à senha original e que seu formato corresponde a um hash produzido pelo mecanismo de codificação de senhas adotado pelo projeto. 5. Usar o mecanismo de verificação correspondente para confirmar que a senha original corresponde ao valor armazenado; não tentar reverter ou decodificar o hash. 6. Autenticar com a senha original e acessar uma funcionalidade interna.
- **Resultado esperado:** Dados obrigatórios do funcionário estão presentes, os identificadores e logins são únicos, o valor armazenado difere da senha original e corresponde ao formato e à verificação do mecanismo de hash adotado. A autenticação com a senha original permite o acesso interno. Nenhuma senha ou valor armazenado é exposto nas evidências.
- **Situação da implementação:** A aplicação possui entidade e repositório de funcionários, BCrypt e autenticação web. A E02 registra testes de hash, credenciais, sessão, logout e proteção das rotas, incluindo integração HTTP real. Essas evidências complementam a identificação realizada na D04, mas não substituem a comprovação de todos os passos administrativos previstos neste CT.

### CT16 — Login inválido e acesso sem autenticação

- **Status:** Cenários de usuário inexistente, senha incorreta e acesso sem autenticação verificados na E02, incluindo testes HTTP integrados e percursos E02-UI01/10.
- **RF/CA:** RF01; CA16, CA23. **RNF:** RNF01.
- **Pré-condições:** Funcionário de teste previamente disponibilizado; sessão não autenticada para o acesso direto.
- **Passos:** 1. Tentar login com usuário inexistente. 2. Em outra tentativa, usar login existente com senha incorreta. 3. Sem possuir sessão autenticada, tentar acessar diretamente uma rota ou funcionalidade interna protegida.
- **Resultado esperado:** As tentativas de login são negadas com mensagem apropriada, sem expor informação sensível. O acesso direto é negado, a funcionalidade protegida não pode ser visualizada nem utilizada e o sistema solicita autenticação.

### CT17 — Persistência de membros após reinício da aplicação

- **Status:** Verificado para o membro identificado em E02-UI08. A aplicação foi encerrada e reiniciada, com nova autenticação e conferência dos dados do membro criado e atualizado. O resultado não se estende automaticamente às demais entidades.
- **RF/CA:** RF02, RF04; CA25. **RNF:** RNF04.
- **Pré-condições:** PostgreSQL de testes configurado; funcionário autenticado; dados fictícios disponíveis.
- **Passos:** Cadastrar um membro com dados válidos e registrar os valores apresentados, incluindo ID e data de cadastro. Atualizar validamente esse membro e registrar os valores atualizados. Encerrar e reiniciar efetivamente a aplicação mantendo o banco; autenticar novamente, consultar o membro e comparar ID, data de cadastro, nome, CPF, telefone e endereço com os valores registrados antes do reinício.
- **Resultado esperado:** Os dados do membro criado e atualizado, incluindo ID e data de cadastro, permanecem disponíveis e correspondem aos valores anteriores ao reinício. Este CT verifica persistência após reinício somente para cadastro e atualização de membros; não verifica persistência após reinício de treinos, pagamentos, atividades ou funcionários.

### CT18 — Listagem geral de pagamentos

- **Status:** Parcialmente verificado em EV23/EV24 e na E02. E02-UI05 complementa a listagem no fluxo autenticado; testes de pagamentos verificam ordenação e apresentação. A aprovação integral depende das variantes previstas neste CT.
- **RF/CA:** RF10; CA31.
- **Pré-condições:** Pagamentos de membros distintos, com datas diferentes e pelo menos dois registros com a mesma data.
- **Passos:** Abrir a listagem sem selecionar membro. Comparar membro, valor, data e status com os registros armazenados. Conferir a ordem por data decrescente e identificador decrescente no desempate.
- **Resultado esperado:** Todos os pagamentos do conjunto de teste são apresentados com seus dados corretos e na ordem definida. Valores são apresentados em reais, datas em DD/MM/AAAA e status como Pago.

### CT19 — Consulta de pagamentos por membro e conjuntos vazios

- **Status:** Parcialmente verificado em EV23/EV24 e E02-UI05. A revisão registra consulta autenticada, ausência de pagamentos, preservação da seleção e ação de limpar, que restaurou a listagem geral. Preservar os limites dos demais conjuntos previstos.
- **RF/CA:** RF10; CA32, CA33.
- **Pré-condições:** Dois membros com pagamentos e um terceiro sem pagamentos. Para o cenário geral vazio, usar um conjunto de teste isolado sem pagamentos.
- **Passos:** Consultar separadamente os dois membros com pagamentos e comparar os resultados. Consultar o membro sem pagamentos. Limpar a seleção e conferir o retorno à listagem geral. Em cenário independente, abrir a listagem geral sem pagamentos.
- **Resultado esperado:** A consulta apresenta somente pagamentos do membro selecionado e preserva a seleção. Os cenários vazios apresentam mensagem correspondente. Limpar a seleção restaura a listagem geral.

### CT20 — Referência inválida na consulta de pagamentos

- **Status:** Parcialmente verificado em EV23 e nos testes HTTP integrados da E02. A revisão complementa referências malformadas e membro inexistente no fluxo autenticado; a cobertura deve ser conferida por variante.
- **RF/CA:** RF10; CA34.
- **Pré-condições:** Existirem pagamentos no ambiente para verificar que não são apresentados indevidamente.
- **Passos:** Consultar com referência não numérica, zero, negativa, acima do limite de `Long` e com identificador inexistente, em tentativas separadas. Como controle, consultar sem informar membro.
- **Resultado esperado:** Referências inválidas produzem mensagem de erro sem apresentar pagamentos. A consulta sem membro retorna a listagem geral.

### CT21 — Persistência de pagamento após reinício

- **Status:** Verificado para o pagamento identificado em E02-UI08, complementando EV24. Houve encerramento e reinício real da aplicação, nova autenticação e comparação dos dados armazenados, incluindo ID, valor, data e status, com consulta do pagamento associado ao membro.
- **RF/CA:** RF08, RF10; CA25.
- **RNF:** RNF04.
- **Pré-condições:** PostgreSQL configurado; pagamento válido registrado; identificação e dados do registro anotados.
- **Passos:** Registrar membro, ID do pagamento, valor, data e status. Encerrar e reiniciar efetivamente a aplicação, mantendo o banco. Autenticar, consultar os pagamentos e comparar os dados com os valores anteriores ao reinício.
- **Resultado esperado:** O mesmo pagamento permanece disponível, com ID, vínculo, valor, data e status preservados.
- **Limite:** Este caso não verifica persistência após reinício das demais entidades.

### CT23 — Carga técnica válida do histórico

- **Status:** Executado com sucesso pelos testes de integração com PostgreSQL — EV27.
- **RF/CA:** RF09, como preparação dos dados; CA28. **RN:** RN14, RN15, RN16.
- **Pré-condições:** PostgreSQL configurado; membro e funcionário existentes, criados no próprio teste, sem IDs fixos; uma atividade válida previamente registrada.
- **Passos:** 1. Incluir pelo procedimento técnico de carga uma atividade com membro e funcionário existentes, nome preenchido, data válida e tempo inteiro positivo. 2. Contar os registros de `historico_atividades` antes e depois da inclusão. 3. Ler o registro gravado no PostgreSQL e conferir ID, membro, funcionário, nome, data e tempo. 4. Consultar o histórico do membro e localizar a atividade.
- **Resultado esperado:** A atividade é persistida com identificador gerado automaticamente, vínculos corretos com o membro e o funcionário responsável e os dados informados. A atividade aparece na consulta do histórico do membro correspondente.
- **Testes:** `CargaHistoricoAtividadePostgresIntegrationTest`: `cargaValidaPersisteAtividadeComIdGeradoEVinculosCorretos` e `cargaValidaFicaDisponivelNoHistoricoDoMembro`.
- **Limite:** A execução válida pelo runner do perfil `carga-historico` não foi registrada no banco local, que não possuía membros nem funcionários. Procedimento descrito em [carga-tecnica-historico.md](../architecture/database/carga-tecnica-historico.md).

### CT24 — Rejeição de dados inválidos na carga técnica do histórico

- **Status:** Executado com sucesso pelos testes de integração com PostgreSQL — EV27; execução do procedimento com membro inexistente registrada em EV28.
- **RF/CA:** RF09, como preparação dos dados; CA29. **RN:** RN14, RN15, RN16, RN21. **RNF:** RNF04.
- **Pré-condições:** As mesmas do CT23, incluindo uma atividade válida existente.
- **Passos:** Em tentativas separadas, mantendo os demais campos válidos, incluir pelo procedimento técnico de carga uma atividade:
  1. sem membro;
  2. com membro inexistente;
  3. sem funcionário responsável;
  4. com funcionário inexistente;
  5. sem nome;
  6. com nome vazio;
  7. com nome somente com espaços;
  8. sem data;
  9. com data inválida;
  10. sem tempo de execução;
  11. com tempo não inteiro;
  12. com tempo igual a zero;
  13. com tempo negativo.

  Antes e depois de cada tentativa, contar os registros e ler a atividade válida existente.

- **Resultado esperado:** Cada tentativa é rejeitada com mensagem que identifica o problema. Nenhum registro é incluído, e a atividade válida existente permanece inalterada.
- **Testes:** `CargaHistoricoAtividadePostgresIntegrationTest`, um teste por condição, de `rejeitaCargaSemMembro` a `rejeitaCargaComTempoNegativo`. A conversão de datas e tempos inválidos também é verificada em `CargaHistoricoAtividadeServiceTest`.

## 4. Verificações de requisitos não funcionais

As verificações abaixo complementam os CT funcionais, sem receber identificadores CT na matriz. A situação individual distingue verificações executadas, cobertura parcial e pendências. Os resultados estão relacionados em `docs/testing/evidencias.md` e nos relatórios específicos.

| ID | Requisito | Procedimento e resultado esperado | Status |
|---|---|---|---|
| VN01 | RNF01 | Usar CT15 e CT16 para verificar autenticação, bloqueio de acesso e senha armazenada por hash apropriado; não expor credenciais nas evidências. | Verificado nos cenários registrados na E02: BCrypt, credenciais, sessão, logout e proteção das rotas. Não equivale a uma auditoria completa de segurança. |
| VN02 | RNF02 | Registrar ambiente, volume de dados, tempos observados nas consultas e ocorrência de travamentos/timeouts, sem presumir limite numérico. | Medições executadas nos volumes e condições da E03. Avaliação sem concorrência. Ver [relatório](relatorio-e03.md). |
| VN03 | RNF03 | Avaliar fluxos principais quanto a campos identificados, obrigatoriedade, clareza das mensagens e navegação; registrar dificuldades. | Parcialmente verificado nos percursos da E02. Navegação completa por teclado, leitor de tela, diferentes navegadores e janela reduzida não foram integralmente avaliados. |
| VN04 | RNF04 | Verificar rejeição de dados inválidos e integridade pelos CT funcionais. CT11 verifica a gravação de pagamento; CT17 verifica membros após reinício; CT21 verifica pagamentos após reinício. Não estender esses resultados às demais entidades. | Parcialmente verificado. E02-UI08 registra reinício real e comparação de membro e pagamento; EV27/EV28 registram verificações da carga técnica do histórico. |
| VN05 | RNF05 | Revisar separação de apresentação, regras de negócio e persistência; registrar análise estática e resultado do quality gate adotado. | Revisão e PMD executados na E03. Uma correção verificada e 30 avisos restantes registrados. Os avisos não constituem um gate bloqueante por quantidade. Ver [relatório](relatorio-e03.md). |
| VN06 | RNF06 | Executar Maven verify, conferir testes executados e ignorados, relatório JaCoCo e limite mínimo de 75% de instruções. Conferir separadamente a execução na CI. | E03 e CI #115: 327 testes aprovados e limite JaCoCo aprovado. CI #119 na main: 327 testes, zero falhas/erros/ignorados e limite JaCoCo aprovado. Resultados vinculados às respectivas versões. |

Referências: [relatório E02](relatorio-e02.md), [relatório E03](relatorio-e03.md) e [evidências](evidencias.md).

## 5. Cobertura e rastreabilidade

| Requisito / critério | Caso relacionado |
|---|---|
| RF02: CA01, CA02, CA03, CA04, CA24, CA26 | CT01, CT02, CT03, CT04 |
| RF03: CA05, CA06 | CT05, CT06 |
| RF04: CA07, CA17, CA18, CA24, CA26 | CT07 — verifica a atualização de membros e reutiliza variações de entrada dos CT02–CT04, que tratam do cadastro. |
| RF05: CA08, CA19 | CT08 |
| RF06: CA09, CA10, CA21 | CT09 |
| RF07: CA20, CA30 | CT10, CT22 |
| RF08: CA11, CA12, CA27 | CT11, CT12 |
| RF09: CA14, CA22, CA30 | CT13, CT14, CT22 |
| RF01: CA15, CA16, CA23 | CT15, CT16 |
| RNF01 a RNF06 | VN01 a VN06; CT15, CT16, CT17 e CT21 complementam conforme indicado |
| RF10: CA31, CA32, CA33, CA34 | CT18, CT19, CT20 |
| RF02, RF04 e RNF04 / CA25: membros após reinício | CT17 |
| RF08, RF10 e RNF04 / CA25: pagamentos após reinício | CT21 |
| RF09 / CA28, CA29: preparação técnica do histórico | CT23, CT24 |
| RF07 e RF09 / CA30: seleção ausente ou referência inválida na consulta | CT22 |

O CA13 permanece fora do escopo de registro pela interface. Os identificadores CT01 a CT24 estão definidos neste plano. CT13 e CT14 tratam das consultas do histórico; CT22 cobre o CA30 e CT23/CT24 cobrem a carga técnica dos CA28/CA29, executada conforme EV27/EV28. A situação de cada CT deve seguir seus registros de execução e limitações.

Na task L03, os casos específicos dos CA28 e CA29 foram definidos como CT23 e CT24 e executados conforme EV27 e EV28. O CT22 da M09 cobre o CA30, com complementação da execução PostgreSQL registrada em EV29.

## 6. Tipos de teste

### 6.1. Testes unitários

Verificar componentes e regras de negócio isoladamente, incluindo validações, CPF, prevenção de duplicidade e operações de cadastro.

### 6.2. Testes de integração

Verificar a comunicação entre os componentes da aplicação e a persistência dos dados no banco de dados, incluindo as operações de consulta e cadastro.

### 6.3. Testes de usabilidade

Avaliar a clareza dos formulários, a compreensão das mensagens de validação, a navegação e a facilidade de utilização das telas implementadas.

### 6.4. Testes de sistema e validação

Verificar os fluxos completos implementados, desde a entrada das informações até a apresentação do resultado ao usuário.

## 7. Estratégia de execução

Os testes serão elaborados de acordo com os requisitos, as regras de negócio e os critérios de aceite documentados.

A estratégia prevê:

1. Criar os testes correspondentes às funcionalidades implementadas.
2. Executar os testes automatizados durante o desenvolvimento.
3. Corrigir falhas identificadas.
4. Reexecutar os testes após as correções.
5. Registrar os resultados e as evidências.
6. Verificar a cobertura de código.

## 8. Ambiente de testes

O ambiente previsto utiliza:

- Java 21.
- Spring Boot.
- Maven.
- JUnit 5.
- Mockito.
- Spring MockMvc, quando aplicável.
- JaCoCo para análise de cobertura.
- PostgreSQL para testes que necessitem de persistência real.

A configuração efetivamente utilizada em cada execução deve ser identificada no respectivo relatório. Os ambientes e as configurações da revisão E02 e da avaliação E03 estão documentados em seus relatórios.

## 9. Dados de teste

Serão utilizados dados fictícios, evitando a utilização de informações pessoais reais.

Os conjuntos de dados deverão incluir:

- Membros com informações válidas.
- Campos obrigatórios vazios.
- CPFs inválidos.
- CPFs já cadastrados.
- Consultas com resultados e sem resultados.
- Treinos, pagamentos e atividades válidos e inválidos, conforme as regras implementadas.
- Credenciais fictícias para os testes de autenticação.

### 9.1. Dados de CPF para CT03 e CT04

Usar os valores abaixo apenas como dados de teste. Manter os demais campos válidos para que o resultado de cada tentativa dependa do CPF.

| Caso | Entrada | Condição ou motivo | Resultado esperado |
|---|---|---|---|
| CT04 | `52998224725` | CPF válido, ainda não cadastrado | Aceitar e gravar `52998224725`. |
| CT04 | ` 529.982.247-25 ` | Mesmo CPF, pontuado e com espaços externos; base independente, sem cadastro prévio | Aceitar e gravar `52998224725`. |
| CT03 | `52998224726` | Dígito verificador incorreto | Rejeitar. |
| CT03 | `5299822472` | Apenas 10 dígitos | Rejeitar. |
| CT03 | `52998224A25` | Contém letra | Rejeitar. |
| CT03 | `529 98224725` | Contém espaço interno | Rejeitar. |
| CT03 | `00000000000` e `11111111111` | Onze dígitos iguais; uma tentativa para cada sequência | Rejeitar ambas. |
| CT04 | `529.982.247-25` | Já existe um membro com `52998224725` | Rejeitar por duplicidade e preservar o cadastro existente. |

### 9.2. Validação de CPF: testes existentes e evidências

| Referência | O que o código de teste verifica | Situação da evidência |
|---|---|---|
| CT03 — `CpfUtilsTest` e `MembroServiceTest` | Validade do CPF, incluindo dígitos verificadores, quantidade de dígitos e sequências repetidas. No serviço, entradas inválidas devem ser rejeitadas antes da persistência. | Execução das classes relacionada no relatório E02. A rejeição visual de `00000000000` está registrada em E02-UI02. A aprovação dessas verificações não comprova automaticamente todas as variantes do CT03. |
| CT04 — `CpfUtilsTest` e `MembroServiceTest` | Normalização de CPF e rejeição de duplicidade pelo serviço, com repositório simulado nos testes unitários. | Execução relacionada no relatório E02. O uso de repositório simulado deve ser distinguido das verificações com PostgreSQL real. |
| CT04 — `MembroCpfPostgresIntegrationTest.postgresConstraintRejectsSecondMemberWithSameCpf` | Após o primeiro cadastro, uma inserção direta no PostgreSQL com o mesmo CPF deve violar a restrição `uk_membros_cpf` (SQLSTATE `23505`). Deve permanecer apenas um registro com esse CPF. | A execução da classe de integração está relacionada às evidências de CPF e ao relatório E02. A afirmação anterior de que a classe nunca havia sido executada foi superada pelos registros posteriores. |
| CT04 — `MembroCpfPostgresIntegrationTest.servicoNormalizaPontuacaoERejeitaCpfDuplicadoMantendoUmRegistro` | Após cadastrar o CPF sem pontuação, uma nova tentativa pelo serviço com o mesmo CPF pontuado deve ser rejeitada. A consulta ao banco deve retornar o CPF sem pontuação e apenas um registro. | Execução da classe relacionada no relatório E02. Interpretar o resultado conforme o cenário e a versão executados, preservando as evidências históricas. |
| CT03, CT04 e CT07 — `MembroCpfHttpPostgresIntegrationTest` | Validação de CPF pelo fluxo HTTP integrado ao PostgreSQL, conforme os cenários implementados na classe. | Execução e revisão de cenários relacionadas no relatório E02. As combinações de campos ausentes, vazios e somente com espaços não estão integralmente comprovadas para CT02/CT07. |

A execução de 10/11/2026 permanece documentada em [evidencias.md](evidencias.md). A EV02 registra 37 testes executados com sucesso no run #27, sem discriminar todos os métodos de CPF; a EV03 registra o carregamento do contexto Spring com PostgreSQL e Flyway. Esses registros históricos, isoladamente, não comprovam a execução integral dos CT03 e CT04.

As evidências posteriores, incluindo EV17 e o [relatório E02](relatorio-e02.md), complementam a validação de CPF. A associação método → cenário → execução deve preservar a distinção entre testes unitários, HTTP integrado, restrições do banco e verificações visuais.

Nas novas execuções, registrar método ou classe, data, resultado e relatório correspondente. As classes condicionadas a `DB_PASSWORD` precisam dessa variável definida e não vazia. Um teste ignorado não deve ser registrado como aprovado.

## 10. Critérios de aceitação dos testes

Uma funcionalidade será considerada aprovada quando:

- Atender aos critérios de aceite correspondentes.
- Produzir o resultado esperado para entradas válidas.
- Rejeitar entradas inválidas conforme as regras definidas.
- Não apresentar falhas que comprometam a integridade dos dados.
- Possuir resultados de teste registrados.

O limite de cobertura configurado para o projeto é de **75% de instruções**, verificado pelo JaCoCo durante o ciclo Maven `verify`. Atingir esse percentual, isoladamente, não comprova que todos os requisitos foram testados. A análise estática utiliza PMD; os avisos são registrados, mas não constituem um gate bloqueante por quantidade.

## 11. Ferramentas e execução

Os testes automatizados e o relatório JaCoCo são executados pelo ciclo Maven `verify`, com PostgreSQL disponível e as variáveis de ambiente configuradas conforme o README.

No Git Bash, Linux ou macOS:

```bash
./mvnw clean verify
```

No PowerShell do Windows:

```powershell
.\mvnw.cmd clean verify
```

Para executar também a análise estática utilizada na CI:

```bash
./mvnw -Panalise-estatica clean verify
```

No PowerShell:

```powershell
.\mvnw.cmd -Panalise-estatica clean verify
```

O JaCoCo 0.8.16 gera os relatórios em:

- `target/site/jacoco/index.html`.
- `target/site/jacoco/jacoco.xml`.

O PMD gera os relatórios em:

- `target/pmd.xml`.
- `target/reports/pmd.html`.

A avaliação de desempenho utiliza `DesempenhoConsultasPostgresIT`, executado por seleção explícita conforme o [relatório E03](relatorio-e03.md). Esse teste não integra a contagem dos 327 testes da execução funcional padrão.

### Execuções registradas

| Execução | Resultado | Referência |
|---|---|---|
| Validação inicial de 10/11/2026 | 37 testes aprovados; resultado histórico. | [Evidências](evidencias.md) |
| D05 | 238 testes, sem falhas, erros ou ignorados; limite JaCoCo aprovado. | EV21–EV23 e [CI da D05](https://github.com/Miaunisul/Vigor/actions/runs/44972713889) |
| E02 — CI #101 | 281 testes, sem falhas, erros ou ignorados; limite JaCoCo aprovado. | [Relatório E02](relatorio-e02.md) e [CI #101](https://github.com/Miaunisul/Vigor/actions/runs/45170884447) |
| E03 — CI #115 | 327 testes, sem falhas, erros ou ignorados; limite JaCoCo aprovado; PMD com 30 avisos e zero erros de análise/configuração. | [Relatório E03](relatorio-e03.md) e [CI #115](https://github.com/Miaunisul/Vigor/actions/runs/46197547886) |
| Main — CI #119 | 327 testes, sem falhas, erros ou ignorados; BUILD SUCCESS, limite JaCoCo aprovado e relatório PMD gerado. | Execução #119 após o PR #66, referente ao [commit 7aeffb8](https://github.com/Miaunisul/Vigor/commit/7aeffb88adda55ad57ece63b5271d8dfd4ff8a11), identificada na captura e no log da entrega. |

A execução local da E03 registrou 3.473 de 3.923 instruções cobertas, equivalentes a 88,53%, conforme os contadores preservados no relatório.

Cada resultado corresponde à versão avaliada. Os resultados anteriores permanecem como histórico e não representam automaticamente uma execução posterior. A aprovação do conjunto automatizado não altera, por si só, o estado dos CTs: a situação deve decorrer das verificações específicas.

## 12. Responsabilidades

A elaboração e a execução dos testes deverão respeitar a divisão de responsabilidades definida no documento `docs/planning/plano-de-tasks.md`, considerando as atualizações de atribuição registradas nas issues e no README.

Cada integrante deverá contribuir com os testes relacionados às funcionalidades sob sua responsabilidade, conforme os acordos do grupo.

As contribuições efetivamente realizadas devem ser vinculadas aos arquivos, PRs e commits correspondentes, preservando a autoria compartilhada quando houver.

## 13. Registro de resultados e defeitos

Os resultados deverão ser documentados em `docs/testing/evidencias.md` ou em relatórios específicos referenciados nesse arquivo.

Para cada execução relevante, registrar:

- Identificador do teste.
- Funcionalidade verificada.
- Resultado obtido.
- Data da execução.
- Ambiente e versão avaliada.
- Evidência disponível.
- Falhas encontradas e situação da correção.

Os defeitos deverão ser acompanhados pela equipe até que sejam corrigidos e verificados novamente. Limitações e verificações não executadas devem permanecer explicitamente registradas.

## 14. Situação atual

Este documento reúne os procedimentos previstos e a situação das verificações registradas. A D05 possui evidências em EV21–EV24; a E02 complementa os fluxos funcionais, a autenticação integrada, a usabilidade e o reinício da aplicação; a L03 e a M09 possuem verificações em EV25 e EV27–EV29; a E03 registra desempenho e análise estática.

As situações dos CTs e VNs distinguem percursos verificados, cobertura parcial e pendências. A aprovação global dos testes, da CI ou do limite JaCoCo não comprova automaticamente todas as variantes de cada caso.

As referências e limitações devem permanecer consistentes com a [matriz de rastreabilidade](../planning/matriz-de-rastreabilidade.md), o [histórico de evidências](evidencias.md) e os relatórios específicos.


## 15. Limitações da entrega e possibilidades de continuidade

A entrega acadêmica foi encerrada. Os itens abaixo registram verificações não concluídas e oportunidades de melhoria identificadas durante o projeto. São mantidos por transparência e rastreabilidade e não representam compromisso de execução pela equipe após a entrega.

- Ampliar a associação individual entre métodos de testes automatizados e os CT/VN aplicáveis, sem inferir cobertura funcional pela execução global.
- Completar as verificações das combinações de campos ausentes, vazios e somente com espaços ainda não comprovadas integralmente em CT02/CT07.
- Registrar a avaliação visual de CT06 com base inteira sem membros e sessão autenticada.
- Concluir as variantes ainda não comprovadas dos demais CTs, preservando as verificações já registradas e os limites de cada camada.
- Complementar a conferência visual dos detalhes de treino prevista no CT10, que não foi executada na revisão E02.
- Concluir as verificações administrativas e de dados ainda não comprovadas integralmente no CT15.
- Ampliar a avaliação de usabilidade quanto a navegação completa por teclado, leitor de tela, diferentes navegadores e janela reduzida.
- Registrar a execução válida pelo runner de carga técnica em ambiente preparado, caso se pretenda comprovar esse percurso além dos testes automatizados da L03.
- Ampliar as verificações de persistência após reinício para outras entidades, conforme o escopo aplicável, sem estender automaticamente os resultados de CT17/CT21.
- Acompanhar os 30 avisos do PMD e as oportunidades de melhoria registradas na E03.
- Preservar as evidências das execuções e atualizar os resultados após alterações relevantes.
