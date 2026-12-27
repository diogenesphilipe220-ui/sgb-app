package sgb.regras;

import sgb.modelo.Livro;
import sgb.modelo.Usuario;

/** Regra que pode bloquear um empréstimo. Cada implementação é um @Component. */
public interface RegraEmprestimo {

    void validar(Usuario usuario, Livro livro);
}
