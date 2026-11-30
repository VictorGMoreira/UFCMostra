package ufconecta.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

// Representa uma atividade prática na modalidade oficina. Herda de Atividade as regras de horário, vagas e inscrições.
public class Oficina extends Atividade {
    // Encaminha os dados a super para reutilizar a inicialização e a validação da classe Atividade.
    public Oficina(int id, String titulo, String descricao, String local, LocalDate data,
                   LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }

    // Cada sobrescrita fornece a informação específica desta modalidade.
    @Override
    public String getTipo() {
        return "Oficina";
    }

    // Combina modalidade, título e descrição para exibir na programação.
    @Override
    public String getResumo() {
        return getTipo() + ": " + getTitulo() + " - " + getDescricao();
    }
}
