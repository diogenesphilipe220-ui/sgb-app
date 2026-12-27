package sgb.dto;

import java.time.LocalDate;
import sgb.modelo.Emprestimo;

/** Datas no formato ISO (aaaa-mm-dd), como o front-end espera. */
public record EmprestimoDto(Integer id, Integer usuarioId, String usuarioNome,
                            Integer livroId, String livroTitulo,
                            String dataEmprestimo, String dataPrevista, String dataDevolucao,
                            double multa, long diasAtraso) {

    /** diasAtraso é calculado em relação à data de referência (só para empréstimos ativos). */
    public static EmprestimoDto de(Emprestimo e, LocalDate referencia) {
        return new EmprestimoDto(
                e.getId(),
                e.getUsuario().getId(),
                e.getUsuario().getNome(),
                e.getLivro().getId(),
                e.getLivro().getTitulo(),
                e.getDataEmprestimo().toString(),
                e.getDataPrevistaDevolucao().toString(),
                e.getDataDevolucao() == null ? null : e.getDataDevolucao().toString(),
                e.getMulta(),
                e.estaAtivo() ? e.diasDeAtraso(referencia) : 0);
    }
}
