# Extensão do Projeto Daily Quest

Esta documentação detalha as implementações referentes ao desafio de avaliação de tarefas pelos usuários.

## 1. Arquivos de código-fonte alterados ou incluídos

**Arquivos Alterados:**
* `src/main/java/ads/pbe/dailyquest/model/TarefaExecucao.java`
* `src/main/java/ads/pbe/dailyquest/dto/EntregaRequest.java`
* `src/main/java/ads/pbe/dailyquest/repository/TarefaExecucaoRepository.java`
* `src/main/java/ads/pbe/dailyquest/service/TarefaExecucaoService.java`
* `src/main/java/ads/pbe/dailyquest/controller/TarefaController.java`

**Arquivos Incluídos:**
* `src/main/java/ads/pbe/dailyquest/dto/TarefaAvaliacaoResponse.java`

## 2. Alterações realizadas

* **Modelo (`TarefaExecucao`)**: Adição do campo `avaliacao` (Integer) para armazenar a nota de 0 a 5 estrelas que o usuário atribui ao entregar uma tarefa realizada.
* **DTOs**: O `EntregaRequest` foi atualizado para receber o campo `avaliacao` no momento da requisição de entrega. Foi criado o novo DTO `TarefaAvaliacaoResponse` para encapsular e formatar as propriedades exigidas pela listagem final (identificador da tarefa, nome da tarefa, nome do usuário e avaliação).
* **Repositório**: Criação do método `@Query` `findTopTarefasAvaliadas` em `TarefaExecucaoRepository`, utilizando a interface `Pageable` do Spring para filtrar tarefas realizadas, que possuam avaliação, ordenando-as de forma decrescente pela nota e limitando a quantidade de resultados trazidos do banco.
* **Service**: Atualização do método `registrarExecucao` no `TarefaExecucaoService` para persistir o campo `avaliacao` caso a tarefa tenha sido realizada. Criação do método `listarMelhoresAvalidas(int limite)` responsável por buscar os dados paginados no repositório e converter as entidades para uma lista do DTO de resposta.
* **Controller**: Inclusão de um novo endpoint `GET` em `TarefaController` para expor a lista gerada para os clientes da API.

## 3. Descrição do novo endpoint

O novo *endpoint* permite que uma aplicação cliente liste as *N* tarefas mais bem avaliadas no sistema.

* **Método:** `GET`
* **URL:** `/tarefas/melhores-avaliadas?n={quantidade}`
* **Query Parameter:** `n` (Integer) - Representa a quantidade de tarefas a serem retornadas no ranking. Caso seja omitido, o padrão definido no sistema é retornar 10 tarefas.

**Exemplo de Requisição (Cliente solicitando as 2 melhores tarefas):**
\`\`\`http
GET http://localhost:8080/tarefas/melhores-avaliadas?n=2
\`\`\`

**Exemplo de Resposta (Status 200 OK):**
\`\`\`json
[
{
"identificacaoTarefa": 1,
"nomeTarefa": "Fazer a extensao do projeto",
"nomeUsuario": "Giuliano",
"avaliacao": 5
},
{
"identificacaoTarefa": 2,
"nomeTarefa": "Testar os endpoints no terminal",
"nomeUsuario": "Giuliano",
"avaliacao": 3
}
]
\`\`\`