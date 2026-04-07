package ads.pbe.dailyquest.repository;

import ads.pbe.dailyquest.model.Contexto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContextoRepository extends JpaRepository<Contexto, Long> {
    Optional<Contexto> findById(Long id);
}
