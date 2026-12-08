package ufcmostra.excecao;

/** Participante, inscrição ou outro registro inexistente. */
public class EntidadeNaoEncontradaException extends UFCMostraException {
    public EntidadeNaoEncontradaException(String mensagem) { super(mensagem); }
}
