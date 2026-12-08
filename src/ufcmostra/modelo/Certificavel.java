package ufcmostra.modelo;

/**
 * Contrato de quem pode receber certificado no UFCMostra.
 * Participante (estudante/professor), Palestrante e Avaliador implementam esta
 * interface, mesmo não tendo uma superclasse em comum.
 */
public interface Certificavel {

    // Nome que será impresso no certificado
    String getNomeCertificado();

    // Papel exercido no evento: Estudante, Professor, Palestrante, Avaliador...
    String getPapelCertificado();

    // E-mail para onde o certificado pode ser enviado
    String getEmailCertificado();
}
