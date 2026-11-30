package ufconecta.repositorio;

import java.util.List;

public interface Repositorio<K, T> {
    void cadastrar(K id, T entidade);
    T buscar(K id);
    List<T> listar();
    void remover(K id);
}
