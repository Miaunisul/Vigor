# E03 — Desempenho e análise estática do VIGOR

## Versão e escopo

Avaliação de Emely Santos da Silveira em 28/11/2026, referente à issue #61, RNF02/VN02 e RNF05/VN05. A base é a `develop` em `bdb355e`, que já inclui M09 e L03. O código avaliado e os dados desta execução estão no commit `6e0a5f0a5c8e9cbd12f35548bcdb3319c6929b60`.

Foram realizadas medições HTTP autenticadas de oito consultas em dois volumes, revisão das responsabilidades das 32 unidades de código Java de produção e análise PMD antes e depois de uma correção localizada. A execução funcional posterior aprovou 327 testes, sem falhas, erros ou ignorados, e o gate JaCoCo.

## Ambiente

| Item | Configuração observada |
|---|---|
| Sistema | Windows 11 Home Single Language, build 10.0.26300, amd64 |
| CPU | Intel Core i7-13620H, 10 núcleos e 16 processadores lógicos |
| Memória visível | 15,71 GiB |
| Java | Oracle JDK 21.0.12.1 |
| Aplicação | Spring Boot 4.1.2, Tomcat incorporado, porta aleatória |
| Build | Maven Wrapper, Apache Maven 3.10.0 |
| Banco | PostgreSQL 18.3, instância temporária em loopback na porta 55461 |
| Esquema | Banco vazio, migrations Flyway V1 a V5 e validação Hibernate |
| Medição | JUnit/Spring Boot em uma JVM local, cliente HTTP da própria suíte, uma sessão e requisições sequenciais |
| Instrumentação | JaCoCo desativado somente na execução de medição. SQL detalhado desativado no contexto da medição. |
| Análise estática | Maven PMD Plugin 3.28.0, PMD 7.17.0, Java 21 |
| Data | Medições concluídas às 19:30:52 e verificação completa às 19:32:40, horário de São Paulo |

A avaliação usa dados integralmente fictícios e banco isolado. Senhas temporárias, cookies e tokens CSRF ficaram fora dos arquivos de evidência. O host executava o ambiente de trabalho habitual. Não houve geração de carga concorrente contra a aplicação nem outra execução Maven simultânea às medições.

## Preparação e volume

A classe [DesempenhoConsultasPostgresIT](../../src/test/java/br/edu/unisul/vigor/controller/DesempenhoConsultasPostgresIT.java) confirma que as cinco tabelas de domínio estão vazias antes de cada conjunto. Cria um funcionário com hash BCrypt e membros com CPFs fictícios válidos e únicos. A carga de treinos, pagamentos e atividades usa JDBC e referências válidas. O preparo é separado do intervalo cronometrado.

| Conjunto | Funcionários | Membros | Treinos | Pagamentos | Atividades |
|---|---|---|---|---|---|
| Menor | 1 | 50 | 250 | 250 | 250 |
| Maior | 1 | 500 | 2500 | 2500 | 2500 |

Cada membro recebe cinco registros de cada módulo. O membro selecionado nas consultas possui cinco treinos, cinco pagamentos e cinco atividades. O cenário maior aumenta tanto o conjunto geral quanto as opções dos seletores presentes nas telas.

As atividades têm data 28/11/2026 e 30 minutos. Os pagamentos têm valor 149,90 e status PAGO. Os treinos têm tipo, descrição, duração de 30 minutos e data de início válidos. A carga confirma as quantidades inseridas e os membros persistidos antes de medir.

Após cada conjunto, o código remove somente os registros identificados pelo prefixo exclusivo da execução. O banco foi novamente conferido como vazio após a avaliação e após a suíte funcional.

## Método das medições

1. Inicializar o contexto real e o servidor HTTP com PostgreSQL.
2. Preparar o volume e autenticar pelo formulário real, mantendo a sessão e o CSRF.
3. Para cada consulta, executar três requisições de aquecimento.
4. Executar dez requisições medidas da mesma consulta, sequencialmente.
5. Cronometrar com `System.nanoTime()` desde a chamada do cliente até a resposta HTTP e a decodificação do corpo.
6. Após encerrar o cronômetro, conferir HTTP 200 e conteúdo esperado, registrar o tempo e o tamanho do HTML em UTF-8.
7. Repetir para todas as consultas e depois para o segundo volume.

