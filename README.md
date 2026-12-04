# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para informatizar o processo de matrículas de uma universidade. A secretaria mantém cursos, disciplinas, professores e períodos; os alunos se matriculam em disciplinas obrigatórias e optativas durante os períodos abertos; e os professores consultam seus alunos matriculados. Projeto do **Laboratório 03 – DIAW (PUC Minas)**.

---

## 📌 Sumário

- [Descrição do Projeto](#-descrição-do-projeto)
- [Stack Tecnológica](#-stack-tecnológica)
- [Arquitetura](#-arquitetura)
- [Modelagem (UML)](#-modelagem-uml)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Regras de Negócio](#-regras-de-negócio)
- [Como Executar](#-como-executar)
- [Conectando ao MongoDB Atlas](#-conectando-ao-mongodb-atlas)
- [Usuários de Demonstração](#-usuários-de-demonstração)
- [Endpoints da API](#-endpoints-da-api)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Autores](#-autores)
- [Licença](#-licença)

---

## 📖 Descrição do Projeto

Uma universidade pretende informatizar seu sistema de matrículas. A secretaria gera o currículo de cada semestre e mantém as informações sobre disciplinas, professores e alunos. Cada curso tem um nome, um número de créditos e é constituído por diversas disciplinas.

Os alunos podem se matricular em **4 disciplinas obrigatórias (1ª opção)** e em mais **2 optativas (alternativas)**. Existem períodos para efetuar matrículas, durante os quais o aluno pode se matricular ou cancelar matrículas. Ao fim do período, uma disciplina só fica ativa (ocorre no semestre seguinte) se tiver pelo menos **3 alunos** inscritos; caso contrário, é cancelada. O número máximo de alunos por disciplina é **60**. Ao concretizar a matrícula, o **sistema de cobrança** é notificado. Os professores acessam o sistema para ver os alunos matriculados em cada disciplina. Todos os usuários possuem senha para login.

---

## 🧰 Stack Tecnológica

| Camada | Tecnologia |
|--------|-----------|
| Back-end | **Java 21** + **Spring Boot 3.3.x** + **Spring Security (JWT)** |
| Build | **Apache Maven** |
| Front-end | **React 18 + Vite** + React Router + Axios |
| Banco de dados | **MongoDB Atlas** (Spring Data MongoDB) |
| Autenticação | Login obrigatório (usuário/senha) com **JWT** e hash **BCrypt** |

> [!NOTE]
> O laboratório sugere JDK 25 / Spring Boot 4.0.x. Como essas versões ainda são muito recentes e o ambiente de desenvolvimento usa o **JDK 21 (LTS)**, o projeto foi construído sobre **Spring Boot 3.3.x + Java 21** para garantir estabilidade. A migração para Spring Boot 4.0.x / JDK 25 é direta: o código não usa APIs removidas.

---

## 🏛 Arquitetura

Arquitetura em camadas (MVC + serviços), típica de aplicações Spring Boot:

```mermaid
flowchart TD
    subgraph Front["Front-end — React + Vite"]
        UI["Páginas por perfil\n(Aluno / Professor / Secretaria)"]
        AX["Axios + interceptor JWT"]
    end
    subgraph Back["Back-end — Spring Boot"]
        C["Controllers (REST)"]
        SEC["Spring Security + Filtro JWT"]
        S["Services (regras de negócio)"]
        R["Repositories (Spring Data)"]
    end
    DB[("MongoDB Atlas")]
    COB["Sistema de Cobrança\n(CobrancaService)"]

    UI --> AX -->|HTTP /api| SEC --> C --> S --> R --> DB
    S -.notifica.-> COB --> DB
```

---

## 📐 Modelagem (UML)

Os diagramas versionados estão em [`docs/`](docs/):

- [Diagrama de Casos de Uso](docs/diagrama-casos-de-uso.md)
- [Diagrama de Classes](docs/diagrama-de-classes.md)

### Diagrama de Casos de Uso

```mermaid
flowchart LR
    Aluno(("👤 Aluno"))
    Professor(("👤 Professor"))
    Secretaria(("👤 Secretaria"))
    Cobranca(("⚙️ Cobrança"))

    subgraph Sistema de Matrículas
        UC1["Efetuar login"]
        UC2["Matricular-se"]
        UC3["Cancelar matrícula"]
        UC4["Consultar minhas matrículas"]
        UC5["Consultar alunos da disciplina"]
        UC6["Gerenciar cursos"]
        UC7["Gerenciar disciplinas"]
        UC8["Gerenciar períodos"]
        UC9["Processar fim do período"]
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

### Diagrama de Classes

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        +String id
        +String nome
        +String login
        +String senha
        +getRole() Role
    }
    class Aluno { +String matricula +String cursoId }
    class Professor { +String registro }
    class Secretaria { +String setor }
    class Curso { +String id +String nome +int creditos +List disciplinaIds }
    class Disciplina {
        +String id +String nome +String codigo +int creditos
        +String cursoId +String professorId
        +StatusDisciplina status
        +int capacidadeMaxima +int minimoParaAtivar
    }
    class Matricula {
        +String id +String alunoId +String disciplinaId
        +String periodoId +TipoMatricula tipo
        +StatusMatricula status +LocalDateTime dataMatricula
    }
    class PeriodoMatricula {
        +String id +String semestre
        +LocalDate dataInicio +LocalDate dataFim +boolean aberto
    }
    class NotificacaoCobranca {
        +String id +String alunoId +String disciplinaId
        +String periodoId +double valor +LocalDateTime dataNotificacao
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Curso "1" o-- "*" Disciplina : contém
    Disciplina --> Professor : lecionada por
    Aluno "1" --> "*" Matricula : realiza
    Matricula --> Disciplina
    Matricula --> PeriodoMatricula
    PeriodoMatricula "1" --> "*" NotificacaoCobranca : gera
```

---

## 📝 Histórias de Usuário

### Aluno
- **Como** aluno, **quero** efetuar login com usuário e senha, **para** acessar o sistema com segurança.
- **Como** aluno, **quero** visualizar as disciplinas disponíveis e suas vagas, **para** decidir em quais me matricular.
- **Como** aluno, **quero** me matricular em até **4 disciplinas obrigatórias** e **2 optativas**, **para** montar minha grade do semestre.
- **Como** aluno, **quero** cancelar uma matrícula durante o período aberto, **para** ajustar minhas escolhas.
- **Como** aluno, **quero** consultar minhas matrículas do período, **para** acompanhar minha situação.

### Professor
- **Como** professor, **quero** efetuar login, **para** acessar minhas turmas.
- **Como** professor, **quero** ver as disciplinas que leciono, **para** acompanhar minhas turmas.
- **Como** professor, **quero** consultar os alunos matriculados em cada disciplina, **para** conhecer minha turma.

### Secretaria
- **Como** secretaria, **quero** cadastrar e manter cursos, disciplinas e usuários, **para** organizar o currículo do semestre.
- **Como** secretaria, **quero** abrir e fechar períodos de matrícula, **para** controlar quando os alunos podem se matricular.
- **Como** secretaria, **quero** que ao fechar o período as disciplinas com **menos de 3 alunos sejam canceladas** e as demais ativadas, **para** definir a oferta do próximo semestre.

---

## ⚖ Regras de Negócio

| # | Regra | Onde é aplicada |
|---|-------|-----------------|
| 1 | Login obrigatório para todos os perfis (aluno, professor, secretaria). | `SecurityConfig`, `AuthService` |
| 2 | Máximo de **4** disciplinas obrigatórias por aluno/período. | `MatriculaService.validarLimitePorTipo` |
| 3 | Máximo de **2** disciplinas optativas por aluno/período. | `MatriculaService.validarLimitePorTipo` |
| 4 | Capacidade máxima de **60** alunos; ao atingir, a disciplina fica **ENCERRADA** (inscrições encerradas). | `MatriculaService.validarCapacidade` + `DisciplinaService.sincronizarLotacao` |
| 5 | Matrícula/cancelamento apenas com **período aberto**. | `PeriodoService.periodoAbertoAtual` |
| 6 | Não permite matrícula duplicada ativa na mesma disciplina. | `MatriculaService.matricular` |
| 7 | Ao fechar o período: disciplina com **≥ 3** alunos → ATIVA; senão → CANCELADA. | `PeriodoService.fecharEProcessar` |
| 8 | Ao concretizar a matrícula, o **sistema de cobrança é notificado**. | `MatriculaService` → `CobrancaService.notificar` |
| 9 | Autorização por perfil (RBAC) nos endpoints. | `@PreAuthorize` nos controllers |

---

## 🚀 Como Executar

### Pré-requisitos
- **JDK 21+** e **Maven 3.9+**
- **Node.js 18+** e **npm**
- Uma instância MongoDB (Atlas ou local). Para demonstração rápida, há um perfil com MongoDB embarcado.

### 1. Back-end

```bash
cd backend

# Opção A — demonstração SEM instalar MongoDB (MongoDB embarcado):
mvn spring-boot:run -Pdev-mongo -Dspring-boot.run.profiles=dev-mongo

# Opção B — com MongoDB Atlas (recomendado para entrega):
# Defina a variável de ambiente e rode normalmente:
#   PowerShell:  $env:MONGODB_URI="mongodb+srv://usuario:senha@cluster.mongodb.net/sistema_matriculas"
#   bash:        export MONGODB_URI="mongodb+srv://..."
mvn spring-boot:run
```

O back-end sobe em **http://localhost:8080**. Na primeira execução com banco vazio, dados de demonstração são criados automaticamente.

### 2. Front-end

```bash
cd frontend
npm install
npm run dev
```

O front-end sobe em **http://localhost:5173** e faz proxy de `/api` para o back-end.

---

## 🍃 Conectando ao MongoDB Atlas

1. Crie um cluster gratuito em [MongoDB Atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário e senha.
3. Em **Network Access**, libere seu IP (ou `0.0.0.0/0` para testes).
4. Em **Connect → Drivers**, copie a *connection string*, no formato:
   `mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/sistema_matriculas`
5. Exporte a variável de ambiente `MONGODB_URI` com essa string antes de iniciar o back-end (veja a Opção B acima).

> [!TIP]
> Não comite a connection string no Git. Use variável de ambiente ou um arquivo `.env` (já ignorado pelo `.gitignore`).

---

## 👥 Usuários de Demonstração

Criados automaticamente quando o banco está vazio (senha padrão `123456`):

| Perfil | Login | Senha |
|--------|-------|-------|
| Secretaria | `secretaria` | `123456` |
| Professor | `professor` | `123456` |
| Aluno | `aluno` | `123456` |

---

## 🔌 Endpoints da API

| Método | Rota | Perfil | Descrição |
|--------|------|--------|-----------|
| POST | `/api/auth/login` | público | Autentica e retorna o token JWT |
| GET | `/api/auth/me` | autenticado | Dados do usuário logado |
| GET | `/api/disciplinas` | autenticado | Lista disciplinas |
| GET | `/api/disciplinas/{id}/alunos` | professor/secretaria | Alunos matriculados na disciplina |
| POST/PUT/DELETE | `/api/disciplinas/**` | secretaria | CRUD de disciplinas |
| GET/POST/PUT/DELETE | `/api/cursos/**` | secretaria (escrita) | CRUD de cursos |
| GET/POST | `/api/periodos` | secretaria (escrita) | Períodos de matrícula |
| PATCH | `/api/periodos/{id}/abrir` | secretaria | Abre o período |
| PATCH | `/api/periodos/{id}/fechar` | secretaria | Fecha e processa disciplinas |
| POST | `/api/matriculas` | aluno | Matricula o aluno em uma disciplina |
| GET | `/api/matriculas/minhas` | aluno | Matrículas do aluno |
| DELETE | `/api/matriculas/{id}` | aluno | Cancela uma matrícula |
| GET/POST | `/api/usuarios` | secretaria | Lista/cria usuários |

---

## 🗂 Estrutura de Pastas

```
sistema_matriculas/
├── backend/            # API Spring Boot (Java 21)
│   └── src/main/java/br/pucminas/diaw/matriculas/
│       ├── config/         # Security, CORS, properties, seeder
│       ├── controller/     # Endpoints REST
│       ├── domain/         # Entidades + enums
│       ├── dto/            # Objetos de transferência
│       ├── exception/      # Tratamento de erros
│       ├── repository/     # Spring Data MongoDB
│       ├── security/        # JWT, UserDetails
│       └── service/        # Regras de negócio
├── frontend/           # React + Vite
│   └── src/
│       ├── components/     # Navbar, rotas protegidas
│       ├── context/        # AuthContext
│       ├── pages/          # Telas por perfil
│       └── services/       # Cliente Axios
└── docs/               # Diagramas UML (casos de uso, classes)
```

---

## 👨‍💻 Autores
- **Autor:** Gabriel de Souza Junqueira Hermont
- **Professor:** João Paulo Carneiro Aramuni
- **Disciplina:** Desenvolvimento e Integração de Aplicações Web (DIAW) — Engenharia de Software, PUC Minas

---

## 📄 Licença

Projeto acadêmico distribuído sob a **Licença MIT**.
