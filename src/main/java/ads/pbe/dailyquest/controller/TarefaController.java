package ads.pbe.dailyquest.controller;

import ads.pbe.dailyquest.dto.EntregaRequest;
import ads.pbe.dailyquest.dto.TarefaAvaliacaoResponse;
import ads.pbe.dailyquest.dto.TarefaRequest;
import ads.pbe.dailyquest.dto.TarefaResponse;
import ads.pbe.dailyquest.model.Tarefa;
import ads.pbe.dailyquest.model.TarefaExecucao;
import ads.pbe.dailyquest.service.TarefaExecucaoService;
import ads.pbe.dailyquest.service.TarefaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TarefaController {

    private final TarefaService tarefaService;
    private final TarefaExecucaoService tarefaExecucaoService;

    @PostMapping("/tarefas")
    public ResponseEntity<Tarefa> publicarTarefa(@Valid @RequestBody TarefaRequest request) {
        Tarefa tarefa = tarefaService.publicarTarefa(request);
        URI location = URI.create("/tarefas/" + tarefa.getId());
        return ResponseEntity.created(location).body(tarefa);
    }

    @GetMapping("/usuarios/{id}/tarefas")
    public ResponseEntity<List<TarefaResponse>> obterTarefas(
            @PathVariable Long id,
            @RequestParam Long contextoId) {
        List<Tarefa> tarefas = tarefaService.obterTarefaParaUsuario(id, contextoId);
        List<TarefaResponse> response = tarefas.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/usuarios/{id}/tarefas/{tarefaId}/execucoes")
    public ResponseEntity<TarefaExecucao> entregarTarefa(
            @PathVariable Long id,
            @PathVariable Long tarefaId,
            @Valid @RequestBody EntregaRequest request) {
        TarefaExecucao execucao = tarefaExecucaoService.registrarExecucao(id, tarefaId, request);
        URI location = URI.create("/usuarios/" + id + "/tarefas/" + tarefaId + "/execucoes/" + execucao.getId());
        return ResponseEntity.created(location).body(execucao);
    }

    private TarefaResponse toResponse(Tarefa tarefa) {
        TarefaResponse dto = new TarefaResponse();
        dto.setId(tarefa.getId());
        dto.setDescricao(tarefa.getDescricao());
        dto.setPontos(tarefa.getPontos());
        dto.setExclusiva(tarefa.isExclusiva());
        dto.setNivel(tarefa.getNivel());
        dto.setContextoId(tarefa.getContexto().getId());
        dto.setContextoNome(tarefa.getContexto().getNome());
        return dto;
    }

    @GetMapping("/tarefas/melhores-avaliadas")
    public ResponseEntity<List<TarefaAvaliacaoResponse>> listarTarefasBemAvaliadas(
        @RequestParam(name = "n", defaultValue = "10") int n) {
        List<TarefaAvaliacaoResponse> response = tarefaExecucaoService.listarMelhoresAvalidas(n);
        return ResponseEntity.ok(response);
    };
}
