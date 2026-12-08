package ufcmostra.modelo;

import java.time.LocalDate;
import ufcmostra.excecao.DadosInvalidosException;

/**
 * Certificado emitido para alguém que participou do evento.
 * Guarda quem recebeu, em qual edição, o motivo e a carga horária.
 */
public class Certificado {

    private final int numero;
    private final Certificavel titular;
    private final Edicao edicao;
    private final String papel; // papel neste certificado (ex.: Estudante, Autor)
    private final String referencia; // atividade ou serviço prestado
    private final double cargaHoraria; // em horas; 0 quando não se aplica
    private final LocalDate emissao;

    // Sobrecarga: o papel é o do próprio titular
    public Certificado(int numero, Certificavel titular, Edicao edicao, String referencia,
                       double cargaHoraria, LocalDate emissao) {
        this(numero, titular, edicao, referencia, cargaHoraria, emissao,
                titular == null ? null : titular.getPapelCertificado());
    }

    public Certificado(int numero, Certificavel titular, Edicao edicao, String referencia,
                       double cargaHoraria, LocalDate emissao, String papel) {
        if (titular == null || edicao == null || emissao == null || papel == null || papel.isBlank()
                || referencia == null || referencia.isBlank() || cargaHoraria < 0) {
            throw new DadosInvalidosException("Dados inválidos para emitir o certificado.");
        }
        this.numero = numero;
        this.titular = titular;
        this.edicao = edicao;
        this.papel = papel.trim();
        this.referencia = referencia.trim();
        this.cargaHoraria = cargaHoraria;
        this.emissao = emissao;
    }

    // Código de validação, por exemplo UFC-2027-0003
    public String getCodigo() {
        return String.format("UFC-%d-%04d", edicao.getAno(), numero);
    }

    public int getNumero() { return numero; }
    public Certificavel getTitular() { return titular; }
    public Edicao getEdicao() { return edicao; }
    public String getPapel() { return papel; }
    public String getReferencia() { return referencia; }
    public double getCargaHoraria() { return cargaHoraria; }
    public LocalDate getEmissao() { return emissao; }

    // Texto completo, pronto para impressão
    public String getTexto() {
        String carga = cargaHoraria > 0
                ? String.format(", com carga horária de %.1f h", cargaHoraria).replace('.', ',')
                : "";
        return String.format("Certificamos que %s participou de \"%s\" no UFCMostra %d, na condição de %s%s.",
                titular.getNomeCertificado(), referencia, edicao.getAno(),
                papel.toLowerCase(), carga);
    }

    // Dois certificados são iguais quando têm o mesmo titular, edição e referência
    public boolean mesmoQue(Certificavel outroTitular, Edicao outraEdicao, String outraReferencia) {
        return titular.equals(outroTitular) && edicao.getAno() == outraEdicao.getAno()
                && referencia.equalsIgnoreCase(outraReferencia);
    }

    @Override
    public String toString() {
        return getCodigo() + " | " + titular.getNomeCertificado() + " | "
                + papel + " | " + referencia;
    }
}
