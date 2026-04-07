package ads.pbe.dailyquest.dto;

import ads.pbe.dailyquest.model.Nivel;
import lombok.Data;

@Data
public class TarefaResponse {
    private Long id;
    private String descricao;
    private int pontos;
    private boolean exclusiva;
    private Nivel nivel;
    private Long contextoId;
    private String contextoNome;
}
