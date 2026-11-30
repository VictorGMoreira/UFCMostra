package ufconecta.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ufconecta.excecao.DadosInvalidosException;
import ufconecta.excecao.RegraNegocioException;

// Representa uma edição do evento e reúne suas atividades e trabalhos.
public class Edicao {
    private int id;
    private int ano;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String descricao;
    private List<Atividade> atividades;
    private List<Trabalho> trabalhos;

    // Valida o período antes de guardar os dados e inicializar as listas.
    public Edicao(int id, int ano, LocalDate dataInicio, LocalDate dataFim, String descricao) {
        // As duas datas são obrigatórias. Uma edição pode começar e terminar no mesmo dia.
        if (dataInicio == null || dataFim == null || dataFim.isBefore(dataInicio)) {
            throw new DadosInvalidosException("Período da edição inválido.");
        }
        this.id = id;
        this.ano = ano;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.descricao = descricao;
        this.atividades = new ArrayList<>();
        this.trabalhos = new ArrayList<>();
    }

    // Cadastra uma atividade que acontece no período desta edição.
    public void adicionarAtividade(Atividade atividade) {
        if (atividade == null || !contemData(atividade.getData())) {
            throw new DadosInvalidosException("Atividade inválida ou fora do período da edição.");
        }
        // Cada atividade pode estar vinculada a uma única edição.
        if (atividade.getEdicao() != null) {
            throw new RegraNegocioException("Atividade já cadastrada.");
        }
        // O identificador de uma atividade precisa ser único dentro da edição.
        for (Atividade cadastrada : atividades) {
            if (cadastrada.getId() == atividade.getId()) {
                throw new RegraNegocioException("Atividade já cadastrada.");
            }
        }
        // Atualiza os dois lados da relação. A edição guarda a atividade, que passa a apontar para a edição.
        atividades.add(atividade);
        atividade.vincularEdicao(this);
    }

    // Se a atividade estava na lista, cancela suas inscrições e desfaz o vínculo com a edição.
    public void removerAtividade(Atividade atividade) {
        if (atividades.remove(atividade)) {
            atividade.cancelar();
            atividade.vincularEdicao(null);
        }
    }

    // Registra um trabalho que já aponta para esta edição.
    public void adicionarTrabalho(Trabalho trabalho) {
        if (trabalho == null || trabalho.getEdicao() != this) {
            throw new DadosInvalidosException("Trabalho de outra edição ou inválido.");
        }
        // Se o mesmo trabalho já foi cadastrado, preserva o registro existente.
        if (trabalhos.contains(trabalho)) {
            return;
        }
        // Rejeita outro trabalho que tente usar um identificador já cadastrado nesta edição.
        for (Trabalho cadastrado : trabalhos) {
            if (cadastrado.getId() == trabalho.getId()) {
                throw new RegraNegocioException("Identificador de trabalho já cadastrado.");
            }
        }
        trabalhos.add(trabalho);
    }

    // Verifica se a data pertence ao período da edição, incluindo o primeiro e o último dia.
    public boolean contemData(LocalDate data) {
        if (data == null || dataInicio == null || dataFim == null) {
            return false;
        }
        return !data.isBefore(dataInicio) && !data.isAfter(dataFim);
    }

    // A consulta sem filtro devolve uma cópia da lista de atividades.
    public List<Atividade> listarAtividades() {
        return new ArrayList<>(atividades);
    }

    // Esta sobrecarga filtra por modalidade e ignora diferenças de maiúsculas e minúsculas.
    public List<Atividade> listarAtividades(String tipo) {
        List<Atividade> filtradas = new ArrayList<>();
        if (tipo == null) {
            return filtradas;
        }
        for (Atividade atividade : atividades) {
            if (tipo.equalsIgnoreCase(atividade.getTipo())) {
                filtradas.add(atividade);
            }
        }
        return filtradas;
    }

    // Esta sobrecarga inclui atividades entre as duas datas, incluindo os limites.
    public List<Atividade> listarAtividades(LocalDate inicio, LocalDate fim) {
        List<Atividade> filtradas = new ArrayList<>();
        if (inicio == null || fim == null) {
            return filtradas;
        }
        for (Atividade atividade : atividades) {
            LocalDate dataAtividade = atividade.getData();
            if (dataAtividade != null && !dataAtividade.isBefore(inicio) && !dataAtividade.isAfter(fim)) {
                filtradas.add(atividade);
            }
        }
        return filtradas;
    }

    // Monta uma lista apenas com os trabalhos cuja situação é APROVADO.
    public List<Trabalho> listarTrabalhosAprovados() {
        List<Trabalho> aprovados = new ArrayList<>();
        for (Trabalho trabalho : trabalhos) {
            if ("APROVADO".equalsIgnoreCase(trabalho.getSituacao())) {
                aprovados.add(trabalho);
            }
        }
        return aprovados;
    }

    // Os gets
    public int getId() {
        return id;
    }

    public int getAno() {
        return ano;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public String getDescricao() {
        return descricao;
    }

    // Protege a lista interna contra adições e remoções feitas pelo chamador.
    public List<Trabalho> getTrabalhos() {
        return new ArrayList<>(trabalhos);
    }
}
