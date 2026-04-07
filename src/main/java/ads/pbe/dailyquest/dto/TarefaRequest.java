package ads.pbe.dailyquest.dto;

import ads.pbe.dailyquest.model.Nivel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TarefaRequest {

    @NotBlank(message = "Descrição é obrigatório")
    private String descricao;

    @NotNull(message = "Nível é obrigatório")
    private Nivel nivel;

    @NotNull(message = "Campo exclusiva é obrigatório")
    private boolean exclusiva;

    @NotNull(message = "Contexto é obrigatório")
    private Long contextoId;
}
