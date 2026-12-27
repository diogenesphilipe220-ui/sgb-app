package sgb.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sgb.excecao.RegraDeNegocioException;
import sgb.modelo.Emprestimo;
import sgb.modelo.Livro;
import sgb.modelo.Usuario;
import sgb.regras.CalculadoraMulta;
import sgb.regras.RegraEmprestimo;
import sgb.repositorio.EmprestimoRepositorio;
import sgb.repositorio.LivroRepositorio;
import sgb.repositorio.UsuarioRepositorio;

@ExtendWith(MockitoExtension.class)
class EmprestimoServicoTest {

    /** Relógio fixo: "hoje" é sempre 10/11/2026. */
    private static final Clock RELOGIO =
            Clock.fixed(Instant.parse("2026-11-10T12:00:00Z"), ZoneId.of("UTC"));

    @Mock
    private EmprestimoRepositorio emprestimos;
    @Mock
    private LivroRepositorio livros;
    @Mock
    private UsuarioRepositorio usuarios;
    @Mock
    private RegraEmprestimo regra;

    private Usuario usuario;
    private Livro livro;

    @BeforeEach
    void preparar() {
        usuario = new Usuario(1, "Maria", "52998224725", "maria@email.com");
        livro = new Livro(1, "Dom Casmurro", "Machado de Assis", "9788525432018", 2);
    }

    private EmprestimoServico criarServico(List<RegraEmprestimo> regras) {
        return new EmprestimoServico(emprestimos, livros, usuarios, regras, new CalculadoraMulta(), RELOGIO);
    }

    @Test
    void emprestimoTemPrazoDeSeteDiasEReduzOEstoque() {
        when(usuarios.findById(1)).thenReturn(Optional.of(usuario));
        when(livros.findById(1)).thenReturn(Optional.of(livro));
        when(emprestimos.save(any(Emprestimo.class))).thenAnswer(i -> i.getArgument(0));

        Emprestimo emprestimo = criarServico(List.of()).registrarEmprestimo(1, 1);

        assertEquals(LocalDate.of(2026, 11, 10), emprestimo.getDataEmprestimo());
        assertEquals(LocalDate.of(2026, 11, 17), emprestimo.getDataPrevistaDevolucao());
        assertEquals(1, livro.getExemplaresDisponiveis());
    }

    @Test
    void regraQueFalhaImpedeOEmprestimo() {
        when(usuarios.findById(1)).thenReturn(Optional.of(usuario));
        when(livros.findById(1)).thenReturn(Optional.of(livro));
        doThrow(new RegraDeNegocioException("bloqueado")).when(regra).validar(usuario, livro);
        EmprestimoServico servico = criarServico(List.of(regra));

        assertThrows(RegraDeNegocioException.class, () -> servico.registrarEmprestimo(1, 1));

        verify(emprestimos, never()).save(any(Emprestimo.class));
        assertEquals(2, livro.getExemplaresDisponiveis());
    }

    @Test
    void devolucaoComTresDiasDeAtrasoGeraMultaDeTresReais() {
        Emprestimo emprestimo = new Emprestimo(5, usuario, livro,
                LocalDate.of(2026, 10, 29), LocalDate.of(2026, 11, 5));
        when(emprestimos.findById(5)).thenReturn(Optional.of(emprestimo));

        Emprestimo devolvido = criarServico(List.of()).registrarDevolucao(5, LocalDate.of(2026, 11, 8));

        assertEquals(3.0, devolvido.getMulta(), 0.001);
        assertEquals(LocalDate.of(2026, 11, 8), devolvido.getDataDevolucao());
        assertEquals(3, livro.getExemplaresDisponiveis());
    }

    @Test
    void devolucaoRepetidaEBloqueada() {
        Emprestimo emprestimo = new Emprestimo(5, usuario, livro,
                LocalDate.of(2026, 10, 29), LocalDate.of(2026, 11, 5));
        emprestimo.registrarDevolucao(LocalDate.of(2026, 11, 5), 0.0);
        when(emprestimos.findById(5)).thenReturn(Optional.of(emprestimo));
        EmprestimoServico servico = criarServico(List.of());

        assertThrows(RegraDeNegocioException.class,
                () -> servico.registrarDevolucao(5, LocalDate.of(2026, 11, 8)));
    }

    @Test
    void devolucaoAnteriorAoEmprestimoEBloqueada() {
        Emprestimo emprestimo = new Emprestimo(5, usuario, livro,
                LocalDate.of(2026, 10, 29), LocalDate.of(2026, 11, 5));
        when(emprestimos.findById(5)).thenReturn(Optional.of(emprestimo));
        EmprestimoServico servico = criarServico(List.of());

        assertThrows(RegraDeNegocioException.class,
                () -> servico.registrarDevolucao(5, LocalDate.of(2026, 10, 1)));
    }
}
