# UML da Sprint 3

O diagrama mostra as abas de trabalhos, avaliações e programação, e como elas usam a persistência. As relações entre edições, atividades, inscrições, autorias e avaliações continuam descritas no [UML da Sprint 2](UML-Sprint2.md).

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
    class DemonstracaoSwing
    class Terminal

    JPanel <|-- PainelMostra
    PainelMostra <|-- PainelTrabalhos
    PainelMostra <|-- PainelAvaliacoes
    PainelMostra <|-- PainelProgramacao
    PainelMostra --> MostraService
    DemonstracaoSwing ..> PainelTrabalhos
    DemonstracaoSwing ..> PainelAvaliacoes
    DemonstracaoSwing ..> PainelProgramacao
    DemonstracaoSwing ..> Armazenamento
    Terminal ..> Armazenamento
    Armazenamento ..> MostraService
    MostraService --> Certificado
    Certificado --> Certificavel : titular
    Participante ..|> Certificavel
    Avaliador ..|> Certificavel
    Palestrante ..|> Certificavel
```

As três abas recebem a mesma instância de `MostraService` da janela. Após uma operação que muda os registros, a aba chama a ação de salvamento fornecida pela janela. A validação de cada operação continua no serviço ou nas classes de domínio.
