package sgb.dto;

import sgb.modelo.Livro;

public record LivroDto(Integer id, String titulo, String autor, String isbn, int exemplares) {

    public static LivroDto de(Livro livro) {
        return new LivroDto(livro.getId(), livro.getTitulo(), livro.getAutor(),
                livro.getIsbn(), livro.getExemplaresDisponiveis());
    }
}
