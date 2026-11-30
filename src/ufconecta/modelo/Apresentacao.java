package ufconecta.modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ufconecta.excecao.RegraNegocioException;

// Representa uma sessão da programação que recebe trabalhos acadêmicos aprovados.
public class Apresentacao extends Atividade {
    // Cada sessão mantém sua própria lista de trabalhos agendados.
    private final List<Trabalho> trabalhos = new ArrayList<>();

    // Delega a inicialização dos dados comuns à classe Atividade.
    public Apresentacao(int id, String titulo, String descricao, String local, LocalDate data,
                        LocalTime horaInicio, LocalTime horaFim, int vagas) {
        super(id, titulo, descricao, local, data, horaInicio, horaFim, vagas);
    }

    // Uma sessão ativa e vinculada só aceita trabalhos aprovados da mesma edição.
    public void adicionarTrabalho(Trabalho trabalho) {
        if (trabalho == null || !trabalho.isAprovado() || getEdicao() == null
                || getEdicao() != trabalho.getEdicao() || isCancelada()) {
            throw new RegraNegocioException("A sessão ativa só aceita trabalhos aprovados da mesma edição.");
        }
        // Procura apenas sessões de apresentação ativas. A busca inclui a sessão atual.
        // Se o trabalho estiver apenas em uma sessão cancelada, pode ser agendado novamente.
        for (Atividade atividade : getEdicao().listarAtividades()) {
            if (atividade instanceof Apresentacao sessao && !sessao.isCancelada()
                    && sessao.trabalhos.contains(trabalho)) {
                throw new RegraNegocioException("O trabalho já tem uma apresentação ativa.");
            }
        }
        // Registra o agendamento após validar a sessão, o trabalho e a duplicidade.
        trabalhos.add(trabalho);
    }

    // Desagenda o trabalho desta sessão quando ele está na lista.
    public void removerTrabalho(Trabalho trabalho) {
        trabalhos.remove(trabalho);
    }

    // Cria uma cópia que pode ser consultada sem permitir alterações na lista retornada.
    public List<Trabalho> getTrabalhos() {
        return Collections.unmodifiableList(new ArrayList<>(trabalhos));
    }

    // Implementa o nome da modalidade previsto pela classe Atividade.
    @Override
    public String getTipo() {
        return "Apresentação";
    }

    // Combina modalidade, título e descrição no formato usado na programação.
    @Override
    public String getResumo() {
        return getTipo() + ": " + getTitulo() + " - " + getDescricao();
    }
}
