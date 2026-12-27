package sgb.servico;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sgb.excecao.RecursoNaoEncontradoException;
import sgb.excecao.RegraDeNegocioException;
import sgb.modelo.Emprestimo;
import sgb.modelo.Livro;
import sgb.modelo.Usuario;
import sgb.regras.CalculadoraMulta;
import sgb.regras.RegraEmprestimo;
import sgb.repositorio.EmprestimoRepositorio;
import sgb.repositorio.LivroRepositorio;
import sgb.repositorio.UsuarioRepositorio;

@Service
public class EmprestimoServico {

    private static final int PRAZO_EM_DIAS = 7; // RN01

    private final EmprestimoRepositorio emprestimos;
    private final LivroRepositorio livros;
    private final UsuarioRepositorio usuarios;
    private final List<RegraEmprestimo> regras;
    private final CalculadoraMulta calculadoraMulta;
    private final Clock relogio;

    /** O Spring injeta aqui todas as classes que implementam RegraEmprestimo. */
    public EmprestimoServico(EmprestimoRepositorio emprestimos,
                             LivroRepositorio livros,
                             UsuarioRepositorio usuarios,
                             List<RegraEmprestimo> regras,
                             CalculadoraMulta calculadoraMulta,
                             Clock relogio) {
        this.emprestimos = emprestimos;
        this.livros = livros;
        this.usuarios = usuarios;
        this.regras = regras;
        this.calculadoraMulta = calculadoraMulta;
        this.relogio = relogio;
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }

    @Transactional
    public Emprestimo registrarEmprestimo(Integer usuarioId, Integer livroId) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
        Livro livro = livros.findById(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado."));

        for (RegraEmprestimo regra : regras) { // RN02 e RN03
            regra.validar(usuario, livro);
        }

        livro.retirarExemplar();
        LocalDate hoje = hoje();
        Emprestimo emprestimo = new Emprestimo(usuario, livro, hoje, hoje.plusDays(PRAZO_EM_DIAS));
        livros.save(livro);
        return emprestimos.save(emprestimo);
    }

    @Transactional
    public Emprestimo registrarDevolucao(Integer emprestimoId, LocalDate dataDevolucao) {
        Emprestimo emprestimo = emprestimos.findById(emprestimoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo não encontrado."));
        if (!emprestimo.estaAtivo()) {
            throw new RegraDeNegocioException("Empréstimo inválido ou já devolvido.");
        }
        if (dataDevolucao.isBefore(emprestimo.getDataEmprestimo())) {
            throw new RegraDeNegocioException("dataDevolucao",
                    "A devolução não pode ser anterior ao empréstimo.");
        }

        double multa = calculadoraMulta.calcular(emprestimo, dataDevolucao); // RN04
        emprestimo.registrarDevolucao(dataDevolucao, multa);
        emprestimo.getLivro().devolverExemplar();
        livros.save(emprestimo.getLivro());
        emprestimos.save(emprestimo);
        return emprestimo;
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> listarAtivos() {
        return emprestimos.findByDataDevolucaoIsNullOrderByDataPrevistaDevolucaoAsc();
    }

    @Transactional(readOnly = true)
    public List<Emprestimo> listarEmAtraso(LocalDate referencia) {
        return listarAtivos().stream()
                .filter(e -> e.estaEmAtraso(referencia))
                .toList();
    }
}
