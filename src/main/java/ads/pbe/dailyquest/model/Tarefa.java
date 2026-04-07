package ads.pbe.dailyquest.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Tarefa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;
    private int pontos;
    private boolean exclusiva;

    @Enumerated(EnumType.STRING)
    private Nivel nivel;

    @ManyToOne
    @JoinColumn(name = "contexto_id")
    private Contexto contexto;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario exclusividade;
}
