package ufconecta.persistencia;

import ufconecta.excecao.UFConectaException;

/** Falha ao ler, interpretar ou gravar o arquivo de dados. */
public class PersistenciaException extends UFConectaException {
    public PersistenciaException(String mensagem) { super(mensagem); }
}
