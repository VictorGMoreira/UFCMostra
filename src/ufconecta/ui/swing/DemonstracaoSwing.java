package ufconecta.ui.swing;

import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import ufconecta.persistencia.Armazenamento;
import ufconecta.persistencia.PersistenciaException;
import ufconecta.servico.MostraService;

// Janela para testar as três abas antes de conectá-las à janela principal.
public class DemonstracaoSwing {
    public static void main(String[] args) {
        Path arquivo = Path.of(args.length > 0 ? args[0] : "ufconecta-dados.txt");
        SwingUtilities.invokeLater(() -> abrir(arquivo));
    }

    private static void abrir(Path arquivo) {
        try {
            MostraService mostra = Files.notExists(arquivo) ? new MostraService() : Armazenamento.carregar(arquivo);
            Runnable salvar = () -> Armazenamento.salvar(mostra, arquivo);
            JTabbedPane abas = new JTabbedPane();
            abas.addTab("Trabalhos", new PainelTrabalhos(mostra, salvar));
            abas.addTab("Avaliações", new PainelAvaliacoes(mostra, salvar));
            abas.addTab("Programação", new PainelProgramacao(mostra, salvar));

            JFrame janela = new JFrame("UFConecta – Trabalhos e programação");
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            janela.add(abas);
            janela.pack();
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Erro ao abrir os dados", JOptionPane.ERROR_MESSAGE);
        }
    }
}
