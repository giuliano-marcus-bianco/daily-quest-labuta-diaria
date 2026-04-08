package ads.pbe.dailyquest.service;

import ads.pbe.dailyquest.dto.TarefaAvaliacaoResponse;
import ads.pbe.dailyquest.dto.EntregaRequest;
import ads.pbe.dailyquest.model.Nivel;
import ads.pbe.dailyquest.model.Tarefa;
import ads.pbe.dailyquest.model.TarefaExecucao;
import ads.pbe.dailyquest.model.Usuario;
import ads.pbe.dailyquest.repository.TarefaExecucaoRepository;
import ads.pbe.dailyquest.repository.TarefaRepository;
import ads.pbe.dailyquest.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class TarefaExecucaoService {

    private final TarefaExecucaoRepository tarefaExecucaoRepository;
    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    public TarefaExecucao registrarExecucao(Long usuarioId, Long tarefaId, EntregaRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));

        Tarefa tarefa = tarefaRepository.findById(tarefaId)
                .orElseThrow(() -> new NoSuchElementException("Tarefa não encontrada"));

        if (tarefa.isExclusiva() && tarefa.getExclusividade() != null) {
            if (tarefa.getExclusividade().getId().equals(usuarioId)) {
                throw new IllegalArgumentException("Você já entregou essa tarefa exclusiva");
            }
            throw new IllegalArgumentException("Tarefa exclusiva já realizada por outro usuário");
        }

        TarefaExecucao execucao = new TarefaExecucao();
        execucao.setUsuario(usuario);
        execucao.setTarefa(tarefa);
        execucao.setRealizada(request.isRealizada());
        execucao.setDataHora(LocalDateTime.now());

        if (request.isRealizada() && request.getAvaliacao() != null) {
            execucao.setAvaliacao(request.getAvaliacao());
        }

        tarefaExecucaoRepository.save(execucao);

        if (request.isRealizada()) {
            usuarioService.atualizarPontuacao(usuarioId, tarefa.getContexto().getId(), tarefa.getPontos());

            if (tarefa.isExclusiva()) {
                tarefa.setExclusividade(usuario);
                tarefaRepository.save(tarefa);
            }

            usuario.setConsecutivaRealizadas(usuario.getConsecutivaRealizadas() + 1);
            usuario.setConsecutivasFalhas(0);
            if (usuario.getConsecutivaRealizadas() >= 5) {
                Nivel[] niveis = Nivel.values();
                int idx = usuario.getExperiencia().ordinal();
                if (idx < niveis.length - 1) {
                    usuario.setExperiencia(niveis[idx + 1]);
                }
                usuario.setConsecutivaRealizadas(0);
            }
        } else {
            usuario.setConsecutivasFalhas(usuario.getConsecutivasFalhas() + 1);
            usuario.setConsecutivaRealizadas(0);
            if (usuario.getConsecutivasFalhas() >= 3) {
                Nivel[] niveis = Nivel.values();
                int idx = usuario.getExperiencia().ordinal();
                if (idx > 0) {
                    usuario.setExperiencia(niveis[idx - 1]);
                }
                usuario.setConsecutivasFalhas(0);
            }
        }

        usuarioRepository.save(usuario);
        return execucao;
    }

    public List<TarefaAvaliacaoResponse> listarMelhoresAvalidas(int limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("Limite deve ser maior que zero");
        }

        List<TarefaExecucao> execucoes = tarefaExecucaoRepository.findTopTarefasAvaliadas(PageRequest.of(0, limite));

        List<TarefaAvaliacaoResponse> listaDeRespostas = new ArrayList<>();

        for (TarefaExecucao execucao: execucoes) {
            TarefaAvaliacaoResponse dto = new TarefaAvaliacaoResponse();

            dto.setIdentificacaoTarefa(execucao.getTarefa().getId());
            dto.setNomeTarefa(execucao.getTarefa().getDescricao());
            dto.setNomeUsuario(execucao.getUsuario().getNome());
            dto.setAvaliacao(execucao.getAvaliacao());

            listaDeRespostas.add(dto);
        }

        return listaDeRespostas;
    }
}
