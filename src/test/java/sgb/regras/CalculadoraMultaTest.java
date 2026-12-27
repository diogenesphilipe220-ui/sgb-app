package sgb.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import sgb.modelo.Emprestimo;
import sgb.modelo.Livro;
import sgb.modelo.Usuario;

class CalculadoraMultaTest {

    private final CalculadoraMulta calculadora = new CalculadoraMulta();

    private Emprestimo criarEmprestimo(LocalDate dataPrevista) {
        Usuario usuario = new Usuario(1, "Maria", "52998224725", "maria@email.com");
        Livro livro = new Livro(1, "Dom Casmurro", "Machado de Assis", "9788525432018", 1);
        return new Emprestimo(1, usuario, livro, dataPrevista.minusDays(7), dataPrevista);
    }

    @Test
    void devolucaoNoPrazoNaoGeraMulta() {
        LocalDate prevista = LocalDate.of(2026, 11, 10);
        assertEquals(0.0, calculadora.calcular(criarEmprestimo(prevista), prevista), 0.001);
    }

    @Test
    void devolucaoAntecipadaNaoGeraMulta() {
        LocalDate prevista = LocalDate.of(2026, 11, 10);
        assertEquals(0.0, calculadora.calcular(criarEmprestimo(prevista), prevista.minusDays(2)), 0.001);
    }

    @Test
    void tresDiasDeAtrasoGeramMultaDeTresReais() {
        LocalDate prevista = LocalDate.of(2026, 11, 10);
        assertEquals(3.0, calculadora.calcular(criarEmprestimo(prevista), prevista.plusDays(3)), 0.001);
    }
}
