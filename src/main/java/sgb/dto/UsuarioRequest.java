package sgb.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "Nome é obrigatório.")
        @Size(min = 3, message = "Nome deve ter pelo menos 3 caracteres.")
        String nome,

        @NotBlank(message = "CPF é obrigatório.")
        String cpf,

        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "Informe um e-mail válido.")
        String email) {
}
