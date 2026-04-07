# Manual — Daily Quest

---

## Arquitetura

### Visão Geral

O Daily Quest é uma API REST para gerenciar tarefas gamificadas. Cada usuário recebe tarefas de acordo com seu nível, ganha pontos ao concluí-las e pode disputar rankings em contextos coletivos.

O projeto usa **Spring Boot** para criar a API e **Spring Data JPA** para acessar o banco de dados. Em desenvolvimento, o banco utilizado é o **H2**, que roda em memória e não precisa de instalação.

---

### Tecnologias

| Tecnologia        | Versão | Função                                    |
|-------------------|--------|-------------------------------------------|
| Java              | 21     | Linguagem do projeto                      |
| Spring Boot       | 4.0.3  | Framework principal e servidor embutido   |
| Spring Data JPA   | —      | Acesso ao banco de dados (ORM)            |
| H2 Database       | —      | Banco em memória para desenvolvimento     |
| Lombok            | —      | Gera getters, setters e construtores      |
| Gradle            | —      | Ferramenta de build                       |

---

### Estrutura de Pacotes

```
ads.pbe.dailyquest/
|-- model/       — Classes que representam as tabelas do banco
|-- repository/  — Interfaces para consultar e salvar dados
|-- service/     — Regras de negócio
|-- controller/  — Endpoints que recebem as requisições HTTP
|-- dto/         — Objetos usados para entrada e saída de dados da API
```

