package ufconecta.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import ufconecta.excecao.DadosInvalidosException;
import ufconecta.excecao.RegraNegocioException;

public abstract class Atividade {
    private int id;
    private String titulo;
    private String descricao;
    private String local;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int vagas;
    private boolean cancelada;
    private LocalDateTime inicioInscricoes;
    private LocalDateTime fimInscricoes;
    private Edicao edicao;
    private final List<Inscricao> inscricoes;
    private final List<Palestrante> palestrantes;

    // Construtor de Atividade
    protected Atividade(int id, String titulo, String descricao, String local, LocalDate data,
                        LocalTime horaInicio, LocalTime horaFim, int vagas) {
        validarDados(titulo, local, data, horaInicio, horaFim, vagas);
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.local = local;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.vagas = vagas;
        this.cancelada = false;
        this.inscricoes = new ArrayList<>();
        this.palestrantes = new ArrayList<>();
    }

    // Getters
    public int getId() {return id;}
    public String getTitulo() {return titulo;}
    public String getDescricao() {return descricao;}
    public String getLocal() {return local;}
    public LocalDate getData() {return data;}
    public LocalTime getHoraInicio() {return horaInicio;}
    public LocalTime getHoraFim() {return horaFim;}
    public int getVagas() {return vagas;}
    public Edicao getEdicao() {return edicao;}


    void vincularEdicao(Edicao edicao) {
        this.edicao = edicao;
    }
    public List<Inscricao> getInscricoes() {
        return new ArrayList<>(inscricoes);
    }
    public List<Palestrante> getPalestrantes() {
        return new ArrayList<>(palestrantes);
    }
    public abstract String getTipo();

    public abstract String getResumo();

    public void editar(String titulo, String descricao, String local, LocalDate data,
                       LocalTime horaInicio, LocalTime horaFim, int vagas) {
        validarDados(titulo, local, data, horaInicio, horaFim, vagas);
        if (cancelada || vagas < contarInscritos()) {
            throw new RegraNegocioException("Atividade cancelada ou capacidade inferior às inscrições ativas.");
        }
        if (fimInscricoes != null && fimInscricoes.isAfter(data.atTime(horaInicio))) {
            throw new RegraNegocioException("A atividade não pode começar antes do fim das inscrições.");
        }
        if (edicao != null && !edicao.contemData(data)) {
            throw new RegraNegocioException("Data fora do período da edição.");
        }
        this.titulo = titulo;
        this.descricao = descricao;
        this.local = local;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.vagas = vagas;
    }

    private static void validarDados(String titulo, String local, LocalDate data,
                                     LocalTime inicio, LocalTime fim, int vagas) {
        if (titulo == null || titulo.isBlank() || local == null || local.isBlank()
                || data == null || inicio == null || fim == null || !inicio.isBefore(fim)
                || vagas < 0) {
            throw new DadosInvalidosException("Informe título, local, data, horários válidos e vagas não negativas.");
        }
    }

    public void cancelar() {
        this.cancelada = true;
        for (Inscricao inscricao : inscricoes) {
            inscricao.cancelar();
        }
    }

    public boolean isCancelada() {
        return this.cancelada;
    }

    // retorna true se a atividade estiver ativa(!cancelada) e
    // chama a função contar inscritos e ver se o número é menor que a quantidade de vagas
    public boolean temVagas() {
        return !cancelada && contarInscritos() < vagas;
    }

    // retorna true se as duas atividades forem
    public boolean conflitaCom(Atividade outra) {
        return outra != null && outra != this
                && !cancelada && !outra.cancelada
                && data != null && data.equals(outra.data)
                && horaInicio != null && horaFim != null
                && outra.horaInicio != null && outra.horaFim != null
                && horaInicio.isBefore(horaFim) && outra.horaInicio.isBefore(outra.horaFim)
                && horaInicio.isBefore(outra.horaFim) && outra.horaInicio.isBefore(horaFim);
    }

    public void definirPeriodoInscricoes(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)
                || fim.isAfter(data.atTime(horaInicio))) {
            throw new DadosInvalidosException("As inscrições devem terminar até o início da atividade.");
        }
        inicioInscricoes = inicio;
        fimInscricoes = fim;
    }

    public void adicionarInscricao(Inscricao inscricao) {
        if (inscricao == null || inscricao.getAtividade() != this || !inscricao.isAtiva()) {
            throw new DadosInvalidosException("Inscrição inválida para esta atividade.");
        }
        for (Inscricao cadastrada : inscricoes) {
            boolean mesmoId = cadastrada.getId() == inscricao.getId();
            boolean mesmoParticipante = cadastrada.getParticipante().equals(inscricao.getParticipante());
            if (mesmoId || (cadastrada.isAtiva() && mesmoParticipante)) {
                throw new RegraNegocioException("Identificador ou inscrição ativa duplicada.");
            }
        }
        LocalDateTime dataHora = inscricao.getDataHora();
        if (inicioInscricoes != null
                && (dataHora.isBefore(inicioInscricoes) || !dataHora.isBefore(fimInscricoes))) {
            throw new RegraNegocioException("Fora do período de inscrição.");
        }
        if (!temVagas()) {
            throw new RegraNegocioException("Atividade cancelada ou sem vagas.");
        }
        inscricoes.add(inscricao);
    }

    public void removerInscricao(Inscricao inscricao) {
        inscricoes.remove(inscricao);
    }

    public int contarInscritos() {
        int total = 0;
        for (Inscricao inscricao : inscricoes) {
            if (inscricao.isAtiva()) {
                total++;
            }
        }
        return total;
    }

    public void adicionarPalestrante(Palestrante p) {
        if (p != null && !palestrantes.contains(p)) {
            palestrantes.add(p);
        }
    }
}
