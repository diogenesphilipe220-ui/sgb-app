package sgb.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LivroTest {

    private Livro criarLivro(int exemplares) {
        return new Livro(1, "Dom Casmurro", "Machado de Assis", "9788525432018", exemplares);
    }

    @Test
    void livroComExemplaresEstaDisponivel() {
        assertTrue(criarLivro(2).temExemplarDisponivel());
    }

    @Test
    void livroSemExemplaresNaoEstaDisponivel() {
        assertFalse(criarLivro(0).temExemplarDisponivel());
    }

    @Test
    void retirarExemplarDiminuiOEstoque() {
        Livro livro = criarLivro(2);
        livro.retirarExemplar();
        assertEquals(1, livro.getExemplaresDisponiveis());
    }

    @Test
    void retirarExemplarSemEstoqueLancaExcecao() {
        Livro livro = criarLivro(0);
        assertThrows(IllegalStateException.class, livro::retirarExemplar);
    }

    @Test
    void devolverExemplarAumentaOEstoque() {
        Livro livro = criarLivro(1);
        livro.devolverExemplar();
        assertEquals(2, livro.getExemplaresDisponiveis());
    }
}
