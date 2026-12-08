package ufcmostra.excecao;

/** Campo obrigatório vazio, e-mail malformado, argumento nulo etc. */
public class DadosInvalidosException extends UFCMostraException {
    public DadosInvalidosException(String mensagem) { super(mensagem); }
}
