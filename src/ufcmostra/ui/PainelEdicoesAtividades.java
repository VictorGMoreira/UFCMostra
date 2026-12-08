package ufcmostra.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import ufcmostra.excecao.DadosInvalidosException;
import ufcmostra.modelo.Apresentacao;
import ufcmostra.modelo.Atividade;
import ufcmostra.modelo.Edicao;
import ufcmostra.modelo.MesaRedonda;
import ufcmostra.modelo.Oficina;
import ufcmostra.modelo.Palestra;
import ufcmostra.modelo.Palestrante;
import ufcmostra.servico.MostraService;

/* Aba de edições do evento e de suas atividades. */
public class PainelEdicoesAtividades extends JPanel implements Atualizavel {

    private static final String[] MODALIDADES = {"Palestra", "Oficina", "Mesa-redonda", "Apresentação"};

    private final MostraService mostra;
    private final Runnable gravarDados;
    private final JComboBox<Edicao> cbEdicao = new JComboBox<>();
    private final JLabel lbPeriodo = new JLabel(" ");
    private final JComboBox<String> cbTipo = new JComboBox<>(
            new String[]{"Todas", "Palestra", "Oficina", "Mesa-redonda", "Apresentação"});
    private final JTextField tfDe = new JTextField(9);
    private final JTextField tfAte = new JTextField(9);
    private final ModeloTabela modelo = new ModeloTabela(new String[]{
            "ID", "Modalidade", "Título", "Data", "Início", "Fim", "Local", "Inscritos", "Situação", "Palestrantes"},
            Integer.class);
    private final JTable tabela = new JTable(modelo);
    private final List<Atividade> linhas = new ArrayList<>(); // mesma ordem do modelo
    private boolean atualizando;