São **160 amostras medidas e 48 requisições de aquecimento**, além dos acessos não medidos do login. Inicialização, carga, autenticação, aquecimento, asserções e limpeza ficam fora dos tempos registrados. As consultas incluem segurança, acesso ao banco, processamento do controller/service, renderização Thymeleaf e transporte local. O desenho visual e o JavaScript de um navegador não são medidos.

O cliente mantém o timeout técnico de 10 segundos já utilizado pela suíte HTTP. Esse timeout protege a execução do experimento. O RNF02 não define meta numérica de resposta, e nenhum tempo foi transformado em limite de aceitação.

| Consulta | Operação executada |
|---|---|
| membros | `GET /membros`, primeira página da listagem |
| membros_filtro | `GET /membros?q=<nome>`, nome completo de um membro do conjunto |
| treinos_membro | `GET /treinos?membroId=<id>` |
| treinos_filtro | Mesma consulta de treinos com `q=<CPF>` |
| historico_membro | `GET /atividades?membroId=<id>` |
| historico_filtro | Histórico do membro com nome e período de 01/11/2026 a 30/11/2026 |
| pagamentos_geral | `GET /pagamentos`, listagem geral |
| pagamentos_membro | `GET /pagamentos?membroId=<id>` |

A avaliação verifica referências válidas e resultados presentes. Os casos de rejeição pertencem à suíte funcional. A seleção obrigatória introduzida na M09 foi respeitada.

## Resultados de desempenho

Todas as 160 respostas medidas foram HTTP 200 e passaram pela verificação do conteúdo esperado. Não ocorreram timeouts, travamentos ou erros durante essa execução.

| Consulta | Membros | Registros por módulo | Mínimo | Mediana | Média | p95/máximo |
|---|---|---|---|---|---|---|
| Histórico por nome e período | 50 | 250 | 11,22 | 13,99 | 13,79 | 16,46 |
| Histórico por nome e período | 500 | 2500 | 13,18 | 15,62 | 15,59 | 19,19 |
| Histórico por membro | 50 | 250 | 11,20 | 13,97 | 13,88 | 16,74 |
| Histórico por membro | 500 | 2500 | 13,60 | 16,91 | 16,68 | 21,21 |
| Listagem de membros | 50 | 250 | 17,06 | 19,27 | 19,95 | 25,34 |
| Listagem de membros | 500 | 2500 | 18,48 | 21,20 | 20,75 | 22,29 |
| Membros por nome | 50 | 250 | 9,78 | 11,10 | 11,51 | 13,99 |
| Membros por nome | 500 | 2500 | 13,97 | 17,87 | 18,66 | 37,08 |
| Pagamentos gerais | 50 | 250 | 28,71 | 33,03 | 34,07 | 46,29 |
| Pagamentos gerais | 500 | 2500 | 71,08 | 91,39 | 92,71 | 116,00 |
| Pagamentos por membro | 50 | 250 | 10,39 | 11,62 | 12,10 | 14,27 |
| Pagamentos por membro | 500 | 2500 | 13,66 | 14,64 | 15,61 | 20,40 |
| Treinos por CPF | 50 | 250 | 11,91 | 14,57 | 14,72 | 18,23 |
| Treinos por CPF | 500 | 2500 | 14,68 | 19,03 | 20,41 | 33,55 |
| Treinos por membro | 50 | 250 | 12,89 | 15,09 | 15,18 | 17,88 |
| Treinos por membro | 500 | 2500 | 16,22 | 18,06 | 18,08 | 19,35 |

Valores em milissegundos, com dez amostras em cada linha. A mediana é a média dos dois valores centrais ordenados. O p95 usa o posto `ceil(0,95 × n)`. Com dez amostras, esse posto coincide com o máximo. Os [dados brutos](e03/medicoes.csv) preservam rota, repetição, status, duração e tamanho do corpo. O [resumo](e03/resumo-consultas.csv) também inclui o máximo.

