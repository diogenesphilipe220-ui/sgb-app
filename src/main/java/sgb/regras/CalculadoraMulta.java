package sgb.regras;

import java.time.LocalDate;
import org.springframework.stereotype.Component;
import sgb.modelo.Emprestimo;

/** RN04: multa de R$ 1,00 por dia de atraso. */
@Component
public class CalculadoraMulta {

    private static final double VALOR_POR_DIA = 1.00;

    public double calcular(Emprestimo emprestimo, LocalDate dataDevolucao) {
        return emprestimo.diasDeAtraso(dataDevolucao) * VALOR_POR_DIA;
    }
}
