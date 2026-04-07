package ads.pbe.dailyquest.service;

import ads.pbe.dailyquest.dto.TarefaRequest;
import ads.pbe.dailyquest.model.Contexto;
import ads.pbe.dailyquest.model.Nivel;
import ads.pbe.dailyquest.model.Tarefa;
import ads.pbe.dailyquest.model.Usuario;
import ads.pbe.dailyquest.repository.ContextoRepository;
import ads.pbe.dailyquest.repository.TarefaRepository;
import ads.pbe.dailyquest.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final ContextoRepository contextoRepository;
    private final UsuarioRepository usuarioRepository;

    public Tarefa publicarTarefa(TarefaRequest request) {
        Contexto contexto = contextoRepository.findById(request.getContextoId()).orElseThrow(() -> new NoSuchElementException("Contexto não encontrado"));

        Tarefa tarefa = new Tarefa();
        tarefa.setDescricao(request.getDescricao());
        tarefa.setNivel(request.getNivel());
        tarefa.setExclusiva(request.isExclusiva());
        tarefa.setContexto(contexto);
        tarefa.setPontos(calcularPontos(request.getNivel()));

        return tarefaRepository.save(tarefa);
    }

    public List<Tarefa> obterTarefaParaUsuario(Long usuarioId, Long contextoId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));

        contextoRepository.findById(contextoId)
                .orElseThrow(() -> new NoSuchElementException("Contexto não encontrado"));

        List<Nivel> niveisPermitidos = new ArrayList<>();
        for (Nivel n : Nivel.values()) {
            niveisPermitidos.add(n);
            if (n == usuario.getExperiencia()) break;
        }

        return tarefaRepository.findTarefasDisponiveis(niveisPermitidos, contextoId, usuarioId);
    }

    private int calcularPontos(Nivel nivel) {
        return switch (nivel) {
            case INICIANTE -> 10;
            case INTERMEDIARIO -> 25;
            case AVANCADO -> 50;
        };
    }
}
