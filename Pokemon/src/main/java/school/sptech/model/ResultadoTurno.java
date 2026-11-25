package school.sptech.model;

import java.util.List;

public record ResultadoTurno(
        List<String> mensagens,
        StatusBatalha status
) {
}
