# Matriz de Rastreabilidade — VIGOR

## 1. Objetivo e situação

Relacionar os requisitos funcionais e não funcionais do VIGOR às regras de negócio, aos critérios de aceite e aos casos ou verificações definidos em `docs/testing/plano-de-testes.md`.

Os resultados globais dos testes não comprovam automaticamente a execução integral de cada cenário. A aprovação de um CT depende das evidências correspondentes aos seus passos, variantes e pré-condições.

Esta consolidação considera:

- [Plano de testes](../testing/plano-de-testes.md).
- [Histórico de evidências](../testing/evidencias.md).
- [Relatório E02 — revisão final](../testing/relatorio-e02.md).
- [Relatório E03 — desempenho e análise estática](../testing/relatorio-e03.md).
- [Relatório M09 — validação de referências](../testing/relatorio-m09.md).
- [Procedimento de carga técnica do histórico — L03](../architecture/database/carga-tecnica-historico.md).

A D05 possui verificações registradas em EV21–EV24. A E02 complementa os cenários funcionais, a autenticação integrada, a usabilidade e a persistência após reinício. A E03 registra desempenho e análise estática.

Na L03, os CA28 e CA29 foram associados aos CT23 e CT24, com execução registrada em EV27 e EV28. A M09 possui verificações em EV25, complementadas pela execução integrada registrada em EV29.


## 2. Requisitos funcionais

Os nomes dos requisitos abaixo reproduzem os definidos em `docs/requirements/requisitos.md`.

| Requisito funcional | Regras de negócio relacionadas | Critérios de aceite relacionados | Casos de teste relacionados | Situação |
|---|---|---|---|---|
| RF01 — Autenticar funcionários | RN18 — Dados obrigatórios do funcionário; RN19 — Login único; RN20 — Validação das credenciais | CA15, CA16, CA23 | CT15, CT16 | Login, credenciais inválidas, sessão, logout e proteção das rotas verificados nos cenários da E02. CT15 permanece parcial quanto ao conjunto completo de verificações previstas; não inferir aprovação integral pela execução global. |
| RF02 — Cadastrar membros | RN01 — Campos obrigatórios do membro; RN02 — Identificação e data de cadastro; RN03 — Validade do CPF; RN04 — CPF único; RN21 — Não persistência de dados inválidos | CA01 — Cadastro válido; CA02 — Campos obrigatórios não preenchidos; CA03 — CPF inválido; CA04 — CPF duplicado; CA24 — Identificação e data de cadastro; CA26 — Normalização e validação do CPF | CT01, CT02, CT03, CT04; CT17 (persistência após cadastro) | Parcialmente verificado — relatório E02, testes de membros/CPF e E02-UI02. Cadastro válido e rejeições foram exercitados; nem todas as combinações de campos ausentes, vazios e somente com espaços estão comprovadas. |
| RF03 — Consultar membros | Não se aplica regra de negócio específica | CA05 — Consulta de membros cadastrados; CA06 — Consulta sem resultados | CT05, CT06 | Parcialmente verificado — relatório E02 e E02-UI03. Consulta e detalhes conferidos; CT06 com base inteira sem membros e sessão autenticada não foi executado visualmente na E02. |
| RF04 — Atualizar membros | RN01 — Campos obrigatórios do membro; RN02 — Identificação e data de cadastro; RN03 — Validade do CPF; RN04 — CPF único; RN05 — Atualização válida; RN21 — Não persistência de dados inválidos | CA07 — Atualização válida; CA17 — Atualização inválida; CA18 — Manutenção do CPF do próprio membro; CA24 — Identificação e data de cadastro; CA26 — Normalização e validação do CPF | CT07; CT17 (persistência após atualização) | Parcialmente verificado — testes de atualização/CPF, E02-UI03 e E02-UI08. Atualização, manutenção do CPF próprio, preservação de ID/data e persistência após reinício conferidas. Permanecem limites nas combinações inválidas de CT07. |
| RF05 — Excluir membros | RN06 — Exclusão de membros; RN21 — Não persistência de dados inválidos | CA08 — Exclusão de membro sem vínculos; CA19 — Exclusão bloqueada por vínculos | CT08 | Parcialmente verificado — relatório E02. Testes automatizados verificam exclusão sem vínculos e bloqueio pelos vínculos existentes; a revisão acrescentou bloqueio por pagamento pelo HTTP e por treino no percurso E02-UI09. |
| RF06 — Cadastrar treinos | RN07 — Vínculo do treino; RN08 — Dados obrigatórios do treino; RN09 — Duração e data do treino; RN21 — Não persistência de dados inválidos | CA09 — Cadastro de treino; CA10 — Treino sem membro ou associado a membro inexistente; CA21 — Dados de treino inválidos | CT09 | Parcialmente verificado — testes de treinos relacionados na E02 e cadastro E02-UI04. Cenários válidos e inválidos foram executados, respeitando os limites das variantes e camadas registradas. |
| RF07 — Consultar treinos | RN07 — Vínculo do treino e isolamento da associação consultada | CA20 — Consulta de treinos; CA30 — Seleção e referência de membro | CT10, CT22 | Parcialmente verificado — E02-UI04, M09, EV25 e EV29. Consulta por membro, ausência e validação de referências exercitadas. A tela de detalhes do treino não foi aberta na avaliação visual E02. |
| RF08 — Registrar pagamentos | RN10, RN11, RN12, RN13, RN21 | CA11, CA12, CA27; CA25 quanto à persistência após reinício | CT11, CT12, CT21 | Parcialmente verificado — EV21–EV24 e relatório E02. A E02 complementa o fluxo HTTP autenticado, a atribuição de PAGO, a rejeição de entradas inválidas e a persistência após reinício. |
| RF09 — Consultar histórico de atividades | RN14, RN15, RN16, RN17, RN21 | CA14, CA22, CA30; CA28 e CA29 para preparação técnica | CT13, CT14, CT22, CT23, CT24 | Parcialmente verificado — E02-UI06/07, M09 e EV27–EV29. Consulta, ausência, isolamento e referências exercitados; carga técnica verificada na L03, preservando a limitação da carga válida pelo runner no banco local. |
| RF10 — Consultar pagamentos | RN10 quanto à associação dos registros consultados | CA31, CA32, CA33, CA34; CA25 quanto à persistência após reinício | CT18, CT19, CT20, CT21 | Parcialmente verificado — EV23/EV24 e relatório E02. E02-UI05 registra listagem, consulta por membro, ausência de resultados e limpeza da seleção; E02-UI08 registra persistência após reinício. |