### Interpretação

O crescimento mais evidente ocorreu em pagamentos gerais. A mediana foi de aproximadamente 33,03 ms para 250 pagamentos a 91,39 ms para 2500, cerca de 2,77 vezes. O maior tempo observado foi 116,00 ms nessa consulta.

O controller de pagamentos solicita a listagem completa e o template apresenta todos os registros. A maior quantidade de entidades e HTML renderizado é uma explicação compatível com o crescimento observado. A medição HTTP não isola o tempo de SQL, do ORM ou da renderização, portanto não atribui causalidade exclusiva ao banco.

As consultas por membro continuaram retornando cinco registros, enquanto o total e os seletores aumentaram. A mediana do histórico por membro passou de aproximadamente 13,97 ms para 16,91 ms, e a de pagamentos por membro de 11,62 ms para 14,64 ms. Isso descreve o recorte executado e não estabelece uma curva de escalabilidade.

Membros e treinos filtram/paginam coleções em memória nos controllers. Mesmo quando a página mostra dez registros, essa paginação não limita necessariamente a leitura do banco. Esse ponto fica registrado para acompanhamento de volumes maiores.

A execução é descritiva, em um host e com uma sessão. Cache do banco, aquecimento da JVM, coleta de lixo e outros processos do host podem influenciar os valores. Volumes maiores, acesso por rede remota e usuários concorrentes ficaram pendentes. A ausência de travamentos e timeouts atende à observação do RNF02 neste ambiente e nestes cenários, sem aprovação de um SLA inexistente.

## Revisão da arquitetura

Foram revisados imports, dependências, operações de persistência e responsabilidades dos arquivos de produção. Os achados foram confrontados com os alertas PMD e os testes existentes.

| Camada | Arquivos e avaliação |
|---|---|
| Controller — 5 arquivos | Membro, Treino, Pagamento, Atividade e Login recebem requisições, tratam vinculação e erros e montam o modelo de apresentação. Dependem dos services. Não foi identificado uso direto de Repository, JdbcTemplate ou EntityManager nesses controllers. |
| Service — 6 arquivos | Cadastro, atualização, duplicidade, vínculos de exclusão, valor/status de pagamento, credenciais e validação da carga técnica são coordenados aqui. As fronteiras transacionais ficam nessa camada. |
| Repository — 5 arquivos | Acesso por Spring Data JPA. A consulta nativa de login está em FuncionarioRepository. EntityGraph carrega relacionamentos usados na apresentação. HistoricoAtividadeRepository recebe a Specification e executa a consulta filtrada. |
| Model — 5 arquivos | Entidades JPA e restrições Bean Validation. Os vínculos de membro, funcionário e registros estão representados sem dependências de controllers ou services. |
| DTO, config, security e validation | Dois DTOs, quatro classes de configuração, um principal e três arquivos de validação complementam a separação. A carga técnica recebe texto, converte no service e delega a persistência. A aplicação principal completa os 32 arquivos. |

### Achados de organização

| ID | Arquivos e constatação | Tratamento |
|---|---|---|
| E03-A01 | `TreinoController.configurarFormulario` capturava RuntimeException na conversão de LocalDate. Isso misturava erro de entrada esperado com outras falhas de execução. | Corrigido para DateTimeParseException, mantendo a mensagem e o tratamento de datas inválidas. |
| E03-A02 | `MembroController.montarLista` e `TreinoController.montarLista` filtram coleções e calculam paginação com estruturas semelhantes. MembroService.listarTodos usa findAll. | Registrado para evolução da consulta/paginação no Repository. A escolha de mover essa lógica precisa preservar filtros, seleção e apresentação e excede a correção localizada desta atividade. |
| E03-A03 | `HistoricoAtividadeService.consultar` constrói Specification e predicados JPA. O repository executa a consulta, mas a construção mistura coordenação com detalhes de persistência. | Registrado como acoplamento a avaliar em evolução posterior, sem alteração das regras ou filtros nesta entrega. |
| E03-A04 | Controllers de membros e treinos concentram estados de lista, cadastro, edição, detalhes e mensagens. PMD também sinaliza GodClass e complexidade. AtividadeController.listar acumula validação de filtros e estados de apresentação. | Alertas mantidos para refatoração dirigida pelos testes. Evitada uma reestruturação extensa para apenas reduzir métricas. |
| E03-A05 | `PagamentoController.registrar` atribui PAGO antes de chamar o service. PagamentoService também valida o status. Há uma decisão de domínio na entrada web, embora a camada interna garanta a restrição. | Registrado. Uma eventual centralização deve preservar o comportamento de ignorar status informado pelo usuário e os contratos existentes. |
| E03-A06 | Há repetição de strings de atributos, estados e caminhos de views, além de EntityGraph. | Alertas registrados. São candidatos a revisão localizada, sem conclusão automática de defeito funcional. |

