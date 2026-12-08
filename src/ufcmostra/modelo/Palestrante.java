package ufcmostra.modelo;

import java.util.Objects;
import ufcmostra.excecao.DadosInvalidosException;

/**
 * Pessoa que conduz uma atividade (palestra, oficina, mesa-redonda).
 * Não é um Participante: o palestrante pode ser convidado externo à UFC.
 * Dois palestrantes com o mesmo e-mail são considerados o mesmo.
 */
public class Palestrante implements Certificavel {

    private String nome;
    private String email;
    private String instituicao;
    private String miniBio; // opcional ("" quando não informada)

    public Palestrante(String nome, String email, String instituicao, String miniBio) {
        this.nome = exigirTexto(nome, "nome do palestrante");
        this.email = validarEmail(email);
        this.instituicao = exigirTexto(instituicao, "instituição");
        this.miniBio = (miniBio == null) ? "" : miniBio.trim();
    }

    // Sobrecarga: palestrante sem mini-biografia
    public Palestrante(String nome, String email, String instituicao) {
        this(nome, email, instituicao, null);
    }

    // Permite que um Professor da casa seja palestrante (antes isso era feito
    // com "Professor implements Palestrante"). A instituição vem da unidade dele.
    public static Palestrante de(Professor professor) {
        if (professor == null) {
            throw new DadosInvalidosException("Professor é obrigatório.");
        }
        return new Palestrante(professor.getNome(), professor.getEmail(), professor.getUnidade());
    }

    private static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DadosInvalidosException("O campo '" + campo + "' é obrigatório.");
        }
        return valor.trim();
    }

    // Mesma regra de formato usada em Participante
    private static String validarEmail(String email) {
        String e = exigirTexto(email, "e-mail");
        if (!e.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new DadosInvalidosException("E-mail inválido: " + e);
        }
        return e;
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getInstituicao() { return instituicao; }
    public String getMiniBio() { return miniBio; }

    // Implementação de Certificavel
    @Override
    public String getNomeCertificado() { return nome; }

    @Override
    public String getPapelCertificado() { return "Palestrante"; }

    @Override
    public String getEmailCertificado() { return email; }

    // Igualdade pelo e-mail, ignorando maiúsculas/minúsculas
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Palestrante)) return false;
        return email.equalsIgnoreCase(((Palestrante) o).email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email.toLowerCase());
    }

    @Override
    public String toString() {
        return nome + " (" + instituicao + ")";
    }
}
