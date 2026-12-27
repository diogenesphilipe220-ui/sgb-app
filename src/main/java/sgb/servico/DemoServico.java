package sgb.servico;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sgb.modelo.Emprestimo;
import sgb.modelo.Livro;
import sgb.modelo.Usuario;
import sgb.repositorio.EmprestimoRepositorio;
import sgb.repositorio.LivroRepositorio;
import sgb.repositorio.UsuarioRepositorio;

/** Dados de demonstração (datas relativas a hoje) e limpeza do banco. */
@Service
public class DemoServico {

    private final EmprestimoRepositorio emprestimos;
    private final LivroRepositorio livros;
    private final UsuarioRepositorio usuarios;
    private final Clock relogio;

    public DemoServico(EmprestimoRepositorio emprestimos, LivroRepositorio livros,
                       UsuarioRepositorio usuarios, Clock relogio) {
        this.emprestimos = emprestimos;
        this.livros = livros;
        this.usuarios = usuarios;
        this.relogio = relogio;
    }

    @Transactional
    public void limpar() {
        emprestimos.deleteAllInBatch(); // primeiro os empréstimos, que referenciam os outros
        livros.deleteAllInBatch();
        usuarios.deleteAllInBatch();
    }

    @Transactional
    public void carregarExemplo() {
        limpar();
        LocalDate hoje = LocalDate.now(relogio);

        Livro dom = livros.save(new Livro("Dom Casmurro", "Machado de Assis", "9788525432018", 1));
        Livro memorias = livros.save(new Livro("Memórias Póstumas de Brás Cubas", "Machado de Assis", "9788535911664", 2));
        Livro cortico = livros.save(new Livro("O Cortiço", "Aluísio Azevedo", "9788508040353", 0));
        livros.save(new Livro("Vidas Secas", "Graciliano Ramos", "9788501015433", 5));

        Usuario maria = usuarios.save(new Usuario("Maria Silva", "52998224725", "maria@email.com"));
        Usuario joao = usuarios.save(new Usuario("João Pereira", "11144477735", "joao@email.com"));
        usuarios.save(new Usuario("Ana Souza", "93541134780", "ana@email.com"));

        emprestimos.save(new Emprestimo(maria, dom, hoje.minusDays(12), hoje.minusDays(5)));   // em atraso
        emprestimos.save(new Emprestimo(maria, memorias, hoje.minusDays(2), hoje.plusDays(5)));
        emprestimos.save(new Emprestimo(joao, cortico, hoje.minusDays(3), hoje.plusDays(4)));
    }
}
