# Diagrama de Casos de Uso — Sistema de Matrículas

```mermaid
flowchart LR
    Aluno(("👤 Aluno"))
    Professor(("👤 Professor"))
    Secretaria(("👤 Secretaria"))
    Cobranca(("⚙️ Sistema de Cobrança"))

    subgraph Sistema de Matrículas
        UC1["Efetuar login"]
        UC2["Matricular-se em disciplina"]
        UC3["Cancelar matrícula"]
        UC4["Consultar minhas matrículas"]
        UC5["Consultar alunos de uma disciplina"]
        UC6["Gerenciar cursos"]
        UC7["Gerenciar disciplinas"]
        UC8["Gerenciar períodos de matrícula"]
        UC9["Processar fim do período\n(ativar/cancelar disciplinas)"]
        UC10["Notificar cobrança"]
    end

    Aluno --- UC1
    Aluno --- UC2
    Aluno --- UC3
    Aluno --- UC4

    Professor --- UC1
    Professor --- UC5

    Secretaria --- UC1
    Secretaria --- UC6
    Secretaria --- UC7
    Secretaria --- UC8
    Secretaria --- UC9

    UC2 -. include .-> UC10
    UC10 --- Cobranca
```

## Descrição dos casos de uso

| ID | Caso de uso | Ator | Descrição |
|----|-------------|------|-----------|
| UC1 | Efetuar login | Todos | Autentica o usuário com e-mail/usuário e senha, retornando um token JWT. |
| UC2 | Matricular-se em disciplina | Aluno | Aluno se inscreve em disciplina como obrigatória (máx. 4) ou optativa (máx. 2), respeitando o limite de 60 vagas e o período aberto. |
| UC3 | Cancelar matrícula | Aluno | Aluno cancela uma matrícula enquanto o período estiver aberto. |
| UC4 | Consultar minhas matrículas | Aluno | Lista as disciplinas em que o aluno está matriculado no semestre. |
| UC5 | Consultar alunos de uma disciplina | Professor | Professor visualiza a lista de alunos matriculados nas disciplinas que leciona. |
| UC6 | Gerenciar cursos | Secretaria | CRUD de cursos (nome, créditos, disciplinas). |
| UC7 | Gerenciar disciplinas | Secretaria | CRUD de disciplinas e associação a professores/cursos. |
| UC8 | Gerenciar períodos de matrícula | Secretaria | Abre/fecha períodos de matrícula de um semestre. |
| UC9 | Processar fim do período | Secretaria | Ao fechar o período, ativa disciplinas com ≥ 3 alunos e cancela as demais. |
| UC10 | Notificar cobrança | Sistema | Ao concretizar matrícula, notifica o sistema de cobrança do aluno. |
