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

public class Terminal {
    private final MostraService mostra = new MostraService();
    private final Scanner entrada = new Scanner(System.in);

    public void executar() {
        System.out.println("UFConecta");
        ajuda();
        while (entrada.hasNextLine()) {
            System.out.print("> ");
            String comando = entrada.nextLine().trim();
            if (comando.equals("sair")) {
                return;
            }
            try {
                executar(comando);
            } catch (UFConectaException | IllegalArgumentException | DateTimeException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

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

    private void executar(String comando) {
        switch (comando) {
            case "ajuda" -> ajuda();
            case "nova-edicao" -> {
                int ano = inteiro("Ano");
                mostra.getEvento().adicionarEdicao(new Edicao(ano, ano, data("Início"),
                        data("Fim"), ler("Descrição")));
                sucesso();
            }
            case "edicoes" -> {
                for (Edicao edicao : mostra.getEvento().getEdicoes()) {
                    System.out.printf("%d | %s a %s | %s%n", edicao.getAno(), edicao.getDataInicio(),
                            edicao.getDataFim(), edicao.getDescricao());
                }
            }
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
            case "programacao" -> {
                int ano = inteiro("Ano");
                String criterio = ler("Ordenar por data, horario, modalidade ou local");
                for (Atividade atividade : mostra.programacao(ano, criterio)) {
                    exibir(atividade);
                }
            }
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
            case "palestrante" -> {
                Atividade a = atividade();
                a.adicionarPalestrante(new Palestrante(ler("Nome"), ler("E-mail"),
                        ler("Instituição"), ler("Mini-biografia (opcional)")));
                sucesso();
            }
            case "novo-participante" -> novoParticipante();
            case "participantes" -> {
                for (Participante item : mostra.listarParticipantes()) {
                    System.out.println(item);
                }
            }
            case "participante" -> System.out.println(mostra.buscarParticipante(ler("Identificador")));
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
                System.out.println("Inscrição " + i.getId());
            }
            case "inscricoes" -> {
                for (Inscricao inscricao : mostra.consultarInscricoes(ler("Participante"))) {
                    System.out.printf("%d | %s | %s%n", inscricao.getId(), inscricao.getAtividade().getTitulo(),
                            inscricao.isAtiva() ? "Ativa" : "Cancelada");
                }
            }
            case "inscritos" -> {
                Atividade a = atividade();
                System.out.println("Inscrições ativas: " + a.contarInscritos());
                for (Inscricao inscricao : a.getInscricoes()) {
                    if (inscricao.isAtiva()) {
                        System.out.println(inscricao.getParticipante());
                    }
                }
            }
            case "cancelar-inscricao" -> {
                mostra.cancelarInscricao(inteiro("Inscrição"));
                sucesso();
            }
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
            case "por-autor" -> exibirTrabalhos(mostra.trabalhosPorAutor(ler("Autor")));
            case "por-situacao" -> exibirTrabalhos(mostra.trabalhosPorSituacao(ler("Situação")));
            case "por-avaliador" -> exibirTrabalhos(avaliador().listarTrabalhosAtribuidos());
            case "novo-avaliador" -> System.out.println(mostra.cadastrarAvaliador(inteiro("Avaliador"), ler("Professor")));
            case "avaliador" -> System.out.println(avaliador());
            case "avaliadores" -> {
                for (Avaliador item : mostra.listarAvaliadores()) {
                    System.out.println(item);
                }
            }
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
                List<Avaliacao> avaliacoes = t.getAvaliacoes();
                for (Avaliacao avaliacao : avaliacoes) {
                    System.out.println(avaliacao + " | " + avaliacao.getParecer());
                }
                if (!avaliacoes.isEmpty()) {
                    System.out.println("Média: " + t.calcularMedia());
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
                    System.out.println("Sem apresentação agendada.");
                }
                for (Apresentacao sessao : sessoes) {
                    exibir(sessao);
                }
            }
            case "" -> { }
            default -> System.out.println("Comando desconhecido. Digite ajuda.");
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
        List<String> ids = new ArrayList<>();
        if (!coautores.isEmpty()) {
            for (String coautor : coautores.split(",", -1)) {
                ids.add(coautor.trim());
            }
        }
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
        System.out.printf("#%d | %s | %s %s–%s | %s | %d/%d inscritos%s%n", a.getId(), a.getResumo(),
                a.getData(), a.getHoraInicio(), a.getHoraFim(), a.getLocal(), a.contarInscritos(),
                a.getVagas(), a.isCancelada() ? " | Cancelada" : "");
        for (Palestrante palestrante : a.getPalestrantes()) {
            System.out.println("  Palestrante: " + palestrante);
        }
        if (a instanceof Apresentacao sessao && !a.isCancelada()) {
            exibirTrabalhos(sessao.getTrabalhos());
        }
    }

    private void exibirTrabalhos(List<Trabalho> trabalhos) {
        for (Trabalho trabalho : trabalhos) {
            exibirTrabalho(trabalho);
        }
    }

    private void exibirTrabalho(Trabalho t) {
        System.out.printf("%d #%d | %s | %s%n", t.getEdicao().getAno(), t.getId(), t.getTitulo(), t.getSituacao());
    }

    private void sucesso() {
        System.out.println("OK");
    }

    private String ler(String rotulo) {
        System.out.println(rotulo + ":");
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
