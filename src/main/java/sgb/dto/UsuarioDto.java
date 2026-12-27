package sgb.dto;

import sgb.modelo.Usuario;

public record UsuarioDto(Integer id, String nome, String cpf, String email) {

    public static UsuarioDto de(Usuario usuario) {
        return new UsuarioDto(usuario.getId(), usuario.getNome(), usuario.getCpf(), usuario.getEmail());
    }
}
