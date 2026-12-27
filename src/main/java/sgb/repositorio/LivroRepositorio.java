package sgb.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sgb.modelo.Livro;

public interface LivroRepositorio extends JpaRepository<Livro, Integer> {

    boolean existsByIsbn(String isbn);

    /** Busca por título, autor ou (se houver dígitos) trecho do ISBN. */
    @Query("""
            select l from Livro l
            where lower(l.titulo) like lower(concat('%', :termo, '%'))
               or lower(l.autor) like lower(concat('%', :termo, '%'))
               or (:digitos <> '' and l.isbn like concat('%', :digitos, '%'))
            order by l.titulo
            """)
    List<Livro> buscar(@Param("termo") String termo, @Param("digitos") String digitos);
}
