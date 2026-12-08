package ufcmostra.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import ufcmostra.excecao.DadosInvalidosException;
import ufcmostra.modelo.Estudante;
import ufcmostra.modelo.Participante;
import ufcmostra.modelo.Professor;
import ufcmostra.servico.MostraService;

/* Aba de cadastro de participantes (estudantes e professores). */
public class PainelParticipantes extends JPanel implements Atualizavel {

    private final MostraService mostra;
    private final Runnable gravarDados;
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Estudante", "Professor"});
    private final JTextField tfId = new JTextField();
    private final JTextField tfNome = new JTextField();
    private final JTextField tfEmail = new JTextField();
    private final JTextField tfCurso = new JTextField();
    private final JTextField tfUnidade = new JTextField();
    private final JLabel lbExtra1 = new JLabel();
    private final JLabel lbExtra2 = new JLabel();
    private final JTextField tfExtra1 = new JTextField();
    private final JTextField tfExtra2 = new JTextField();
    private final JTextField tfBusca = new JTextField(18);

    private final ModeloTabela modelo = new ModeloTabela(
            new String[]{"Papel", "ID", "Nome", "E-mail", "Curso", "Unidade", "Detalhes"});
    private final JTable tabela = new JTable(modelo);
    private final TableRowSorter<ModeloTabela> ordenador = new TableRowSorter<>(modelo);
    private final List<Participante> linhas = new ArrayList<>(); // mesma ordem do modelo
    private boolean carregando;

