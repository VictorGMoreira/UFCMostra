import java.awt.Component;
import java.awt.Container;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import ufcmostra.modelo.Apresentacao;
import ufcmostra.modelo.Edicao;
import ufcmostra.modelo.Estudante;
import ufcmostra.modelo.Professor;
import ufcmostra.modelo.Trabalho;
import ufcmostra.persistencia.Armazenamento;
import ufcmostra.servico.MostraService;
import ufcmostra.ui.swing.PainelAvaliacoes;
import ufcmostra.ui.swing.PainelProgramacao;
import ufcmostra.ui.swing.PainelTrabalhos;

public class Pessoa3SwingTest {
    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("ufcmostra-swing");
        Path arquivo = pasta.resolve("dados.txt");
        try {
            SwingUtilities.invokeAndWait(() -> testarAbas(arquivo));
            MostraService reaberto = Armazenamento.carregar(arquivo);
            Trabalho trabalho = reaberto.buscarTrabalho(2030, 1);
            verificar(trabalho.isAprovado() && trabalho.calcularMedia() == 8.5, "Avaliação recuperada");
            verificar(trabalho.getAutores().size() == 2, "Autoria recuperada");
            verificar(reaberto.apresentacoes(trabalho).size() == 1, "Agendamento recuperado");
            System.out.println("Testes das abas Swing aprovados.");
        } finally {
            Files.deleteIfExists(arquivo);
            Files.deleteIfExists(pasta);
        }
    }

    private static void testarAbas(Path arquivo) {
        MostraService mostra = new MostraService();
        LocalDate data = LocalDate.of(2030, 6, 10);
        Edicao edicao = new Edicao(1, 2030, data, data, "Mostra");
        mostra.getEvento().adicionarEdicao(edicao);
        edicao.adicionarAtividade(new Apresentacao(3, "Sessão", "Finalistas", "Sala 1", data,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 20));
        mostra.cadastrarParticipante(new Estudante("ana", "Ana", "ana@example.com", "TI", "UFC", "1", 2));
        mostra.cadastrarParticipante(new Estudante("caio", "Caio", "caio@example.com", "TI", "UFC", "2", 3));
        mostra.cadastrarParticipante(new Professor("bia", "Bia", "bia@example.com", "TI", "UFC", "3", "TI"));

        Runnable salvar = () -> Armazenamento.salvar(mostra, arquivo);
        PainelTrabalhos trabalhos = new PainelTrabalhos(mostra, salvar);
        PainelAvaliacoes avaliacoes = new PainelAvaliacoes(mostra, salvar);
        PainelProgramacao programacao = new PainelProgramacao(mostra, salvar);

        preencher(trabalhos, "Ano da edição", "2030");
        preencher(trabalhos, "ID do trabalho", "1");
        preencher(trabalhos, "Título", "Pesquisa");
        preencher(trabalhos, "Resumo", "Teste Swing");
        preencher(trabalhos, "Área temática", "TI");
        preencher(trabalhos, "ID do autor", "ana");
        preencher(trabalhos, "IDs dos coautores (vírgula)", "caio");
        clicar(trabalhos, "Submeter");
        Trabalho trabalho = mostra.buscarTrabalho(2030, 1);
        verificar(saida(trabalhos).contains("Autor responsável: Ana"), "Exibição da autoria");

        preencher(programacao, "Ano da edição", "2030");
        preencher(programacao, "ID da sessão", "3");
        preencher(programacao, "ID do trabalho", "1");
        clicar(programacao, "Agendar");
        verificar(mostra.apresentacoes(trabalho).isEmpty(), "Trabalho submetido não pode ser agendado");

        preencher(avaliacoes, "Ano da edição", "2030");
        preencher(avaliacoes, "ID do trabalho", "1");
        preencher(avaliacoes, "ID do avaliador", "1");
        preencher(avaliacoes, "ID do professor", "bia");
        clicar(avaliacoes, "Cadastrar avaliador");
        clicar(avaliacoes, "Atribuir avaliador");
        preencher(avaliacoes, "Nota (0 a 10)", "11");
        preencher(avaliacoes, "Parecer", "Bom trabalho");
        clicar(avaliacoes, "Registrar avaliação");
        verificar(trabalho.getAvaliacoes().isEmpty(), "Nota inválida deve ser rejeitada");
        preencher(avaliacoes, "Nota (0 a 10)", "8,5");
        clicar(avaliacoes, "Registrar avaliação");
        clicar(avaliacoes, "Definir resultado");
        verificar(saida(avaliacoes).contains("APROVADO") && saida(avaliacoes).contains("Média: 8.5"),
                "Resultado mostrado após registrar a avaliação");

        clicar(programacao, "Agendar");
        clicar(programacao, "Ver programação");
        verificar(saida(programacao).contains("Sala 1") && saida(programacao).contains("Pesquisa"),
                "Trabalho agendado aparece na programação");
        clicar(programacao, "Desagendar");
        verificar(mostra.apresentacoes(trabalho).isEmpty(), "Desagendar remove o trabalho");
        clicar(programacao, "Agendar");
        preencher(trabalhos, "Situação (ex.: APROVADO)", "APROVADO");
        clicar(trabalhos, "Por situação");
        verificar(saida(trabalhos).contains("Pesquisa"), "Consulta por situação");
    }

    private static void preencher(Container painel, String rotulo, String valor) {
        JLabel etiqueta = encontrar(painel, JLabel.class, rotulo);
        verificar(etiqueta != null, "Campo ausente: " + rotulo);
        ((JTextField) etiqueta.getLabelFor()).setText(valor);
    }

    private static void clicar(Container painel, String nome) {
        JButton botao = encontrar(painel, JButton.class, nome);
        verificar(botao != null, "Botão ausente: " + nome);
        botao.doClick(0);
    }

    private static String saida(Container painel) {
        return encontrar(painel, JTextArea.class, null).getText();
    }

    private static <T extends Component> T encontrar(Container painel, Class<T> tipo, String texto) {
        for (Component componente : painel.getComponents()) {
            if (tipo.isInstance(componente)) {
                if (texto == null
                        || componente instanceof JLabel etiqueta && texto.equals(etiqueta.getText())
                        || componente instanceof JButton botao && texto.equals(botao.getText())) {
                    return tipo.cast(componente);
                }
            }
            if (componente instanceof Container filho) {
                T encontrado = encontrar(filho, tipo, texto);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
