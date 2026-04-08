package ads.pbe.dailyquest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class EntregaRequest {
    private boolean realizada;

    @Min(value = 0, message = "A avaliação deve ser no mínimo 0")
    @Max(value = 5, message = "A avaliação deve ser no máximo 5")
    private Integer avaliacao;
}
