package ufcmostra.ui.swing;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import ufcmostra.modelo.Participante;
import ufcmostra.modelo.Trabalho;
import ufcmostra.servico.MostraService;

// Aba de submissão e consulta. As regras de autoria e situação são aplicadas pelo modelo.
public class PainelTrabalhos extends PainelMostra {
    private final JTextField ano = campo("Ano da edição");
    private final JTextField id = campo("ID do trabalho");
    private final JTextField titulo = campo("Título");
    private final JTextField resumo = campo("Resumo");
    private final JTextField area = campo("Área temática");
    private final JTextField autor = campo("ID do autor");
    private final JTextField coautores = campo("IDs dos coautores (vírgula)");
    private final JTextField situacao = campo("Situação (ex.: APROVADO)");
    private final JTextField avaliador = campo("ID do avaliador");

    // Associa cada botão ao cadastro, à edição ou à consulta correspondente.
    public PainelTrabalhos(MostraService mostra, Runnable salvar) {
        super(mostra, salvar);
        botao("Submeter", () -> submeter());
        botao("Consultar", () -> consultar());
        botao("Editar", () -> editar());
        botao("Adicionar coautor", () -> adicionarCoautor());
        botao("Cancelar trabalho", () -> cancelar());
        botao("Listar todos", () -> mostrarTrabalhos(mostra.trabalhos()));
        botao("Por autor", () -> mostrarTrabalhos(mostra.trabalhosPorAutor(texto(autor))));
        botao("Por situação", () -> mostrarTrabalhos(mostra.trabalhosPorSituacao(texto(situacao))));
        botao("Por avaliador", () ->
                mostrarTrabalhos(mostra.buscarAvaliador(numero(avaliador)).listarTrabalhosAtribuidos()));
    }

    // Lê o ano e o identificador dos campos compartilhados pelas operações da aba.
    private Trabalho buscarTrabalho() {
        return mostra.buscarTrabalho(numero(ano), numero(id));
    }

    // Lê os IDs de coautores separados por vírgula antes de enviar a submissão ao serviço.
    private void submeter() {
        List<String> ids = new ArrayList<>();
        if (!texto(coautores).isEmpty()) {
            for (String idCoautor : texto(coautores).split(",", -1)) {
                ids.add(idCoautor.trim());
            }
        }
        Trabalho trabalho = mostra.submeter(numero(ano), numero(id), texto(titulo), texto(resumo),
                texto(area), texto(autor), ids);
        mostrarDetalhes(trabalho);
        salvarAlteracao();
    }

    // Preenche o formulário com os dados encontrados para facilitar uma edição posterior.
    private void consultar() {
        Trabalho trabalho = buscarTrabalho();
        titulo.setText(trabalho.getTitulo());
        resumo.setText(trabalho.getResumo());
        area.setText(trabalho.getAreaTematica());
        mostrarDetalhes(trabalho);
    }

    // Envia os campos editáveis ao modelo, que verifica se a situação atual permite alterações.
    private void editar() {
        Trabalho trabalho = buscarTrabalho();
        trabalho.editar(texto(titulo), texto(resumo), texto(area));
        mostrarDetalhes(trabalho);
        salvarAlteracao();
    }

    // O ID informado no campo de autor é buscado no cadastro. O argumento false indica coautoria sem responsabilidade.
    private void adicionarCoautor() {
        Trabalho trabalho = buscarTrabalho();
        trabalho.adicionarCoautor(mostra.buscarParticipante(texto(autor)), false);
        mostrarDetalhes(trabalho);
        salvarAlteracao();
    }

    // Solicita a mudança de situação e exibe o estado resultante.
    private void cancelar() {
        Trabalho trabalho = buscarTrabalho();
        trabalho.cancelar();
        mostrarDetalhes(trabalho);
        salvarAlteracao();
    }

    // Combina a identificação do trabalho com seu resumo, área e lista de autores.
    private void mostrarDetalhes(Trabalho trabalho) {
        StringBuilder dados = new StringBuilder(linhaTrabalho(trabalho));
        dados.append("\nÁrea: ").append(trabalho.getAreaTematica());
        dados.append("\nResumo: ").append(trabalho.getResumo());
        dados.append("\nAutor responsável: ").append(trabalho.getAutorResponsavel().getNome());
        dados.append("\nAutores:");
        for (Participante participante : trabalho.getAutores()) {
            dados.append("\n").append(participante.getId()).append(" | ").append(participante.getNome());
        }
        mostrar(dados.toString());
    }
}
