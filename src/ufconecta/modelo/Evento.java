package ufconecta.modelo;
//VICTOR

import java.util.ArrayList;
import java.util.List;
import ufconecta.excecao.RegraNegocioException;

// Representa o evento como umtodo
public class Evento {
    private String nome;
    private String descricao;
    // Reúne as edições cadastradas para este evento.
    private List<Edicao> edicoes;

    // Inicializa os dados do evento e cria uma lista vazia
    public Evento(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
        this.edicoes = new ArrayList<>();
    }

    // ceita somente edições válidas
    public void adicionarEdicao(Edicao edicao) {
        if (edicao == null) {
            throw new RegraNegocioException("Edição inválida ou duplicada.");
        }
        // verifica os dois critérios de duplicidade
        for (Edicao cadastrada : edicoes) {
            if (cadastrada.getAno() == edicao.getAno() || cadastrada.getId() == edicao.getId()) {
                throw new RegraNegocioException("Edição inválida ou duplicada.");
            }
        }
        edicoes.add(edicao);
    }

    // percorre as edições e devolve a primeira que corresponde ao ano
    public Edicao buscarEdicao(int ano) {
        for (Edicao edicao : edicoes) {
            if (edicao.getAno() == ano) {
                return edicao;
            }
        }
        //  sinaliza que o ano não foi encontrado.
        return null;
    }

    // Devolve uma cópia da lista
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