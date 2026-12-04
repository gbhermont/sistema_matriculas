# Diagrama de Classes — Sistema de Matrículas

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        +String id
        +String nome
        +String login
        +String senha
        +Role role
    }

    class Aluno {
        +String matricula
        +String cursoId
    }

    class Professor {
        +String registro
    }

    class Secretaria {
        +String setor
    }

    class Curso {
        +String id
        +String nome
        +int creditos
        +List~String~ disciplinaIds
    }

    class Disciplina {
        +String id
        +String nome
        +String codigo
        +String cursoId
        +String professorId
        +StatusDisciplina status
        +int capacidadeMaxima
        +int minimoParaAtivar
        +int totalMatriculados()
        +boolean temVaga()
    }

    class Matricula {
        +String id
        +String alunoId
        +String disciplinaId
        +String periodoId
        +TipoMatricula tipo
        +StatusMatricula status
        +LocalDateTime dataMatricula
    }

    class PeriodoMatricula {
        +String id
        +String semestre
        +LocalDate dataInicio
        +LocalDate dataFim
        +boolean aberto
    }

    class NotificacaoCobranca {
        +String id
        +String alunoId
        +String periodoId
        +List~String~ disciplinaIds
        +double valor
        +LocalDateTime dataNotificacao
    }

    class Role {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }

    class StatusDisciplina {
        <<enumeration>>
        PLANEJADA
        ATIVA
        CANCELADA
    }

    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }

    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario --> Role

    Curso "1" o-- "*" Disciplina : contém
    Disciplina --> Professor : lecionada por
    Disciplina --> StatusDisciplina
    Aluno "1" --> "*" Matricula : realiza
    Matricula --> Disciplina
    Matricula --> PeriodoMatricula
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
    PeriodoMatricula "1" --> "*" NotificacaoCobranca : gera
    Aluno "1" --> "*" NotificacaoCobranca : cobrado
```

## Regras de negócio refletidas no modelo

- **Aluno**: até **4** matrículas `OBRIGATORIA` e **2** `OPTATIVA` por período.
- **Disciplina**: `capacidadeMaxima = 60`; ao atingir, não aceita novas matrículas. `minimoParaAtivar = 3`.
- **PeriodoMatricula**: matrícula e cancelamento só são permitidos com `aberto == true`.
- **Fim do período**: disciplinas com `totalMatriculados() >= 3` tornam-se `ATIVA`; as demais `CANCELADA`.
- **NotificacaoCobranca**: criada automaticamente quando o aluno concretiza matrícula no período.