### Implementação e testes de referência

Os componentes estão em `src/main/java/br/edu/unisul/vigor`, e os testes estão em `src/test/java/br/edu/unisul/vigor`. Os arquivos relacionados podem ter contribuições de mais de um integrante.

| Requisitos | Componentes de implementação | Testes automatizados de referência |
|---|---|---|
| RF01 | FuncionarioSecurityConfiguration, FuncionarioService e FuncionarioRepository. | FuncionarioServiceTest, FuncionarioValidationTest, FuncionarioSecurityFlowTest, FuncionarioPostgresIntegrationTest e RevisaoFinalHttpPostgresIntegrationTest. |
| RF02–RF05 | MembroController, MembroService e MembroRepository. | MembroControllerTest, MembroTemplateRenderingTest, MembroServiceTest, CpfUtilsTest, MembroCpfHttpPostgresIntegrationTest, MembroCpfPostgresIntegrationTest, MembroAtualizacaoPostgresIntegrationTest, MembroExclusaoPostgresIntegrationTest e RevisaoFinalHttpPostgresIntegrationTest. |
| RF06–RF07 | TreinoController, TreinoService e TreinoRepository. | TreinoControllerTest, TreinoTemplateRenderingTest, TreinoServiceTest, TreinoHttpPostgresIntegrationTest e TreinoPostgresIntegrationTest. |
| RF08 e RF10 | PagamentoController, PagamentoService e PagamentoRepository. | PagamentoControllerTest, PagamentoTemplateRenderingTest, PagamentoServiceTest, PagamentoPostgresIntegrationTest e RevisaoFinalHttpPostgresIntegrationTest. |
| RF09 | AtividadeController, HistoricoAtividadeService e HistoricoAtividadeRepository. Para a preparação técnica: CargaHistoricoAtividadeService e CargaHistoricoAtividadeRunner. | AtividadeTemplateRenderingTest, HistoricoAtividadeServiceTest, HistoricoAtividadePostgresIntegrationTest, RevisaoFinalHttpPostgresIntegrationTest, CargaHistoricoAtividadeServiceTest, CargaHistoricoAtividadeRunnerTest e CargaHistoricoAtividadePostgresIntegrationTest. |

