package sgb.servico;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sgb.excecao.RegraDeNegocioException;
import sgb.modelo.Livro;
import sgb.repositorio.LivroRepositorio;
import sgb.util.Documentos;

@Service
public class LivroServico {

    private final LivroRepositorio livros;

    public LivroServico(LivroRepositorio livros) {
        this.livros = livros;
    }

    @Transactional
    public Livro cadastrar(String titulo, String autor, String isbn, int exemplares) {
        if (!Documentos.isbnValido(isbn)) {
            throw new RegraDeNegocioException("isbn", "O ISBN deve ter 10 ou 13 dígitos.");
        }
        String isbnNormalizado = Documentos.somenteDigitos(isbn);
        if (livros.existsByIsbn(isbnNormalizado)) { // RN05
            throw new RegraDeNegocioException("isbn", "ISBN já cadastrado.");
        }
        return livros.save(new Livro(titulo.trim(), autor.trim(), isbnNormalizado, exemplares));
    }

    @Transactional(readOnly = true)
    public List<Livro> buscar(String termo) {
        String busca = termo == null ? "" : termo.trim();
        return livros.buscar(busca, Documentos.somenteDigitos(busca));
    }

    @Transactional(readOnly = true)
    public long contar() {
        return livros.count();
    }
}