O mapeamento predominante segue Controller → Service → Repository → Model. Os pontos acima delimitam responsabilidades que podem ser melhoradas. A análise manual e o PMD não constituem prova de ausência de todos os problemas de arquitetura.

## Ferramenta de análise estática

Não havia ferramenta dedicada de análise estática no POM e no workflow da versão-base. Foi adicionado o perfil Maven `analise-estatica`, com **Maven PMD Plugin 3.28.0 e PMD 7.17.0**, versão confirmada na saída da execução. A configuração usa Java 21 e analisa os 32 arquivos de produção. Os testes são verificados por compilação e execução e não integram esse conjunto PMD.

O [conjunto versionado](../../config/pmd/ruleset.xml) inclui a categoria Error Prone e regras de código sem uso/imports, captura de exceção genérica, complexidade ciclomática e cognitiva, contagem de instruções, acoplamento e GodClass. Os parâmetros das regras mantêm os padrões do PMD. Nenhum achado foi excluído ou suprimido para reduzir os totais.

O objetivo `pmd` está vinculado a `verify` no perfil. Ele gera XML e HTML. A CI ativa o perfil e publica o artefato `relatorio-pmd`, com retenção de 14 dias. Os avisos ficam registrados e não constituem um novo gate bloqueante. Erros de configuração ou execução da ferramenta fazem o Maven falhar. O gate JaCoCo de 75% de instruções permanece na mesma execução.

