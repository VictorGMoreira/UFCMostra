package ufconecta.modelo;

import java.time.LocalDate;
import ufconecta.excecao.DadosInvalidosException;

/**
 * Avaliação de um trabalho feita por um avaliador (nota de 0 a 10 e parecer).
 * Depois de criada não muda (só getters).
 */
public class Avaliacao {

    // Escala de notas
    private static final double NOTA_MIN = 0.0;
    private static final double NOTA_MAX = 10.0;

    private int id;
    private Trabalho trabalho;
    private Avaliador avaliador;
    private double nota;
    private String parecer;
    private LocalDate data;

    // Package-private: só o Avaliador cria avaliações
    Avaliacao(int id, Trabalho trabalho, Avaliador avaliador,
              double nota, String parecer) {
        this(id, trabalho, avaliador, nota, parecer, LocalDate.now());
    }

    // Package-private: usado ao recarregar uma avaliação já salva
    Avaliacao(int id, Trabalho trabalho, Avaliador avaliador,
              double nota, String parecer, LocalDate data) {
        if (trabalho == null) {
            throw new DadosInvalidosException("Trabalho é obrigatório.");
        }
        if (avaliador == null) {
            throw new DadosInvalidosException("Avaliador é obrigatório.");
        }
        // Escrito assim para rejeitar também NaN (comparações com NaN são sempre false)
        if (!(nota >= NOTA_MIN && nota <= NOTA_MAX)) {
            throw new DadosInvalidosException(
                "Nota deve estar entre " + NOTA_MIN + " e " + NOTA_MAX + ".");
        }
        if (parecer == null || parecer.isBlank()) {
            throw new DadosInvalidosException("Informe o parecer.");
        }
        this.id = id;
        this.trabalho = trabalho;
        this.avaliador = avaliador;
        this.nota = nota;
        this.parecer = parecer;
        this.data = (data == null) ? LocalDate.now() : data;
    }

    public int getId() { return id; }
    public Trabalho getTrabalho() { return trabalho; }
    public Avaliador getAvaliador() { return avaliador; }
    public double getNota() { return nota; }
    public String getParecer() { return parecer; }
    public LocalDate getData() { return data; }

    @Override
    public String toString() {
        return "Avaliação #" + id + " - nota " + nota + " por " + avaliador.getProfessor().getNome();
    }
}
