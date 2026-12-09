package ufcmostra.ui.swing;

import java.nio.file.Path;
import ufcmostra.ui.JanelaPrincipal;

// Mantém o atalho de execução usado antes da integração das seis abas.
public class DemonstracaoSwing {
    // Abre a janela integrada com o arquivo informado ou com o caminho padrão.
    public static void main(String[] args) {
        Path arquivo = Path.of(args.length > 0 ? args[0] : "ufcmostra-dados.txt");
        JanelaPrincipal.abrir(arquivo);
    }
}
