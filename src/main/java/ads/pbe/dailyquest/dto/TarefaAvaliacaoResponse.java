package ads.pbe.dailyquest.dto;

import lombok.Data;

@Data
public class TarefaAvaliacaoResponse {
    private Long identificacaoTarefa;
    private String nomeTarefa;
    private String nomeUsuario;
    private Integer avaliacao;

}