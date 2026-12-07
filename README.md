# UFConecta

Sistema de gestão dos Encontros Universitários da UFC. A versão atual usa o terminal e recupera os registros de um arquivo de texto ao iniciar.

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

## Arquivo de dados

O terminal salva em `ufconecta-dados.txt` na pasta de execução. Para usar outro arquivo, passe seu caminho ao iniciar, por exemplo, `java -cp out Main dados/teste.txt`. Se o arquivo ainda não existir, o terminal começa com os cadastros vazios.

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

## Demonstrar as abas Swing de trabalhos, avaliações e programação

No IntelliJ, execute `DemonstracaoSwing`. Para experimentar com dados já cadastrados, use o mesmo arquivo de dados do `Main` e feche o terminal antes de abrir o Swing. Na linha de comando, indique o arquivo ao executar cada interface:

```text
java -cp out Main dados/teste.txt
java -cp out ufconecta.ui.swing.DemonstracaoSwing dados/teste.txt
```

1. Pelo terminal, cadastre uma edição, uma atividade da modalidade Apresentação, um autor e um professor. Saia com `sair`.
2. Em **Trabalhos**, informe ano, ID, título, resumo, área e ID do autor. Clique em **Submeter**.
3. Em **Avaliações**, cadastre o professor como avaliador. Informe o ano e os IDs do trabalho e do avaliador. Atribua o avaliador, informe nota e parecer, registre a avaliação e defina o resultado.
4. Em **Programação**, informe ano e IDs da sessão e do trabalho. Clique em **Agendar** e consulte a programação.
5. Feche e reabra o Swing com o mesmo arquivo. Confira o trabalho, a média e a sessão.

Rode `java -Djava.awt.headless=true -cp out Pessoa3SwingTest` para testar os botões e a recuperação dos dados sem abrir uma janela. A janela principal pode incorporar as três abas passando o mesmo `MostraService` e a mesma ação de salvamento aos três painéis. A relação entre as classes está no [UML da Sprint 3](docs/UML-Sprint3.md).
