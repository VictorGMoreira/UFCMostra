package ufcmostra.ui.swing;

import java.util.List;
import javax.swing.JTextField;
import ufcmostra.excecao.DadosInvalidosException;
import ufcmostra.modelo.Apresentacao;
import ufcmostra.modelo.Atividade;
import ufcmostra.modelo.Trabalho;
import ufcmostra.servico.MostraService;

// Aba que consulta atividades por edição e gerencia o agendamento de trabalhos.
public class PainelProgramacao extends PainelMostra {
    private final JTextField ano = campo("Ano da edição");
    private final JTextField sessaoId = campo("ID da sessão");
    private final JTextField trabalhoId = campo("ID do trabalho");
    private final JTextField ordem = campo("Ordenação (data, horario, modalidade ou local)");

    // A consulta começa com data como ordem padrão. Os botões usam os campos do formulário.
    public PainelProgramacao(MostraService mostra, Runnable salvar) {
        super(mostra, salvar);
        ordem.setText("data");
        botao("Ver programação", () -> listar());
        botao("Ver apresentação do trabalho", () -> consultarApresentacao());
        botao("Agendar", () -> agendar());
        botao("Desagendar", () -> desagendar());
    }

    // Exibe as atividades na ordem pedida ao serviço e lista os trabalhos de cada sessão ativa.
    private void listar() {
        StringBuilder dados = new StringBuilder();
        for (Atividade atividade : mostra.programacao(numero(ano), texto(ordem))) {
            dados.append(linhaAtividade(atividade)).append('\n');
            if (atividade instanceof Apresentacao sessao && !sessao.isCancelada()) {
                for (Trabalho trabalho : sessao.getTrabalhos()) {
                    dados.append("  ").append(linhaTrabalho(trabalho)).append('\n');
                }
            }
        }
        mostrar(dados.length() == 0 ? "Nenhuma atividade na programação." : dados.toString());
    }

    // Busca as sessões ativas do trabalho escolhido pelo ano e pelo ID.
    private void consultarApresentacao() {
        Trabalho trabalho = mostra.buscarTrabalho(numero(ano), numero(trabalhoId));
        List<Apresentacao> sessoes = mostra.apresentacoes(trabalho);
        StringBuilder dados = new StringBuilder(linhaTrabalho(trabalho));
        for (Apresentacao sessao : sessoes) {
            dados.append("\n").append(linhaAtividade(sessao));
        }
        mostrar(sessoes.isEmpty() ? dados + "\nSem apresentação agendada." : dados.toString());
    }

    // A sessão valida o trabalho antes da inclusão. Depois, a aba atualiza a consulta e solicita a gravação.
    private void agendar() {
        Apresentacao sessao = buscarSessao();
        sessao.adicionarTrabalho(mostra.buscarTrabalho(numero(ano), numero(trabalhoId)));
        consultarApresentacao();
        salvarAlteracao();
    }

    // Retira o trabalho da sessão escolhida e mostra os agendamentos restantes.
    private void desagendar() {
        Apresentacao sessao = buscarSessao();
        sessao.removerTrabalho(mostra.buscarTrabalho(numero(ano), numero(trabalhoId)));
        consultarApresentacao();
        salvarAlteracao();
    }

    // O ID precisa identificar uma atividade da modalidade Apresentacao.
    private Apresentacao buscarSessao() {
        Atividade atividade = mostra.buscarAtividade(numero(ano), numero(sessaoId));
        if (atividade instanceof Apresentacao sessao) {
            return sessao;
        }
        throw new DadosInvalidosException("Informe o ID de uma sessão de apresentação.");
    }

    private String linhaAtividade(Atividade atividade) {
        return "#" + atividade.getId() + " | " + atividade.getTipo() + " | " + atividade.getTitulo()
                + " | " + atividade.getData() + " " + atividade.getHoraInicio() + "–" + atividade.getHoraFim()
                + " | " + atividade.getLocal() + (atividade.isCancelada() ? " | Cancelada" : "");
    }
}
