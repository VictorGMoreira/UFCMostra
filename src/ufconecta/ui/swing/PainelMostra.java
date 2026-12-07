package ufconecta.ui.swing;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import ufconecta.excecao.UFConectaException;
import ufconecta.modelo.Trabalho;
import ufconecta.servico.MostraService;

// Componentes e tratamento de erros que as três abas usam da mesma forma.
abstract class PainelMostra extends JPanel {
    protected final MostraService mostra;
    private final Runnable salvar;
    private final JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 4));
    private final JPanel acoes = new JPanel(new GridLayout(0, 3, 6, 6));
    private final JTextArea resultado = new JTextArea(12, 55);
    private final JLabel aviso = new JLabel(" ");

    protected PainelMostra(MostraService mostra, Runnable salvar) {
        super(new BorderLayout(8, 8));
        this.mostra = mostra;
        this.salvar = salvar;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(acoes, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);
        resultado.setEditable(false);
        resultado.setLineWrap(true);
        resultado.setWrapStyleWord(true);
        add(new JScrollPane(resultado), BorderLayout.CENTER);
        add(aviso, BorderLayout.SOUTH);
    }

    protected JTextField campo(String rotulo) {
        JTextField campo = new JTextField(18);
        JLabel etiqueta = new JLabel(rotulo);
        etiqueta.setLabelFor(campo);
        formulario.add(etiqueta);
        formulario.add(campo);
        return campo;
    }

    protected void botao(String nome, Runnable acao) {
        JButton botao = new JButton(nome);
        botao.addActionListener(evento -> executar(acao));
        acoes.add(botao);
    }

    private void executar(Runnable acao) {
        aviso.setText(" ");
        try {
            acao.run();
        } catch (NumberFormatException e) {
            aviso.setText("Confira os números informados.");
        } catch (UFConectaException e) {
            aviso.setText(e.getMessage());
        }
    }

    protected void salvarAlteracao() {
        aviso.setText("Alteração realizada. Salvando...");
        try {
            salvar.run();
            aviso.setText("Alteração salva.");
        } catch (UFConectaException e) {
            aviso.setText("Alteração em memória. Falha ao salvar: " + e.getMessage());
        }
    }

    protected String texto(JTextField campo) {
        return campo.getText().trim();
    }

    protected int numero(JTextField campo) {
        return Integer.parseInt(texto(campo));
    }

    protected String linhaTrabalho(Trabalho trabalho) {
        return trabalho.getEdicao().getAno() + " / " + trabalho.getId() + " | "
                + trabalho.getTitulo() + " | " + trabalho.getSituacao();
    }

    protected void mostrar(String texto) {
        resultado.setText(texto);
        resultado.setCaretPosition(0);
    }

    protected void mostrarTrabalhos(List<Trabalho> trabalhos) {
        StringBuilder texto = new StringBuilder();
        for (Trabalho trabalho : trabalhos) {
            texto.append(linhaTrabalho(trabalho)).append('\n');
        }
        mostrar(trabalhos.isEmpty() ? "Nenhum trabalho encontrado." : texto.toString());
    }
}
