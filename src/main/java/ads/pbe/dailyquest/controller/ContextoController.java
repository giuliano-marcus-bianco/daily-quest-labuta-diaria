package ads.pbe.dailyquest.controller;

import ads.pbe.dailyquest.dto.ClassificacaoResponse;
import ads.pbe.dailyquest.dto.ContextoRequest;
import ads.pbe.dailyquest.dto.ContextoResponse;
import ads.pbe.dailyquest.model.Contexto;
import ads.pbe.dailyquest.model.ContextoUsuario;
import ads.pbe.dailyquest.service.ContextoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/contextos")
@RequiredArgsConstructor
public class ContextoController {

    private final ContextoService contextoService;

    @PostMapping
    public ResponseEntity<ContextoResponse> criarContexto(@Valid @RequestBody ContextoRequest request) {
        Contexto contexto = contextoService.criarContexto(request.getNome(), request.getDescricao(), request.getTipo());

        URI location = URI.create("/contextos/" + contexto.getId());
        return ResponseEntity.created(location).body(toResponse(contexto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContextoResponse> buscarPorId(@PathVariable Long id) {
        Contexto contexto = contextoService.buscarPorId(id);

        return ResponseEntity.ok(toResponse(contexto));
    }

    private ContextoResponse toResponse(Contexto contexto) {
        ContextoResponse dto = new ContextoResponse();
        dto.setId(contexto.getId());
        dto.setNome(contexto.getNome());
        dto.setDescricao(contexto.getDescricao());
        dto.setTipo(contexto.getTipo());
        return dto;
    }

    @GetMapping("/{id}/classificacao")
    public ResponseEntity<List<ClassificacaoResponse>> obterClassificacao(@PathVariable Long id) {
        List<ContextoUsuario> classificacao = contextoService.obterClassificacao(id);

        List<ClassificacaoResponse> response = new ArrayList<>();
        for (int i = 0; i < classificacao.size(); i++) {
            ContextoUsuario cu = classificacao.get(i);
            ClassificacaoResponse item = new ClassificacaoResponse();
            item.setPosicao(i + 1);
            item.setUsuarioId(cu.getUsuario().getId());
            item.setNomeUsuario(cu.getUsuario().getNome());
            item.setPontuacao(cu.getPontuacao());
            response.add(item);
        }

        return ResponseEntity.ok(response);
    }
}
