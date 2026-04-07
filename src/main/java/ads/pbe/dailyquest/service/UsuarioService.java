package ads.pbe.dailyquest.service;

import ads.pbe.dailyquest.model.ContextoUsuario;
import ads.pbe.dailyquest.model.ContextoUsuarioId;
import ads.pbe.dailyquest.model.Nivel;
import ads.pbe.dailyquest.model.Usuario;
import ads.pbe.dailyquest.repository.ContextoRepository;
import ads.pbe.dailyquest.repository.ContextoUsuarioRepository;
import ads.pbe.dailyquest.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ContextoUsuarioRepository contextoUsuarioRepository;
    private final ContextoRepository contextoRepository;

    public Usuario criarUsuario(String nome, Nivel nivel) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setConsecutivasFalhas(0);
        usuario.setConsecutivaRealizadas(0);
        usuario.setExperiencia(nivel);

        return usuarioRepository.save(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));
    }

    public List<ContextoUsuario> obterPontuacao(Long usuarioId, Long contextoId) {
        buscarPorId(usuarioId);

        if (contextoId != null) {
            ContextoUsuario contextoUsuario = contextoUsuarioRepository
                    .findByUsuario_IdAndContexto_Id(usuarioId, contextoId)
                    .orElseThrow(() -> new NoSuchElementException("Pontuação não encontrada para este contexto"));
            return List.of(contextoUsuario);
        }

        return contextoUsuarioRepository.findByUsuario_Id(usuarioId);
    }

    public void atualizarPontuacao(Long usuarioId, Long contextoId, int pontosGanhos) {
        ContextoUsuario contextoUsuario = contextoUsuarioRepository.findByUsuario_IdAndContexto_Id(usuarioId, contextoId)
                .orElseGet(() -> {
                    ContextoUsuarioId novoId = new ContextoUsuarioId();
                    novoId.setContextoId(contextoId);
                    novoId.setUsuarioId(usuarioId);
                    ContextoUsuario novo = new ContextoUsuario();
                    novo.setId(novoId);
                    novo.setUsuario(usuarioRepository.findById(usuarioId).orElseThrow());
                    novo.setContexto(contextoRepository.findById(contextoId).orElseThrow());
                    novo.setPontuacao(0);
                    return novo;
                });

        contextoUsuario.setPontuacao(contextoUsuario.getPontuacao() + pontosGanhos);
        contextoUsuarioRepository.save(contextoUsuario);
    }
}
