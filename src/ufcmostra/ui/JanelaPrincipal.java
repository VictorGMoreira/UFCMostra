package ufcmostra.ui;

import java.awt.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import ufcmostra.persistencia.Armazenamento;
import ufcmostra.persistencia.PersistenciaException;
import ufcmostra.servico.MostraService;
import ufcmostra.ui.swing.PainelAvaliacoes;
import ufcmostra.ui.swing.PainelProgramacao;
import ufcmostra.ui.swing.PainelTrabalhos;

/* Janela principal: um JTabbedPane com as abas do sistema. */
public class JanelaPrincipal extends JFrame {

    private final MostraService mostra;
    private final JTabbedPane abas = new JTabbedPane();

    public JanelaPrincipal(MostraService mostra, Runnable gravarDados) {
        super("UFCMostra");
        this.mostra = mostra;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 700);
        setMinimumSize(new java.awt.Dimension(900, 550));
        setLocationRelativeTo(null);

        adicionarAba("Edições e atividades", new PainelEdicoesAtividades(mostra, gravarDados));
        adicionarAba("Participantes", new PainelParticipantes(mostra, gravarDados));
        adicionarAba("Inscrições", new PainelInscricoes(mostra, gravarDados));

        adicionarAba("Trabalhos", new PainelTrabalhos(mostra, gravarDados));
        adicionarAba("Avaliações", new PainelAvaliacoes(mostra, gravarDados));
        adicionarAba("Programação", new PainelProgramacao(mostra, gravarDados));

        // Ao abrir uma aba, recarrega os dados (outra aba pode ter alterado o estado).
        abas.addChangeListener(e -> {
            Component aba = abas.getSelectedComponent();
            if (aba instanceof Atualizavel a) {
                a.atualizar();
            }
        });
        add(abas);
    }

    /* Adiciona a aba e carrega seus dados iniciais quando necessário. */
    public void adicionarAba(String titulo, JComponent painel) {
        abas.addTab(titulo, painel);
        if (painel instanceof Atualizavel a) {
            a.atualizar();
        }
    }

    public MostraService getMostra() {
        return mostra;
    }

    /* Lê o arquivo antes de abrir a janela, preservando-o caso não possa ser carregado. */
    public static void abrir(Path arquivo) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
                // Usa o visual padrão do Swing quando o visual do sistema não está disponível.
            }
            try {
                MostraService mostra = Files.notExists(arquivo)
                        ? new MostraService() : Armazenamento.carregar(arquivo);
                Runnable gravarDados = () -> Armazenamento.salvar(mostra, arquivo);
                new JanelaPrincipal(mostra, gravarDados).setVisible(true);
            } catch (PersistenciaException e) {
                Mensagens.erro(null, e);
            }
        });
    }
}
