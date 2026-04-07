package ads.pbe.dailyquest.repository;

import ads.pbe.dailyquest.model.TarefaExecucao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TarefaExecucaoRepository extends JpaRepository<TarefaExecucao, Long> {

    @Query("SELECT e.tarefa.id FROM TarefaExecucao e WHERE e.usuario.id = :usuarioId AND e.tarefa.exclusiva = true AND e.realizada = true")
    List<Long> findTarefasExclusivasConcluidas(@Param("usuarioId") Long usuarioId);

    boolean existsByUsuario_IdAndTarefa_IdAndRealizadaTrue(Long usuarioId, Long tarefaId);
}
