import java.nio.file.Path;
import ufconecta.ui.Terminal;

/** Ponto de entrada. Argumento opcional: caminho do arquivo de dados. */
public class Main {
    public static void main(String[] args) {
        Path arquivo = Path.of(args.length > 0 ? args[0] : "ufconecta-dados.txt");
        new Terminal(arquivo).executar();
    }
}
