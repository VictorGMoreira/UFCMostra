package ufconecta.ui.swing;

import java.nio.file.Path;
import ufconecta.ui.JanelaPrincipal;

// Mantém o atalho de execução usado antes da integração das seis abas.
public class DemonstracaoSwing {
    public static void main(String[] args) {
        Path arquivo = Path.of(args.length > 0 ? args[0] : "ufconecta-dados.txt");
        JanelaPrincipal.abrir(arquivo);
    }
}
