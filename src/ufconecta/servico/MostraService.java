package ufconecta.servico;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import ufconecta.excecao.DadosInvalidosException;
import ufconecta.excecao.EntidadeNaoEncontradaException;
import ufconecta.excecao.RegraNegocioException;
import ufconecta.modelo.*;
import ufconecta.repositorio.Repositorio;
import ufconecta.repositorio.RepositorioEmMemoria;

public class MostraService {
    private final Evento evento = new Evento("UFConecta", "Encontros Universitários da UFC");
    private final Repositorio<String, Participante> participantes = new RepositorioEmMemoria<>();
    private final Repositorio<Integer, Avaliador> avaliadores = new RepositorioEmMemoria<>();
    private final Repositorio<Integer, Inscricao> inscricoes = new RepositorioEmMemoria<>();
    private int proximaInscricao = 1;

    public Evento getEvento() {
        return evento;
    }

    public Edicao buscarEdicao(int ano) {
        Edicao edicao = evento.buscarEdicao(ano);
        if (edicao == null) {
            throw new EntidadeNaoEncontradaException("Edição inexistente: " + ano);
        }
        return edicao;
    }

    public Atividade buscarAtividade(int ano, int id) {
        return buscarEdicao(ano).listarAtividades().stream()
                .filter(a -> a.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Atividade inexistente: " + id));
    }

    public void cadastrarParticipante(Participante participante) {
        participantes.cadastrar(participante.getId(), participante);
    }

    public Participante buscarParticipante(String id) {
        return participantes.buscar(id);
    }

    public List<Participante> listarParticipantes() {
        return participantes.listar();
    }

    public void removerParticipante(String id) {
        Participante participante = buscarParticipante(id);
        if (inscricoes.listar().stream().anyMatch(i -> i.getParticipante().equals(participante))
                || trabalhos().stream().anyMatch(t -> t.temAutor(participante))
                || listarAvaliadores().stream().anyMatch(a -> a.getProfessor().equals(participante))) {
            throw new RegraNegocioException("Participante possui inscrições, autorias ou cadastro de avaliador.");
        }
        participantes.remover(id);
    }

    public Inscricao inscrever(String participanteId, int ano, int atividadeId) {
        Atividade atividade = buscarAtividade(ano, atividadeId);
        Inscricao inscricao = new Inscricao(proximaInscricao, buscarParticipante(participanteId), atividade);
        atividade.adicionarInscricao(inscricao);
        inscricoes.cadastrar(proximaInscricao++, inscricao);
        return inscricao;
    }

    public void cancelarInscricao(int id) {
        inscricoes.buscar(id).cancelar();
    }

    public List<Inscricao> consultarInscricoes(String participanteId) {
        Participante participante = buscarParticipante(participanteId);
        return inscricoes.listar().stream()
                .filter(i -> i.getParticipante().equals(participante)).toList();
    }

    public Avaliador cadastrarAvaliador(int id, String professorId) {
        if (!(buscarParticipante(professorId) instanceof Professor professor)) {
            throw new DadosInvalidosException("Somente professores podem ser avaliadores.");
        }
        Avaliador avaliador = new Avaliador(id, professor);
        if (listarAvaliadores().contains(avaliador)) {
            throw new RegraNegocioException("Professor já cadastrado como avaliador.");
        }
        avaliadores.cadastrar(id, avaliador);
        return avaliador;
    }

    public Avaliador buscarAvaliador(int id) {
        return avaliadores.buscar(id);
    }

    public void removerAvaliador(int id) {
        if (!buscarAvaliador(id).listarTrabalhosAtribuidos().isEmpty()) {
            throw new RegraNegocioException("Avaliador possui trabalhos atribuídos.");
        }
        avaliadores.remover(id);
    }

    public List<Avaliador> listarAvaliadores() {
        return avaliadores.listar();
    }

    public Trabalho submeter(int ano, int id, String titulo, String resumo, String area,
                             String responsavel, List<String> coautores) {
        Edicao edicao = buscarEdicao(ano);
        Participante autor = buscarParticipante(responsavel);
        List<Participante> demais = coautores.stream().map(this::buscarParticipante).toList();
        return new Trabalho(id, titulo, resumo, area, edicao, autor, demais);
    }

    public Trabalho buscarTrabalho(int ano, int id) {
        return buscarEdicao(ano).getTrabalhos().stream()
                .filter(t -> t.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Trabalho inexistente: " + id));
    }

    public List<Trabalho> trabalhos() {
        return evento.getEdicoes().stream().flatMap(e -> e.getTrabalhos().stream()).toList();
    }

    public List<Trabalho> trabalhosPorAutor(String id) {
        Participante autor = buscarParticipante(id);
        return trabalhos().stream().filter(t -> t.temAutor(autor)).toList();
    }

    public List<Trabalho> trabalhosPorSituacao(String situacao) {
        return trabalhos().stream().filter(t -> t.getSituacao().equalsIgnoreCase(situacao)).toList();
    }

    public List<Atividade> programacao(int ano, String criterio) {
        Comparator<Atividade> cronologica = Comparator.comparing(Atividade::getData)
                .thenComparing(Atividade::getHoraInicio);
        Comparator<Atividade> ordenacao = switch (criterio.toLowerCase(Locale.ROOT)) {
            case "data" -> cronologica;
            case "horario" -> Comparator.comparing(Atividade::getHoraInicio).thenComparing(Atividade::getData);
            case "modalidade" -> Comparator.comparing(Atividade::getTipo).thenComparing(cronologica);
            case "local" -> Comparator.comparing(Atividade::getLocal, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(cronologica);
            default -> throw new DadosInvalidosException("Use data, horario, modalidade ou local.");
        };
        return buscarEdicao(ano).listarAtividades().stream().sorted(ordenacao).toList();
    }

    public List<Apresentacao> apresentacoes(Trabalho trabalho) {
        return trabalho.getEdicao().listarAtividades().stream()
                .filter(Apresentacao.class::isInstance).map(Apresentacao.class::cast)
                .filter(a -> !a.isCancelada() && a.getTrabalhos().contains(trabalho)).toList();
    }
}