    public PainelEdicoesAtividades(MostraService mostra, Runnable gravarDados) {
        super(new BorderLayout(8, 8));
        this.mostra = mostra;
        this.gravarDados = gravarDados;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        cbEdicao.setRenderer(Textos.renderer());
        cbEdicao.addActionListener(e -> {
            if (!atualizando) {
                carregar();
            }
        });
        tabela.setAutoCreateRowSorter(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);

        add(montarTopo(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(montarBotoes(), BorderLayout.SOUTH);
    }

    private JPanel montarTopo() {
        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        linha1.add(new JLabel("Edição:"));
        linha1.add(cbEdicao);
        JButton nova = new JButton("Nova edição...");
        nova.addActionListener(e -> novaEdicao());
        linha1.add(nova);
        linha1.add(lbPeriodo);

        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        linha2.add(new JLabel("Modalidade:"));
        linha2.add(cbTipo);
        linha2.add(new JLabel("De (AAAA-MM-DD):"));
        linha2.add(tfDe);
        linha2.add(new JLabel("Até:"));
        linha2.add(tfAte);
        JButton filtrar = new JButton("Filtrar");
        filtrar.addActionListener(e -> carregar());
        JButton limpar = new JButton("Limpar filtros");
        limpar.addActionListener(e -> {
            tfDe.setText("");
            tfAte.setText("");
            cbTipo.setSelectedIndex(0);
            carregar();
        });
        linha2.add(filtrar);
        linha2.add(limpar);

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.add(linha1);
        topo.add(linha2);
        return topo;
    }

    private JPanel montarBotoes() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        p.add(botao("Nova atividade...", this::novaAtividade));
        p.add(botao("Editar...", this::editarAtividade));
        p.add(botao("Cancelar atividade", this::cancelarAtividade));
        p.add(botao("Remover da edição", this::removerAtividade));
        p.add(botao("Período de inscrição...", this::definirPeriodo));
        p.add(botao("Adicionar palestrante...", this::adicionarPalestrante));
        p.add(botao("Atualizar", this::atualizar));
        return p;
    }

    private JButton botao(String texto, Runnable acao) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> acao.run());
        return b;
    }

    // dados

    @Override
    public void atualizar() {
        Edicao selecionada = edicaoSelecionada();
        atualizando = true;
        try {
            cbEdicao.removeAllItems();
            List<Edicao> edicoes = new ArrayList<>(mostra.getEvento().getEdicoes());
            edicoes.sort(Comparator.comparingInt(Edicao::getAno));
            for (Edicao e : edicoes) {
                cbEdicao.addItem(e);
            }
            if (selecionada != null) {
                cbEdicao.setSelectedItem(selecionada);
            }
        } finally {
            atualizando = false;
        }
        carregar();
    }

    private Edicao edicaoSelecionada() {
        return (Edicao) cbEdicao.getSelectedItem();
    }

    private Atividade atividadeSelecionada() {
        int visivel = tabela.getSelectedRow();
        if (visivel < 0) {
            return null;
        }
        return linhas.get(tabela.convertRowIndexToModel(visivel));
    }

    private void carregar() {
        modelo.setRowCount(0);
        linhas.clear();
        Edicao ed = edicaoSelecionada();
        if (ed == null) {
            lbPeriodo.setText("Nenhuma edição cadastrada. Use \"Nova edição...\".");
            return;
        }
        lbPeriodo.setText("Período: " + ed.getDataInicio() + " a " + ed.getDataFim());
        try {
            String de = tfDe.getText().trim();
            String ate = tfAte.getText().trim();
            List<Atividade> base;
            if (de.isEmpty() && ate.isEmpty()) {
                base = ed.listarAtividades();
            } else {
                LocalDate inicio = de.isEmpty() ? ed.getDataInicio() : LocalDate.parse(de);
                LocalDate fim = ate.isEmpty() ? ed.getDataFim() : LocalDate.parse(ate);
                base = ed.listarAtividades(inicio, fim);
            }
            String tipo = (String) cbTipo.getSelectedItem();
            for (Atividade a : base) {
                if (tipo != null && !tipo.equals("Todas") && !tipo.equalsIgnoreCase(a.getTipo())) {
                    continue;
                }
                linhas.add(a);
                modelo.addRow(new Object[]{a.getId(), a.getTipo(), a.getTitulo(), a.getData(),
                        a.getHoraInicio(), a.getHoraFim(), a.getLocal(),
                        a.contarInscritos() + "/" + a.getVagas(), Textos.situacao(a), palestrantes(a)});
            }
        } catch (DateTimeParseException e) {
            Mensagens.erro(this, e);
        }
    }

    private static String palestrantes(Atividade a) {
        return a.getPalestrantes().stream().map(Palestrante::getNome).collect(Collectors.joining(", "));
    }

    private static int proximoId(Edicao ed) {
        int maior = 0;
        for (Atividade a : ed.listarAtividades()) {
            maior = Math.max(maior, a.getId());
        }
        return maior + 1;
    }

    // Açoes

    private void novaEdicao() {
        Formulario f = new Formulario();
        JTextField ano = f.campo("Ano", String.valueOf(LocalDate.now().getYear()));
        JTextField inicio = f.campo("Início (AAAA-MM-DD)", "");
        JTextField fim = f.campo("Fim (AAAA-MM-DD)", "");
        JTextField descricao = f.campo("Descrição", "");
        if (!f.exibir(this, "Nova edição")) {
            return;
        }
        boolean ok = Mensagens.executar(this, gravarDados, "Edição cadastrada com sucesso.", () -> {
            int a = Integer.parseInt(Formulario.t(ano));
            // Mesma convenção do terminal: o identificador da edição é o próprio ano.
            mostra.getEvento().adicionarEdicao(new Edicao(a, a, LocalDate.parse(Formulario.t(inicio)),
                    LocalDate.parse(Formulario.t(fim)), Formulario.t(descricao)));
        });
        if (ok) {
            atualizar();
            cbEdicao.setSelectedItem(mostra.getEvento().buscarEdicao(Integer.parseInt(Formulario.t(ano))));
        }
    }

    private void novaAtividade() {
        Edicao ed = edicaoSelecionada();
        if (ed == null) {
            Mensagens.aviso(this, "Cadastre ou selecione uma edição primeiro.");
            return;
        }
        Formulario f = new Formulario();
        JComboBox<String> modalidade = f.adicionar("Modalidade", new JComboBox<>(MODALIDADES));
        JTextField id = f.campo("Identificador", String.valueOf(proximoId(ed)));
        JTextField titulo = f.campo("Título", "");
        JTextField descricao = f.campo("Descrição", "");
        JTextField local = f.campo("Local", "");
        JTextField data = f.campo("Data (AAAA-MM-DD)", ed.getDataInicio().toString());
        JTextField inicio = f.campo("Início (HH:MM)", "");
        JTextField fim = f.campo("Fim (HH:MM)", "");
        JTextField vagas = f.campo("Vagas", "");
        if (!f.exibir(this, "Nova atividade em " + ed.getAno())) {
            return;
        }
        boolean ok = Mensagens.executar(this, gravarDados, "Atividade cadastrada com sucesso.", () -> {
            int codigo = Integer.parseInt(Formulario.t(id));
            String tit = Formulario.t(titulo);
            String desc = Formulario.t(descricao);
            String loc = Formulario.t(local);
            LocalDate dia = LocalDate.parse(Formulario.t(data));
            LocalTime ini = LocalTime.parse(Formulario.t(inicio));
            LocalTime fi = LocalTime.parse(Formulario.t(fim));
            int qtd = Integer.parseInt(Formulario.t(vagas));
            Atividade nova = switch (modalidade.getSelectedIndex()) {
                case 0 -> new Palestra(codigo, tit, desc, loc, dia, ini, fi, qtd);
                case 1 -> new Oficina(codigo, tit, desc, loc, dia, ini, fi, qtd);
                case 2 -> new MesaRedonda(codigo, tit, desc, loc, dia, ini, fi, qtd);
                case 3 -> new Apresentacao(codigo, tit, desc, loc, dia, ini, fi, qtd);
                default -> throw new DadosInvalidosException("Modalidade inválida.");
            };
            ed.adicionarAtividade(nova);
        });
        if (ok) {
            carregar();
        }
    }

    private void editarAtividade() {
        Atividade a = atividadeSelecionada();
        if (a == null) {
            Mensagens.aviso(this, "Selecione uma atividade na tabela.");
            return;
        }
        Formulario f = new Formulario();
        f.campo("Modalidade", a.getTipo()).setEnabled(false);
        JTextField titulo = f.campo("Título", a.getTitulo());
        JTextField descricao = f.campo("Descrição", a.getDescricao());
        JTextField local = f.campo("Local", a.getLocal());
        JTextField data = f.campo("Data (AAAA-MM-DD)", a.getData().toString());
        JTextField inicio = f.campo("Início (HH:MM)", a.getHoraInicio().toString());
        JTextField fim = f.campo("Fim (HH:MM)", a.getHoraFim().toString());
        JTextField vagas = f.campo("Vagas", String.valueOf(a.getVagas()));
        if (!f.exibir(this, "Editar atividade #" + a.getId())) {
            return;
        }
        boolean ok = Mensagens.executar(this, gravarDados, "Atividade atualizada com sucesso.", () ->
                a.editar(Formulario.t(titulo), Formulario.t(descricao), Formulario.t(local),
                        LocalDate.parse(Formulario.t(data)), LocalTime.parse(Formulario.t(inicio)),
                        LocalTime.parse(Formulario.t(fim)), Integer.parseInt(Formulario.t(vagas))));
        if (ok) {
            carregar();
        }
    }

    private void cancelarAtividade() {
        Atividade a = atividadeSelecionada();
        if (a == null) {
            Mensagens.aviso(this, "Selecione uma atividade na tabela.");
            return;
        }
        if (!Mensagens.confirmar(this, "Cancelar a atividade \"" + a.getTitulo()
                + "\"? As inscrições dela também serão canceladas.")) {
            return;
        }
        Mensagens.executar(this, gravarDados, "Atividade cancelada.", a::cancelar);
        carregar();
    }

    private void removerAtividade() {
        Atividade a = atividadeSelecionada();
        Edicao ed = edicaoSelecionada();
        if (a == null || ed == null) {
            Mensagens.aviso(this, "Selecione uma atividade na tabela.");
            return;
        }
        if (!Mensagens.confirmar(this, "Remover \"" + a.getTitulo()
                + "\" da edição? As inscrições serão canceladas.")) {
            return;
        }
        Mensagens.executar(this, gravarDados, "Atividade removida da edição.", () -> ed.removerAtividade(a));
        carregar();
    }

    private void definirPeriodo() {
        Atividade a = atividadeSelecionada();
        if (a == null) {
            Mensagens.aviso(this, "Selecione uma atividade na tabela.");
            return;
        }
        Formulario f = new Formulario();
        JTextField abertura = f.campo("Abertura (AAAA-MM-DD HH:MM)",
                LocalDateTime.now().withSecond(0).withNano(0).toString().replace('T', ' '));
        JTextField encerramento = f.campo("Encerramento (AAAA-MM-DD HH:MM)",
                a.getData().atTime(a.getHoraInicio()).toString().replace('T', ' '));
        if (!f.exibir(this, "Período de inscrição - " + a.getTitulo())) {
            return;
        }
        Mensagens.executar(this, gravarDados, "Período de inscrição definido.", () ->
                a.definirPeriodoInscricoes(dataHora(abertura), dataHora(encerramento)));
    }

    private static LocalDateTime dataHora(JTextField campo) {
        return LocalDateTime.parse(Formulario.t(campo).replace(' ', 'T'));
    }

    private void adicionarPalestrante() {
        Atividade a = atividadeSelecionada();
        if (a == null) {
            Mensagens.aviso(this, "Selecione uma atividade na tabela.");
            return;
        }
        Formulario f = new Formulario();
        JTextField nome = f.campo("Nome", "");
        JTextField email = f.campo("E-mail", "");
        JTextField instituicao = f.campo("Instituição", "");
        JTextField bio = f.campo("Mini-biografia (opcional)", "");
        if (!f.exibir(this, "Palestrante - " + a.getTitulo())) {
            return;
        }
        boolean ok = Mensagens.executar(this, gravarDados, "Palestrante adicionado.", () ->
                a.adicionarPalestrante(new Palestrante(Formulario.t(nome), Formulario.t(email),
                        Formulario.t(instituicao), Formulario.t(bio))));
        if (ok) {
            carregar();
        }
    }
}
