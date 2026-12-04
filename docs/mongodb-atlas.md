# Conectando ao MongoDB Atlas

Guia para apontar o back-end para um cluster MongoDB Atlas.

## 1. Criar o cluster (resumo)

1. Crie conta em https://www.mongodb.com/cloud/atlas/register
2. **Build a Database** → plano **M0 Free** → **Create Deployment**.
3. **Database Access** → **Add New Database User** (Password). Guarde usuário e senha.
4. **Network Access** → **Add IP Address** → `0.0.0.0/0` (libera de qualquer lugar; ok para o laboratório).
5. **Database** → **Connect** → **Drivers** (Java) → copie a connection string.

## 2. Montar a connection string

A string vem assim:

```
mongodb+srv://USUARIO:<db_password>@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0
```

Ajuste duas coisas:
- Troque `<db_password>` pela senha real do usuário do banco.
- Insira o nome do banco `sistema_matriculas` logo após o host (antes do `?`):

```
mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/sistema_matriculas?retryWrites=true&w=majority&appName=Cluster0
```

> Se a senha tiver caracteres especiais (`@ : / ? # %`), faça o *URL-encode* (ex.: `@` → `%40`).

## 3. Fornecer a URI ao back-end

A aplicação lê a variável de ambiente `MONGODB_URI` (veja `application.yml`). Há duas formas:

### Opção A — Variável de ambiente na sessão (PowerShell)

```powershell
$env:MONGODB_URI = "mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/sistema_matriculas?retryWrites=true&w=majority&appName=Cluster0"
cd backend
mvn spring-boot:run
```

(A variável vale só para a janela atual do terminal.)

### Opção B — Arquivo `.env` (não versionado)

1. Copie `backend/.env.example` para `backend/.env` e preencha `MONGODB_URI`.
2. Carregue o `.env` antes de rodar. No PowerShell:

```powershell
cd backend
Get-Content .env | Where-Object { $_ -and $_ -notmatch '^\s*#' } | ForEach-Object {
  $k, $v = $_ -split '=', 2
  Set-Item "Env:$($k.Trim())" $v.Trim()
}
mvn spring-boot:run
```

## 4. Verificar

- No log de inicialização, não deve haver tentativa de conexão com `localhost:27017`.
- Na primeira execução com banco vazio, o `DataSeeder` cria os usuários de demonstração (secretaria/professor/aluno, senha `123456`).
- No Atlas, em **Database** → **Browse Collections**, você verá o banco `sistema_matriculas` com as coleções `usuarios`, `cursos`, `disciplinas`, `periodos`, `matriculas`, `notificacoes_cobranca`.

## Segurança

- Nunca comite a connection string nem o arquivo `.env` (já ignorado).
- Para a entrega, `0.0.0.0/0` no Network Access é aceitável; em produção, restrinja ao IP do servidor.
