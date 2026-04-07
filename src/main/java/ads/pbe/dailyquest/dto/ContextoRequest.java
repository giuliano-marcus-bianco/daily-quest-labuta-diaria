package ads.pbe.dailyquest.dto;

import ads.pbe.dailyquest.model.TipoContexto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ContextoRequest {

    @NotBlank
    private String nome;
    private String descricao;

    @NotNull
    private TipoContexto tipo;
}
