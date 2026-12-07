package ufconecta.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import ufconecta.modelo.Atividade;
import ufconecta.modelo.Edicao;
import ufconecta.modelo.Inscricao;
import ufconecta.modelo.Participante;
import ufconecta.servico.MostraService;

/* Aba de inscrições: inscrever, consultar por participante ou atividade e cancelar. */
public class PainelInscricoes extends JPanel implements Atualizavel {

    private final MostraService mostra;
    private final Runnable gravarDados;
    private final JComboBox<Participante> cbParticipante = new JComboBox<>();
    private final JComboBox<Edicao> cbEdicao = new JComboBox<>();
    private final JComboBox<Atividade> cbAtividade = new JComboBox<>();
    private final JLabel lbVagas = new JLabel(" ");

    private final ModeloTabela modeloMinhas = new ModeloTabela(
            new String[]{"Inscrição", "Edição", "Atividade", "Data/hora", "Situação"}, Integer.class);
    private final JTable tabelaMinhas = new JTable(modeloMinhas);
    private final List<Inscricao> minhas = new ArrayList<>(); // mesma ordem do modelo

    private final ModeloTabela modeloInscritos = new ModeloTabela(
            new String[]{"Inscrição", "Participante", "Data/hora", "Situação"}, Integer.class);
    private final JTable tabelaInscritos = new JTable(modeloInscritos);

    private boolean atualizando;

    public PainelInscricoes(MostraService mostra, Runnable gravarDados) {
        super(new BorderLayout(8, 8));
        this.mostra = mostra;
        this.gravarDados = gravarDados;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        cbParticipante.setRenderer(Textos.renderer());
        cbEdicao.setRenderer(Textos.renderer());
        cbAtividade.setRenderer(Textos.renderer());

        cbParticipante.addActionListener(e -> {
            if (!atualizando) {
                carregarMinhas();
            }
        });
        cbEdicao.addActionListener(e -> {
            if (!atualizando) {
                atualizando = true;
                try {
                    recarregarAtividades(null);
                } finally {
                    atualizando = false;
                }
                carregarInscritos();
            }
        });
        cbAtividade.addActionListener(e -> {
            if (!atualizando) {
                carregarInscritos();
            }
        });

        for (JTable t : new JTable[]{tabelaMinhas, tabelaInscritos}) {
            t.setAutoCreateRowSorter(true);
            t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            t.setFillsViewportHeight(true);
        }

        add(montarFormulario(), BorderLayout.NORTH);
        add(montarTabelas(), BorderLayout.CENTER);
    }

