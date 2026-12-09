package ufcmostra.servico;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import ufcmostra.excecao.DadosInvalidosException;
import ufcmostra.excecao.EntidadeNaoEncontradaException;
import ufcmostra.excecao.RegraNegocioException;
import ufcmostra.modelo.*;
import ufcmostra.repositorio.Repositorio;
import ufcmostra.repositorio.RepositorioEmMemoria;

// Coordena operações do evento para que o terminal e as telas consultem e alterem os mesmos cadastros.
public class MostraService {
    private final Evento evento = new Evento("UFCMostra", "Encontros Universitários da UFC");
    // Cada cadastro usa o contrato Repositorio. Os participantes têm ID de texto, e os demais usam inteiros.
    private final Repositorio<String, Participante> participantes = new RepositorioEmMemoria<>();
    private final Repositorio<Integer, Avaliador> avaliadores = new RepositorioEmMemoria<>();
    private final Repositorio<Integer, Inscricao> inscricoes = new RepositorioEmMemoria<>();
    private final List<Certificado> certificados = new ArrayList<>();
    // Mantém o próximo identificador disponível para uma nova inscrição.
    private int proximaInscricao = 1;
    private int proximoCertificado = 1;

    public Evento getEvento() {
        return evento;
    }

    // Converte a ausência de uma edição em erro para que as operações seguintes não recebam null.
    public Edicao buscarEdicao(int ano) {
        Edicao edicao = evento.buscarEdicao(ano);
        if (edicao == null) {
            throw new EntidadeNaoEncontradaException("Edição inexistente: " + ano);
        }
        return edicao;
    }

