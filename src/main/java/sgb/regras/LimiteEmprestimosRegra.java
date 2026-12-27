package sgb.regras;

import org.springframework.stereotype.Component;
import sgb.excecao.RegraDeNegocioException;
import sgb.modelo.Livro;
import sgb.modelo.Usuario;
import sgb.repositorio.EmprestimoRepositorio;

/** RN02: no máximo 3 empréstimos ativos por usuário. */
@Component
public class LimiteEmprestimosRegra implements RegraEmprestimo {

    private static final int LIMITE_MAXIMO = 3;

    private final EmprestimoRepositorio emprestimos;

    public LimiteEmprestimosRegra(EmprestimoRepositorio emprestimos) {
        this.emprestimos = emprestimos;
    }

    @Override
    public void validar(Usuario usuario, Livro livro) {
        if (emprestimos.countByUsuarioIdAndDataDevolucaoIsNull(usuario.getId()) >= LIMITE_MAXIMO) {
            throw new RegraDeNegocioException(
                    "O usuário atingiu o limite de " + LIMITE_MAXIMO + " empréstimos ativos.");
        }
    }
}