    private JPanel montarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Nova inscrição"));
        celula(p, 0, 0, new JLabel("Participante:"), 0);
        celula(p, 1, 0, cbParticipante, 3);
        celula(p, 0, 1, new JLabel("Edição:"), 0);
        celula(p, 1, 1, cbEdicao, 1);
        celula(p, 2, 1, new JLabel("Atividade:"), 0);
        celula(p, 3, 1, cbAtividade, 2);
        JButton inscrever = new JButton("Inscrever");
        inscrever.addActionListener(e -> inscrever());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        rodape.add(inscrever);
        rodape.add(lbVagas);
        celula(p, 1, 2, rodape, 3);
        return p;
    }

    private static void celula(JPanel painel, int x, int y, JComponent c, double pesoX) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.weightx = pesoX;
        g.insets = new Insets(3, 4, 3, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = pesoX > 0 ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        if (y == 0 || y == 2) {
            g.gridwidth = 3; // linhas de largura total (a partir da coluna 1)
        }
        painel.add(c, g);
    }

    private JPanel montarTabelas() {
        JPanel superior = new JPanel(new BorderLayout(0, 4));
        superior.setBorder(new TitledBorder("Inscrições do participante selecionado"));
        superior.add(new JScrollPane(tabelaMinhas), BorderLayout.CENTER);
        JButton cancelar = new JButton("Cancelar inscrição selecionada");
        cancelar.addActionListener(e -> cancelar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        botoes.add(cancelar);
        superior.add(botoes, BorderLayout.SOUTH);

        JPanel inferior = new JPanel(new BorderLayout());
        inferior.setBorder(new TitledBorder("Inscritos na atividade selecionada"));
        inferior.add(new JScrollPane(tabelaInscritos), BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 8));
        centro.add(superior);
        centro.add(inferior);
        return centro;
    }

    // dados

    @Override
    public void atualizar() {
        atualizando = true;
        try {
            Participante p = (Participante) cbParticipante.getSelectedItem();
            Edicao ed = (Edicao) cbEdicao.getSelectedItem();
            Atividade at = (Atividade) cbAtividade.getSelectedItem();

            cbParticipante.removeAllItems();
            for (Participante x : mostra.listarParticipantes()) {
                cbParticipante.addItem(x);
            }
            if (p != null) {
                cbParticipante.setSelectedItem(p);
            }

            cbEdicao.removeAllItems();
            List<Edicao> edicoes = new ArrayList<>(mostra.getEvento().getEdicoes());
            edicoes.sort(Comparator.comparingInt(Edicao::getAno));
            for (Edicao e : edicoes) {
                cbEdicao.addItem(e);
            }
            if (ed != null) {
                cbEdicao.setSelectedItem(ed);
            }
            recarregarAtividades(at);
        } finally {
            atualizando = false;
        }
        carregarMinhas();
        carregarInscritos();
    }

    private void recarregarAtividades(Atividade manter) {
        cbAtividade.removeAllItems();
        Edicao ed = (Edicao) cbEdicao.getSelectedItem();
        if (ed != null) {
            List<Atividade> lista = new ArrayList<>(ed.listarAtividades());
            lista.sort(Comparator.comparing(Atividade::getData).thenComparing(Atividade::getHoraInicio));
            for (Atividade a : lista) {
                cbAtividade.addItem(a);
            }
        }
        if (manter != null) {
            cbAtividade.setSelectedItem(manter);
        }
    }

    private void carregarMinhas() {
        modeloMinhas.setRowCount(0);
        minhas.clear();
        Participante p = (Participante) cbParticipante.getSelectedItem();
        if (p == null) {
            return;
        }
        try {
            for (Inscricao i : mostra.consultarInscricoes(p.getId())) {
                minhas.add(i);
                Atividade a = i.getAtividade();
                Edicao e = a.getEdicao();
                modeloMinhas.addRow(new Object[]{i.getId(), e == null ? "-" : String.valueOf(e.getAno()),
                        a.getTitulo(), Textos.DATA_HORA.format(i.getDataHora()),
                        i.isAtiva() ? "Ativa" : "Cancelada"});
            }
        } catch (RuntimeException ex) {
            Mensagens.erro(this, ex);
        }
    }

    private void carregarInscritos() {
        modeloInscritos.setRowCount(0);
        Atividade a = (Atividade) cbAtividade.getSelectedItem();
        if (a == null) {
            lbVagas.setText(" ");
            return;
        }
        for (Inscricao i : a.getInscricoes()) {
            modeloInscritos.addRow(new Object[]{i.getId(), i.getParticipante().getNome(),
                    Textos.DATA_HORA.format(i.getDataHora()), i.isAtiva() ? "Ativa" : "Cancelada"});
        }
        lbVagas.setText("Vagas ocupadas: " + a.contarInscritos() + "/" + a.getVagas()
                + (a.isCancelada() ? " - atividade cancelada" : (a.temVagas() ? "" : " - sem vagas")));
        cbAtividade.repaint(); // o texto do item mostra [esgotada]/[cancelada]
    }

    // acoes

    private void inscrever() {
        Participante p = (Participante) cbParticipante.getSelectedItem();
        Edicao ed = (Edicao) cbEdicao.getSelectedItem();
        Atividade at = (Atividade) cbAtividade.getSelectedItem();
        if (p == null || ed == null || at == null) {
            Mensagens.aviso(this, "Selecione participante, edição e atividade.");
            return;
        }
        Mensagens.tentar(this, gravarDados, () -> {
            Inscricao i = mostra.inscrever(p.getId(), ed.getAno(), at.getId());
            return "Inscrição #" + i.getId() + " realizada: " + p.getNome() + " em \"" + at.getTitulo() + "\".";
        });
        carregarMinhas();
        carregarInscritos();
    }

    private void cancelar() {
        int visivel = tabelaMinhas.getSelectedRow();
        if (visivel < 0) {
            Mensagens.aviso(this, "Selecione uma inscrição na tabela de cima.");
            return;
        }
        Inscricao i = minhas.get(tabelaMinhas.convertRowIndexToModel(visivel));
        if (!i.isAtiva()) {
            Mensagens.aviso(this, "Esta inscrição já está cancelada.");
            return;
        }
        if (!Mensagens.confirmar(this, "Cancelar a inscrição #" + i.getId() + " em \""
                + i.getAtividade().getTitulo() + "\"?")) {
            return;
        }
        Mensagens.executar(this, gravarDados, "Inscrição cancelada com sucesso.", () -> mostra.cancelarInscricao(i.getId()));
        carregarMinhas();
        carregarInscritos();
    }
}
