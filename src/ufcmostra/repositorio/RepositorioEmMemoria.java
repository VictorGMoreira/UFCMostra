package ufcmostra.repositorio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ufcmostra.excecao.EntidadeNaoEncontradaException;
import ufcmostra.excecao.RegraNegocioException;

// Implementa o cadastro em memória, com uma entrada no mapa para cada identificador.
public class RepositorioEmMemoria<K, T> implements Repositorio<K, T> {
    // O LinkedHashMap preserva a ordem de cadastro ao listar os registros.
    private final Map<K, T> dados = new LinkedHashMap<>();

    public void cadastrar(K id, T entidade) {
        // Insere apenas quando o ID está livre, preservando o registro anterior em caso de duplicidade.
        if (dados.putIfAbsent(id, entidade) != null) {
            throw new RegraNegocioException("Identificador já cadastrado: " + id);
        }
    }

    public T buscar(K id) {
        T entidade = dados.get(id);
        // Sinaliza uma busca sem resultado para que o serviço ou a interface possa tratar o erro.
        if (entidade == null) {
            throw new EntidadeNaoEncontradaException("Identificador não encontrado: " + id);
        }
        return entidade;
    }

    public List<T> listar() {
        // A lista retornada é independente do mapa e não permite inclusão ou remoção de itens.
        return List.copyOf(dados.values());
    }

    public void remover(K id) {
        // Reutiliza a busca para sinalizar um ID inexistente antes de tentar remover.
        buscar(id);
        dados.remove(id);
    }
}
