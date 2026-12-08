package ufcmostra.modelo;
//VICRTOR
import java.time.LocalDate;
import java.time.LocalTime;

// Representa a modalidade palestra na programação
public class Palestra extends Atividade {
    // Encaminha os dados a super para reutilizar a inicialização e a validação da classe Atividade.
    public Palestra(int id, String titulo, String descricao, String local, LocalDate data,
                    LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }

    // as soobrescritas fornecem a informação específica da modalidade
    @Override
    public String getTipo() {
        return "Palestra";
    }

    // combina modalidade título e descrição
    @Override
    public String getResumo() {
        return getTipo() + ": " + getTitulo() + " - " + getDescricao();
    }
}
