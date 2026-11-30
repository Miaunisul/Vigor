# Arquitetura Geral — VIGOR

## 1. Visão geral

O VIGOR é uma aplicação web para apoiar o gerenciamento de informações de uma academia. Seu usuário interno é o funcionário autenticado. Os membros são pessoas cadastradas no sistema e não acessam diretamente a aplicação nesta entrega.

A implementação contempla autenticação de funcionários; cadastro, consulta, atualização e exclusão de membros; cadastro e consulta de treinos; registro, listagem e consulta de pagamentos por membro; e consulta do histórico de atividades.

A presença de uma funcionalidade na implementação não significa que todos os seus critérios de aceitação tenham sido integralmente verificados. Os resultados e as limitações da entrega estão registrados no plano de testes, na matriz de rastreabilidade e nas evidências.

## 2. Estilo arquitetural

O sistema é uma aplicação Spring Boot organizada em camadas, com páginas renderizadas no servidor por Thymeleaf.

A organização separa:

- Apresentação e tratamento das requisições HTTP.
- Regras de negócio e coordenação das operações.
- Entidades e validações de domínio.
- Consultas e persistência no PostgreSQL.
- Configuração de autenticação e proteção das rotas.

As responsabilidades estão distribuídas principalmente entre os pacotes `controller`, `service`, `model`, `repository`, `dto`, `validation` e os componentes de configuração e segurança.

A documentação de decisões técnicas preserva o histórico das escolhas realizadas durante o desenvolvimento. Descrições de etapas iniciais devem ser interpretadas conforme o momento em que foram registradas.

## 3. Tecnologias

| Tecnologia | Responsabilidade |
|---|---|
| Java 21 | Linguagem da aplicação. |
| Spring Boot | Inicialização, configuração e integração dos componentes. |
| Spring Web MVC | Tratamento das requisições e respostas web. |
| Thymeleaf, HTML e CSS | Renderização das telas e identidade visual. |
| Spring Security | Autenticação, sessão, proteção das rotas e proteção CSRF. |
| BCrypt | Hash e verificação das senhas dos funcionários. |
| Spring Data JPA e Hibernate | Mapeamento das entidades e acesso aos dados. |
| PostgreSQL | Persistência relacional. |
| Flyway | Versionamento e aplicação das migrations do banco. |
| Jakarta Bean Validation | Validações declarativas dos dados. |
| Maven e Maven Wrapper | Build, dependências e execução das verificações. |
| JUnit, Mockito e MockMvc | Testes automatizados de serviços, validações e fluxos web. |
| JaCoCo | Relatórios e verificação do limite mínimo de cobertura de instruções. |
| PMD | Análise estática do código Java. |
| GitHub Actions | Execução da integração contínua e publicação de relatórios. |

As versões e configurações utilizadas estão definidas no `pom.xml`, no Maven Wrapper e no workflow de integração contínua.

## 4. Organização em camadas

- **Apresentação:** templates Thymeleaf apresentam formulários, listagens, consultas e mensagens de validação, sucesso ou ausência de registros.
- **Controle:** controllers recebem as requisições, convertem e validam os dados de entrada, acionam os serviços e retornam páginas ou redirecionamentos.
- **Serviços:** aplicam regras de negócio, verificam referências e coordenam operações de cadastro, consulta, atualização, exclusão e carga técnica.
- **Domínio:** entidades JPA representam membros, funcionários, treinos, pagamentos e histórico de atividades. As validações são complementadas por regras dos serviços e restrições do banco.
- **Persistência:** repositórios Spring Data JPA executam consultas e operações de gravação no PostgreSQL.
- **Segurança:** componentes Spring Security controlam a autenticação e o acesso às funcionalidades internas. O serviço de funcionários consulta o login e verifica a senha com o PasswordEncoder configurado.

A validação é distribuída entre a entrada HTTP, as regras de negócio e as restrições de persistência. A existência de uma dessas camadas não substitui a verificação das demais.

## 5. Módulos funcionais

| Módulo | Comportamento implementado |
|---|---|
| Autenticação de funcionários | Login, verificação de senha com BCrypt, sessão autenticada, logout e proteção das rotas internas. |
| Membros | Cadastro, listagem, consulta, atualização e exclusão, com validação e normalização de CPF, controle de duplicidade e bloqueio de exclusão quando há vínculos. |
| Treinos | Cadastro associado a membro existente e consulta dos treinos do membro selecionado. |
| Pagamentos | Registro com valor e data, atribuição automática de `PAGO` no fluxo de registro, listagem e consulta por membro. |
| Histórico de atividades | Consulta por membro e período, com apresentação dos dados da atividade e do funcionário responsável. Os registros podem ser preparados por carga técnica. |

Os funcionários precisam ser previamente cadastrados no banco utilizado pela aplicação, com senha armazenada como hash BCrypt. Não há cadastro público de funcionários.

O histórico possui serviço e runner para carga técnica. Essa operação não corresponde a uma tela de cadastro de atividades.

Não integram as funcionalidades desta entrega as telas de criação, atualização ou exclusão de atividades, nem a edição ou exclusão de pagamentos.