    // O número da atividade é procurado apenas na edição indicada pelo ano.
    public Atividade buscarAtividade(int ano, int id) {
        return buscarEdicao(ano).listarAtividades().stream()
                .filter(a -> a.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Atividade inexistente: " + id));
    }

    // Usa o ID do próprio participante como chave no cadastro.
    public void cadastrarParticipante(Participante participante) {
        participantes.cadastrar(participante.getId(), participante);
    }

    public Participante buscarParticipante(String id) {
        return participantes.buscar(id);
    }

    public List<Participante> listarParticipantes() {
        return participantes.listar();
    }

    // Preserva os vínculos existentes com inscrições, trabalhos e avaliadores antes de remover a pessoa.
    public void removerParticipante(String id) {
        Participante participante = buscarParticipante(id);
        if (inscricoes.listar().stream().anyMatch(i -> i.getParticipante().equals(participante))
                || trabalhos().stream().anyMatch(t -> t.temAutor(participante))
                || listarAvaliadores().stream().anyMatch(a -> a.getProfessor().equals(participante))) {
            throw new RegraNegocioException("Participante possui inscrições, autorias ou cadastro de avaliador.");
        }
        participantes.remover(id);
    }

    // Busca os dois objetos, cria a inscrição e pede à atividade que valide e aceite a inscrição.
    public Inscricao inscrever(String participanteId, int ano, int atividadeId) {
        Atividade atividade = buscarAtividade(ano, atividadeId);
        Inscricao inscricao = new Inscricao(proximaInscricao, buscarParticipante(participanteId), atividade);
        atividade.adicionarInscricao(inscricao);
        // Registra a inscrição no cadastro geral e avança o ID depois da aceitação pela atividade.
        inscricoes.cadastrar(proximaInscricao++, inscricao);
        return inscricao;
    }

    // Mantém a inscrição no cadastro para consulta do histórico e muda seu estado para cancelada.
    public void cancelarInscricao(int id) {
        inscricoes.buscar(id).cancelar();
    }

    // Filtra o cadastro geral pelas inscrições do participante, incluindo as canceladas.
    public List<Inscricao> consultarInscricoes(String participanteId) {
        Participante participante = buscarParticipante(participanteId);
        return inscricoes.listar().stream()
                .filter(i -> i.getParticipante().equals(participante)).toList();
    }

    // Somente um professor cadastrado pode receber o papel de avaliador, uma vez por professor.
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

    // Mantém o cadastro enquanto o avaliador estiver ligado a algum trabalho.
    public void removerAvaliador(int id) {
        if (!buscarAvaliador(id).listarTrabalhosAtribuidos().isEmpty()) {
            throw new RegraNegocioException("Avaliador possui trabalhos atribuídos.");
        }
        avaliadores.remover(id);
    }

    public List<Avaliador> listarAvaliadores() {
        return avaliadores.listar();
    }

    // Resolve o ano e os IDs de autoria. O construtor de Trabalho valida e registra a submissão na edição.
    public Trabalho submeter(int ano, int id, String titulo, String resumo, String area,
                             String responsavel, List<String> coautores) {
        Edicao edicao = buscarEdicao(ano);
        Participante autor = buscarParticipante(responsavel);
        List<Participante> demais = coautores.stream().map(this::buscarParticipante).toList();
        return new Trabalho(id, titulo, resumo, area, edicao, autor, demais);
    }

    // Usa ano e ID porque a identificação do trabalho é verificada dentro da edição.
    public Trabalho buscarTrabalho(int ano, int id) {
        return buscarEdicao(ano).getTrabalhos().stream()
                .filter(t -> t.getId() == id).findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Trabalho inexistente: " + id));
    }

    // Reúne em uma única lista os trabalhos de todas as edições.
    public List<Trabalho> trabalhos() {
        return evento.getEdicoes().stream().flatMap(e -> e.getTrabalhos().stream()).toList();
    }

    // Consulta tanto autorias principais quanto coautorias.
    public List<Trabalho> trabalhosPorAutor(String id) {
        Participante autor = buscarParticipante(id);
        return trabalhos().stream().filter(t -> t.temAutor(autor)).toList();
    }

    // Compara a situação ignorando diferenças entre maiúsculas e minúsculas.
    public List<Trabalho> trabalhosPorSituacao(String situacao) {
        return trabalhos().stream().filter(t -> t.getSituacao().equalsIgnoreCase(situacao)).toList();
    }

    // Cada opção ordena os resultados sem alterar a ordem das atividades guardadas na edição.
    public List<Atividade> programacao(int ano, String criterio) {
        // A ordem cronológica usa a data primeiro e o horário de início para desempatar.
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

    // Procura sessões ativas na edição do trabalho e mantém as que já o têm na lista.
    public List<Apresentacao> apresentacoes(Trabalho trabalho) {
        return trabalho.getEdicao().listarAtividades().stream()
                .filter(Apresentacao.class::isInstance).map(Apresentacao.class::cast)
                .filter(a -> !a.isCancelada() && a.getTrabalhos().contains(trabalho)).toList();
    }

    // ---------- Restauração (usada pelo pacote persistencia) ----------

    public List<Inscricao> listarInscricoes() {
        return inscricoes.listar();
    }

    // Registra uma inscrição já existente e garante que o próximo ID continue livre
    public void restaurarInscricao(Inscricao inscricao) {
        inscricoes.cadastrar(inscricao.getId(), inscricao);
        proximaInscricao = Math.max(proximaInscricao, inscricao.getId() + 1);
    }

    public void restaurarCertificado(Certificado certificado) {
        certificados.add(certificado);
        proximoCertificado = Math.max(proximoCertificado, certificado.getNumero() + 1);
    }

    // ---------- Certificados ----------

    // Marca a presença de um inscrito; sem presença não há certificado de participante
    public void registrarPresenca(int inscricaoId) {
        inscricoes.buscar(inscricaoId).registrarPresenca();
    }

    // Emite os certificados de uma atividade: inscritos presentes e palestrantes.
    // Chamar de novo não duplica: só devolve os certificados novos.
    public List<Certificado> emitirCertificados(int ano, int atividadeId) {
        Atividade atividade = buscarAtividade(ano, atividadeId);
        if (atividade.isCancelada()) {
            throw new RegraNegocioException("Atividade cancelada não gera certificados.");
        }
        Edicao edicao = atividade.getEdicao();
        double horas = Duration.between(atividade.getHoraInicio(), atividade.getHoraFim()).toMinutes() / 60.0;
        String referencia = atividade.getTipo() + ": " + atividade.getTitulo();
        List<Certificado> emitidos = new ArrayList<>();
        for (Inscricao inscricao : atividade.getInscricoes()) {
            if (inscricao.isAtiva() && inscricao.isPresente()) {
                emitir(inscricao.getParticipante(), edicao, referencia, horas, emitidos);
            }
        }
        for (Palestrante palestrante : atividade.getPalestrantes()) {
            emitir(palestrante, edicao, referencia, horas, emitidos);
        }
        return emitidos;
    }

    // Certificado de autoria: todos os autores de um trabalho aprovado
    public List<Certificado> emitirCertificadosTrabalho(int ano, int trabalhoId) {
        Trabalho trabalho = buscarTrabalho(ano, trabalhoId);
        if (!trabalho.isAprovado()) {
            throw new RegraNegocioException("Só trabalhos aprovados geram certificado de autoria.");
        }
        List<Certificado> emitidos = new ArrayList<>();
        for (Participante autor : trabalho.getAutores()) {
            emitir(autor, trabalho.getEdicao(), "Trabalho: " + trabalho.getTitulo(), 0, "Autor", emitidos);
        }
        return emitidos;
    }

    // Certificado de avaliador: precisa ter ao menos uma avaliação na edição
    public Certificado emitirCertificadoAvaliador(int avaliadorId, int ano) {
        Avaliador avaliador = buscarAvaliador(avaliadorId);
        Edicao edicao = buscarEdicao(ano);
        long feitas = avaliador.getAvaliacoes().stream()
                .filter(a -> a.getTrabalho().getEdicao() == edicao).count();
        if (feitas == 0) {
            throw new RegraNegocioException("O avaliador não avaliou trabalhos nesta edição.");
        }
        List<Certificado> emitidos = new ArrayList<>();
        emitir(avaliador, edicao, "Avaliação de " + feitas + " trabalho(s)", 0, emitidos);
        if (emitidos.isEmpty()) {
            throw new RegraNegocioException("Certificado já emitido.");
        }
        return emitidos.get(0);
    }

    // Certificados já emitidos para uma pessoa, pelo e-mail (vale para qualquer Certificavel)
    public List<Certificado> consultarCertificados(String email) {
        return certificados.stream()
                .filter(c -> c.getTitular().getEmailCertificado().equalsIgnoreCase(email)).toList();
    }

    public List<Certificado> listarCertificados() {
        return new ArrayList<>(certificados);
    }

    // Cria o certificado só se ainda não existir um igual
    private void emitir(Certificavel titular, Edicao edicao, String referencia, double horas,
                        List<Certificado> emitidos) {
        emitir(titular, edicao, referencia, horas, titular.getPapelCertificado(), emitidos);
    }

    private void emitir(Certificavel titular, Edicao edicao, String referencia, double horas,
                        String papel, List<Certificado> emitidos) {
        for (Certificado existente : certificados) {
            if (existente.mesmoQue(titular, edicao, referencia)) {
                return;
            }
        }
        Certificado novo = new Certificado(proximoCertificado++, titular, edicao, referencia,
                horas, LocalDate.now(), papel);
        certificados.add(novo);
        emitidos.add(novo);
    }
}
