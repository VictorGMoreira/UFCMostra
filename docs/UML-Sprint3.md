# UML da Sprint 3

O diagrama mostra como as abas da janela principal usam o serviço e a persistência. As relações entre edições, atividades, inscrições, autorias e avaliações continuam descritas no [UML da Sprint 2](UML-Sprint2.md).

```mermaid
classDiagram
    class PainelMostra {
        <<abstract>>
        #salvarAlteracao()
    }
    class PainelTrabalhos
    class PainelAvaliacoes
    class PainelProgramacao
    class MostraService
    class Armazenamento {
        +carregar(arquivo)$ MostraService
        +salvar(mostra, arquivo)$
    }
    class Certificavel {
        <<interface>>
    }
    class Certificado
    class Main
    class JanelaPrincipal
    class Atualizavel {
        <<interface>>
        +atualizar()
    }
    class PainelEdicoesAtividades
    class PainelParticipantes
    class PainelInscricoes
    class DemonstracaoSwing
    class Terminal

    JPanel <|-- PainelMostra
    PainelMostra <|-- PainelTrabalhos
    PainelMostra <|-- PainelAvaliacoes
    PainelMostra <|-- PainelProgramacao
    PainelMostra --> MostraService
    Main ..> JanelaPrincipal
    Main ..> Terminal
    DemonstracaoSwing ..> JanelaPrincipal
    JFrame <|-- JanelaPrincipal
    JanelaPrincipal --> MostraService
    JanelaPrincipal ..> Armazenamento
    JanelaPrincipal --> PainelEdicoesAtividades
    JanelaPrincipal --> PainelParticipantes
    JanelaPrincipal --> PainelInscricoes
    JanelaPrincipal --> PainelTrabalhos
    JanelaPrincipal --> PainelAvaliacoes
    JanelaPrincipal --> PainelProgramacao
    PainelEdicoesAtividades ..|> Atualizavel
    PainelParticipantes ..|> Atualizavel
    PainelInscricoes ..|> Atualizavel
    Terminal ..> Armazenamento
    Armazenamento ..> MostraService
    MostraService --> Certificado
    Certificado --> Certificavel : titular
    Participante ..|> Certificavel
    Avaliador ..|> Certificavel
    Palestrante ..|> Certificavel
```

As seis abas recebem a mesma instância de `MostraService` da janela. Após uma operação que muda os registros, a aba chama a ação de salvamento fornecida pela janela. As abas de cadastro e inscrições atualizam suas tabelas ao serem selecionadas. A validação de cada operação continua no serviço ou nas classes de domínio.
