package sgb.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sgb.modelo.Usuario;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    boolean existsByCpf(String cpf);

    /** Busca por nome ou (se houver dígitos) trecho do CPF. */
    @Query("""
            select u from Usuario u
            where lower(u.nome) like lower(concat('%', :termo, '%'))
               or (:digitos <> '' and u.cpf like concat('%', :digitos, '%'))
            order by u.nome
            """)
    List<Usuario> buscar(@Param("termo") String termo, @Param("digitos") String digitos);
}
