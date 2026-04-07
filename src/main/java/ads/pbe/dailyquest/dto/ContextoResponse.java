package ads.pbe.dailyquest.dto;

import ads.pbe.dailyquest.model.TipoContexto;
import lombok.Data;

@Data
public class ContextoResponse {
    private Long id;
    private String nome;
    private String descricao;
    private TipoContexto tipo;
}
