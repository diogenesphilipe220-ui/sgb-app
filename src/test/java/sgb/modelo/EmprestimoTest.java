package sgb.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EmprestimoTest {

    private static final LocalDate PREVISTA = LocalDate.of(2026, 11, 10);

    private Emprestimo criarEmprestimo() {
        Usuario usuario = new Usuario(1, "Maria", "52998224725", "maria@email.com");
        Livro livro = new Livro(1, "Dom Casmurro", "Machado de Assis", "9788525432018", 1);
        return new Emprestimo(1, usuario, livro, PREVISTA.minusDays(7), PREVISTA);
    }

    @Test
    void emprestimoNovoEstaAtivo() {
        assertTrue(criarEmprestimo().estaAtivo());
    }

    @Test
    void emprestimoDevolvidoNaoEstaAtivo() {
        Emprestimo emprestimo = criarEmprestimo();
        emprestimo.registrarDevolucao(PREVISTA, 0.0);
        assertFalse(emprestimo.estaAtivo());
    }

    @Test
    void diasDeAtrasoNoPrazoEZero() {
        assertEquals(0, criarEmprestimo().diasDeAtraso(PREVISTA));
    }

    @Test
    void diasDeAtrasoAntesDoPrazoEZero() {
        assertEquals(0, criarEmprestimo().diasDeAtraso(PREVISTA.minusDays(3)));
    }

    @Test
    void diasDeAtrasoContaOsDiasAposOPrazo() {
        assertEquals(3, criarEmprestimo().diasDeAtraso(PREVISTA.plusDays(3)));
    }

    @Test
    void emprestimoAtivoAposOPrazoEstaEmAtraso() {
        assertTrue(criarEmprestimo().estaEmAtraso(PREVISTA.plusDays(1)));
    }

    @Test
    void emprestimoAtivoDentroDoPrazoNaoEstaEmAtraso() {
        assertFalse(criarEmprestimo().estaEmAtraso(PREVISTA));
    }

    @Test
    void emprestimoDevolvidoNaoEstaEmAtraso() {
        Emprestimo emprestimo = criarEmprestimo();
        emprestimo.registrarDevolucao(PREVISTA.plusDays(5), 5.0);
        assertFalse(emprestimo.estaEmAtraso(PREVISTA.plusDays(10)));
    }

    @Test
    void registrarDevolucaoGuardaDataEMulta() {
        Emprestimo emprestimo = criarEmprestimo();
        LocalDate devolucao = PREVISTA.plusDays(2);
        emprestimo.registrarDevolucao(devolucao, 2.0);
        assertEquals(devolucao, emprestimo.getDataDevolucao());
        assertEquals(2.0, emprestimo.getMulta(), 0.001);
    }
}