## 6. Fluxo geral de funcionamento

1. O funcionário acessa a aplicação e informa suas credenciais.
2. Os componentes de segurança verificam a autenticação e controlam o acesso às rotas internas.
3. O controller responsável recebe a requisição e trata os parâmetros ou dados do formulário.
4. Os dados são validados e encaminhados ao serviço correspondente.
5. O serviço aplica as regras de negócio e utiliza os repositórios para consultar ou persistir dados.
6. O controller retorna uma página Thymeleaf ou redireciona para a próxima etapa do fluxo.

Quando há erro de entrada ou violação de uma regra, o fluxo apresenta a mensagem correspondente e impede a operação inválida conforme as validações implementadas.

No registro de pagamentos, o funcionário informa membro, valor e data. A aplicação atribui `PAGO` antes da persistência; um status enviado pelo cliente não deve substituir essa atribuição.

## 7. Persistência

O PostgreSQL armazena os dados de membros, funcionários, treinos, pagamentos e histórico de atividades. As entidades são mapeadas por JPA e acessadas pelos repositórios.

O Flyway controla a evolução do schema por migrations. Relacionamentos, restrições e detalhes das tabelas estão descritos no [Modelo de dados](database/modelo-de-dados.md).

A configuração local utiliza o banco `vigor`, normalmente em `localhost:5432`, com o usuário `postgres` e a senha fornecida pela variável de ambiente `DB_PASSWORD`, conforme a configuração do projeto.

As migrations preparam a estrutura do banco, mas não disponibilizam automaticamente o funcionário cadastrado no ambiente de outro integrante. Cada ambiente precisa de seu próprio provisionamento de acesso.

Há testes de integração com PostgreSQL e verificações de persistência registradas nas evidências. A comparação após reinício foi documentada para os cenários de membros e pagamentos da revisão E02; isso não comprova automaticamente a mesma verificação para todas as entidades.

## 8. Segurança

A aplicação utiliza Spring Security para autenticação, controle de sessão, logout e proteção das funcionalidades internas. A proteção CSRF permanece habilitada nos formulários POST.

As senhas de funcionários são verificadas com BCrypt. O hash não deve ser apresentado nas páginas nem incluído nos dados públicos da sessão.

O cadastro inicial de funcionários é uma operação administrativa no banco de cada ambiente. O procedimento deve gerar o hash com o PasswordEncoder configurado e persistir somente o hash, nunca a senha em texto puro.

A senha do PostgreSQL é informada por `DB_PASSWORD`. Ela é diferente da senha utilizada pelo funcionário na tela de login.

Os testes e as verificações de segurança executados estão registrados no relatório E02. Esses resultados se limitam aos controles e cenários efetivamente avaliados.

## 9. Testes e qualidade

O projeto contém testes unitários, de validação, de renderização de templates, de fluxos HTTP, de segurança e de integração com PostgreSQL.

O comando `clean verify` executa as verificações configuradas no Maven, gera os relatórios JaCoCo e aplica o limite mínimo de 75% de cobertura de instruções.

O perfil `analise-estatica` acrescenta a geração do relatório PMD. Na configuração registrada para a entrega, o PMD produz um relatório de achados; a existência de alertas não funciona como um bloqueio equivalente ao limite de cobertura JaCoCo.

A execução #119 na branch `main`, vinculada ao commit `7aeffb8`, registrou 327 testes, sem falhas, erros ou testes ignorados, com aprovação da verificação de cobertura e geração do relatório PMD.

A revisão E03 registrou a redução de 31 para 30 alertas PMD, além de medições de desempenho em ambiente e volumes documentados. Os alertas remanescentes e os limites das verificações foram preservados como limitações da entrega.

Os resultados globais da suíte não comprovam, por si só, o atendimento integral de cada requisito ou critério de aceitação. A associação entre implementação, testes, resultados e limitações está detalhada na documentação de qualidade.

## 10. Referências

- [Requisitos do sistema](../requirements/requisitos.md)
- [Regras de negócio](../requirements/regras-de-negocio.md)
- [Critérios de aceitação](../requirements/criterios-de-aceite.md)
- [Decisões técnicas](decisoes.md)
- [Modelo de dados](database/modelo-de-dados.md)
- [Plano de testes](../testing/plano-de-testes.md)
- [Matriz de rastreabilidade](../planning/matriz-de-rastreabilidade.md)
- [Evidências](../testing/evidencias.md)
- [Relatório E02](../testing/relatorio-e02.md)
- [Relatório E03](../testing/relatorio-e03.md)
- [README do projeto](../../README.md)

Diagramas preservados do desenvolvimento:

- [Casos de uso](../diagrams/01_caso_de_uso.png)
- [BPMN de cadastro e gestão de membros](../diagrams/04_bpmn_cadastro_gestao_membros.png)
- [Sequência do cadastro de membro](../diagrams/03_seq_rf01_cadastrar_membro.png)
- [Classes de domínio](../diagrams/02a_classes_dominio.png)
- [Classes das camadas da aplicação](../diagrams/02b_classes_camadas.png)
