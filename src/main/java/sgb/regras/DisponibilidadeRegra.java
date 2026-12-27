package sgb.regras;

import org.springframework.stereotype.Component;
import sgb.excecao.RegraDeNegocioException;
import sgb.modelo.Livro;
import sgb.modelo.Usuario;

/** RN03: não é possível emprestar um livro sem exemplares disponíveis. */
@Component
public class DisponibilidadeRegra implements RegraEmprestimo {

    @Override
    public void validar(Usuario usuario, Livro livro) {
        if (!livro.temExemplarDisponivel()) {
            throw new RegraDeNegocioException("Livro sem exemplares disponíveis.");
        }
    }
}
