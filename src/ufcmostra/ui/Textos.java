package ufcmostra.ui;

import java.awt.Component;
import java.time.format.DateTimeFormatter;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import ufcmostra.modelo.Atividade;
import ufcmostra.modelo.Edicao;
import ufcmostra.modelo.Participante;

/*Textos de exibição para objetos do modelo (usados nas caixas de seleção e tabelas). */
final class Textos {

    static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Textos() {
    }

    static String descrever(Object o) {
        if (o == null) {
            return "(nenhum)";
        }
        if (o instanceof Edicao e) {
            return e.getAno() + (e.getDescricao() == null ? "" : " - " + e.getDescricao());
        }
        if (o instanceof Atividade a) {
            String sufixo = a.isCancelada() ? " [cancelada]" : (!a.temVagas() ? " [esgotada]" : "");
            return "#" + a.getId() + " " + a.getTipo() + " - " + a.getTitulo() + sufixo;
        }
        if (o instanceof Participante p) {
            return p.getNome() + " (" + p.getId() + ")";
        }
        return o.toString();
    }

    static String situacao(Atividade a) {
        if (a.isCancelada()) {
            return "Cancelada";
        }
        return a.temVagas() ? "Aberta" : "Esgotada";
    }

    static ListCellRenderer<Object> renderer() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean selecionado, boolean foco) {
                return super.getListCellRendererComponent(lista, descrever(valor), indice, selecionado, foco);
            }
        };
    }
}
