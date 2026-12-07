# UFConecta

Sistema de gestão dos Encontros Universitários da UFC. A versão atual abre a interface Swing e recupera os registros de um arquivo de texto ao iniciar.

## Executar e testar

Use um JDK 21 ou posterior. No IntelliJ, configure o SDK do projeto e execute `Main` ou `Sprint2Test`. Pelo terminal, na raiz do projeto:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src tests -name '*.java')
java -cp out Main
java -cp out Sprint2Test
bash tests/testar-terminal.sh out
```

No PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem src,tests -Recurse -Filter *.java).FullName
java -cp out Main
java -cp out Sprint2Test
```

Para usar o menu de texto, rode `java -cp out Main --terminal`. Os comandos de presença e certificados estão disponíveis nesse modo.

## Arquivo de dados

A interface gráfica e o terminal salvam em `ufconecta-dados.txt` na pasta de execução. Para escolher outro arquivo, use `java -cp out Main dados/teste.txt` para o Swing ou `java -cp out Main --terminal dados/teste.txt` para o terminal. Se o arquivo ainda não existir, a aplicação começa com os cadastros vazios. Feche uma interface antes de abrir a outra com o mesmo arquivo.

## Demonstrar a Sprint 2

1. Cadastre uma edição com `nova-edicao`, uma sessão `nova-atividade` de modalidade 4 e participantes, incluindo um autor e um professor distinto.
2. Use `inscrever` e `inscritos` para conferir a inscrição. O sistema impede duplicidade e respeita o limite de vagas.
3. Use `submeter` com o identificador do autor responsável. Você pode informar coautores separados por vírgula.
4. Use `novo-avaliador`, `atribuir`, `avaliar` e `avaliacoes`. Cada avaliador atribuído pode registrar uma nota de 0 a 10 com parecer. O autor de um trabalho fica impedido de avaliá-lo.
5. Use `resultado` quando todas as avaliações estiverem registradas. A média mínima para aprovação é 7,0. Consulte por autor, avaliador ou situação.
6. Use `agendar` para vincular o trabalho aprovado a uma sessão ativa da mesma edição. Confira com `apresentacao` e consulte `programacao` por data, horário, modalidade ou local.

A inscrição fica disponível nas atividades ativas com vagas, dentro do período quando configurado com `periodo-inscricao`. Cancelar uma atividade cancela as inscrições ativas e libera o reagendamento dos trabalhos da sessão. O histórico de inscrições e autorias restringe a remoção de participantes referenciados.

Consulte o [diagrama UML da Sprint 2](docs/UML-Sprint2.md).

O [enunciado original](docs/UFCMostra.pdf) e a [versão anterior do diagrama](docs/UFCMostraDiagrama_editavel.drawio.pdf) também estão disponíveis em `docs`.

## Demonstrar a Sprint 3 pelo Swing

No IntelliJ, execute `Main`.

1. Em **Edições e atividades**, crie uma edição e uma atividade da modalidade Apresentação. Anote o ano e o ID da sessão.
2. Em **Participantes**, cadastre um estudante como autor e um professor como avaliador. Em **Inscrições**, selecione o estudante e a atividade e clique em **Inscrever**.
3. Em **Trabalhos**, informe ano, ID, título, resumo, área e ID do autor. Clique em **Submeter**.
4. Em **Avaliações**, cadastre o professor como avaliador. Informe o ano e os IDs do trabalho e do avaliador. Atribua o avaliador, registre nota e parecer e defina o resultado.
5. Em **Programação**, informe o ano e os IDs da sessão e do trabalho. Clique em **Agendar** e consulte a programação.
6. Feche e reabra a aplicação com o mesmo arquivo. Confira a inscrição, o trabalho, a média e a sessão.

Rode `java -Djava.awt.headless=true -cp out Pessoa3SwingTest` para verificar os botões de trabalhos, avaliações e programação e a recuperação dos dados. O [UML da Sprint 3](docs/UML-Sprint3.md) descreve como as seis abas usam o mesmo serviço.
