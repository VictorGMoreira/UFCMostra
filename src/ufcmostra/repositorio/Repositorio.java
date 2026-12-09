package ufcmostra.repositorio;

import java.util.List;

// Contrato usado pelo serviço para acessar os cadastros. K é o tipo do ID e T é o tipo da entidade.
public interface Repositorio<K, T> {
    // Registra a entidade usando o identificador recebido.
    void cadastrar(K id, T entidade);
    // Localiza o registro pelo identificador.
    T buscar(K id);
    // Devolve os registros disponíveis para consulta.
    List<T> listar();
    // Retira do cadastro o registro associado ao identificador.
    void remover(K id);
}
