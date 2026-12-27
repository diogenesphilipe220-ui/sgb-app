package sgb.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sgb.dto.LivroDto;
import sgb.dto.LivroRequest;
import sgb.servico.LivroServico;

@RestController
@RequestMapping("/api/livros")
public class LivroController {

    private final LivroServico servico;

    public LivroController(LivroServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<LivroDto> listar(@RequestParam(defaultValue = "") String busca) {
        return servico.buscar(busca).stream().map(LivroDto::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivroDto cadastrar(@Valid @RequestBody LivroRequest requisicao) {
        return LivroDto.de(servico.cadastrar(requisicao.titulo(), requisicao.autor(),
                requisicao.isbn(), requisicao.exemplares()));
    }
}