A relação identifica os arquivos relevantes, mas não significa que cada arquivo verifique integralmente todos os requisitos da linha. A cobertura por cenário é delimitada pelos CTs, pelas asserções e pelas evidências correspondentes.

## 3. Requisitos não funcionais

Os nomes reproduzem `docs/requirements/requisitos.md`. Resultados observados e verificações pendentes devem ser distinguidos. Evidências locais não substituem a conferência da integração contínua nem a execução integral dos cenários.

| Requisito não funcional | Forma de verificação e vínculos | Evidências esperadas ou registradas | Verificação / CT | Situação |
|---|---|---|---|---|
| RNF01 — Segurança | Verificar restrição de acesso a funcionários autenticados e armazenamento de senhas por hash apropriado, sem texto puro. Relaciona-se a RF01 e aos CA15, CA16 e CA23. | Relatório E02: BCrypt, credenciais, proteção de rotas, sessão e logout verificados por testes e percursos funcionais, incluindo E02-UI01 e E02-UI10. | VN01; CT15, CT16 | Verificado nos cenários registrados; não equivale a uma auditoria completa de segurança. |
| RNF02 — Desempenho | Avaliar os fluxos no ambiente de testes e registrar tempos observados nas consultas e ocorrência de travamentos ou erros de tempo limite. Não há limite numérico de resposta definido. | Relatório E03 e DesempenhoConsultasPostgresIT: ambiente, volumes de 50 e 500 membros e 160 amostras de consultas documentados. Avaliação sem concorrência e sem meta numérica de resposta. | VN02 | Verificado no recorte da E03. |
| RNF03 — Usabilidade | Avaliar os fluxos principais quanto à identificação de campos, indicação de obrigatoriedade e clareza das mensagens de validação, sucesso e ausência de registros. | Relatório E02: observações dos percursos principais. Navegação completa por teclado, leitor de tela, diferentes navegadores e janela reduzida não foram integralmente avaliados. | VN03 | Parcialmente verificado. |
| RNF04 — Integridade e persistência | Verificar persistência, rejeição de dados inválidos e integridade. CT17 trata de membros após reinício; CT21 trata de pagamentos após reinício. As demais entidades não ficam cobertas automaticamente. | Testes PostgreSQL, EV27–EV29 e E02-UI08. A E02 registra reinício real da aplicação e comparação dos dados de membro e pagamento, sem estender a conclusão a todas as entidades. | VN04; CT08–CT13; CT17; CT21; CT23; CT24 | Parcialmente verificado. |
| RNF05 — Manutenibilidade | Revisar a separação entre apresentação, regras de negócio e persistência e a execução de análise estática. | Relatório E03: revisão da organização do código e PMD 7.17.0. Os avisos passaram de 31 para 30 após uma correção, sem erros de análise/configuração. Os avisos restantes estão registrados para acompanhamento. | VN05 | Análise executada; melhorias e avisos pendentes. |
| RNF06 — Testabilidade | Verificar execução dos testes com Maven e na CI, geração do relatório JaCoCo e aprovação do limite mínimo de 75% de cobertura de instruções. Os resultados globais não substituem a verificação individual dos requisitos. | E03 e CI #115: 327 testes aprovados e limite JaCoCo aprovado. Execução local E03: 3.473/3.923 instruções, 88,53%. CI #119 na main: 327 testes, zero falhas/erros/ignorados e limite JaCoCo aprovado. | VN06 | Verificado nas execuções identificadas. |

## 4. Cobertura dos critérios de aceite

Os identificadores dos critérios correspondem a `docs/requirements/criterios-de-aceite.md`. A coluna CT segue a definição individual em `docs/testing/plano-de-testes.md`.

