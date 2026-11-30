package ufconecta.repositorio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ufconecta.excecao.EntidadeNaoEncontradaException;
import ufconecta.excecao.RegraNegocioException;

public class RepositorioEmMemoria<K, T> implements Repositorio<K, T> {
    private final Map<K, T> dados = new LinkedHashMap<>();

    public void cadastrar(K id, T entidade) {
        if (dados.putIfAbsent(id, entidade) != null) {
            throw new RegraNegocioException("Identificador já cadastrado: " + id);
        }
    }

    public T buscar(K id) {
        T entidade = dados.get(id);
        if (entidade == null) {
            throw new EntidadeNaoEncontradaException("Identificador não encontrado: " + id);
        }
        return entidade;
    }

    public List<T> listar() {
        return List.copyOf(dados.values());
    }

    public void remover(K id) {
        buscar(id);
        dados.remove(id);
    }
}
