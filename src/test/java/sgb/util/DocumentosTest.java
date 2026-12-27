package sgb.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DocumentosTest {

    @Test
    void cpfValidoComESemMascara() {
        assertTrue(Documentos.cpfValido("52998224725"));
        assertTrue(Documentos.cpfValido("529.982.247-25"));
    }

    @Test
    void cpfComDigitosRepetidosEInvalido() {
        assertFalse(Documentos.cpfValido("111.111.111-11"));
    }

    @Test
    void cpfComDigitoVerificadorErradoEInvalido() {
        assertFalse(Documentos.cpfValido("123.456.789-00"));
    }

    @Test
    void cpfComTamanhoErradoEInvalido() {
        assertFalse(Documentos.cpfValido("123"));
        assertFalse(Documentos.cpfValido(null));
    }

    @Test
    void isbnAceitaDezOuTrezeDigitos() {
        assertTrue(Documentos.isbnValido("9788525432018"));
        assertTrue(Documentos.isbnValido("978-85-359-0277-5"));
        assertTrue(Documentos.isbnValido("8525432016"));
    }

    @Test
    void isbnComOutroTamanhoEInvalido() {
        assertFalse(Documentos.isbnValido("123"));
        assertFalse(Documentos.isbnValido(""));
    }

    @Test
    void somenteDigitosRemoveMascara() {
        assertEquals("52998224725", Documentos.somenteDigitos("529.982.247-25"));
    }
}
