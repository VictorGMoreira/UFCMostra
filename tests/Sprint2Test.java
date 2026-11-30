import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import ufconecta.excecao.*;
import ufconecta.modelo.*;
import ufconecta.servico.MostraService;
import ufconecta.ui.Terminal;

public class Sprint2Test {
    private static final LocalDate DATA = LocalDate.of(2030, 6, 10);
    private static final LocalTime INICIO = LocalTime.of(9, 0);
    private static final LocalTime FIM = LocalTime.of(10, 0);

    public static void main(String[] args) {
        testarInscricoes();
        testarSubmissaoEAvaliacao();
        testarTerminal();
        System.out.println("Testes da Sprint 2 aprovados.");
    }

    private static MostraService prepararMostra() {
        MostraService mostra = new MostraService();
        mostra.getEvento().adicionarEdicao(new Edicao(1, 2030, DATA, DATA.plusDays(1), "Mostra"));
        mostra.cadastrarParticipante(new Estudante("ana", "Ana", "ana@example.com", "TI", "UFC", "1", 2));
        mostra.cadastrarParticipante(new Professor("bia", "Bia", "bia@example.com", "TI", "UFC", "2", "TI"));
        mostra.cadastrarParticipante(new Professor("caio", "Caio", "caio@example.com", "TI", "UFC", "3", "TI"));
        return mostra;
    }

    private static void testarInscricoes() {
        MostraService mostra = prepararMostra();
        Edicao edicao = mostra.buscarEdicao(2030);
        Atividade palestra = new Palestra(2, "Java", "POO", "Z", DATA, INICIO, FIM, 1);
        edicao.adicionarAtividade(palestra);
        verificar(mostra.programacao(2030, "modalidade").getFirst() == palestra, "Programação");
        esperar(EntidadeNaoEncontradaException.class, () -> mostra.inscrever("ana", 2030, 99));
        esperar(DadosInvalidosException.class, () -> new Palestra(3, "Java", "", "Z", DATA, FIM, INICIO, 1));
        esperar(DadosInvalidosException.class, () -> edicao.adicionarAtividade(
                new Palestra(3, "Java", "", "Z", DATA.plusDays(3), INICIO, FIM, 1)));
        esperar(RegraNegocioException.class, () -> palestra.editar("Java", "", "Z",
                DATA.plusDays(3), INICIO, FIM, 1));

        Inscricao inscricao = mostra.inscrever("ana", 2030, 2);
        esperar(RegraNegocioException.class, () -> mostra.inscrever("ana", 2030, 2));
        esperar(RegraNegocioException.class, () -> mostra.inscrever("bia", 2030, 2));
        esperar(RegraNegocioException.class, () -> mostra.removerParticipante("ana"));
        mostra.cancelarInscricao(inscricao.getId());
        Inscricao segunda = mostra.inscrever("bia", 2030, 2);
        palestra.cancelar();
        verificar(!segunda.isAtiva() && palestra.contarInscritos() == 0, "Cancelamento de atividade");
        esperar(RegraNegocioException.class, () -> mostra.inscrever("caio", 2030, 2));
        Atividade oficina = new Oficina(3, "Oficina", "", "A", DATA, INICIO, FIM, 1);
        edicao.adicionarAtividade(oficina);
        oficina.definirPeriodoInscricoes(LocalDate.of(1900, 1, 1).atTime(INICIO),
                LocalDate.of(1900, 1, 1).atTime(FIM));
        esperar(RegraNegocioException.class, () -> mostra.inscrever("caio", 2030, 3));
        mostra.removerParticipante("caio");
        esperar(EntidadeNaoEncontradaException.class, () -> mostra.buscarParticipante("caio"));
    }

