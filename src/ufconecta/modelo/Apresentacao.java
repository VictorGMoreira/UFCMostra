package ufconecta.modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import ufconecta.excecao.RegraNegocioException;

public class Apresentacao extends Atividade {
    private final List<Trabalho> trabalhos = new ArrayList<>();

    public Apresentacao(int id, String titulo, String descricao, String local, LocalDate data,
                        LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }

    public void adicionarTrabalho(Trabalho trabalho) {
        if (trabalho == null || !trabalho.isAprovado() || getEdicao() == null
                || getEdicao() != trabalho.getEdicao() || isCancelada()) {
            throw new RegraNegocioException("A sessão ativa só aceita trabalhos aprovados da mesma edição.");
        }
        boolean jaAgendado = getEdicao().listarAtividades().stream()
                .filter(Apresentacao.class::isInstance)
                .map(Apresentacao.class::cast)
                .anyMatch(sessao -> !sessao.isCancelada() && sessao.trabalhos.contains(trabalho));
        if (jaAgendado) {
            throw new RegraNegocioException("O trabalho já tem uma apresentação ativa.");
        }
        trabalhos.add(trabalho);
    }

    public void removerTrabalho(Trabalho trabalho) {
        trabalhos.remove(trabalho);
    }

    public List<Trabalho> getTrabalhos() {
        return List.copyOf(trabalhos);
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
