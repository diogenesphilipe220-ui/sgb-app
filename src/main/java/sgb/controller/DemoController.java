package sgb.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sgb.servico.DemoServico;

/** Apoio à demonstração e aos testes manuais: carrega dados de exemplo ou limpa o banco. */
@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private final DemoServico servico;

    public DemoController(DemoServico servico) {
        this.servico = servico;
    }

    @PostMapping("/exemplo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void carregarExemplo() {
        servico.carregarExemplo();
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void limpar() {
        servico.limpar();
    }
}
