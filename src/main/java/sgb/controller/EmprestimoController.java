package sgb.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sgb.dto.DevolucaoRequest;
import sgb.dto.EmprestimoDto;
import sgb.dto.EmprestimoRequest;
import sgb.excecao.RegraDeNegocioException;
import sgb.modelo.Emprestimo;
import sgb.servico.EmprestimoServico;

@RestController
@RequestMapping("/api/emprestimos")
public class EmprestimoController {

    private final EmprestimoServico servico;

    public EmprestimoController(EmprestimoServico servico) {
        this.servico = servico;
    }

    /** situacao = "ativos" (padrão) ou "atraso"; referencia = data aaaa-mm-dd (padrão: hoje). */
    @GetMapping
    public List<EmprestimoDto> listar(@RequestParam(defaultValue = "ativos") String situacao,
                                      @RequestParam(required = false) String referencia) {
        LocalDate dataReferencia = (referencia == null || referencia.isBlank())
                ? servico.hoje()
                : lerData("referencia", referencia);
        List<Emprestimo> lista = "atraso".equals(situacao)
                ? servico.listarEmAtraso(dataReferencia)
                : servico.listarAtivos();
        return lista.stream().map(e -> EmprestimoDto.de(e, dataReferencia)).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoDto registrar(@Valid @RequestBody EmprestimoRequest requisicao) {
        Emprestimo emprestimo = servico.registrarEmprestimo(requisicao.usuarioId(), requisicao.livroId());
        return EmprestimoDto.de(emprestimo, servico.hoje());
    }

    @PostMapping("/{id}/devolucao")
    public EmprestimoDto devolver(@PathVariable Integer id, @Valid @RequestBody DevolucaoRequest requisicao) {
        LocalDate data = lerData("dataDevolucao", requisicao.dataDevolucao());
        Emprestimo emprestimo = servico.registrarDevolucao(id, data);
        return EmprestimoDto.de(emprestimo, data);
    }

    private LocalDate lerData(String campo, String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new RegraDeNegocioException(campo, "Data inválida (use aaaa-mm-dd).");
        }
    }
}
