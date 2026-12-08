package ufcmostra.modelo;
//VICTOR
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import ufcmostra.excecao.DadosInvalidosException;
import ufcmostra.excecao.RegraNegocioException;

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
    public LocalDateTime getInicioInscricoes() {return inicioInscricoes;}
    public LocalDateTime getFimInscricoes() {return fimInscricoes;}


    // A classe Edicao usa este método para registrar ou desfazer a associação.
    void vincularEdicao(Edicao edicao) {
        this.edicao = edicao;
    }
    // Devolve uma cópia da lista, com referências às mesmas inscrições.
    public List<Inscricao> getInscricoes() {
        return new ArrayList<>(inscricoes);
    }
    // Devolve uma cópia da lista de palestrantes para consulta.
    public List<Palestrante> getPalestrantes() {
        return new ArrayList<>(palestrantes);
    }
    // Cada subclasse informa o nome da sua modalidade.
    public abstract String getTipo();

    // Cada subclasse fornece o resumo que será mostrado na programação.
    public abstract String getResumo();

    // Valida todos os valores novos antes de modificar os campos da atividade.
    public void editar(String titulo, String descricao, String local, LocalDate data,
                       LocalTime horaInicio, LocalTime horaFim, int vagas) {
        validarDados(titulo, local, data, horaInicio, horaFim, vagas);
        // Impede a edição de atividades canceladas e preserva as vagas já ocupadas.
        if (cancelada || vagas < contarInscritos()) {
            throw new RegraNegocioException("Atividade cancelada ou capacidade inferior às inscrições ativas.");
        }
        // Se houver período de inscrição, o novo início deve ficar no encerramento ou depois dele.
        if (fimInscricoes != null && fimInscricoes.isAfter(data.atTime(horaInicio))) {
            throw new RegraNegocioException("A atividade não pode começar antes do fim das inscrições.");
        }
        // Uma atividade vinculada precisa continuar dentro do período da sua edição.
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

    // Aplica as mesmas regras básicas na criação e na edição. Zero vagas é uma capacidade válida.
    private static void validarDados(String titulo, String local, LocalDate data,
                                     LocalTime inicio, LocalTime fim, int vagas) {
        if (titulo == null || titulo.isBlank() || local == null || local.isBlank()
                || data == null || inicio == null || fim == null || !inicio.isBefore(fim)
                || vagas < 0) {
            throw new DadosInvalidosException("Informe título, local, data, horários válidos e vagas não negativas.");
        }
    }

    // Cancela a atividade e suas inscrições. As inscrições permanecem disponíveis no histórico.
    public void cancelar() {
        this.cancelada = true;
        for (Inscricao inscricao : inscricoes) {
            inscricao.cancelar();
        }
    }

    public boolean isCancelada() {
        return this.cancelada;
    }

    // Há capacidade quando a atividade está ativa e o total de inscritos ativos é menor que o limite.
    public boolean temVagas() {
        return !cancelada && contarInscritos() < vagas;
    }

    // Compara duas atividades ativas da mesma data e verifica se seus horários se sobrepõem.
    // Cada atividade precisa começar antes de a outra terminar. O local fica fora dessa comparação.
    public boolean conflitaCom(Atividade outra) {
        return outra != null && outra != this
                && !cancelada && !outra.cancelada
                && data != null && data.equals(outra.data)
                && horaInicio != null && horaFim != null
                && outra.horaInicio != null && outra.horaFim != null
                && horaInicio.isBefore(horaFim) && outra.horaInicio.isBefore(outra.horaFim)
                && horaInicio.isBefore(outra.horaFim) && outra.horaInicio.isBefore(horaFim);
    }

    // Exige uma abertura anterior ao encerramento, que deve ocorrer até o início da atividade.
    public void definirPeriodoInscricoes(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)
                || fim.isAfter(data.atTime(horaInicio))) {
            throw new DadosInvalidosException("As inscrições devem terminar até o início da atividade.");
        }
        inicioInscricoes = inicio;
        fimInscricoes = fim;
    }

    // Só registra inscrições válidas, ativas e associadas a esta atividade.
    public void adicionarInscricao(Inscricao inscricao) {
        if (inscricao == null || inscricao.getAtividade() != this || !inscricao.isAtiva()) {
            throw new DadosInvalidosException("Inscrição inválida para esta atividade.");
        }
        validarDuplicidade(inscricao);
        // Quando há janela definida, a abertura conta como válida e o encerramento fica fora do período.
        LocalDateTime dataHora = inscricao.getDataHora();
        if (inicioInscricoes != null
                && (dataHora.isBefore(inicioInscricoes) || !dataHora.isBefore(fimInscricoes))) {
            throw new RegraNegocioException("Fora do período de inscrição.");
        }
        // A inscrição só entra na lista se a atividade estiver ativa e houver vaga.
        if (!temVagas()) {
            throw new RegraNegocioException("Atividade cancelada ou sem vagas.");
        }
        inscricoes.add(inscricao);
    }

    // Recupera o estado salvo sem aplicar o período atual a inscrições históricas.
    public void restaurarInscricao(Inscricao inscricao) {
        if (inscricao == null || inscricao.getAtividade() != this) {
            throw new DadosInvalidosException("Inscrição inválida para esta atividade.");
        }
        validarDuplicidade(inscricao);
        if (inscricao.isAtiva() && !temVagas()) {
            throw new RegraNegocioException("Atividade cancelada ou sem vagas.");
        }
        inscricoes.add(inscricao);
    }

    private void validarDuplicidade(Inscricao inscricao) {
        // Rejeita ID repetido ou outra inscrição ativa do mesmo participante.
        // Uma inscrição cancelada não impede que o participante tente se inscrever de novo com outro ID.
        for (Inscricao cadastrada : inscricoes) {
            boolean mesmoId = cadastrada.getId() == inscricao.getId();
            boolean mesmoParticipante = cadastrada.getParticipante().equals(inscricao.getParticipante());
            if (mesmoId || (inscricao.isAtiva() && cadastrada.isAtiva() && mesmoParticipante)) {
                throw new RegraNegocioException("Identificador ou inscrição ativa duplicada.");
            }
        }
    }

    // Retira a inscrição da lista interna. O estado da inscrição é controlado por Inscricao.cancelar.
    public void removerInscricao(Inscricao inscricao) {
        inscricoes.remove(inscricao);
    }

    // Conta somente as inscrições ativas para calcular a ocupação das vagas.
    public int contarInscritos() {
        int total = 0;
        for (Inscricao inscricao : inscricoes) {
            if (inscricao.isAtiva()) {
                total++;
            }
        }
        return total;
    }

    // Ignora valores nulos e usa a igualdade por e-mail do Palestrante para evitar duplicidade.
    public void adicionarPalestrante(Palestrante p) {
        if (p != null && !palestrantes.contains(p)) {
            palestrantes.add(p);
        }
    }
}