| Critério de aceite | Requisito(s) | Regra(s) relacionada(s) | Caso(s) relacionado(s) | Cobertura |
|---|---|---|---|---|
| CA01 — Cadastro válido | RF02 — Cadastrar membros | RN01, RN03, RN04, RN21 | CT01 | Cadastro válido verificado nos testes de membros e em E02-UI02. Resultado referente ao percurso registrado. |
| CA02 — Campos obrigatórios não preenchidos | RF02 — Cadastrar membros | RN01, RN21 | CT02 | Parcialmente verificado — testes relacionados na E02. Nem todas as combinações de campos ausentes, vazios e somente com espaços foram comprovadas. |
| CA03 — CPF inválido | RF02 — Cadastrar membros | RN03, RN21 | CT03 | Parcialmente verificado — testes de CPF relacionados na E02 e rejeição visual em E02-UI02. Preservar os limites por variante e camada. |
| CA04 — CPF duplicado | RF02 — Cadastrar membros | RN04, RN21 | CT04 | Parcialmente verificado — testes de duplicidade de CPF relacionados na E02. A execução global não comprova todas as variantes do CT04. |
| CA05 — Consulta de membros cadastrados | RF03 — Consultar membros | Sem regra específica | CT05 | Consulta e detalhes de membro conferidos em E02-UI03, com complementação dos testes automatizados relacionados na E02. |
| CA06 — Consulta sem resultados | RF03 — Consultar membros | Sem regra específica | CT06 | Verificação automatizada de estado vazio relacionada na E02. A avaliação visual com base inteira sem membros e sessão autenticada permanece pendente. |
| CA07 — Atualização válida | RF04 — Atualizar membros | RN01, RN03, RN04, RN05 | CT07 | Atualização válida verificada nos testes de atualização e em E02-UI03, com conferência dos dados e confirmação da operação. |
| CA08 — Exclusão de membro sem vínculos | RF05 — Excluir membros | RN06 | CT08 | Exclusão sem vínculos verificada nos testes automatizados relacionados na E02. Não equivale à execução integral de todos os percursos do CT08. |
| CA09 — Cadastro de treino | RF06 — Cadastrar treinos | RN07, RN08, RN09 | CT09 | Parcialmente verificado — testes de treinos relacionados na E02 e cadastro E02-UI04. Preservar os limites das verificações por campo e camada. |
| CA10 — Treino sem membro ou associado a membro inexistente | RF06 — Cadastrar treinos | RN07, RN21 | CT09 | Cenários de vínculo inválido relacionados nos testes de treinos da E02. A cobertura deve ser conferida por variante, distinguindo referência ausente e inexistente. |
| CA11 — Registro de pagamento válido | RF08 — Registrar pagamentos | RN10, RN11, RN12, RN13 | CT11 | Parcialmente verificado — EV23/EV24 e E02. O fluxo autenticado e a atribuição automática de PAGO foram exercitados; preservar os limites das demais variantes do CT11. |
| CA12 — Dados de pagamento inválidos | RF08 — Registrar pagamentos | RN10, RN11, RN12, RN13, RN21 | CT12 | Parcialmente verificado — EV23 e E02. A revisão HTTP complementou oito variantes inválidas de valor/data e cenários de referência de membro. |
| CA13 — Registro de atividade — Futuro | Fora do escopo desta entrega; sem requisito funcional de registro pela interface | Não aplicável a um fluxo de registro por interface nesta entrega | Nenhum; sem CT por escopo | Não aplicável. A preparação técnica dos dados é tratada em CA28 e CA29. |
| CA14 — Consulta de histórico | RF09 — Consultar histórico de atividades | RN14, RN15, RN16 (verificação dos registros em CT13); RN17 (consulta) | CT13 | Parcialmente verificado — E02-UI06, testes de histórico, EV25 e EV29. Consulta e apresentação dos dados exercitadas, preservando os limites do CT13. |
| CA15 — Login válido | RF01 — Autenticar funcionários | RN18, RN19 (verificações de dados/hash em CT15); RN20 | CT15 | Login válido verificado em E02-UI01 e na integração HTTP. CT15 permanece parcial quanto ao conjunto completo de verificações administrativas e de dados. |
| CA16 — Login inválido | RF01 — Autenticar funcionários | RN20 | CT16 | Usuário inexistente e senha incorreta verificados na E02, incluindo integração HTTP e percurso visual. |
| CA17 — Atualização inválida | RF04 — Atualizar membros | RN01, RN03, RN04, RN05, RN21 | CT07 | Parcialmente verificado — testes de atualização e CPF relacionados na E02. Permanecem combinações de campos inválidos de CT07 sem comprovação integral. |
| CA18 — Manutenção do CPF do próprio membro | RF04 — Atualizar membros | RN04, RN05 | CT07 | Manutenção do CPF do próprio membro verificada nos testes automatizados e em E02-UI03. |
| CA19 — Exclusão bloqueada por vínculos | RF05 — Excluir membros | RN06, RN21 | CT08 | Bloqueios por vínculos verificados nos testes relacionados na E02; pagamento exercitado pelo HTTP e treino no percurso visual E02-UI09. Preservar os limites do CT08. |
| CA20 — Consulta de treinos | RF07 — Consultar treinos | RN07 (vínculo dos registros consultados) | CT10 | Parcialmente verificado — E02-UI04, M09, EV25 e EV29. Consulta e ausência exercitadas; detalhes do treino não conferidos visualmente na E02. |
| CA21 — Dados de treino inválidos | RF06 — Cadastrar treinos | RN07, RN08, RN09, RN21 | CT09 | Parcialmente verificado — testes de treinos relacionados na E02, incluindo entradas inválidas e rejeições nas camadas correspondentes. Não inferir execução de todas as variantes pela contagem global. |
| CA22 — Histórico sem atividades | RF09 — Consultar histórico de atividades | RN17 | CT14 | Ausência de atividades e isolamento entre membros verificados em E02-UI07, com complementação dos testes de histórico. |
| CA23 — Acesso sem autenticação | RF01 — Autenticar funcionários; RNF01 — Segurança | Restrição de acesso definida em RF01/RNF01 | CT16 | E02: proteção de seis rotas sem login e acesso direto após logout verificados nos cenários registrados. |
| CA24 — Identificação e data de cadastro | RF02 — Cadastrar membros; RF04 — Atualizar membros | RN02 | CT01, CT07 | Geração e preservação de ID/data verificadas nos testes de membros e em E02-UI02/03. E02-UI08 complementa a conferência após reinício. |
| CA25 — Persistência dos dados | RF02, RF04, RF08, RF10; RNF04 | Persistência após reinício | CT17 para membros; CT21 para pagamentos | E02-UI08: aplicação encerrada e reiniciada, com comparação dos dados do membro e do pagamento. Resultado limitado aos registros e campos conferidos; não abrange automaticamente as demais entidades. |
| CA26 — Normalização e validação do CPF | RF02 — Cadastrar membros; RF04 — Atualizar membros | RN03, RN04, RN05, RN21 | CT03, CT04, CT07 | Parcialmente verificado — testes de normalização, validação e duplicidade de CPF relacionados na E02; CPF pontuado aceito em E02-UI02. Preservar os limites das variantes de CT03, CT04 e CT07. |
| CA27 — Pagamento associado a membro inexistente | RF08 — Registrar pagamentos | RN10, RN21 | CT12 | Rejeição de pagamento associado a membro inexistente verificada em EV23 e nos testes HTTP integrados da E02, com verificação de não persistência. |
| CA28 — Registro técnico válido de histórico | RF09, como preparação dos dados | RN14, RN15, RN16 | CT23 | Executado com sucesso pelos testes PostgreSQL — EV27. A carga válida pelo runner não foi registrada no banco local; limites em CT23. |
| CA29 — Rejeição de dados inválidos do histórico | RF09, como preparação dos dados; RNF04 | RN14, RN15, RN16, RN21 | CT24 | Executado com sucesso — EV27; procedimento com membro inexistente em EV28. |
| CA30 — Consulta com referência de membro inválida | RF07, RF09 | Validação da seleção e da referência na consulta | CT22 | Verificado em PostgreSQL — EV29; preservar as limitações funcionais anteriores documentadas em EV25. |
| CA31 — Listagem geral de pagamentos | RF10 | Sem regra específica de ordenação; comportamento definido no RF10 | CT18 | Parcialmente verificado — EV23/EV24 e E02-UI05. Listagem exercitada; preservar os limites das variantes do CT18. |
| CA32 — Consulta de pagamentos por membro | RF10 | RN10 quanto à associação consultada | CT19 | Parcialmente verificado — EV23/EV24 e E02-UI05. Consulta por membro e ação de limpar a seleção verificadas. |
| CA33 — Consulta de pagamentos sem resultados | RF10 | Sem regra específica | CT19 | EV23 e E02-UI05: ausência de pagamentos e preservação da seleção verificadas nos cenários registrados. |
| CA34 — Consulta de pagamentos com referência inválida | RF10 | Validação da referência definida no RF10 | CT20 | Parcialmente verificado — EV23 e testes HTTP integrados da E02; preservar os limites das variantes do CT20. |

