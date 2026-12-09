package ufcmostra.ui.swing;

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
import ufcmostra.excecao.UFCMostraException;
import ufcmostra.modelo.Trabalho;
import ufcmostra.servico.MostraService;

// Componentes e tratamento de erros que as três abas usam da mesma forma.
abstract class PainelMostra extends JPanel {
    // O serviço é fornecido pela janela para que as três abas trabalhem com os mesmos dados.
    protected final MostraService mostra;
    // A janela fornece a ação de salvar. O painel executa essa ação depois de alterar os dados.
    private final Runnable salvar;
    private final JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 4));
    private final JPanel acoes = new JPanel(new GridLayout(0, 3, 6, 6));
    private final JTextArea resultado = new JTextArea(12, 55);
    private final JLabel aviso = new JLabel(" ");

    // Distribui os campos e botões no topo, a área de resultados no centro e o aviso no rodapé.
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

    // Cria e associa o rótulo ao campo para identificar o dado que deve ser digitado.
    protected JTextField campo(String rotulo) {
        JTextField campo = new JTextField(18);
        JLabel etiqueta = new JLabel(rotulo);
        etiqueta.setLabelFor(campo);
        formulario.add(etiqueta);
        formulario.add(campo);
        return campo;
    }

    // Ao clicar, o Swing chama a ação que a subclasse associou ao botão.
    protected void botao(String nome, Runnable acao) {
        JButton botao = new JButton(nome);
        botao.addActionListener(evento -> executar(acao));
        acoes.add(botao);
    }

    // Mostra erros de preenchimento ou de negócio na própria aba.
    private void executar(Runnable acao) {
        aviso.setText(" ");
        try {
            acao.run();
        } catch (NumberFormatException e) {
            aviso.setText("Confira os números informados.");
        } catch (UFCMostraException e) {
            aviso.setText(e.getMessage());
        }
    }

    // Confirma a gravação ou avisa que a alteração ficou em memória.
    protected void salvarAlteracao() {
        aviso.setText("Alteração realizada. Salvando...");
        try {
            salvar.run();
            aviso.setText("Alteração salva.");
        } catch (UFCMostraException e) {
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

    // Substitui o resultado anterior e volta a rolagem para o início do texto.
    protected void mostrar(String texto) {
        resultado.setText(texto);
        resultado.setCaretPosition(0);
    }

    // Usa o mesmo formato em todas as listagens, com uma linha por trabalho.
    protected void mostrarTrabalhos(List<Trabalho> trabalhos) {
        StringBuilder texto = new StringBuilder();
        for (Trabalho trabalho : trabalhos) {
            texto.append(linhaTrabalho(trabalho)).append('\n');
        }
        mostrar(trabalhos.isEmpty() ? "Nenhum trabalho encontrado." : texto.toString());
    }
}
