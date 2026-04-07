package ads.pbe.dailyquest.dto;

import ads.pbe.dailyquest.model.Nivel;
import lombok.Data;

@Data
public class UsuarioResponse {
    private Long id;
    private String nome;
    private Nivel experiencia;
    private int consecutivaRealizadas;
    private int consecutivasFalhas;
}