    public PainelParticipantes(MostraService mostra, Runnable gravarDados) {
        super(new BorderLayout(8, 8));
        this.mostra = mostra;
        this.gravarDados = gravarDados;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        tabela.setRowSorter(ordenador);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !carregando) {
                aoSelecionar();
            }
        });
        cbTipo.addActionListener(e -> atualizarRotulos());
        tfBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        add(montarFormulario(), BorderLayout.NORTH);
        add(montarTabela(), BorderLayout.CENTER);
        atualizarRotulos();
    }

    private JPanel montarFormulario() {
        JPanel campos = new JPanel(new GridLayout(4, 4, 8, 6));
        campos.add(new JLabel("Tipo:"));
        campos.add(cbTipo);
        campos.add(new JLabel("Identificador:"));
        campos.add(tfId);
        campos.add(new JLabel("Nome:"));
        campos.add(tfNome);
        campos.add(new JLabel("E-mail:"));
        campos.add(tfEmail);
        campos.add(new JLabel("Curso:"));
        campos.add(tfCurso);
        campos.add(new JLabel("Unidade:"));
        campos.add(tfUnidade);
        campos.add(lbExtra1);
        campos.add(tfExtra1);
        campos.add(lbExtra2);
        campos.add(tfExtra2);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        botoes.add(botao("Cadastrar", this::cadastrar));
        botoes.add(botao("Salvar alterações", this::salvar));
        botoes.add(botao("Remover", this::remover));
        botoes.add(botao("Novo / limpar", this::limpar));

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(new TitledBorder("Dados do participante (selecione uma linha para editar)"));
        painel.add(campos, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarTabela() {
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        busca.add(new JLabel("Buscar:"));
        busca.add(tfBusca);
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        painel.add(busca, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JButton botao(String texto, Runnable acao) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> acao.run());
        return b;
    }

    // dados

    @Override
    public void atualizar() {
        Participante antes = selecionado();
        carregando = true;
        try {
            modelo.setRowCount(0);
            linhas.clear();
            for (Participante p : mostra.listarParticipantes()) {
                linhas.add(p);
                modelo.addRow(new Object[]{p.getPapel(), p.getId(), p.getNome(), p.getEmail(),
                        p.getCurso(), p.getUnidade(), detalhes(p)});
            }
        } finally {
            carregando = false;
        }
        if (antes != null) {
            int indice = linhas.indexOf(antes);
            if (indice >= 0) {
                int visivel = tabela.convertRowIndexToView(indice);
                if (visivel >= 0) {
                    tabela.setRowSelectionInterval(visivel, visivel);
                }
            }
        }
    }

    private static String detalhes(Participante p) {
        if (p instanceof Estudante e) {
            return "Mat. " + e.getMatricula() + ", " + e.getSemestre() + "º semestre";
        }
        if (p instanceof Professor pr) {
            return "SIAPE " + pr.getSiape() + ", " + pr.getDepartamento();
        }
        return "";
    }

    private Participante selecionado() {
        int visivel = tabela.getSelectedRow();
        if (visivel < 0) {
            return null;
        }
        return linhas.get(tabela.convertRowIndexToModel(visivel));
    }

    private void filtrar() {
        String texto = tfBusca.getText().trim();
        ordenador.setRowFilter(texto.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
    }

    // forms

    private void atualizarRotulos() {
        boolean estudante = cbTipo.getSelectedIndex() == 0;
        lbExtra1.setText(estudante ? "Matrícula:" : "SIAPE:");
        lbExtra2.setText(estudante ? "Semestre:" : "Departamento:");
    }

    /** Preenche o formulário com a linha selecionada (modo edição). */
    private void aoSelecionar() {
        Participante p = selecionado();
        if (p == null) {
            return;
        }
        cbTipo.setSelectedIndex(p instanceof Estudante ? 0 : 1);
        cbTipo.setEnabled(false);
        tfId.setText(p.getId());
        tfId.setEditable(false);
        tfNome.setText(p.getNome());
        tfEmail.setText(p.getEmail());
        tfCurso.setText(p.getCurso());
        tfUnidade.setText(p.getUnidade());
        tfExtra1.setEditable(false); // matrícula e SIAPE não têm alteração no modelo
        if (p instanceof Estudante e) {
            tfExtra1.setText(e.getMatricula());
            tfExtra2.setText(String.valueOf(e.getSemestre()));
        } else if (p instanceof Professor pr) {
            tfExtra1.setText(pr.getSiape());
            tfExtra2.setText(pr.getDepartamento());
        }
    }

    private void modoNovo() {
        cbTipo.setEnabled(true);
        tfId.setEditable(true);
        tfExtra1.setEditable(true);
        for (JTextField campo : new JTextField[]{tfId, tfNome, tfEmail, tfCurso, tfUnidade, tfExtra1, tfExtra2}) {
            campo.setText("");
        }
    }

    private void limpar() {
        carregando = true; // evita que o clearSelection dispare aoSelecionar
        tabela.clearSelection();
        carregando = false;
        modoNovo();
    }

    // acoes

    private void cadastrar() {
        if (selecionado() != null) {
            Mensagens.aviso(this, "Há um participante selecionado. Clique em \"Novo / limpar\" para cadastrar outro.");
            return;
        }
        boolean ok = Mensagens.executar(this, gravarDados, "Participante cadastrado com sucesso.", () -> {
            String id = Formulario.t(tfId);
            String nome = Formulario.t(tfNome);
            String email = Formulario.t(tfEmail);
            String curso = Formulario.t(tfCurso);
            String unidade = Formulario.t(tfUnidade);
            Participante novo;
            if (cbTipo.getSelectedIndex() == 0) {
                novo = new Estudante(id, nome, email, curso, unidade, Formulario.t(tfExtra1),
                        Integer.parseInt(Formulario.t(tfExtra2)));
            } else {
                novo = new Professor(id, nome, email, curso, unidade, Formulario.t(tfExtra1),
                        Formulario.t(tfExtra2));
            }
            mostra.cadastrarParticipante(novo);
        });
        if (ok) {
            atualizar();
            modoNovo();
        }
    }

    private void salvar() {
        Participante p = selecionado();
        if (p == null) {
            Mensagens.aviso(this, "Selecione um participante na tabela para editar.");
            return;
        }
        boolean ok = Mensagens.executar(this, gravarDados, "Participante atualizado com sucesso.", () -> {
            String nome = Formulario.t(tfNome);
            String email = Formulario.t(tfEmail);
            String curso = Formulario.t(tfCurso);
            String unidade = Formulario.t(tfUnidade);
            // Valida o campo específico antes de alterar qualquer dado.
            if (p instanceof Estudante e) {
                int semestre = Integer.parseInt(Formulario.t(tfExtra2));
                if (semestre < 1) {
                    throw new DadosInvalidosException("Semestre deve ser >= 1.");
                }
                p.atualizar(nome, email, curso, unidade);
                e.setSemestre(semestre);
            } else if (p instanceof Professor pr) {
                String departamento = Formulario.t(tfExtra2);
                if (departamento.isEmpty()) {
                    throw new DadosInvalidosException("O campo 'departamento' é obrigatório.");
                }
                p.atualizar(nome, email, curso, unidade);
                pr.setDepartamento(departamento);
            }
        });
        if (ok) {
            atualizar();
        }
    }

    private void remover() {
        Participante p = selecionado();
        if (p == null) {
            Mensagens.aviso(this, "Selecione um participante na tabela.");
            return;
        }
        if (!Mensagens.confirmar(this, "Remover " + p.getNome() + " (" + p.getId() + ")?")) {
            return;
        }
        boolean ok = Mensagens.executar(this, gravarDados, "Participante removido.", () ->
                mostra.removerParticipante(p.getId()));
        if (ok) {
            limpar();
            atualizar();
        }
    }
}
