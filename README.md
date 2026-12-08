# UFCMostra

Sistema Java para organizar os Encontros Universitários da UFC. A aplicação reúne cadastros, inscrições, trabalhos acadêmicos, avaliações e programação. A janela principal usa Swing e os dados são recuperados ao reiniciar.

**Documentação** — [Diagrama de classes final em PDF](docs/UFCMostraFinalDiagram.drawio.pdf) · [Integração da Sprint 3](docs/UML-Sprint3.md) · [Enunciado do trabalho](docs/UFCMostra.pdf)

## Compilar e executar

Use um **JDK 21 ou posterior**. O projeto usa apenas bibliotecas do Java. Para abrir a janela Swing, execute em um ambiente com interface gráfica.

**IntelliJ IDEA.** Abra a pasta do projeto, selecione o JDK em **File → Project Structure → Project SDK** e execute a classe `Main`, em `src/Main.java`.

**Linux, macOS ou Git Bash.** Na raiz do repositório, rode:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src tests -name '*.java')
java -cp out Main
```

**Windows PowerShell.** Na raiz do repositório, rode:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem src,tests -Recurse -Filter *.java).FullName
java -cp out Main
```

Para abrir o modo de texto, execute `java -cp out Main --terminal`. Digite `ajuda` para listar os comandos e `sair` para encerrar.

## Funcionalidades

| Onde | O que é possível fazer |
|---|---|
| **Edições e atividades** | Cadastrar edições e gerenciar palestras, oficinas, mesas-redondas e sessões de apresentação. Filtrar atividades, definir vagas e período de inscrição e adicionar palestrantes. |
| **Participantes** | Cadastrar, consultar, editar e remover estudantes e professores. Registros ainda referenciados ficam protegidos contra remoção. |
| **Inscrições** | Inscrever participantes, consultar inscrições por pessoa ou atividade e cancelar. O sistema verifica período, vagas, cancelamento da atividade e duplicidade. |
| **Trabalhos** | Submeter com autor responsável e coautores, consultar, editar e cancelar conforme a situação e filtrar por autor, avaliador ou situação. |
| **Avaliações** | Cadastrar e atribuir avaliadores, registrar nota de 0 a 10 e parecer, consultar a média e definir o resultado. A aprovação exige média mínima de 7,0 após o registro de todas as avaliações atribuídas. |
| **Programação** | Consultar a programação por data, horário, modalidade ou local. Agendar e desagendar trabalhos aprovados em sessões da mesma edição. |
| **Presença e certificados** | No modo de texto, registrar presença, emitir certificados para inscritos presentes e palestrantes, emitir certificados de autoria de trabalhos aprovados e de avaliadores e consultar certificados por e-mail. |

## Organização dos dados

A aplicação usa por padrão o arquivo `ufcmostra-dados.txt` na pasta de execução. Se ainda não houver arquivo, ela começa com a base vazia. As alterações são gravadas durante o uso. Para testar com um arquivo separado, feche uma interface antes de usar a outra com o mesmo arquivo.

```text
java -cp out Main dados/teste.txt
java -cp out Main --terminal dados/teste.txt
```

Para aproveitar os dados de uma instalação anterior, copie o arquivo antigo de dados para `ufcmostra-dados.txt`, se esse destino ainda estiver livre. O programa aceita o cabeçalho antigo e grava o novo no próximo salvamento.

O arquivo é texto UTF-8, com um cabeçalho versionado e registros separados por tabulações. Ele guarda edições, atividades, participantes, inscrições, autorias, avaliadores, avaliações, agendamentos e certificados. Os vínculos são gravados por identificador. Por exemplo, uma inscrição guarda o ID do participante e o ano e o ID da atividade. Ao abrir o programa, `Armazenamento` recria os objetos e restabelece esses vínculos. A gravação usa um arquivo temporário antes de substituir o anterior.

A remoção de uma atividade cancela suas inscrições. As inscrições de uma atividade removida ficam fora do arquivo de dados, pois a atividade já não pertence a uma edição.

## Decisões de projeto

| Decisão | Aplicação no código |
|---|---|
| Separar telas, regras e gravação | Os pacotes `ui` e `ui.swing` cuidam da interação. `MostraService` coordena operações, e `modelo` reúne os objetos e as regras. `persistencia` salva e recupera os dados. |
| Compartilhar o estado entre as abas | As seis abas recebem a mesma instância de `MostraService`. Uma edição criada em uma aba pode ser consultada e usada em outra. |
| Reaproveitar comportamentos com herança | `Atividade` concentra as regras de horário, vagas e inscrições. Suas subclasses fornecem o tipo e o resumo da modalidade. `Participante` reúne dados comuns a `Estudante` e `Professor`. |
| Controlar mudanças pelo modelo | Campos privados e métodos como `Atividade.editar()` e `Apresentacao.adicionarTrabalho()` protegem as regras. A tela apresenta as mensagens de erro. |
| Usar interfaces para contratos específicos | `Certificavel` fornece os dados do titular de um certificado. `Atualizavel` permite recarregar as abas que implementam o contrato. `Repositorio` define as operações de cadastro usadas pelos repositórios em memória. |

## Testar e demonstrar

Depois de compilar, rode:

```bash
java -cp out Sprint2Test
java -Djava.awt.headless=true -cp out Pessoa3SwingTest
bash tests/testar-terminal.sh out
```

Os dois primeiros comandos também podem ser usados no PowerShell ou executados pelas classes de teste no IntelliJ. O último requer Bash.

Para demonstrar o fluxo pela janela, cadastre uma edição, uma sessão de apresentação, um estudante e um professor. Inscreva o estudante, submeta um trabalho, atribua o professor como avaliador e registre uma nota com parecer. Defina o resultado, agende o trabalho aprovado e feche e reabra o programa para conferir se a inscrição, a avaliação e o agendamento voltaram.
