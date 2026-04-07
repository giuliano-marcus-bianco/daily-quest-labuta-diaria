package ads.pbe.dailyquest.repository;

import ads.pbe.dailyquest.model.Nivel;
import ads.pbe.dailyquest.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    @Query("SELECT t FROM Tarefa t WHERE t.nivel IN :niveis AND t.contexto.id = :contextoId " +
           "AND (t.exclusiva = false OR t.id NOT IN " +
           "(SELECT e.tarefa.id FROM TarefaExecucao e WHERE e.usuario.id = :usuarioId AND e.tarefa.exclusiva = true AND e.realizada = true))")
    List<Tarefa> findTarefasDisponiveis(@Param("niveis") List<Nivel> niveis,
                                        @Param("contextoId") Long contextoId,
                                        @Param("usuarioId") Long usuarioId);
}
