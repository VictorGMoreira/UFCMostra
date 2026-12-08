package ufcmostra.persistencia;

import ufcmostra.excecao.UFCMostraException;

/** Falha ao ler, interpretar ou gravar o arquivo de dados. */
public class PersistenciaException extends UFCMostraException {
    public PersistenciaException(String mensagem) { super(mensagem); }
}
