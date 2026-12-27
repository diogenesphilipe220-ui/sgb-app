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
import sgb.dto.UsuarioDto;
import sgb.dto.UsuarioRequest;
import sgb.servico.UsuarioServico;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioServico servico;

    public UsuarioController(UsuarioServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<UsuarioDto> listar(@RequestParam(defaultValue = "") String busca) {
        return servico.buscar(busca).stream().map(UsuarioDto::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDto cadastrar(@Valid @RequestBody UsuarioRequest requisicao) {
        return UsuarioDto.de(servico.cadastrar(requisicao.nome(), requisicao.cpf(), requisicao.email()));
    }
}
