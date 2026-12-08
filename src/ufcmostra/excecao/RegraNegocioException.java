package ufcmostra.excecao;

/** Violação de regra: duplicidade, sem vagas, atividade cancelada, remoção com vínculos... */
public class RegraNegocioException extends UFCMostraException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