## 5. Relação das regras de negócio

Esta seção diferencia a existência de um CT da existência de evidência de sua execução. “Procedimento definido” significa que o CT descreve passos e resultado esperado; não significa que o teste tenha sido executado ou aprovado.

A cobertura parcial indica verificações executadas sem comprovação integral de todas as variantes previstas. A mera preparação de dados não conta como verificação.

| Regra de negócio | Requisito(s) / critério(s) relacionados | CT relacionado(s) | Procedimento e cobertura documentada |
|---|---|---|---|
| RN01 — Campos obrigatórios do membro | RF02/CA02; RF04/CA17 | CT02, CT07 | CT02 e CT07 preveem rejeição e não persistência para campos ausentes, vazios ou somente com espaços. A E02 registra verificações executadas, mas nem todas as combinações foram comprovadas. |
| RN02 — Identificação e data de cadastro | RF02/CA24; RF04/CA24 | CT01, CT07 | CT01 verifica geração automática de ID/data e CT07 verifica sua preservação. Testes de membros e E02-UI02/03 registram essas verificações; E02-UI08 complementa a comparação após reinício. |
| RN03 — Validade do CPF | RF02/CA03, CA26; RF04/CA17, CA26 | CT03, CT07 | CT03 e CT07 contemplam quantidade de dígitos, dígitos verificadores e sequências repetidas, com e sem pontuação. A E02 registra testes de CPF e rejeição visual em E02-UI02; preservar os limites por variante. |
| RN04 — CPF único | RF02/CA04, CA26; RF04/CA17, CA18, CA26 | CT04, CT07 | CT04 e CT07 contemplam duplicidade, formas de apresentação e CPF próprio. Testes relacionados na E02 verificam esses comportamentos; E02-UI03 também confirma a manutenção do CPF do próprio membro. |
| RN05 — Atualização válida | RF04/CA07, CA17, CA18 | CT07 | CT07 contempla atualização válida e rejeição de dados inválidos com preservação dos anteriores. A E02 registra testes e o percurso E02-UI03; as combinações inválidas não estão integralmente comprovadas. |
| RN06 — Exclusão de membros | RF05/CA08, CA19 | CT08 | CT08 contempla exclusão sem vínculos e bloqueio com cada tipo de vínculo. A E02 relaciona testes automatizados, bloqueio por pagamento pelo HTTP e bloqueio por treino em E02-UI09. |
| RN07 — Vínculo do treino | RF06/CA09, CA10, CA21; RF07/CA20, CA30 | CT09, CT10, CT22 | CT09 verifica associação a membro existente e rejeição de inexistente; CT10 e CT22 verificam filtro obrigatório e isolamento da consulta. Testes unitários e de renderização aprovados em M09; a execução PostgreSQL posteriormente registrada em EV29 complementa a pendência histórica de EV25. |
| RN08 — Dados obrigatórios do treino | RF06/CA09, CA21 | CT09 | CT09 contempla campos obrigatórios, tipo/descrição preenchidos e ID automático. A E02 registra testes de treinos e cadastro E02-UI04; a comprovação deve ser interpretada por campo e variante. |
| RN09 — Duração e data do treino | RF06/CA09, CA21 | CT09 | CT09 contempla duração inteira positiva e data válida. A E02 relaciona testes de entrada web, serviço e banco, incluindo duração não inteira/não positiva e datas inválidas. |
| RN10 — Vínculo do pagamento | RF08/CA11, CA12, CA27; RF10/CA32 | CT11, CT12, CT19 | EV23/EV24 e E02 registram associação a membro existente, rejeição de referência inválida no registro e isolamento da consulta por membro. Cobertura parcial conforme CT11, CT12 e CT19. |
| RN11 — Dados obrigatórios do pagamento | RF08/CA11, CA12 | CT11, CT12 | EV23 e E02 registram validação dos dados obrigatórios e cenários HTTP de valor/data ausentes ou inválidos. O status é atribuído pela aplicação no fluxo web antes da persistência. |
| RN12 — Valor do pagamento | RF08/CA11, CA12 | CT11, CT12 | Valor positivo com até 10 dígitos inteiros e duas casas decimais. EV23 e E02 registram verificações de limites e rejeições; a E02 complementa oito variantes inválidas de valor/data pelo HTTP. |
| RN13 — Status do pagamento | RF08/CA11, CA12 | CT11, CT12 | EV23 e E02 verificam PAGO automático e que o cliente não substitui essa atribuição. Status diferente de PAGO é rejeitado na validação interna; ausência de status no formulário é permitida. |
| RN14 — Vínculos da atividade | RF09/CA14, CA28, CA29 | CT13, CT23, CT24 | A V5 e a entidade definem vínculos obrigatórios com membro e funcionário. CT23 confere os vínculos gravados pela carga técnica; CT24 verifica a rejeição de membro ou funcionário ausente ou inexistente — EV27. |
| RN15 — Dados obrigatórios da atividade | RF09/CA14, CA28, CA29 | CT13, CT23, CT24 | Dados obrigatórios definidos no modelo e na V5. CT24 verifica nome ausente, vazio ou somente com espaços e data ausente ou inválida — EV27. |
| RN16 — Tempo de execução | RF09/CA14, CA28, CA29 | CT13, CT23, CT24 | CT13 confere tempo inteiro positivo; CT24 verifica tempo ausente, não inteiro, igual a zero e negativo — EV27. |
| RN17 — Consulta do histórico | RF09/CA14, CA22, CA30 | CT13, CT14, CT22 | CT13, CT14 e CT22 contemplam consulta, ausência e validação de referências. E02-UI06/07, M09 e EV29 registram verificações de dados, isolamento e referências, com os limites de cada cenário. |
| RN18 — Dados obrigatórios do funcionário | RF01/CA15; RNF01 | CT15 | A E02 relaciona testes de dados obrigatórios, BCrypt e autenticação. Essas evidências complementam a identificação da entidade e do encoder na D04, sem comprovar automaticamente todas as verificações administrativas do CT15. |
| RN19 — Login único | RF01/CA15 | CT15 | A E02 relaciona testes de login normalizado e único. A normalização deve corresponder a `lower(btrim(login))`; a aprovação desses testes não representa uma auditoria de todos os registros de cada banco local. |
| RN20 — Validação das credenciais | RF01/CA15, CA16 | CT15, CT16 | CT15 verifica autenticação válida; CT16 verifica login inexistente, senha incorreta e acesso sem autenticação. A E02 registra execução integrada desses cenários, além de sessão e logout. |
| RN21 — Não persistência de dados inválidos | RF02/CA02–CA04, CA26; RF04/CA17, CA26; RF05/CA19; RF06/CA10, CA21; RF08/CA12, CA27; RF09/CA29 | CT02–CT04, CT07–CT09, CT12, CT24 | A E02 relaciona cenários de rejeição, não persistência e preservação de dados de membros, treinos e pagamentos. CT24 compara o banco antes/depois das cargas rejeitadas em EV27/EV28. Permanecem os limites das variantes ainda não comprovadas integralmente. |

