package ufconecta.ui;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/* Monta formulários simples (rótulo + campo) para exibir em JOptionPane. */
final class Formulario {

    private final JPanel painel = new JPanel(new GridBagLayout());
    private int linha;

    JTextField campo(String rotulo, String valor) {
        return adicionar(rotulo, new JTextField(valor == null ? "" : valor, 24));
    }

    <T extends JComponent> T adicionar(String rotulo, T componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha++;
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        painel.add(new JLabel(rotulo), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        painel.add(componente, c);
        return componente;
    }

    /* true se a pessoa confirmou com OK. */
    boolean exibir(Component pai, String titulo) {
        return JOptionPane.showConfirmDialog(pai, painel, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    static String t(JTextField campo) {
        return campo.getText().trim();
    }
}
