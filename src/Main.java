import java.nio.file.Path;
import ufconecta.ui.JanelaPrincipal;
import ufconecta.ui.Terminal;

public class Main {
    public static void main(String[] args) {
        boolean modoTerminal = args.length > 0 && args[0].equals("--terminal");
        int posicaoArquivo = modoTerminal ? 1 : 0;
        Path arquivo = Path.of(args.length > posicaoArquivo ? args[posicaoArquivo] : "ufconecta-dados.txt");
        if (modoTerminal) {
            new Terminal(arquivo).executar();
        } else {
            JanelaPrincipal.abrir(arquivo);
        }
    }
}
