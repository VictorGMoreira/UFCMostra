package ufconecta.modelo;

import java.time.LocalDateTime;
import ufconecta.excecao.DadosInvalidosException;

public class Inscricao {
    private final int id;
    private final Participante participante;
    private final Atividade atividade;
    private final LocalDateTime dataHora;
    private boolean ativa;

    public Inscricao(int id, Participante participante, Atividade atividade) {
        this(id, participante, atividade, LocalDateTime.now(), true);
    }

    public Inscricao(int id, Participante participante, Atividade atividade,
                     LocalDateTime dataHora, boolean ativa) {
        if (participante == null || atividade == null || dataHora == null) {
            throw new DadosInvalidosException("Informe participante, atividade e data da inscrição.");
        }
        this.id = id;
        this.participante = participante;
        this.atividade = atividade;
        this.dataHora = dataHora;
        this.ativa = ativa;
    }

    public int getId() {
        return id;
    }

    public Participante getParticipante() {
        return participante;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void cancelar() {
        ativa = false;
    }

    public boolean isAtiva() {
        return ativa;
    }

    @Override
    public String toString() {
        return "Inscrição #" + id + " - " + participante.getNome()
                + " em " + atividade.getTitulo() + " (" + (ativa ? "ativa" : "cancelada") + ")";
    }
}
