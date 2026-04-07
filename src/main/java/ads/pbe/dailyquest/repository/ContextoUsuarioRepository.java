package ads.pbe.dailyquest.repository;

import ads.pbe.dailyquest.model.ContextoUsuario;
import ads.pbe.dailyquest.model.ContextoUsuarioId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContextoUsuarioRepository extends JpaRepository<ContextoUsuario, ContextoUsuarioId> {

    List<ContextoUsuario> findByContexto_IdOrderByPontuacaoDesc(Long contextoId);

    List<ContextoUsuario> findByUsuario_Id(Long usuarioId);

    Optional<ContextoUsuario> findByUsuario_IdAndContexto_Id(Long usuarioId, Long contextoId);
}