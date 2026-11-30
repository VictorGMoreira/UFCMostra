package ufconecta.modelo;

import java.util.ArrayList;
import java.util.List;
import ufconecta.excecao.RegraNegocioException;

// Representa o evento como um todo. Cada ano cadastrado tem uma edição.
public class Evento {
    private String nome;
    private String descricao;
    // Reúne as edições cadastradas para este evento.
    private List<Edicao> edicoes;

    // Inicializa os dados do evento e cria uma lista vazia para suas edições.
    public Evento(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
        this.edicoes = new ArrayList<>();
    }

    // Aceita somente edições válidas, com ano e identificador únicos no evento.
    public void adicionarEdicao(Edicao edicao) {
        if (edicao == null) {
            throw new RegraNegocioException("Edição inválida ou duplicada.");
        }
        // Verifica os dois critérios de duplicidade antes de alterar a lista.
        for (Edicao cadastrada : edicoes) {
            if (cadastrada.getAno() == edicao.getAno() || cadastrada.getId() == edicao.getId()) {
                throw new RegraNegocioException("Edição inválida ou duplicada.");
            }
        }
        edicoes.add(edicao);
    }

    // Percorre as edições e devolve a primeira que corresponde ao ano solicitado.
    public Edicao buscarEdicao(int ano) {
        for (Edicao edicao : edicoes) {
            if (edicao.getAno() == ano) {
                return edicao;
            }
        }
        // Ao chegar ao fim da lista, sinaliza que o ano não foi encontrado.
        return null;
    }

    // Devolve uma cópia da lista. Remover um item da cópia não altera o cadastro.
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