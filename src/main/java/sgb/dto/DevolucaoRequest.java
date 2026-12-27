package sgb.dto;

import jakarta.validation.constraints.NotBlank;

public record DevolucaoRequest(
        @NotBlank(message = "Informe a data da devolução.")
        String dataDevolucao) {
}
