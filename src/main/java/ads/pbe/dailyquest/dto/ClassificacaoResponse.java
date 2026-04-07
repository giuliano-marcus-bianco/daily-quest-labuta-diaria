package ads.pbe.dailyquest.dto;

import lombok.Data;

@Data
public class ClassificacaoResponse {
    private int posicao;
    private Long usuarioId;
    private String nomeUsuario;
    private int pontuacao;
}
