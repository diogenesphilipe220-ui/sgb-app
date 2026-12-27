package sgb.repositorio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import sgb.modelo.Emprestimo;

public interface EmprestimoRepositorio extends JpaRepository<Emprestimo, Integer> {

    /** Empréstimos ainda não devolvidos, do prazo mais próximo para o mais distante. */
    List<Emprestimo> findByDataDevolucaoIsNullOrderByDataPrevistaDevolucaoAsc();

    long countByUsuarioIdAndDataDevolucaoIsNull(Integer usuarioId);

    long countByDataDevolucaoIsNull();
}
