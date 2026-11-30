package ufconecta.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

// Representa uma discussão em grupo na modalidade mesa-redonda. Herda de Atividade as regras de horário, vagas e inscrições.
public class MesaRedonda extends Atividade {
    // Encaminha os dados a super para reutilizar a inicialização e a validação da classe Atividade.
    public MesaRedonda(int id, String titulo, String descricao, String local, LocalDate data,
                       LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }

    // Cada sobrescrita fornece a informação específica desta modalidade.
    @Override
    public String getTipo() {
        return "Mesa-redonda";
    }

    // Combina modalidade, título e descrição para exibir na programação.
    @Override
    public String getResumo() {
        return getTipo() + ": " + getTitulo() + " - " + getDescricao();
    }
}
