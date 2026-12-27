package sgb.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sgb.dto.ResumoDto;
import sgb.servico.ResumoServico;

@RestController
@RequestMapping("/api/resumo")
public class ResumoController {

    private final ResumoServico servico;

    public ResumoController(ResumoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public ResumoDto resumir() {
        return servico.resumir();
    }
}
