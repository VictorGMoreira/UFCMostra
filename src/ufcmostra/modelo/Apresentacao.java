package ufcmostra.modelo;
//VICTOR
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ufcmostra.excecao.RegraNegocioException;

// sessão da programação que recebe trabalhos aprovados.
public class Apresentacao extends Atividade {
    private final List<Trabalho> trabalhos = new ArrayList<>();

    public Apresentacao(int id, String titulo, String descricao, String local, LocalDate data,
                        LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }

    // sessão ativa só aceita trabalhos da mesma edição.
    public void adicionarTrabalho(Trabalho trabalho) {
        if (trabalho == null || !trabalho.isAprovado() || getEdicao() == null
                || getEdicao() != trabalho.getEdicao() || isCancelada()) {
            throw new RegraNegocioException("A sessão ativa só aceita trabalhos aprovados da mesma edição.");
        }
        // apenas sessões de apresentação ativas
        // reagendar
        for (Atividade atividade : getEdicao().listarAtividades()) {
            if (atividade instanceof Apresentacao sessao && !sessao.isCancelada()
                    && sessao.trabalhos.contains(trabalho)) {
                throw new RegraNegocioException("O trabalho já tem uma apresentação ativa.");
            }
        }
        trabalhos.add(trabalho);
    }

    public void removerTrabalho(Trabalho trabalho) {
        trabalhos.remove(trabalho);
    }

    public List<Trabalho> getTrabalhos() {
        return Collections.unmodifiableList(new ArrayList<>(trabalhos));
    }

    @Override
    public String getTipo() {
        return "Apresentação";
    }

    @Override
    public String getResumo() {
        return getTipo() + ": " + getTitulo() + " - " + getDescricao();
    }
}
