package ufconecta.modelo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ufconecta.excecao.DadosInvalidosException;
import ufconecta.excecao.RegraNegocioException;

/**
 * Papel de avaliador exercido por um Professor.
 * Guarda os trabalhos atribuídos a ele e as avaliações que já fez.
 * Dois Avaliador do mesmo professor são considerados o mesmo.
 */
public class Avaliador implements Certificavel {

    private int id;
    private Professor professor;
    private List<Avaliacao> avaliacoes = new ArrayList<>();
    private Set<Trabalho> trabalhos = new HashSet<>();

    public Avaliador(int id, Professor professor) {
        if (professor == null) {
            throw new DadosInvalidosException("Professor é obrigatório.");
        }
        this.id = id;
        this.professor = professor;
    }

    // Avalia um trabalho que foi atribuído a este avaliador
    public Avaliacao avaliar(Trabalho trabalho, double nota, String parecer) {
        return avaliar(trabalho, nota, parecer, null);
    }

    // Sobrecarga com a data da avaliação (null = hoje); usada ao recarregar dados salvos
    public Avaliacao avaliar(Trabalho trabalho, double nota, String parecer, java.time.LocalDate data) {
        if (trabalho == null) {
            throw new DadosInvalidosException("Trabalho é obrigatório.");
        }
        if (!trabalhos.contains(trabalho)) {
            throw new RegraNegocioException("Trabalho não atribuído a este avaliador.");
        }
        // O construtor de Avaliacao valida a nota (0 a 10)
        Avaliacao avaliacao = new Avaliacao(
            avaliacoes.size() + 1, trabalho, this, nota, parecer, data
        );
        // Ordem importa: o Trabalho valida primeiro. Se recusar (já avaliou,
        // cancelado...), lança exceção aqui e nada fica gravado neste avaliador.
        trabalho.adicionarAvaliacao(avaliacao);
        registrarAvaliacao(avaliacao);
        return avaliacao;
    }

    // Package-private: só é chamado por avaliar()
    void registrarAvaliacao(Avaliacao avaliacao) {
        if (avaliacao == null) {
            throw new DadosInvalidosException("Avaliação é obrigatória.");
        }
        if (!equals(avaliacao.getAvaliador())) {
            throw new RegraNegocioException("Avaliação pertence a outro avaliador.");
        }
        if (!avaliacoes.contains(avaliacao)) {
            avaliacoes.add(avaliacao);
        }
    }

    // Package-private: quem chama é Trabalho.adicionarAvaliador()
    void atribuirTrabalho(Trabalho trabalho) {
        if (trabalho != null) {
            trabalhos.add(trabalho);
        }
    }

    // Cópia em List; o Set interno fica protegido
    public List<Trabalho> listarTrabalhosAtribuidos() {
        return new ArrayList<>(trabalhos);
    }

    public int getId() { return id; }
    public Professor getProfessor() { return professor; }
    public List<Avaliacao> getAvaliacoes() { return new ArrayList<>(avaliacoes); }

    // Implementação de Certificavel
    @Override
    public String getNomeCertificado() { return professor.getNome(); }

    @Override
    public String getPapelCertificado() { return "Avaliador"; }

    @Override
    public String getEmailCertificado() { return professor.getEmail(); }

    // Igualdade pelo professor (Participante.equals compara pelo id)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Avaliador)) return false;
        return professor.equals(((Avaliador) o).professor);
    }

    // Regra do Java: se equals usa o professor, hashCode também
    @Override
    public int hashCode() {
        return professor.hashCode();
    }

    @Override
    public String toString() {
        return "Avaliador #" + id + " - " + professor.getNome();
    }
}