## 6. Lacunas, testes sem vínculo e divergências

- **Requisitos sem caso planejado:** RF01–RF10 possuem casos relacionados. CA28 e CA29 estão associados aos CT23 e CT24 (L03); CA30 está associado ao CT22 (M09). CA13 permanece futuro e sem teste de interface por não integrar esta entrega.

- **Regras com procedimento definido:** RN01–RN21 possuem verificações descritas nos CTs correspondentes. A existência de procedimento não comprova execução integral. As verificações executadas e suas limitações estão discriminadas nas seções anteriores e nos relatórios.

- **Regras usadas somente como preparação:** nenhuma das RN14, RN15, RN16, RN18 ou RN19 permanece apenas como pré-condição. CT13 inspeciona os registros de atividades e seus vínculos/dados; CT15 contempla os dados dos funcionários, a unicidade dos logins e o procedimento de hash. A carga técnica continua sendo necessária para fornecer os registros de teste. CT23 e CT24 verificam especificamente os cenários de carga dos CA28 e CA29.

- **Cobertura parcial e dependências:** a representação física do funcionário responsável está definida na V5. A E02 registra verificações de BCrypt, autenticação, sessão, logout e proteção das rotas. Permanecem limites no conjunto completo de verificações do CT15 e nas combinações de entradas de CT02/CT07, além das demais verificações parciais descritas no relatório. CT06 com base inteira sem membros e sessão autenticada não foi executado visualmente na E02.

