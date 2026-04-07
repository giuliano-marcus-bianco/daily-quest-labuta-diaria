package ads.pbe.dailyquest.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private int consecutivaRealizadas;
    private int consecutivasFalhas;

    @Enumerated(EnumType.STRING)
    private Nivel experiencia;
}