Referências da ferramenta e da integração são fornecidas pela documentação oficial. [Maven PMD Plugin](https://maven.apache.org/plugins/maven-pmd-plugin/) · [Uso no Maven](https://maven.apache.org/plugins/maven-pmd-plugin/usage.html)

### Resultado antes e depois

| Regra | Antes | Depois | Avaliação |
|---|---|---|---|
| AvoidCatchingGenericException | 1 | 0 | Corrigida a captura genérica na conversão de data em TreinoController. |
| AvoidDuplicateLiterals | 17 | 17 | Strings de apresentação e atributos. Pendentes de revisão localizada. |
| AvoidLiteralsInIfCondition | 3 | 3 | Inclui comparações de estados de tela e uma comparação da validação de CPF. Exigem interpretação do contexto. |
| CognitiveComplexity | 2 | 2 | AtividadeController.listar e TreinoController.salvar. |
| CyclomaticComplexity | 6 | 6 | Métodos nos controllers de atividade/membro/treino e na exclusão de MembroService. |
| GodClass | 2 | 2 | Controllers de membros e treinos. |
| **Total** | **31** | **30** | Todos os achados têm prioridade 3 na classificação do PMD. |

A análise inicial usa o código de produção de `bdb355e` com a configuração PMD deste PR. A análise final usa o código da correção em `6e0a5f0` e o mesmo conjunto de regras. A comparação preserva os achados completos com arquivo, linha, regra, prioridade e mensagem nos arquivos [pmd-antes.csv](e03/pmd-antes.csv) e [pmd-depois.csv](e03/pmd-depois.csv). A execução final não registrou erros de análise ou configuração.

Os 30 avisos restantes estão identificados para acompanhamento. O total não equivale a 30 defeitos funcionais confirmados. Por exemplo, a comparação de repetição de dígitos no CPF usa um literal do algoritmo, e as strings de EntityGraph são metadados do mapeamento. As ocorrências de complexidade indicam pontos para revisão e não justificam mudar regras de negócio.

## Verificação da correção

A única alteração de produção restringe a exceção capturada na conversão de data de treino. O teste existente de formato de data inválido em TreinoControllerTest foi reexecutado junto com o restante da suíte.

| Execução | Resultado |
|---|---|
| `mvnw.cmd --batch-mode --no-transfer-progress -Dtest=DesempenhoConsultasPostgresIT -Djacoco.skip=true test` | Um teste de avaliação aprovado, 160 amostras, zero falhas/erros/ignorados. |
| `mvnw.cmd --batch-mode --no-transfer-progress -Panalise-estatica clean verify` | 327 testes aprovados, zero falhas/erros/ignorados. BUILD SUCCESS. |
| JaCoCo | 3473 de 3923 instruções, 88,53%. Gate de 75% aprovado. |
| PMD posterior | 30 avisos e zero erros de análise/configuração. |

O [registro local](e03/execucao-local.txt) preserva os totais e a conclusão. Os [contadores JaCoCo](e03/cobertura-local.csv) são extraídos do XML da execução. A integração de desempenho usa o sufixo IT e é executada por seleção explícita, sem acrescentar testes ignorados ao ciclo funcional padrão.

A [CI #115](https://github.com/Miaunisul/Vigor/actions/runs/46197547886), em 28/11/2026, avaliou o commit `89b8e1095cf68064f19bc307ceae1a03673f9715` do [PR #65](https://github.com/Miaunisul/Vigor/pull/65). Foram aprovados os 327 testes, sem falhas, erros ou ignorados, e o gate JaCoCo de 75% de instruções. O XML publicado pelo PMD confirmou 30 avisos e zero erros de análise/configuração. Os artefatos têm retenção até 12/12/2026. [Relatório PMD](https://github.com/Miaunisul/Vigor/actions/runs/46197547886/artifacts/15283159953) · [Relatório JaCoCo](https://github.com/Miaunisul/Vigor/actions/runs/46197547886/artifacts/15283549035)

Os resultados de desempenho deste relatório pertencem ao Windows local descrito acima. A execução optativa de desempenho não faz parte da suíte funcional executada na CI.

## Reprodução

Usar um banco PostgreSQL de avaliação vazio e configurar `DB_PASSWORD` e `SPRING_DATASOURCE_URL` no terminal para essa instância. O banco não deve conter dados de uso da aplicação.

No PowerShell, citar a propriedade que contém ponto:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress '-Dtest=DesempenhoConsultasPostgresIT' '-Djacoco.skip=true' test
```

A saída bruta fica em `target/e03/medicoes.csv`. Preservar esse arquivo antes de executar `clean`. Os conjuntos são executados na ordem 50 e 500. O resumo usa mínimo, média aritmética, mediana e p95 pelo posto especificado acima. Valores CSV usam ponto decimal.

Para executar os testes, a cobertura e o PMD após as alterações:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress -Panalise-estatica clean verify
```

Para executar somente a análise sobre as classes compiladas:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress -Panalise-estatica -DskipTests compile pmd:pmd
```

O PMD gera `target/pmd.xml` e `target/reports/pmd.html`, com os recursos visuais em `target/reports/`. No Linux, os mesmos comandos utilizam `./mvnw`.

## Situação e encaminhamentos

RNF02/VN02 possui ambiente, volumes, consultas, repetições, tempos e análise documentados para este recorte. RNF05/VN05 possui revisão manual, ferramenta configurada, resultado inicial e final e uma correção revalidada.

Permanecem para acompanhamento a complexidade e distribuição de responsabilidades dos controllers, a paginação/filtragem sobre coleções completas, o acoplamento da Specification e os demais avisos registrados. Volumes maiores e usuários concorrentes dependem de avaliação própria. Esses pontos foram registrados sem alterar o escopo funcional, as regras de negócio ou os critérios de tempo dos requisitos.

As evidências históricas da E02 continuam vinculadas às suas próprias versões. A consolidação documental pode utilizar este relatório para atualizar o acompanhamento de RNF02 e RNF05.