- **model/** — entidades `Usuario`, `Tarefa`, `Contexto`, `ContextoUsuario`, `TarefaExecucao` e os enums `Nivel` e `TipoContexto`.
- **repository/** — interfaces que estendem `JpaRepository`, dando acesso ao banco com operações prontas de CRUD.
- **service/** — contém toda a lógica do sistema: calcular pontos, progressão de nível, ranking, filtragem de tarefas.
- **controller/** — recebe as requisições HTTP, chama o service e devolve a resposta. O `GlobalExceptionHandler` trata os erros e retorna o código HTTP adequado.
- **dto/** — classes usadas para receber dados do cliente (request) e enviar respostas (response), sem expor as entidades diretamente.

---

### Fluxo de uma Requisição

```
Cliente HTTP
    |
Controller  ->  Service  ->  Repository  ->  Banco H2
                  |
            Regras de negócio
            (pontos, nível, ranking)
```

Erros lançados no service são tratados automaticamente pelo `GlobalExceptionHandler`:
- `NoSuchElementException` → HTTP 404 (não encontrado)
- `IllegalArgumentException` → HTTP 400 (requisição inválida)

---

### Modelo de Dados

#### Entidades Principais

**Usuario**
- `id` (Long), `nome` (String), `experiencia` (Nivel)
- `consecutivaRealizadas`, `consecutivasFalhas` (int)
- Regras: ≥5 consecutivas realizadas → sobe nível; ≥3 falhas → desce nível

**Contexto**
- `id` (Long), `nome` (String), `descricao` (String), `tipo` (TipoContexto)
- Tipos: INDIVIDUAL (sem ranking) ou COLETIVO (com ranking)

**ContextoUsuario**
- Relacionamento N:N entre Usuario e Contexto
- Chave composta: `contextoId` + `usuarioId`
- `pontuacao` (int) — pontos do usuário no contexto

**Tarefa**
- `id` (Long), `descricao` (String), `pontos` (int), `nivel` (Nivel)
- `exclusiva` (boolean), `contexto` (FK), `exclusividade` (Usuario, nullable)
- Pontos: INICIANTE=10, INTERMEDIARIO=25, AVANCADO=50
- Tarefas exclusivas só podem ser feitas uma vez

**TarefaExecucao**
- `id` (Long), `usuario` (FK), `tarefa` (FK)
- `realizada` (boolean), `dataHora` (LocalDateTime)
- Histórico de entregas de tarefas

#### Enums

- **Nivel:** INICIANTE, INTERMEDIARIO, AVANCADO
- **TipoContexto:** INDIVIDUAL, COLETIVO

#### Relacionamentos

```
Usuario (1) --> (N) TarefaExecucao (N) --> (1) Tarefa (N) --> (1) Contexto
   |                                                              ^
   |-----------------> (N) ContextoUsuario (N) -------------------|
```

---

### Configuração

As configurações ficam em `src/main/resources/application.properties`:

- Banco H2 em memória: `jdbc:h2:mem:dailyquest`
- Console do H2 disponível em `/h2-console` (útil para inspecionar os dados durante o desenvolvimento)
- O Hibernate cria e atualiza as tabelas automaticamente (`ddl-auto=update`)
- Log de SQL ativado para facilitar a depuração

## API — Endpoints

### Convenções

- Base URL: `http://localhost:8080`
- Content-Type: `application/json`
- Erros seguem o formato: `{ "status": <código>, "erro": "<mensagem>" }`

---

### POST /contextos

Cria um novo contexto.

**Body:**
```json
{
  "nome": "string",
  "descricao": "string",
  "tipo": "INDIVIDUAL | COLETIVO"
}
```

**Respostas:**

| Código | Descrição                      |
|--------|--------------------------------|
| 201    | Contexto criado com sucesso    |
| 400    | Dados inválidos                |

---

### GET /contextos/{id}

Retorna os dados de um contexto pelo ID.

**Parâmetros de rota:** `id` - ID do contexto

**Respostas:**

| Código | Descrição               |
|--------|-------------------------|
| 200    | Dados do contexto       |
| 404    | Contexto não encontrado |

---

### GET /contextos/{id}/classificacao

Retorna o ranking de pontuação dos usuários em um contexto COLETIVO, ordenado do maior para o menor.

**Parâmetros de rota:** `id` - ID do contexto

**Resposta (200):**
```json
[
  { "posicao": 1, "usuarioId": 1, "nomeUsuario": "string", "pontuacao": 100 }
]
```

**Respostas:**

| Código | Descrição                                        |
|--------|--------------------------------------------------|
| 200    | Classificação retornada                          |
| 400    | Contexto é INDIVIDUAL e não possui classificação |
| 404    | Contexto não encontrado                          |

---

### POST /usuarios

Cria um novo usuário. O nível inicial é INICIANTE.

**Body:**
```json
{
  "nome": "string",
  "email": "string",
  "nivel": "INICIANTE | INTERMEDIARIO | AVANCADO"
}
```

**Respostas:**

| Código | Descrição               |
|--------|-------------------------|
| 201    | Usuário criado          |
| 400    | Dados inválidos         |

---

### GET /usuarios/{id}/pontuacao

Retorna a pontuação do usuário. Se `contextoId` for informado, retorna apenas a pontuação naquele contexto; caso contrário, retorna todos os contextos.

**Parâmetros de rota:** `id` - ID do usuário

**Query params:** `contextoId` (opcional) - ID do contexto

**Resposta (200):**
```json
[
  { "usuario": { "id": 1, "nome": "string" }, "contexto": { "id": 1, "nome": "string" }, "pontuacao": 50 }
]
```

**Respostas:**

| Código | Descrição                           |
|--------|-------------------------------------|
| 200    | Pontuação retornada                 |
| 404    | Usuário ou contexto não encontrado  |

---

### POST /tarefas

Publica uma nova tarefa em um contexto. Os pontos são calculados automaticamente com base no nível: INICIANTE=10, INTERMEDIARIO=25, AVANCADO=50.

**Body:**
```json
{
  "descricao": "string",
  "nivel": "INICIANTE | INTERMEDIARIO | AVANCADO",
  "exclusiva": true,
  "contextoId": 1
}
```

**Respostas:**

| Código | Descrição               |
|--------|-------------------------|
| 201    | Tarefa publicada        |
| 400    | Dados inválidos         |
| 404    | Contexto não encontrado |

---

### GET /usuarios/{id}/tarefas?contextoId={id}

Retorna as tarefas disponíveis para o usuário no contexto informado. Filtra pelo nível do usuário e exclui tarefas exclusivas já concluídas.

**Parâmetros de rota:** `id` - ID do usuário

**Query params:** `contextoId` (obrigatório) - ID do contexto

**Resposta (200):**
```json
[
  {
    "id": 1,
    "descricao": "string",
    "pontos": 10,
    "exclusiva": false,
    "nivel": "INICIANTE",
    "contextoId": 1,
    "contextoNome": "string"
  }
]
```

**Respostas:**

| Código | Descrição                                              |
|--------|--------------------------------------------------------|
| 200    | Lista de tarefas (pode ser vazia se não houver nenhuma)|
| 404    | Usuário ou contexto não encontrado                     |

---

### POST /usuarios/{id}/tarefas/{tarefaId}/entrega

Registra a entrega de uma tarefa. Se `realizada = true`, adiciona pontos ao usuário no contexto da tarefa e aplica a lógica de progressão de nível. Tarefas exclusivas só podem ser entregues uma vez.

**Parâmetros de rota:** `id` - ID do usuário, `tarefaId` - ID da tarefa

**Body:**
```json
{
  "realizada": true
}
```

**Resposta (201):** objeto `TarefaExecucao` com os campos `id`, `usuario`, `tarefa`, `realizada` e `dataHora`.

**Respostas:**

| Código | Descrição                                        |
|--------|--------------------------------------------------|
| 201    | Entrega registrada                               |
| 400    | Tarefa exclusiva já concluída                    |
| 404    | Usuário ou tarefa não encontrados                |

**Regras de progressão de nível:**
- ≥ 5 tarefas consecutivas realizadas → sobe um nível (se não for AVANCADO)
- ≥ 3 tarefas consecutivas não realizadas → desce um nível (se não for INICIANTE)
- Ao quebrar a sequência, o contador oposto é zerado