package ufcmostra.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ufcmostra.modelo.*;
import ufcmostra.servico.MostraService;

/**
 * Salva e carrega todo o estado do MostraService em um arquivo de texto.
 *
 * Formato: uma linha por registro, campos separados por TAB. O primeiro campo é o
 * tipo do registro (EDICAO, PARTICIPANTE, ATIVIDADE...). Dentro dos campos, \, TAB e
 * quebra de linha são escritos como \\, \t e \n. A primeira linha é "UFCMOSTRA 1".
 *
 * Os vínculos são gravados por identificador (ano + id da atividade, id do participante
 * etc.). Ao carregar, os objetos são recriados pelos próprios construtores e métodos
 * do modelo, então todas as regras de negócio valem de novo e um arquivo adulterado
 * é recusado em vez de gerar objetos inconsistentes.
 */
public class Armazenamento {

    private static final String CABECALHO = "UFCMOSTRA\t1";

    // Arquivos gravados antes da troca de nome usam o mesmo formato.
    private static final String CABECALHO_ANTERIOR = "UFCONECTA\t1";

    private Armazenamento() { }

    // =====================================================================
    // SALVAR
    // =====================================================================

    /** Grava o estado inteiro. Escreve num arquivo temporário e só então troca o original. */
    public static void salvar(MostraService mostra, Path arquivo) {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);

        for (Edicao e : mostra.getEvento().getEdicoes()) {
            linhas.add(reg("EDICAO", e.getId(), e.getAno(), e.getDataInicio(), e.getDataFim(), e.getDescricao()));
        }
        for (Participante p : mostra.listarParticipantes()) {
            if (p instanceof Estudante s) {
                linhas.add(reg("PARTICIPANTE", "ESTUDANTE", p.getId(), p.getNome(), p.getEmail(),
                        p.getCurso(), p.getUnidade(), s.getMatricula(), s.getSemestre()));
            } else if (p instanceof Professor pr) {
                linhas.add(reg("PARTICIPANTE", "PROFESSOR", p.getId(), p.getNome(), p.getEmail(),
                        p.getCurso(), p.getUnidade(), pr.getSiape(), pr.getDepartamento()));
            }
        }
        for (Avaliador a : mostra.listarAvaliadores()) {
            linhas.add(reg("AVALIADOR", a.getId(), a.getProfessor().getId()));
        }

        for (Edicao e : mostra.getEvento().getEdicoes()) {
            for (Trabalho t : e.getTrabalhos()) {
                Participante resp = t.getAutorResponsavel();
                linhas.add(reg("TRABALHO", e.getAno(), t.getId(), t.getTitulo(), t.getResumo(),
                        t.getAreaTematica(), t.getSituacao(), resp == null ? "" : resp.getId()));
                for (Participante autor : t.getAutores()) {
                    linhas.add(reg("AUTOR", e.getAno(), t.getId(), autor.getId()));
                }
                for (Avaliador av : ordenados(t.getAvaliadores())) {
                    linhas.add(reg("ATRIBUICAO", e.getAno(), t.getId(), av.getId()));
                }
                for (Avaliacao ac : t.getAvaliacoes()) {
                    linhas.add(reg("AVALIACAO", e.getAno(), t.getId(), ac.getAvaliador().getId(),
                            ac.getNota(), ac.getParecer(), ac.getData()));
                }
            }
            for (Atividade a : e.listarAtividades()) {
                linhas.add(reg("ATIVIDADE", tipoDe(a), e.getAno(), a.getId(), a.getTitulo(), a.getDescricao(),
                        a.getLocal(), a.getData(), a.getHoraInicio(), a.getHoraFim(), a.getVagas(),
                        a.isCancelada(), a.getInicioInscricoes(), a.getFimInscricoes()));
                for (Palestrante p : a.getPalestrantes()) {
                    linhas.add(reg("PALESTRANTE", e.getAno(), a.getId(), p.getNome(), p.getEmail(),
                            p.getInstituicao(), p.getMiniBio()));
                }
                if (a instanceof Apresentacao ap) {
                    for (Trabalho t : ap.getTrabalhos()) {
                        linhas.add(reg("AGENDAMENTO", e.getAno(), a.getId(), t.getId()));
                    }
                }
            }
        }
        for (Inscricao i : mostra.listarInscricoes()) {
            Atividade a = i.getAtividade();
            if (a.getEdicao() == null) {
                continue; // atividade removida: a inscrição não tem mais onde ser recuperada
            }
            linhas.add(reg("INSCRICAO", i.getId(), i.getParticipante().getId(), a.getEdicao().getAno(),
                    a.getId(), i.getDataHora(), i.isAtiva(), i.isPresente()));
        }
        for (Certificado c : mostra.listarCertificados()) {
            Certificavel t = c.getTitular();
            if (t instanceof Participante p) {
                linhas.add(reg("CERTIFICADO", c.getNumero(), c.getEdicao().getAno(), c.getPapel(),
                        c.getReferencia(), c.getCargaHoraria(), c.getEmissao(), "PARTICIPANTE", p.getId()));
            } else if (t instanceof Avaliador a) {
                linhas.add(reg("CERTIFICADO", c.getNumero(), c.getEdicao().getAno(), c.getPapel(),
                        c.getReferencia(), c.getCargaHoraria(), c.getEmissao(), "AVALIADOR", a.getId()));
            } else if (t instanceof Palestrante p) {
                linhas.add(reg("CERTIFICADO", c.getNumero(), c.getEdicao().getAno(), c.getPapel(),
                        c.getReferencia(), c.getCargaHoraria(), c.getEmissao(), "PALESTRANTE",
                        p.getNome(), p.getEmail(), p.getInstituicao(), p.getMiniBio()));
            }
        }

