package ads.pbe.dailyquest.service;

import ads.pbe.dailyquest.model.Contexto;
import ads.pbe.dailyquest.model.ContextoUsuario;
import ads.pbe.dailyquest.model.TipoContexto;
import ads.pbe.dailyquest.repository.ContextoRepository;
import ads.pbe.dailyquest.repository.ContextoUsuarioRepository;
import java.util.List;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContextoService {

    private final ContextoRepository contextoRepository;
    private final ContextoUsuarioRepository contextoUsuarioRepository;

    public Contexto criarContexto(
        String nome,
        String descricao,
        TipoContexto tipo
    ) {
        Contexto contexto = new Contexto();
        contexto.setNome(nome);
        contexto.setDescricao(descricao);
        contexto.setTipo(tipo);

        return contextoRepository.save(contexto);
    }

    public Contexto buscarPorId(Long id) {
        return contextoRepository
            .findById(id)
            .orElseThrow(() ->
                new NoSuchElementException("Contexto não encontrado")
            );
    }

    public List<ContextoUsuario> obterClassificacao(Long contextoId) {
        Contexto contexto = contextoRepository
            .findById(contextoId)
            .orElseThrow(() ->
                new NoSuchElementException("Contexto não encontrado")
            );

        if (contexto.getTipo() == TipoContexto.INDIVIDUAL) {
            throw new IllegalArgumentException(
                "Contexto INDIVIDUAL não possui classificação"
            );
        }

        return contextoUsuarioRepository.findByContexto_IdOrderByPontuacaoDesc(
            contextoId
        );
    }
}
