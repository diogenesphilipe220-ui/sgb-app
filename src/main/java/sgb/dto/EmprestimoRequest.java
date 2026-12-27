package sgb.dto;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(
        @NotNull(message = "Selecione um usuário.")
        Integer usuarioId,

        @NotNull(message = "Selecione um livro.")
        Integer livroId) {
}
