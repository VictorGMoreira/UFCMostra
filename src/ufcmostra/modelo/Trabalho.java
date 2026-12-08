package ufcmostra.modelo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ufcmostra.excecao.DadosInvalidosException;
import ufcmostra.excecao.RegraNegocioException;

/**
 * Trabalho acadêmico submetido a uma edição do evento.
 *
 * Ciclo de vida: SUBMETIDO -> EM_AVALIACAO -> APROVADO ou NAO_APROVADO.
 * Pode ser CANCELADO enquanto ainda não foi decidido.
 *
 * Regra de aprovação: a decisão só é tomada quando todos os avaliadores
 * atribuídos já avaliaram; é APROVADO se a média das notas for >= 7.0.
 */
public class Trabalho {

    // Valores possíveis de situação (constantes evitam erro de digitação)
    public static final String SUBMETIDO = "SUBMETIDO";
    public static final String EM_AVALIACAO = "EM_AVALIACAO";
    public static final String APROVADO = "APROVADO";
    public static final String NAO_APROVADO = "NAO_APROVADO";
    public static final String CANCELADO = "CANCELADO";

    // Média mínima para aprovação
    private static final double NOTA_APROVACAO = 7.0;

    private int id;
    private String titulo;
    private String resumo;
    private String areaTematica;
    private String situacao;
    private Edicao edicao;

    // List mantém a ordem dos autores; Set impede avaliador repetido
    private List<Autoria> autorias = new ArrayList<>();
    private Set<Avaliador> avaliadores = new HashSet<>();
    private List<Avaliacao> avaliacoes = new ArrayList<>();

    // Cria o trabalho já como SUBMETIDO e o registra na edição
    public Trabalho(int id, String titulo, String resumo,
                    String areaTematica, Edicao edicao,
                    Participante responsavel, List<Participante> coautores) {
        validar(titulo, resumo, areaTematica);
        if (edicao == null) {
            throw new DadosInvalidosException("Edição é obrigatória.");
        }
        this.id = id;
        this.titulo = titulo.trim();
        this.resumo = resumo.trim();
        this.areaTematica = areaTematica.trim();
        this.edicao = edicao;
        this.situacao = SUBMETIDO;

        if (coautores == null) {
            throw new DadosInvalidosException("Informe a lista de coautores, mesmo que vazia.");
        }
        adicionarAutorInterno(responsavel, true);
        for (Participante coautor : coautores) {
            adicionarAutorInterno(coautor, false);
        }

        // Mantém os dois lados da relação consistentes: a edição passa a
        // conhecer este trabalho (Edicao.adicionarTrabalho ignora repetidos).
        edicao.adicionarTrabalho(this);
    }

    // Rejeita null e texto vazio ou só com espaços
    private void validar(String titulo, String resumo, String area) {
        if (titulo == null || titulo.isBlank()) {
            throw new DadosInvalidosException("O campo 'título' é obrigatório.");
        }
        if (resumo == null || resumo.isBlank()) {
            throw new DadosInvalidosException("O campo 'resumo' é obrigatório.");
        }
        if (area == null || area.isBlank()) {
            throw new DadosInvalidosException("O campo 'área temática' é obrigatório.");
        }
    }

    // ===== Autores =====

    // Autor principal: entra como responsável
    public void adicionarAutor(Participante participante) {
        adicionarAutorInterno(participante, true);
    }

    // Sobrecarga: coautor, com a opção de ser responsável ou não
    public void adicionarAutor(Participante participante, boolean responsavel) {
        adicionarAutorInterno(participante, responsavel);
    }

    // Mesma operação com outro nome, como está no diagrama (adicionarCoautor)
    public void adicionarCoautor(Participante participante, boolean responsavel) {
        adicionarAutorInterno(participante, responsavel);
    }

    private void adicionarAutorInterno(Participante participante, boolean responsavel) {
        if (participante == null) {
            throw new DadosInvalidosException("Autor é obrigatório.");
        }
        if (!podeSerEditado()) {
            throw new RegraNegocioException("Trabalho " + id + " não permite alterações.");
        }
        for (Autoria a : autorias) {
            // A mesma pessoa não pode ser autora duas vezes
            if (a.getParticipante().equals(participante)) {
                throw new RegraNegocioException("Autor já associado ao trabalho.");
            }
            // Só pode haver um responsável
            if (responsavel && a.isResponsavel()) {
                throw new RegraNegocioException("Já existe autor responsável.");
            }
        }
        // A ordem do autor é a posição dele na lista (1, 2, 3...)
        autorias.add(new Autoria(participante, this, responsavel, autorias.size() + 1));
    }

    // Devolve o responsável, ou null se ainda não houver
    public Participante getAutorResponsavel() {
        for (Autoria a : autorias) {
            if (a.isResponsavel()) return a.getParticipante();
        }
        return null;
    }

