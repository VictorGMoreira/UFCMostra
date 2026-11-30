package ufconecta.ui;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import ufconecta.excecao.DadosInvalidosException;
import ufconecta.excecao.UFConectaException;
import ufconecta.modelo.*;
import ufconecta.servico.MostraService;

// Interface de texto do UFConecta. Lê comandos, chama os serviços ou modelos e exibe os resultados.
public class Terminal {
    // O mesmo serviço é usado durante toda a sessão para manter os cadastros em memória.
    private final MostraService mostra = new MostraService();
    // Lê os dados do teclado por linha, incluindo textos com espaços.
    private final Scanner entrada = new Scanner(System.in);

    // Exibe a ajuda e mantém o terminal rodando até receber sair ou chegar ao fim da entrada.
    public void executar() {
        System.out.println("UFConecta");
        ajuda();
        // Cada volta do laço lê um novo comando e remove espaços das pontas.
        while (entrada.hasNextLine()) {
            System.out.print("> ");
            String comando = entrada.nextLine().trim();
            if (comando.equals("sair")) {
                return;
            }
            // Um erro de formato ou de negócio encerra somente o comando atual.
            try {
                executar(comando);
            } catch (UFConectaException | IllegalArgumentException | DateTimeException e) {
                System.out.println("Erro: " + e.getMessage());
            // Se a entrada acabar no meio de uma operação, encerra a sessão.
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    // Mostra os comandos agrupados pelo tipo de operação.
    private void ajuda() {
        System.out.println("""
                Edições: nova-edicao, edicoes
                Atividades: nova-atividade, atividade, editar-atividade, cancelar-atividade,
                            remover-atividade, programacao, filtrar-atividades, palestrante
                Participantes: novo-participante, participantes, participante, editar-participante,
                               remover-participante
                Inscrições: periodo-inscricao, inscrever, inscricoes, inscritos, cancelar-inscricao
                Trabalhos: submeter, trabalhos, trabalho, coautor, editar-trabalho,
                           cancelar-trabalho, por-autor, por-situacao, por-avaliador
                Avaliação: novo-avaliador, avaliador, avaliadores, remover-avaliador, atribuir, avaliar, avaliacoes, resultado
                Apresentações: agendar, desagendar, apresentacao
                Digite ajuda ou sair.
                """);
    }

    // Esta sobrecarga recebe um comando já lido. O switch com seta executa apenas o caso escolhido.
    private void executar(String comando) {
        switch (comando) {
            case "ajuda" -> ajuda();
            // Na interface, o ano também serve como identificador da edição cadastrada.
            case "nova-edicao" -> {
                int ano = inteiro("Ano");
                mostra.getEvento().adicionarEdicao(new Edicao(ano, ano, data("Início"),
                        data("Fim"), ler("Descrição")));
                sucesso();
            }
            // Formata cada edição com ano, período e descrição. %n inicia uma nova linha.
            case "edicoes" -> {
                for (Edicao edicao : mostra.getEvento().getEdicoes()) {
                    System.out.printf("%d | %s a %s | %s%n", edicao.getAno(), edicao.getDataInicio(),
                            edicao.getDataFim(), edicao.getDescricao());
                }
            }
            // O cadastro lê os dados de uma nova atividade. A consulta busca uma que já existe.
            case "nova-atividade" -> novaAtividade();
            case "atividade" -> exibir(atividade());
            // Busca a atividade pelo ano e ID antes de pedir os novos dados.
            case "editar-atividade" -> {
                Atividade a = atividade();
                a.editar(ler("Título"), ler("Descrição"), ler("Local"), data("Data"),
                        hora("Início"), hora("Fim"), inteiro("Vagas"));
                sucesso();
            }
            // Cancelar encerra as inscrições e preserva a atividade na programação.
            case "cancelar-atividade" -> {
                atividade().cancelar();
                sucesso();
            }
            // Pede à edição responsável que retire a atividade da programação.
            case "remover-atividade" -> {
                Atividade atividade = atividade();
                atividade.getEdicao().removerAtividade(atividade);
                sucesso();
            }
            // O serviço ordena as atividades pelo critério escolhido e o terminal mostra cada uma.
            case "programacao" -> {
                int ano = inteiro("Ano");
                String criterio = ler("Ordenar por data, horario, modalidade ou local");
                for (Atividade atividade : mostra.programacao(ano, criterio)) {
                    exibir(atividade);
                }
            }
            // Filtra primeiro pelo intervalo de datas. Uma modalidade vazia aceita todos os tipos.
            case "filtrar-atividades" -> {
                Edicao edicao = mostra.buscarEdicao(inteiro("Ano"));
                String tipo = ler("Modalidade (vazio para todas)");
                List<Atividade> atividades = edicao.listarAtividades(data("De"), data("Até"));
                for (Atividade atividade : atividades) {
                    if (tipo.isEmpty() || tipo.equalsIgnoreCase(atividade.getTipo())) {
                        exibir(atividade);
                    }
                }
            }
            // Monta o palestrante com os dados informados e o associa à atividade selecionada.
            case "palestrante" -> {
                Atividade a = atividade();
                a.adicionarPalestrante(new Palestrante(ler("Nome"), ler("E-mail"),
                        ler("Instituição"), ler("Mini-biografia (opcional)")));
                sucesso();
            }
            // O auxiliar de cadastro pede campos diferentes para estudante e professor.
            case "novo-participante" -> novoParticipante();
            // Percorre os cadastros. Ao imprimir um objeto, o Java usa sua representação em texto.
            case "participantes" -> {
                for (Participante item : mostra.listarParticipantes()) {
                    System.out.println(item);
                }
            }
            case "participante" -> System.out.println(mostra.buscarParticipante(ler("Identificador")));
            // Carrega o participante antes de ler os dados comuns que serão atualizados.
            case "editar-participante" -> {
                Participante p = mostra.buscarParticipante(ler("Identificador"));
                p.atualizar(ler("Nome"), ler("E-mail"), ler("Curso"), ler("Unidade"));
                sucesso();
            }
            // O serviço verifica se o participante ainda é referenciado antes de removê-lo.
            case "remover-participante" -> {
                mostra.removerParticipante(ler("Identificador"));
                sucesso();
            }
            // Lê a abertura e o encerramento com data e hora. O T separa as duas partes.
            case "periodo-inscricao" -> {
                Atividade atividade = atividade();
                atividade.definirPeriodoInscricoes(
                        LocalDateTime.parse(ler("Abertura (AAAA-MM-DDTHH:MM)")),
                        LocalDateTime.parse(ler("Encerramento (AAAA-MM-DDTHH:MM)")));
                sucesso();
            }
            // O serviço busca o participante e a atividade, registra a inscrição e devolve seu ID.
            case "inscrever" -> {
                Inscricao i = mostra.inscrever(ler("Participante"), inteiro("Ano"), inteiro("Atividade"));
                System.out.println("Inscrição " + i.getId());
            }
            // Mostra o histórico individual, incluindo o estado de cada inscrição.
            case "inscricoes" -> {
                for (Inscricao inscricao : mostra.consultarInscricoes(ler("Participante"))) {
                    System.out.printf("%d | %s | %s%n", inscricao.getId(), inscricao.getAtividade().getTitulo(),
                            inscricao.isAtiva() ? "Ativa" : "Cancelada");
                }
            }
            // Mostra a ocupação da atividade e exibe somente os participantes com inscrição ativa.
            case "inscritos" -> {
                Atividade a = atividade();
                System.out.println("Inscrições ativas: " + a.contarInscritos());
                for (Inscricao inscricao : a.getInscricoes()) {
                    if (inscricao.isAtiva()) {
                        System.out.println(inscricao.getParticipante());
                    }
                }
            }
            // Recebe o ID exibido no cadastro e pede ao serviço para cancelar a inscrição.
            case "cancelar-inscricao" -> {
                mostra.cancelarInscricao(inteiro("Inscrição"));
                sucesso();
            }
            // Os comandos de trabalho usam uma exibição resumida ou detalhada, conforme a consulta.
            case "submeter" -> submeter();
            case "trabalhos" -> exibirTrabalhos(mostra.trabalhos());
            case "trabalho" -> {
                Trabalho t = trabalho();
                exibirTrabalho(t);
                System.out.println("Resumo: " + t.getResumo());
                System.out.println("Área: " + t.getAreaTematica());
                System.out.println("Responsável: " + t.getAutorResponsavel());
                System.out.println("Autores: " + t.getAutores());
            }
            // O argumento false inclui o participante como coautor, sem atribuir a responsabilidade.
            case "coautor" -> {
                trabalho().adicionarCoautor(mostra.buscarParticipante(ler("Coautor")), false);
                sucesso();
            }
            // O próprio trabalho verifica se sua situação permite editar ou cancelar.
            case "editar-trabalho" -> {
                trabalho().editar(ler("Título"), ler("Resumo"), ler("Área temática"));
                sucesso();
            }
            case "cancelar-trabalho" -> {
                trabalho().cancelar();
                sucesso();
            }
            // Consulta os trabalhos por autor, situação ou atribuição a um avaliador.
            case "por-autor" -> exibirTrabalhos(mostra.trabalhosPorAutor(ler("Autor")));
            case "por-situacao" -> exibirTrabalhos(mostra.trabalhosPorSituacao(ler("Situação")));
            case "por-avaliador" -> exibirTrabalhos(avaliador().listarTrabalhosAtribuidos());
            // Cadastra um avaliador a partir do identificador de um professor existente.
            case "novo-avaliador" -> System.out.println(mostra.cadastrarAvaliador(inteiro("Avaliador"), ler("Professor")));
            case "avaliador" -> System.out.println(avaliador());
            case "avaliadores" -> {
                for (Avaliador item : mostra.listarAvaliadores()) {
                    System.out.println(item);
                }
            }
            // O serviço só remove o avaliador se não houver trabalhos atribuídos a ele.
            case "remover-avaliador" -> {
                mostra.removerAvaliador(inteiro("Avaliador"));
                sucesso();
            }
            // Busca primeiro o trabalho e depois o avaliador que será associado a ele.
            case "atribuir" -> {
                trabalho().adicionarAvaliador(avaliador());
                sucesso();
            }
            // Troca vírgula por ponto para aceitar as duas formas de digitar a nota decimal.
            case "avaliar" -> {
                Trabalho t = trabalho();
                Avaliador a = avaliador();
                a.avaliar(t, Double.parseDouble(ler("Nota (0 a 10)").replace(',', '.')), ler("Parecer"));
                sucesso();
            }
            // Exibe notas e pareceres. Mostra a média quando existe pelo menos uma avaliação.
            case "avaliacoes" -> {
                Trabalho t = trabalho();
                List<Avaliacao> avaliacoes = t.getAvaliacoes();
                for (Avaliacao avaliacao : avaliacoes) {
                    System.out.println(avaliacao + " | " + avaliacao.getParecer());
                }
                if (!avaliacoes.isEmpty()) {
                    System.out.println("Média: " + t.calcularMedia());
                }
            }
            // A decisão final pertence a Trabalho. O terminal mostra a situação resultante.
            case "resultado" -> {
                Trabalho t = trabalho();
                t.definirSituacaoFinal();
                exibirTrabalho(t);
            }
            // Lê o ano e o ID da sessão antes do ano e do ID do trabalho.
            case "agendar" -> {
                sessao().adicionarTrabalho(trabalho());
                sucesso();
            }
            // Desfaz a associação com a sessão escolhida.
            case "desagendar" -> {
                sessao().removerTrabalho(trabalho());
                sucesso();
            }
            // Consulta as sessões ativas a partir do trabalho selecionado.
            case "apresentacao" -> {
                List<Apresentacao> sessoes = mostra.apresentacoes(trabalho());
                if (sessoes.isEmpty()) {
                    System.out.println("Sem apresentação agendada.");
                }
                for (Apresentacao sessao : sessoes) {
                    exibir(sessao);
                }
            }
            // Uma linha vazia volta à espera. Um comando desconhecido recebe uma orientação.
            case "" -> { }
            default -> System.out.println("Comando desconhecido. Digite ajuda.");
        }
    }

    // Lê os campos comuns antes de escolher a subclasse da atividade.
    private void novaAtividade() {
        Edicao edicao = mostra.buscarEdicao(inteiro("Ano"));
        int modalidade = inteiro("Modalidade (1 palestra, 2 oficina, 3 mesa-redonda, 4 apresentação)");
        int id = inteiro("Atividade");
        String titulo = ler("Título");
        String descricao = ler("Descrição");
        String local = ler("Local");
        LocalDate data = data("Data");
        LocalTime inicio = hora("Início");
        LocalTime fim = hora("Fim");
        int vagas = inteiro("Vagas");
        // A expressão switch retorna uma modalidade concreta, armazenada como Atividade.
        // Isso permite cadastrar todas as modalidades pela mesma chamada a adicionarAtividade.
        Atividade atividade = switch (modalidade) {
            case 1 -> new Palestra(id, titulo, descricao, local, data, inicio, fim, vagas);
            case 2 -> new Oficina(id, titulo, descricao, local, data, inicio, fim, vagas);
            case 3 -> new MesaRedonda(id, titulo, descricao, local, data, inicio, fim, vagas);
            case 4 -> new Apresentacao(id, titulo, descricao, local, data, inicio, fim, vagas);
            default -> throw new DadosInvalidosException("Modalidade inválida.");
        };
        edicao.adicionarAtividade(atividade);
        sucesso();
    }

    // Os tipos compartilham os dados básicos. Cada caso do switch pede seus campos específicos.
    private void novoParticipante() {
        String tipo = ler("Tipo (estudante ou professor)");
        String id = ler("Identificador");
        String nome = ler("Nome");
        String email = ler("E-mail");
        String curso = ler("Curso");
        String unidade = ler("Unidade");
        Participante participante = switch (tipo) {
            case "estudante" -> new Estudante(id, nome, email, curso, unidade, ler("Matrícula"),
                    inteiro("Semestre"));
            case "professor" -> new Professor(id, nome, email, curso, unidade, ler("SIAPE"),
                    ler("Departamento"));
            default -> throw new DadosInvalidosException("Tipo de participante inválido.");
        };
        mostra.cadastrarParticipante(participante);
        sucesso();
    }

    // Reúne os dados da submissão. O serviço resolve os IDs de autor e coautores.
    private void submeter() {
        int ano = inteiro("Ano");
        int id = inteiro("Trabalho");
        String titulo = ler("Título");
        String resumo = ler("Resumo");
        String area = ler("Área temática");
        String responsavel = ler("Autor responsável");
        String coautores = ler("Coautores separados por vírgula (opcional)");
        List<String> ids = new ArrayList<>();
        // Se houver coautores, separa os IDs por vírgula e limpa espaços.
        // O -1 no split preserva campos vazios para que entradas malformadas sejam detectadas na busca.
        if (!coautores.isEmpty()) {
            for (String coautor : coautores.split(",", -1)) {
                ids.add(coautor.trim());
            }
        }
        exibirTrabalho(mostra.submeter(ano, id, titulo, resumo, area, responsavel, ids));
    }

    // Centraliza a leitura do ano e do ID sempre que um comando precisa de uma atividade.
    private Atividade atividade() {
        return mostra.buscarAtividade(inteiro("Ano"), inteiro("Atividade"));
    }

    // Para agendar um trabalho, exige que a atividade encontrada seja da modalidade Apresentacao.
    // O instanceof testa o tipo e disponibiliza a variável sessao dentro do if.
    private Apresentacao sessao() {
        if (atividade() instanceof Apresentacao sessao) {
            return sessao;
        }
        throw new DadosInvalidosException("Selecione uma sessão de apresentação.");
    }

    // O trabalho é procurado pelo ID dentro da edição escolhida.
    private Trabalho trabalho() {
        return mostra.buscarTrabalho(inteiro("Ano"), inteiro("Trabalho"));
    }

    // O serviço procura o avaliador cadastrado pelo identificador digitado.
    private Avaliador avaliador() {
        return mostra.buscarAvaliador(inteiro("Avaliador"));
    }

    // Exibe os dados comuns de qualquer modalidade. getResumo usa o método do tipo real do objeto.
    private void exibir(Atividade a) {
        System.out.printf("#%d | %s | %s %s–%s | %s | %d/%d inscritos%s%n", a.getId(), a.getResumo(),
                a.getData(), a.getHoraInicio(), a.getHoraFim(), a.getLocal(), a.contarInscritos(),
                a.getVagas(), a.isCancelada() ? " | Cancelada" : "");
        for (Palestrante palestrante : a.getPalestrantes()) {
            System.out.println("  Palestrante: " + palestrante);
        }
        // Exibe os trabalhos agendados quando a atividade é uma sessão ativa.
        if (a instanceof Apresentacao sessao && !a.isCancelada()) {
            exibirTrabalhos(sessao.getTrabalhos());
        }
    }

    // Reutiliza o formato de um trabalho para imprimir todos os itens da consulta.
    private void exibirTrabalhos(List<Trabalho> trabalhos) {
        for (Trabalho trabalho : trabalhos) {
            exibirTrabalho(trabalho);
        }
    }

    // Mostra ano e ID do trabalho, além do título e da situação atual.
    private void exibirTrabalho(Trabalho t) {
        System.out.printf("%d #%d | %s | %s%n", t.getEdicao().getAno(), t.getId(), t.getTitulo(), t.getSituacao());
    }

    // Confirma que a operação chegou ao fim sem lançar uma exceção.
    private void sucesso() {
        System.out.println("OK");
    }

    // Exibe um rótulo e devolve a linha digitada sem espaços nas pontas.
    private String ler(String rotulo) {
        System.out.println(rotulo + ":");
        return entrada.nextLine().trim();
    }

    // Converte a resposta de texto para inteiro. Um texto inválido gera uma exceção.
    private int inteiro(String rotulo) {
        return Integer.parseInt(ler(rotulo));
    }

    // Converte uma data no formato ano-mês-dia para LocalDate.
    private LocalDate data(String rotulo) {
        return LocalDate.parse(ler(rotulo + " (AAAA-MM-DD)"));
    }

    // Converte um horário no formato horas:minutos para LocalTime.
    private LocalTime hora(String rotulo) {
        return LocalTime.parse(ler(rotulo + " (HH:MM)"));
    }
}