- **Execução e cobertura automatizadas:** a execução global de 10/11/2026 permanece registrada em `docs/testing/evidencias.md`, incluindo 37 testes aprovados e os resultados JaCoCo. Na D05, EV21–EV23 registram a execução local de 21/11/2026 com 238 testes sem falhas, erros ou ignorados, cobertura de 83% de instruções e 64% de branches e aprovação do limite de 75% de instruções. A CI da D05, execução 44972713889, também aprovou 238 testes, o limite JaCoCo e a publicação do relatório. Esses resultados pertencem às respectivas versões e não equivalem à execução integral de cada CT/VN.

- **Atualização após a auditoria da Issue #20:** ficam preservadas as referências estabelecidas nessa revisão: CT07 para atualização, CT10 para consulta e conferência dos detalhes do treino, CT12 para pagamentos inválidos/inexistência de membro e CT15 para os dados do funcionário e proteção por hash. As situações foram complementadas pelas evidências posteriores, sem apagar o histórico da auditoria.

- **Complementação da D05:** CT11 e CT12 distinguem a atribuição automática de PAGO no fluxo web da validação interna do registro. CT18–CT20 contemplam listagem, consulta por membro, conjuntos vazios e referência inválida. CT21 trata da persistência de pagamentos após reinício. EV23/EV24 preservam as evidências originais; a E02 complementa a integração autenticada, a limpeza da seleção e o reinício real com comparação dos dados. As demais limitações permanecem conforme os cenários registrados.

