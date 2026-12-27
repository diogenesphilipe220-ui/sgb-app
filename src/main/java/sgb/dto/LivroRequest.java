package sgb.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LivroRequest(
        @NotBlank(message = "Título é obrigatório.")
        @Size(min = 2, message = "Título deve ter pelo menos 2 caracteres.")
        String titulo,

        @NotBlank(message = "Autor é obrigatório.")
        @Size(min = 3, message = "Autor deve ter pelo menos 3 caracteres.")
        String autor,

        @NotBlank(message = "ISBN é obrigatório.")
        String isbn,

        @NotNull(message = "Exemplares é obrigatório.")
        @Min(value = 0, message = "Informe um número inteiro maior ou igual a 0.")
        Integer exemplares) {
}
