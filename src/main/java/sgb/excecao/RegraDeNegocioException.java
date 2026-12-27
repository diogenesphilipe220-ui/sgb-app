package sgb.excecao;

/** Violação de uma regra de negócio (RN01 a RN05) ou dado inválido. */
public class RegraDeNegocioException extends RuntimeException {

    private final String campo;

    public RegraDeNegocioException(String mensagem) {
        this(null, mensagem);
    }

    /** O campo indica qual campo do formulário deve exibir o erro (pode ser nulo). */
    public RegraDeNegocioException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
