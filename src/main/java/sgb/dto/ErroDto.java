package sgb.dto;

import java.util.Map;

public record ErroDto(String mensagem, String campo, Map<String, String> erros) {
}
