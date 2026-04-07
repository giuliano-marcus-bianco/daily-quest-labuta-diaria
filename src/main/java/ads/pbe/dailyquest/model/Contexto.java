package ads.pbe.dailyquest.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Contexto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private String descricao;

    @Enumerated(EnumType.STRING)
    private TipoContexto tipo;
}
