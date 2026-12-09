import java.nio.file.Path;
import ufcmostra.ui.JanelaPrincipal;
import ufcmostra.ui.Terminal;

public class Main {
    public static void main(String[] args) {
        boolean modoTerminal = args.length > 0 && args[0].equals("--terminal");
        // O caminho opcional fica depois de --terminal. No Swing, ele é o primeiro argumento.
        int posicaoArquivo = modoTerminal ? 1 : 0;
        Path arquivo = Path.of(args.length > posicaoArquivo ? args[posicaoArquivo] : "ufcmostra-dados.txt");
        if (modoTerminal) {
            new Terminal(arquivo).executar();
        } else {
            JanelaPrincipal.abrir(arquivo);
        }
    }
}
