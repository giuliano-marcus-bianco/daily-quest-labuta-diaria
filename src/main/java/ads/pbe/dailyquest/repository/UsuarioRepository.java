package ads.pbe.dailyquest.repository;

import ads.pbe.dailyquest.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