        gravar(arquivo, linhas);
    }

    private static void gravar(Path arquivo, List<String> linhas) {
        Path destino = arquivo.toAbsolutePath();
        Path temporario = destino.resolveSibling(destino.getFileName() + ".tmp");
        try {
            if (destino.getParent() != null) {
                Files.createDirectories(destino.getParent());
            }
            Files.write(temporario, linhas, StandardCharsets.UTF_8);
            try {
                Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(temporario);
            } catch (IOException ignorado) {
                // nada a fazer: o erro principal é o que importa
            }
            throw new PersistenciaException("Não foi possível salvar em " + destino + ": " + e.getMessage());
        }
    }

    // =====================================================================
    // CARREGAR
    // =====================================================================

    /** Indica se já existe arquivo de dados (false na primeira execução). */
    public static boolean existe(Path arquivo) {
        return Files.isRegularFile(arquivo);
    }

    /**
     * Lê o arquivo e devolve um MostraService com tudo recriado.
     * Qualquer problema (arquivo ilegível, linha malformada, vínculo inexistente, regra violada)
     * vira PersistenciaException; nesse caso nenhum dado parcial é devolvido.
     */
    public static MostraService carregar(Path arquivo) {
        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            throw new PersistenciaException("Não foi possível ler " + arquivo + ": " + e.getMessage());
        }
        if (linhas.isEmpty() || (!linhas.get(0).equals(CABECALHO)
                && !linhas.get(0).equals(CABECALHO_ANTERIOR))) {
            throw new PersistenciaException("Arquivo não reconhecido (cabeçalho ausente ou de outra versão).");
        }

        // Separa os registros por tipo, mantendo a ordem do arquivo
        List<String[]> edicoes = new ArrayList<>(), participantes = new ArrayList<>(),
                avaliadores = new ArrayList<>(), trabalhos = new ArrayList<>(), autores = new ArrayList<>(),
                atribuicoes = new ArrayList<>(), avaliacoes = new ArrayList<>(), atividades = new ArrayList<>(),
                palestrantes = new ArrayList<>(), agendamentos = new ArrayList<>(),
                inscricoes = new ArrayList<>(), certificados = new ArrayList<>();
        for (int n = 1; n < linhas.size(); n++) {
            if (linhas.get(n).isBlank()) {
                continue;
            }
            String[] c = dividir(linhas.get(n));
            switch (c[0]) {
                case "EDICAO" -> edicoes.add(c);
                case "PARTICIPANTE" -> participantes.add(c);
                case "AVALIADOR" -> avaliadores.add(c);
                case "TRABALHO" -> trabalhos.add(c);
                case "AUTOR" -> autores.add(c);
                case "ATRIBUICAO" -> atribuicoes.add(c);
                case "AVALIACAO" -> avaliacoes.add(c);
                case "ATIVIDADE" -> atividades.add(c);
                case "PALESTRANTE" -> palestrantes.add(c);
                case "AGENDAMENTO" -> agendamentos.add(c);
                case "INSCRICAO" -> inscricoes.add(c);
                case "CERTIFICADO" -> certificados.add(c);
                default -> throw new PersistenciaException("Linha " + (n + 1) + ": registro desconhecido '" + c[0] + "'.");
            }
        }

        try {
            return reconstruir(edicoes, participantes, avaliadores, trabalhos, autores, atribuicoes,
                    avaliacoes, atividades, palestrantes, agendamentos, inscricoes, certificados);
        } catch (PersistenciaException e) {
            throw e;
        } catch (RuntimeException e) {
            // NumberFormatException, DateTimeParseException, índice fora do vetor, regra de negócio...
            throw new PersistenciaException("Arquivo inválido: " + e.getMessage());
        }
    }

    private static MostraService reconstruir(List<String[]> edicoes, List<String[]> participantes,
            List<String[]> avaliadores, List<String[]> trabalhos, List<String[]> autores,
            List<String[]> atribuicoes, List<String[]> avaliacoes, List<String[]> atividades,
            List<String[]> palestrantes, List<String[]> agendamentos, List<String[]> inscricoes,
            List<String[]> certificados) {

        MostraService mostra = new MostraService();

        for (String[] c : edicoes) {
            mostra.getEvento().adicionarEdicao(new Edicao(inteiro(c, 1), inteiro(c, 2),
                    LocalDate.parse(c[3]), LocalDate.parse(c[4]), c[5]));
        }
        for (String[] c : participantes) {
            Participante p = switch (c[1]) {
                case "ESTUDANTE" -> new Estudante(c[2], c[3], c[4], c[5], c[6], c[7], inteiro(c, 8));
                case "PROFESSOR" -> new Professor(c[2], c[3], c[4], c[5], c[6], c[7], c[8]);
                default -> throw new PersistenciaException("Tipo de participante desconhecido: " + c[1]);
            };
            mostra.cadastrarParticipante(p);
        }
        for (String[] c : avaliadores) {
            mostra.cadastrarAvaliador(inteiro(c, 1), c[2]);
        }

        // Trabalhos: criação com autores, depois avaliadores atribuídos e avaliações, e por fim a situação final
        for (String[] c : trabalhos) {
            int ano = inteiro(c, 1), id = inteiro(c, 2);
            List<String> ids = new ArrayList<>();
            for (String[] a : autores) {
                if (inteiro(a, 1) == ano && inteiro(a, 2) == id) {
                    ids.add(a[3]);
                }
            }
            String responsavel = c[7];
            ids.remove(responsavel);
            mostra.submeter(ano, id, c[3], c[4], c[5], responsavel, ids);
        }
        for (String[] c : atribuicoes) {
            mostra.buscarTrabalho(inteiro(c, 1), inteiro(c, 2)).adicionarAvaliador(mostra.buscarAvaliador(inteiro(c, 3)));
        }
        for (String[] c : avaliacoes) {
            mostra.buscarAvaliador(inteiro(c, 3)).avaliar(mostra.buscarTrabalho(inteiro(c, 1), inteiro(c, 2)),
                    Double.parseDouble(c[4]), c[5], LocalDate.parse(c[6]));
        }
        for (String[] c : trabalhos) {
            Trabalho t = mostra.buscarTrabalho(inteiro(c, 1), inteiro(c, 2));
            switch (c[6]) {
                case Trabalho.APROVADO, Trabalho.NAO_APROVADO -> t.definirSituacaoFinal();
                case Trabalho.CANCELADO -> t.cancelar();
                default -> { }
            }
            if (!t.getSituacao().equals(c[6])) {
                throw new PersistenciaException("Situação do trabalho " + t.getId()
                        + " não confere (salvo: " + c[6] + ", recalculado: " + t.getSituacao() + ").");
            }
        }

        // Atividades canceladas primeiro: assim um trabalho agendado numa sessão cancelada
        // e depois reagendado em outra sessão ativa não viola a regra "uma apresentação ativa".
        List<String[]> ordem = new ArrayList<>(atividades);
        ordem.sort(Comparator.comparing(c -> !Boolean.parseBoolean(c[11])));
        for (String[] c : ordem) {
            int ano = inteiro(c, 2), id = inteiro(c, 3);
            LocalDate data = LocalDate.parse(c[7]);
            LocalTime ini = LocalTime.parse(c[8]), fim = LocalTime.parse(c[9]);
            int vagas = inteiro(c, 10);
            Atividade a = switch (c[1]) {
                case "PALESTRA" -> new Palestra(id, c[4], c[5], c[6], data, ini, fim, vagas);
                case "OFICINA" -> new Oficina(id, c[4], c[5], c[6], data, ini, fim, vagas);
                case "MESA_REDONDA" -> new MesaRedonda(id, c[4], c[5], c[6], data, ini, fim, vagas);
                case "APRESENTACAO" -> new Apresentacao(id, c[4], c[5], c[6], data, ini, fim, vagas);
                default -> throw new PersistenciaException("Modalidade desconhecida: " + c[1]);
            };
            mostra.buscarEdicao(ano).adicionarAtividade(a);
            if (!c[12].isEmpty()) {
                a.definirPeriodoInscricoes(LocalDateTime.parse(c[12]), LocalDateTime.parse(c[13]));
            }
            for (String[] p : palestrantes) {
                if (inteiro(p, 1) == ano && inteiro(p, 2) == id) {
                    a.adicionarPalestrante(new Palestrante(p[3], p[4], p[5], p[6]));
                }
            }
            // Recupera o estado salvo, inclusive inscrições já canceladas.
            List<String[]> dela = new ArrayList<>();
            for (String[] i : inscricoes) {
                if (inteiro(i, 3) == ano && inteiro(i, 4) == id) {
                    dela.add(i);
                }
            }
            dela.sort(Comparator.comparingInt(i -> Integer.parseInt(i[1])));
            for (String[] i : dela) {
                Inscricao nova = new Inscricao(inteiro(i, 1), mostra.buscarParticipante(i[2]), a,
                        LocalDateTime.parse(i[5]), Boolean.parseBoolean(i[6]), Boolean.parseBoolean(i[7]));
                a.restaurarInscricao(nova);
                mostra.restaurarInscricao(nova);

            }
            if (a instanceof Apresentacao ap) {
                for (String[] g : agendamentos) {
                    if (inteiro(g, 1) == ano && inteiro(g, 2) == id) {
                        ap.adicionarTrabalho(mostra.buscarTrabalho(ano, inteiro(g, 3)));
                    }
                }
            }
            if (Boolean.parseBoolean(c[11])) {
                a.cancelar();
            }
        }

        // Inscrições cuja atividade não foi encontrada indicam arquivo inconsistente
        int esperadas = inscricoes.size();
        if (mostra.listarInscricoes().size() != esperadas) {
            throw new PersistenciaException("Há inscrições ligadas a atividades inexistentes.");
        }

        for (String[] c : certificados) {
            Edicao edicao = mostra.buscarEdicao(inteiro(c, 2));
            Certificavel titular = switch (c[7]) {
                case "PARTICIPANTE" -> mostra.buscarParticipante(c[8]);
                case "AVALIADOR" -> mostra.buscarAvaliador(Integer.parseInt(c[8]));
                case "PALESTRANTE" -> new Palestrante(c[8], c[9], c[10], c[11]);
                default -> throw new PersistenciaException("Titular de certificado desconhecido: " + c[7]);
            };
            mostra.restaurarCertificado(new Certificado(inteiro(c, 1), titular, edicao, c[4],
                    Double.parseDouble(c[5]), LocalDate.parse(c[6]), c[3]));
        }
        return mostra;
    }

    // =====================================================================
    // Auxiliares
    // =====================================================================

    private static String tipoDe(Atividade a) {
        if (a instanceof Palestra) return "PALESTRA";
        if (a instanceof Oficina) return "OFICINA";
        if (a instanceof MesaRedonda) return "MESA_REDONDA";
        if (a instanceof Apresentacao) return "APRESENTACAO";
        throw new PersistenciaException("Modalidade sem suporte para salvar: " + a.getClass().getSimpleName());
    }

    private static List<Avaliador> ordenados(java.util.Set<Avaliador> conjunto) {
        List<Avaliador> lista = new ArrayList<>(conjunto);
        lista.sort(Comparator.comparingInt(Avaliador::getId));
        return lista;
    }

    private static int inteiro(String[] campos, int posicao) {
        return Integer.parseInt(campos[posicao]);
    }

    // Monta uma linha: campos escapados, separados por TAB. null vira texto vazio.
    private static String reg(Object... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append('\t');
            sb.append(escapar(campos[i] == null ? "" : String.valueOf(campos[i])));
        }
        return sb.toString();
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
    }

    // Divide a linha em campos e desfaz o escape
    private static String[] dividir(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (int i = 0; i < linha.length(); i++) {
            char ch = linha.charAt(i);
            if (ch == '\t') {
                campos.add(atual.toString());
                atual.setLength(0);
            } else if (ch == '\\' && i + 1 < linha.length()) {
                char prox = linha.charAt(++i);
                atual.append(switch (prox) {
                    case 't' -> '\t';
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    default -> prox;
                });
            } else {
                atual.append(ch);
            }
        }
        campos.add(atual.toString());
        return campos.toArray(new String[0]);
    }
}
