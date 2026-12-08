package ufcmostra.ui;

import java.awt.Component;
import java.time.format.DateTimeParseException;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import ufcmostra.persistencia.PersistenciaException;

/* Diálogos padronizados de sucesso, aviso, erro e confirmação. */
final class Mensagens {

    private Mensagens() {
    }

    static void sucesso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    static void aviso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    static void erro(Component pai, Throwable e) {
        String texto;
        if (e instanceof NumberFormatException) {
            texto = "Informe um número inteiro válido nos campos numéricos.";
        } else if (e instanceof DateTimeParseException) {
            texto = "Data ou hora em formato inválido. Use AAAA-MM-DD e HH:MM.";
        } else if (e.getMessage() == null || e.getMessage().isBlank()) {
            texto = "Operação não realizada (" + e.getClass().getSimpleName() + ").";
        } else {
            texto = e.getMessage();
        }
        JOptionPane.showMessageDialog(pai, texto, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    static boolean confirmar(Component pai, String texto) {
        return JOptionPane.showConfirmDialog(pai, texto, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /* Executa a ação; mostra a mensagem de sucesso ou o erro. Devolve true se deu certo. */
    static boolean executar(Component pai, Runnable gravarDados, String sucesso, Runnable acao) {
        return tentar(pai, gravarDados, () -> {
            acao.run();
            return sucesso;
        });
    }

    /* Variante em que a mensagem de sucesso depende do resultado da ação. */
    static boolean tentar(Component pai, Runnable gravarDados, Supplier<String> acao) {
        String texto;
        try {
            texto = acao.get();
        } catch (RuntimeException e) {
            erro(pai, e);
            return false;
        }
        try {
            gravarDados.run();
        } catch (PersistenciaException e) {
            aviso(pai, "Alteração em memória. Falha ao salvar: " + e.getMessage());
            return true;
        }
        if (texto != null) {
            sucesso(pai, texto);
        }
        return true;
    }
}
