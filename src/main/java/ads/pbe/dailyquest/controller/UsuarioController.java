package ads.pbe.dailyquest.controller;

import ads.pbe.dailyquest.dto.UsuarioRequest;
import ads.pbe.dailyquest.dto.UsuarioResponse;
import ads.pbe.dailyquest.model.ContextoUsuario;
import ads.pbe.dailyquest.model.Usuario;
import ads.pbe.dailyquest.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioResponse> criarUsuario(@Valid @RequestBody UsuarioRequest request) {
        Usuario usuario = usuarioService.criarUsuario(request.getNome(), request.getNivel());

        URI location = URI.create("/usuarios/" + usuario.getId());
        return ResponseEntity.created(location).body(toResponse(usuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarPorId(id);

        return ResponseEntity.ok(toResponse(usuario));
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        UsuarioResponse dto = new UsuarioResponse();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setExperiencia(usuario.getExperiencia());
        dto.setConsecutivaRealizadas(usuario.getConsecutivaRealizadas());
        dto.setConsecutivasFalhas(usuario.getConsecutivasFalhas());
        return dto;
    }

    @GetMapping("/{id}/pontuacao")
    public ResponseEntity<List<ContextoUsuario>> obterPontuacao(@PathVariable Long id, @RequestParam(required = false) Long contextoId) {

        return ResponseEntity.ok(usuarioService.obterPontuacao(id, contextoId));
    }
}