- **Complementação da L03 e M09:** o procedimento técnico de carga do histórico está descrito em [carga-tecnica-historico.md](../architecture/database/carga-tecnica-historico.md). CT23 verifica a carga válida (CA28) e CT24 verifica as 13 condições inválidas do CA29, com leitura do banco antes e depois de cada tentativa (EV27/EV28). A carga válida pelo runner não foi registrada no banco local. CT22 verifica a seleção e a referência inválida do CA30 (M09), com complementação PostgreSQL em EV29.

- **Complementação da E02 e E03:** a E02 registra verificações funcionais, de autenticação, usabilidade e reinício da aplicação, além da CI #101 com 281 testes aprovados. A E03 registra desempenho, análise estática e a CI #115 com 327 testes aprovados. A CI #119 na main também aprovou 327 testes e o limite JaCoCo. Esses resultados não aprovam automaticamente todas as variantes dos CT/VN.

- **Análise estática e desempenho:** permanecem 30 avisos do PMD, documentados na E03. O PMD não aplica gate bloqueante por quantidade de avisos. Os avisos não equivalem automaticamente a 30 defeitos funcionais confirmados. As medições de desempenho correspondem ao ambiente e aos volumes registrados, sem concorrência e sem meta numérica de tempo definida.

- **Usabilidade:** a E02 registra observações dos percursos principais. Navegação completa por teclado, leitor de tela, diferentes navegadores e janela reduzida não foram integralmente avaliados.

- **Persistência após reinício:** E02-UI08 registra encerramento e nova inicialização da aplicação, com comparação dos dados de membro e pagamento. Essa evidência não comprova automaticamente todas as variantes de persistência das demais entidades.

- **Testes sem requisito associado:** os CT01–CT24 e VN01–VN06 possuem vínculos documentados. A associação individual de todos os métodos automatizados aos respectivos cenários pode ser ampliada. A existência dos vínculos não elimina as limitações dos cenários nem comprova aprovação integral de cada requisito.

## 7. Acompanhamento

A situação de cada CT/VN deve acompanhar as evidências específicas. Uma verificação parcial não deve ser apresentada como execução integral, e a aprovação global do build não aprova automaticamente os casos funcionais.

Ao concluir uma execução, registrar data, ambiente, resultado, referência ao teste ou procedimento, versão avaliada e limitações em `docs/testing/evidencias.md` ou no relatório específico referenciado, mantendo o plano e esta matriz consistentes.

### Referências das execuções

| Execução | Resultado registrado | Referência |
|---|---|---|
| D05 | 238 testes, sem falhas, erros ou ignorados; limite JaCoCo aprovado e relatório publicado. | [GitHub Actions](https://github.com/Miaunisul/Vigor/actions/runs/44972713889) |
| E02 — CI #101 | 281 testes, sem falhas, erros ou ignorados; limite JaCoCo aprovado. | [GitHub Actions](https://github.com/Miaunisul/Vigor/actions/runs/45170884447) e [relatório E02](../testing/relatorio-e02.md) |
| E03 — CI #115 | 327 testes, sem falhas, erros ou ignorados; limite JaCoCo aprovado; PMD com 30 avisos e zero erros de análise/configuração. | [GitHub Actions](https://github.com/Miaunisul/Vigor/actions/runs/46197547886) e [relatório E03](../testing/relatorio-e03.md) |
| Main — CI #119 | 327 testes, sem falhas, erros ou ignorados; BUILD SUCCESS, limite JaCoCo aprovado e relatório PMD gerado. | Execução #119 após o PR #66, referente ao [commit 7aeffb8](https://github.com/Miaunisul/Vigor/commit/7aeffb88adda55ad57ece63b5271d8dfd4ff8a11) e no log da entrega. |