package ufcmostra.ui.swing;

import javax.swing.JTextField;
import ufcmostra.modelo.Avaliacao;
import ufcmostra.modelo.Avaliador;
import ufcmostra.modelo.Trabalho;
import ufcmostra.servico.MostraService;

// Aba que reúne cadastro de avaliadores, atribuições, avaliações e consulta do resultado.
public class PainelAvaliacoes extends PainelMostra {
    private final JTextField ano = campo("Ano da edição");
    private final JTextField trabalhoId = campo("ID do trabalho");
    private final JTextField avaliadorId = campo("ID do avaliador");
    private final JTextField professorId = campo("ID do professor");
    private final JTextField nota = campo("Nota (0 a 10)");
    private final JTextField parecer = campo("Parecer");

    // Liga os botões às ações e usa os campos da aba para identificar trabalhos e avaliadores.
    public PainelAvaliacoes(MostraService mostra, Runnable salvar) {
        super(mostra, salvar);
        botao("Cadastrar avaliador", () -> cadastrar());
        botao("Listar avaliadores", () -> listar());
        botao("Remover avaliador", () -> remover());
        botao("Atribuir avaliador", () -> atribuir());
        botao("Registrar avaliação", () -> avaliar());
        botao("Consultar avaliações", () -> mostrarAvaliacoes(buscarTrabalho()));
        botao("Definir resultado", () -> definirResultado());
    }

    private Trabalho buscarTrabalho() {
        return mostra.buscarTrabalho(numero(ano), numero(trabalhoId));
    }

    // Usa o ID do professor cadastrado para criar um avaliador com o identificador informado.
    private void cadastrar() {
        Avaliador avaliador = mostra.cadastrarAvaliador(numero(avaliadorId), texto(professorId));
        mostrar(avaliador.toString());
        salvarAlteracao();
    }

    private void listar() {
        StringBuilder dados = new StringBuilder();
        for (Avaliador avaliador : mostra.listarAvaliadores()) {
            dados.append(avaliador).append('\n');
        }
        mostrar(dados.length() == 0 ? "Nenhum avaliador cadastrado." : dados.toString());
    }

    // A lista é atualizada após o serviço aceitar a remoção.
    private void remover() {
        mostra.removerAvaliador(numero(avaliadorId));
        listar();
        salvarAlteracao();
    }

    // Liga o avaliador selecionado ao trabalho antes que ele possa registrar nota e parecer.
    private void atribuir() {
        Trabalho trabalho = buscarTrabalho();
        trabalho.adicionarAvaliador(mostra.buscarAvaliador(numero(avaliadorId)));
        mostrarAvaliacoes(trabalho);
        salvarAlteracao();
    }

    // Aceita ponto ou vírgula na nota digitada. A escala e o parecer são validados no modelo.
    private void avaliar() {
        Trabalho trabalho = buscarTrabalho();
        Avaliador avaliador = mostra.buscarAvaliador(numero(avaliadorId));
        double valor = Double.parseDouble(texto(nota).replace(',', '.'));
        avaliador.avaliar(trabalho, valor, texto(parecer));
        mostrarAvaliacoes(trabalho);
        salvarAlteracao();
    }

    // O trabalho confere as avaliações atribuídas e determina sua situação final.
    private void definirResultado() {
        Trabalho trabalho = buscarTrabalho();
        trabalho.definirSituacaoFinal();
        mostrarAvaliacoes(trabalho);
        salvarAlteracao();
    }

    // Exibe os avaliadores, as notas e os pareceres. A média só aparece se já houver notas.
    private void mostrarAvaliacoes(Trabalho trabalho) {
        StringBuilder dados = new StringBuilder(linhaTrabalho(trabalho));
        dados.append("\nAvaliadores atribuídos: ").append(trabalho.getAvaliadores());
        for (Avaliacao avaliacao : trabalho.getAvaliacoes()) {
            dados.append("\n").append(avaliacao).append(" | Parecer: ").append(avaliacao.getParecer());
        }
        if (!trabalho.getAvaliacoes().isEmpty()) {
            dados.append("\nMédia: ").append(trabalho.calcularMedia());
        }
        mostrar(dados.toString());
    }
}
