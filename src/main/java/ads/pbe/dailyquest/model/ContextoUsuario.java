package ads.pbe.dailyquest.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ContextoUsuario {

    @EmbeddedId
    private ContextoUsuarioId id;

    @ManyToOne
    @MapsId("contextoId")
    @JoinColumn(name = "contexto_id")
    private Contexto contexto;

    @ManyToOne
    @MapsId("usuarioId")
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private int pontuacao;
}
