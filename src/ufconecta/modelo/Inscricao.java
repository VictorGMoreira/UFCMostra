package ufconecta.modelo;

import java.time.LocalDateTime;
import ufconecta.excecao.DadosInvalidosException;
import ufconecta.excecao.RegraNegocioException;

public class Inscricao {
    private final int id;
    private final Participante participante;
    private final Atividade atividade;
    private final LocalDateTime dataHora;
    private boolean ativa;
    private boolean presente;

    public Inscricao(int id, Participante participante, Atividade atividade) {
        this(id, participante, atividade, LocalDateTime.now(), true);
    }

    public Inscricao(int id, Participante participante, Atividade atividade,
                     LocalDateTime dataHora, boolean ativa) {
        this(id, participante, atividade, dataHora, ativa, false);
    }

    // Usado ao recarregar os dados salvos
    public Inscricao(int id, Participante participante, Atividade atividade,
                     LocalDateTime dataHora, boolean ativa, boolean presente) {
        if (participante == null || atividade == null || dataHora == null) {
            throw new DadosInvalidosException("Informe participante, atividade e data da inscrição.");
        }
        this.id = id;
        this.participante = participante;
        this.atividade = atividade;
        this.dataHora = dataHora;
        this.ativa = ativa;
        this.presente = presente;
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

    // Só quem está com inscrição ativa em atividade não cancelada pode ter presença
    public void registrarPresenca() {
        if (!ativa || atividade.isCancelada()) {
            throw new RegraNegocioException("Inscrição cancelada ou atividade cancelada.");
        }
        presente = true;
    }

    public boolean isPresente() {
        return presente;
    }

    @Override
    public String toString() {
        return "Inscrição #" + id + " - " + participante.getNome()
                + " em " + atividade.getTitulo() + " (" + (ativa ? "ativa" : "cancelada") + ")";
    }
}
