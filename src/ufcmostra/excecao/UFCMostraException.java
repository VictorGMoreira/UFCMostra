package ufcmostra.excecao;

/** Raiz das exceções do sistema (não verificada, para não poluir as assinaturas). */
public class UFCMostraException extends RuntimeException {
    public UFCMostraException(String mensagem) { super(mensagem); }
}