    private static void testarSubmissaoEAvaliacao() {
        MostraService mostra = prepararMostra();
        Edicao edicao = mostra.buscarEdicao(2030);
        edicao.adicionarAtividade(new Palestra(2, "Java", "POO", "Z", DATA, INICIO, FIM, 1));
        Apresentacao sessao = new Apresentacao(3, "Sessão", "", "A", DATA.plusDays(1), INICIO, FIM, 4);
        edicao.adicionarAtividade(sessao);
        verificar(mostra.programacao(2030, "local").getFirst() == sessao, "Ordenação por local");
        esperar(EntidadeNaoEncontradaException.class, () -> mostra.buscarTrabalho(2030, 9));
        esperar(DadosInvalidosException.class,
                () -> new Trabalho(1, "Título", "Resumo", "TI", edicao, null, List.of()));
        esperar(RegraNegocioException.class,
                () -> mostra.submeter(2030, 1, "Título", "Resumo", "TI", "ana", List.of("ana")));
        verificar(edicao.getTrabalhos().isEmpty(), "Submissões inválidas não deixam registros");

        Trabalho trabalho = mostra.submeter(2030, 1, "Título", "Resumo", "TI", "ana", List.of("bia"));
        verificar(trabalho.getAutorResponsavel().getId().equals("ana"), "Autoria responsável");
        verificar(mostra.trabalhosPorAutor("bia").contains(trabalho), "Consulta por coautor");
        esperar(RegraNegocioException.class, () -> sessao.adicionarTrabalho(trabalho));
        Avaliador bia = mostra.cadastrarAvaliador(1, "bia");
        Avaliador caio = mostra.cadastrarAvaliador(2, "caio");
        esperar(RegraNegocioException.class, () -> trabalho.adicionarAvaliador(bia));
        esperar(RegraNegocioException.class, () -> caio.avaliar(trabalho, 8, "Bom"));
        trabalho.adicionarAvaliador(caio);
        verificar(caio.listarTrabalhosAtribuidos().contains(trabalho), "Consulta por avaliador");
        esperar(RegraNegocioException.class, trabalho::definirSituacaoFinal);
        for (double nota : new double[] {-1, 11, Double.NaN}) {
            esperar(DadosInvalidosException.class, () -> caio.avaliar(trabalho, nota, "Parecer"));
        }
        esperar(DadosInvalidosException.class, () -> caio.avaliar(trabalho, 7, ""));
        verificar(trabalho.getAvaliacoes().isEmpty(), "Validação anterior ao registro");
        caio.avaliar(trabalho, 7, "Aprovado");
        esperar(RegraNegocioException.class, () -> caio.avaliar(trabalho, 8, "Duplicada"));
        trabalho.definirSituacaoFinal();
        verificar(trabalho.calcularMedia() == 7 && trabalho.isAprovado(), "Nota de corte");
        verificar(mostra.trabalhosPorSituacao("APROVADO").contains(trabalho), "Consulta por situação");
        esperar(RegraNegocioException.class, trabalho::cancelar);
        sessao.adicionarTrabalho(trabalho);
        esperar(RegraNegocioException.class, () -> sessao.adicionarTrabalho(trabalho));
        verificar(mostra.apresentacoes(trabalho).equals(List.of(sessao)), "Sessão do trabalho");
        sessao.cancelar();
        verificar(mostra.apresentacoes(trabalho).isEmpty(), "Sessão cancelada sai da programação do trabalho");

        Trabalho reprovado = mostra.submeter(2030, 2, "Outro", "Resumo", "TI", "ana", List.of());
        reprovado.adicionarAvaliador(bia);
        reprovado.adicionarAvaliador(caio);
        bia.avaliar(reprovado, 5, "Nota abaixo da média");
        esperar(RegraNegocioException.class, reprovado::definirSituacaoFinal);
        caio.avaliar(reprovado, 8, "Bom");
        reprovado.definirSituacaoFinal();
        verificar(reprovado.calcularMedia() == 6.5
                && reprovado.getSituacao().equals(Trabalho.NAO_APROVADO), "Média de duas avaliações");

        Trabalho cancelado = mostra.submeter(2030, 3, "Outro", "Resumo", "TI", "ana", List.of());
        cancelado.editar("Novo título", "Novo resumo", "TI");
        cancelado.cancelar();
        esperar(RegraNegocioException.class, () -> cancelado.editar("Título", "Resumo", "TI"));
    }

    private static void testarTerminal() {
        String comandos = """
                trabalho
                2030
                99
                nova-edicao
                2030
                2030-06-10
                2030-06-11
                Edição de teste
                edicoes
                sair
                """;
        var resultado = new ByteArrayOutputStream();
        var entrada = new ByteArrayInputStream(comandos.getBytes(StandardCharsets.UTF_8));
        new Terminal(entrada, new PrintStream(resultado, true, StandardCharsets.UTF_8)).executar();
        String texto = resultado.toString(StandardCharsets.UTF_8);
        verificar(texto.contains("Erro: Edição inexistente: 2030")
                && texto.contains("2030 | 2030-06-10 a 2030-06-11 | Edição de teste"),
                "Terminal retoma após um erro");
    }

    private static void esperar(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            if (tipo.isInstance(e)) {
                return;
            }
            throw new AssertionError("Exceção inesperada", e);
        }
        throw new AssertionError("Exceção esperada: " + tipo.getSimpleName());
    }

    private static void verificar(boolean condicao, String regra) {
        if (!condicao) {
            throw new AssertionError(regra);
        }
    }
}
