package ufcmostra.modelo;
//VICTOR
import java.time.LocalDate;
import java.time.LocalTime;

// O código das modalidades é basicamente o mesmo, não preciso comentar tudo dnv eu acho
public class Oficina extends Atividade {
    // Encaminha os dados a super para reutilizar a inicialização e a validação da classe Atividade.
    public Oficina(int id, String titulo, String descricao, String local, LocalDate data,
                   LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }


    @Override
    public String getTipo() {
        return "Oficina";
    }


    @Override
    public String getResumo() {
        return getTipo() + ": " + getTitulo() + " - " + getDescricao();
    }
}
