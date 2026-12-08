# Diagrama de classes da Sprint 2

```mermaid
classDiagram
    direction LR
    class Main
    class Terminal {
        +executar()
    }
    class MostraService {
        +inscrever(participanteId, ano, atividadeId) Inscricao
        +submeter(ano, id, titulo, resumo, area, responsavel, coautores) Trabalho
        +buscarTrabalho(ano, id) Trabalho
        +programacao(ano, criterio) List
    }
    class Repositorio {
        <<interface>>
        +cadastrar(id, entidade)
        +buscar(id) T
        +listar() List
        +remover(id)
    }
    class RepositorioEmMemoria
    class Evento
    class Edicao {
        +listarAtividades() List
        +listarAtividades(tipo) List
        +listarAtividades(inicio, fim) List
        +listarTrabalhosAprovados() List
    }
    class Atividade {
        <<abstract>>
        +getTipo()* String
        +getResumo()* String
        +definirPeriodoInscricoes(inicio, fim)
        +adicionarInscricao(inscricao)
        +cancelar()
    }
    class Palestra
    class Oficina
    class MesaRedonda
    class Apresentacao {
        +adicionarTrabalho(trabalho)
        +removerTrabalho(trabalho)
        +getTrabalhos() List
    }
    class Participante {
        <<abstract>>
        +getPapel()* String
        +atualizar(nome, email, curso, unidade)
    }
    class Estudante
    class Professor
    class Palestrante {
        +de(professor)$ Palestrante
    }
    class Inscricao {
        +cancelar()
        +isAtiva() boolean
    }
    class Trabalho {
        +adicionarAutor(participante)
        +adicionarAutor(participante, responsavel)
        +adicionarAvaliador(avaliador)
        +calcularMedia() double
        +definirSituacaoFinal()
    }
    class Autoria
    class Avaliador {
        +avaliar(trabalho, nota, parecer) Avaliacao
    }
    class Avaliacao
    class UFCMostraException
    class DadosInvalidosException
    class RegraNegocioException
    class EntidadeNaoEncontradaException

    Main ..> Terminal
    Terminal --> MostraService
    MostraService --> Evento
    MostraService --> Repositorio
    RepositorioEmMemoria ..|> Repositorio
    Evento "1" --> "0..*" Edicao
    Edicao "0..1" --> "0..*" Atividade
    Edicao "1" --> "0..*" Trabalho
    Atividade <|-- Palestra
    Atividade <|-- Oficina
    Atividade <|-- MesaRedonda
    Atividade <|-- Apresentacao
    Atividade "1" --> "0..*" Inscricao
    Atividade "0..*" --> "0..*" Palestrante
    Palestrante ..> Professor : fábrica
    Participante <|-- Estudante
    Participante <|-- Professor
    Inscricao "0..*" --> "1" Participante
    Trabalho "1" *-- "1..*" Autoria
    Autoria "0..*" --> "1" Participante
    Trabalho "0..*" --> "0..*" Avaliador
    Avaliador "0..1" --> "1" Professor
    Trabalho "1" --> "0..*" Avaliacao
    Avaliacao "0..*" --> "1" Avaliador
    Apresentacao --> "0..*" Trabalho : programação
    UFCMostraException <|-- DadosInvalidosException
    UFCMostraException <|-- RegraNegocioException
    UFCMostraException <|-- EntidadeNaoEncontradaException
```

Cada trabalho tem um autor responsável. Uma apresentação ativa recebe trabalhos aprovados da própria edição. Cada trabalho pode ocupar até uma sessão ativa. Sessões canceladas podem manter o registro dos trabalhos que estavam associados a elas.
