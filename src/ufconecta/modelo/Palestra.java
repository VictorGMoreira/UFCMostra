package ufconecta.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

// Representa a modalidade palestra na programação. Herda de Atividade as regras de horário, vagas e inscrições.
public class Palestra extends Atividade {
    // Encaminha os dados a super para reutilizar a inicialização e a validação da classe Atividade.
    public Palestra(int id, String titulo, String descricao, String local, LocalDate data,
                    LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }

    // Cada sobrescrita fornece a informação específica desta modalidade.
    @Override
    public String getTipo() {
        return "Palestra";
    }

    // Combina modalidade, título e descrição para exibir na programação.
    @Override
    public String getResumo() {
        return getTipo() + ": " + getTitulo() + " - " + getDescricao();
    }
}
