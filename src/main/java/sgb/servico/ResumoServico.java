package sgb.servico;

import org.springframework.stereotype.Service;
import sgb.dto.ResumoDto;

@Service
public class ResumoServico {

    private final LivroServico livros;
    private final EmprestimoServico emprestimos;

    public ResumoServico(LivroServico livros, EmprestimoServico emprestimos) {
        this.livros = livros;
        this.emprestimos = emprestimos;
    }

    public ResumoDto resumir() {
        return new ResumoDto(
                livros.contar(),
                emprestimos.listarAtivos().size(),
                emprestimos.listarEmAtraso(emprestimos.hoje()).size());
    }
}
