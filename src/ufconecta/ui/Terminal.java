package ufconecta.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import ufconecta.excecao.DadosInvalidosException;
import ufconecta.excecao.UFConectaException;
import ufconecta.modelo.*;
import ufconecta.servico.MostraService;

public class Terminal {
    private final MostraService mostra = new MostraService();
    private final Scanner entrada;
    private final PrintStream saida;

    public Terminal(InputStream entrada, PrintStream saida) {
        this.entrada = new Scanner(entrada);
        this.saida = saida;
    }

    public void executar() {
        saida.println("UFConecta");
        ajuda();
        while (entrada.hasNextLine()) {
            saida.print("> ");
            String comando = entrada.nextLine().trim();
            if (comando.equals("sair")) {
                return;
            }
            try {
                executar(comando);
            } catch (UFConectaException | IllegalArgumentException | DateTimeException e) {
                saida.println("Erro: " + e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private void ajuda() {
        saida.println("""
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

    private void executar(String comando) {
        switch (comando) {
            case "ajuda" -> ajuda();
            case "nova-edicao" -> {
                int ano = inteiro("Ano");
                mostra.getEvento().adicionarEdicao(new Edicao(ano, ano, data("Início"),
                        data("Fim"), ler("Descrição")));
                sucesso();
            }
            case "edicoes" -> mostra.getEvento().getEdicoes().forEach(e -> saida.printf(
                    "%d | %s a %s | %s%n", e.getAno(), e.getDataInicio(), e.getDataFim(), e.getDescricao()));
            case "nova-atividade" -> novaAtividade();
            case "atividade" -> exibir(atividade());
            case "editar-atividade" -> {
                Atividade a = atividade();
                a.editar(ler("Título"), ler("Descrição"), ler("Local"), data("Data"),
                        hora("Início"), hora("Fim"), inteiro("Vagas"));
                sucesso();
            }
            case "cancelar-atividade" -> {
                atividade().cancelar();
                sucesso();
            }
            case "remover-atividade" -> {
                Atividade atividade = atividade();
                atividade.getEdicao().removerAtividade(atividade);
                sucesso();
            }
            case "programacao" -> mostra.programacao(inteiro("Ano"),
                    ler("Ordenar por data, horario, modalidade ou local")).forEach(this::exibir);
            case "filtrar-atividades" -> {
                Edicao edicao = mostra.buscarEdicao(inteiro("Ano"));
                String tipo = ler("Modalidade (vazio para todas)");
                List<Atividade> atividades = edicao.listarAtividades(data("De"), data("Até"));
                atividades.stream().filter(a -> tipo.isEmpty() || tipo.equalsIgnoreCase(a.getTipo()))
                        .forEach(this::exibir);
            }
            case "palestrante" -> {
                Atividade a = atividade();
                a.adicionarPalestrante(new Palestrante(ler("Nome"), ler("E-mail"),
                        ler("Instituição"), ler("Mini-biografia (opcional)")));
                sucesso();
            }
            case "novo-participante" -> novoParticipante();
            case "participantes" -> mostra.listarParticipantes().forEach(saida::println);
            case "participante" -> saida.println(mostra.buscarParticipante(ler("Identificador")));
            case "editar-participante" -> {
                Participante p = mostra.buscarParticipante(ler("Identificador"));
                p.atualizar(ler("Nome"), ler("E-mail"), ler("Curso"), ler("Unidade"));
                sucesso();
            }
            case "remover-participante" -> {
                mostra.removerParticipante(ler("Identificador"));
                sucesso();
            }
            case "periodo-inscricao" -> {
                Atividade atividade = atividade();
                atividade.definirPeriodoInscricoes(
                        LocalDateTime.parse(ler("Abertura (AAAA-MM-DDTHH:MM)")),
                        LocalDateTime.parse(ler("Encerramento (AAAA-MM-DDTHH:MM)")));
                sucesso();
            }
            case "inscrever" -> {
                Inscricao i = mostra.inscrever(ler("Participante"), inteiro("Ano"), inteiro("Atividade"));
                saida.println("Inscrição " + i.getId());
            }
            case "inscricoes" -> mostra.consultarInscricoes(ler("Participante")).forEach(i -> saida.printf(
                    "%d | %s | %s%n", i.getId(), i.getAtividade().getTitulo(), i.isAtiva() ? "Ativa" : "Cancelada"));
            case "inscritos" -> {
                Atividade a = atividade();
                saida.println("Inscrições ativas: " + a.contarInscritos());
                a.getInscricoes().stream().filter(Inscricao::isAtiva)
                        .map(Inscricao::getParticipante).forEach(saida::println);
            }
            case "cancelar-inscricao" -> {
                mostra.cancelarInscricao(inteiro("Inscrição"));
                sucesso();
            }
            case "submeter" -> submeter();
            case "trabalhos" -> mostra.trabalhos().forEach(this::exibirTrabalho);
            case "trabalho" -> {
                Trabalho t = trabalho();
                exibirTrabalho(t);
                saida.println("Resumo: " + t.getResumo());
                saida.println("Área: " + t.getAreaTematica());
                saida.println("Responsável: " + t.getAutorResponsavel());
                saida.println("Autores: " + t.getAutores());
            }
            case "coautor" -> {
                trabalho().adicionarCoautor(mostra.buscarParticipante(ler("Coautor")), false);
                sucesso();
            }
            case "editar-trabalho" -> {
                trabalho().editar(ler("Título"), ler("Resumo"), ler("Área temática"));
                sucesso();
            }
            case "cancelar-trabalho" -> {
                trabalho().cancelar();
                sucesso();
            }
            case "por-autor" -> mostra.trabalhosPorAutor(ler("Autor")).forEach(this::exibirTrabalho);
            case "por-situacao" -> mostra.trabalhosPorSituacao(ler("Situação")).forEach(this::exibirTrabalho);
            case "por-avaliador" -> avaliador().listarTrabalhosAtribuidos().forEach(this::exibirTrabalho);
            case "novo-avaliador" -> saida.println(mostra.cadastrarAvaliador(inteiro("Avaliador"), ler("Professor")));
            case "avaliador" -> saida.println(avaliador());
            case "avaliadores" -> mostra.listarAvaliadores().forEach(saida::println);
            case "remover-avaliador" -> {
                mostra.removerAvaliador(inteiro("Avaliador"));
                sucesso();
            }
            case "atribuir" -> {
                trabalho().adicionarAvaliador(avaliador());
                sucesso();
            }
            case "avaliar" -> {
                Trabalho t = trabalho();
                Avaliador a = avaliador();
                a.avaliar(t, Double.parseDouble(ler("Nota (0 a 10)").replace(',', '.')), ler("Parecer"));
                sucesso();
            }
            case "avaliacoes" -> {
                Trabalho t = trabalho();
                t.getAvaliacoes().forEach(a -> saida.println(a + " | " + a.getParecer()));
                if (!t.getAvaliacoes().isEmpty()) {
                    saida.println("Média: " + t.calcularMedia());
                }
            }
            case "resultado" -> {
                Trabalho t = trabalho();
                t.definirSituacaoFinal();
                exibirTrabalho(t);
            }
            case "agendar" -> {
                sessao().adicionarTrabalho(trabalho());
                sucesso();
            }
            case "desagendar" -> {
                sessao().removerTrabalho(trabalho());
                sucesso();
            }
            case "apresentacao" -> {
                List<Apresentacao> sessoes = mostra.apresentacoes(trabalho());
                if (sessoes.isEmpty()) {
                    saida.println("Sem apresentação agendada.");
                }
                sessoes.forEach(this::exibir);
            }
            case "" -> { }
            default -> saida.println("Comando desconhecido. Digite ajuda.");
        }
    }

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

    private void submeter() {
        int ano = inteiro("Ano");
        int id = inteiro("Trabalho");
        String titulo = ler("Título");
        String resumo = ler("Resumo");
        String area = ler("Área temática");
        String responsavel = ler("Autor responsável");
        String coautores = ler("Coautores separados por vírgula (opcional)");
        List<String> ids = coautores.isEmpty() ? List.of()
                : Arrays.stream(coautores.split(",", -1)).map(String::trim).toList();
        exibirTrabalho(mostra.submeter(ano, id, titulo, resumo, area, responsavel, ids));
    }

    private Atividade atividade() {
        return mostra.buscarAtividade(inteiro("Ano"), inteiro("Atividade"));
    }

    private Apresentacao sessao() {
        if (atividade() instanceof Apresentacao sessao) {
            return sessao;
        }
        throw new DadosInvalidosException("Selecione uma sessão de apresentação.");
    }

    private Trabalho trabalho() {
        return mostra.buscarTrabalho(inteiro("Ano"), inteiro("Trabalho"));
    }

    private Avaliador avaliador() {
        return mostra.buscarAvaliador(inteiro("Avaliador"));
    }

    private void exibir(Atividade a) {
        saida.printf("#%d | %s | %s %s–%s | %s | %d/%d inscritos%s%n", a.getId(), a.getResumo(),
                a.getData(), a.getHoraInicio(), a.getHoraFim(), a.getLocal(), a.contarInscritos(),
                a.getVagas(), a.isCancelada() ? " | Cancelada" : "");
        a.getPalestrantes().forEach(p -> saida.println("  Palestrante: " + p));
        if (a instanceof Apresentacao sessao && !a.isCancelada()) {
            sessao.getTrabalhos().forEach(this::exibirTrabalho);
        }
    }

    private void exibirTrabalho(Trabalho t) {
        saida.printf("%d #%d | %s | %s%n", t.getEdicao().getAno(), t.getId(), t.getTitulo(), t.getSituacao());
    }

    private void sucesso() {
        saida.println("OK");
    }

    private String ler(String rotulo) {
        saida.println(rotulo + ":");
        return entrada.nextLine().trim();
    }

    private int inteiro(String rotulo) {
        return Integer.parseInt(ler(rotulo));
    }

    private LocalDate data(String rotulo) {
        return LocalDate.parse(ler(rotulo + " (AAAA-MM-DD)"));
    }

    private LocalTime hora(String rotulo) {
        return LocalTime.parse(ler(rotulo + " (HH:MM)"));
    }
}
