package ufconecta.modelo;

import java.util.ArrayList;
import java.util.List;
import ufconecta.excecao.RegraNegocioException;

public class Evento {
    private String nome;
    private String descricao;
    private List<Edicao> edicoes;

    public Evento(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
        this.edicoes = new ArrayList<>();
    }

    public void adicionarEdicao(Edicao edicao) {
        if (edicao == null) {
            throw new RegraNegocioException("Edição inválida ou duplicada.");
        }
        for (Edicao cadastrada : edicoes) {
            if (cadastrada.getAno() == edicao.getAno() || cadastrada.getId() == edicao.getId()) {
                throw new RegraNegocioException("Edição inválida ou duplicada.");
            }
        }
        edicoes.add(edicao);
    }

    public Edicao buscarEdicao(int ano) {
        for (Edicao edicao : edicoes) {
            if (edicao.getAno() == ano) {
                return edicao;
            }
        }
        return null;
    }

    public List<Edicao> getEdicoes() {
        return new ArrayList<>(edicoes);
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }
}