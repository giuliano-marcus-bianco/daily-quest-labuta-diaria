package ads.pbe.dailyquest.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;

@Embeddable
@Data
public class ContextoUsuarioId implements Serializable {
    private Long contextoId;
    private Long usuarioId;
}