    // Autores na ordem de autoria (cópia; a lista interna fica protegida)
    public List<Participante> getAutores() {
        List<Participante> autores = new ArrayList<>();
        for (Autoria a : autorias) autores.add(a.getParticipante());
        return autores;
    }

    // Útil para "consultar os trabalhos de determinado autor"
    public boolean temAutor(Participante participante) {
        for (Autoria a : autorias) {
            if (a.getParticipante().equals(participante)) return true;
        }
        return false;
    }

    // ===== Edição e cancelamento =====

    // Só é possível alterar enquanto o trabalho está SUBMETIDO
    public boolean podeSerEditado() {
        return situacao.equals(SUBMETIDO);
    }

    public void editar(String titulo, String resumo, String areaTematica) {
        if (!podeSerEditado()) {
            throw new RegraNegocioException("Trabalho " + id + " não pode mais ser editado.");
        }
        validar(titulo, resumo, areaTematica); // valida tudo antes de alterar qualquer campo
        this.titulo = titulo.trim();
        this.resumo = resumo.trim();
        this.areaTematica = areaTematica.trim();
    }

    public void cancelar() {
        if (situacao.equals(APROVADO) || situacao.equals(NAO_APROVADO)) {
            throw new RegraNegocioException("Trabalho já avaliado, não pode cancelar.");
        }
        if (situacao.equals(CANCELADO)) {
            throw new RegraNegocioException("Trabalho " + id + " já está cancelado.");
        }
        this.situacao = CANCELADO;
    }

    // ===== Avaliadores e avaliações =====

    public void adicionarAvaliador(Avaliador avaliador) {
        if (avaliador == null) {
            throw new DadosInvalidosException("Avaliador é obrigatório.");
        }
        if (!situacao.equals(SUBMETIDO) && !situacao.equals(EM_AVALIACAO)) {
            throw new RegraNegocioException("Trabalho não aceita avaliadores na situação " + situacao + ".");
        }
        if (getAutorResponsavel() == null) {
            throw new RegraNegocioException("Informe o autor responsável antes de avaliar.");
        }
        // Conflito de interesse: professor não avalia o próprio trabalho
        if (temAutor(avaliador.getProfessor())) {
            throw new RegraNegocioException("Avaliador não pode ser autor do próprio trabalho.");
        }
        if (!avaliadores.add(avaliador)) {
            throw new RegraNegocioException("Avaliador já atribuído a este trabalho.");
        }
        this.situacao = EM_AVALIACAO;
        // Atualiza o outro lado da relação (o avaliador conhece o trabalho)
        avaliador.atribuirTrabalho(this);
    }

    // Package-private: só o Avaliador chama, assim ninguém cria avaliação sem as regras
    void adicionarAvaliacao(Avaliacao avaliacao) {
        if (avaliacao == null) {
            throw new DadosInvalidosException("Avaliação é obrigatória.");
        }
        if (!situacao.equals(EM_AVALIACAO)) {
            throw new RegraNegocioException("Trabalho não está em avaliação.");
        }
        if (!avaliadores.contains(avaliacao.getAvaliador())) {
            throw new RegraNegocioException("Avaliador não associado ao trabalho.");
        }
        for (Avaliacao a : avaliacoes) {
            if (a.getAvaliador().equals(avaliacao.getAvaliador())) {
                throw new RegraNegocioException("Avaliador já avaliou este trabalho.");
            }
        }
        avaliacoes.add(avaliacao);
    }

    // ===== Resultado =====

    // Média simples das notas; 0.0 se ainda não há avaliações
    public double calcularMedia() {
        if (avaliacoes.isEmpty()) return 0.0;
        double soma = 0;
        for (Avaliacao a : avaliacoes) soma += a.getNota();
        return soma / avaliacoes.size();
    }

    public void definirSituacaoFinal() {
        if (!situacao.equals(EM_AVALIACAO)) {
            throw new RegraNegocioException("Trabalho não está em avaliação.");
        }
        if (avaliacoes.isEmpty()) {
            throw new RegraNegocioException("Sem avaliações para decidir.");
        }
        // Só decide quando todos os avaliadores atribuídos já avaliaram
        if (avaliacoes.size() < avaliadores.size()) {
            throw new RegraNegocioException("Ainda há avaliadores pendentes.");
        }
        this.situacao = (calcularMedia() >= NOTA_APROVACAO) ? APROVADO : NAO_APROVADO;
    }

    // ===== Getters (listas devolvidas são cópias) =====
    public boolean isAprovado() { return situacao.equals(APROVADO); }
    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getResumo() { return resumo; }
    public String getAreaTematica() { return areaTematica; }
    public String getSituacao() { return situacao; }
    public Edicao getEdicao() { return edicao; }
    public List<Avaliacao> getAvaliacoes() { return new ArrayList<>(avaliacoes); }
    public Set<Avaliador> getAvaliadores() { return new HashSet<>(avaliadores); }

    @Override
    public String toString() {
        return "Trabalho #" + id + " - " + titulo + " (" + situacao + ")";
    }
}
