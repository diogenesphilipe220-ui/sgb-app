package sgb.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "emprestimos")
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "livro_id")
    private Livro livro;

    @Column(name = "data_emprestimo", nullable = false)
    private LocalDate dataEmprestimo;

    @Column(name = "data_prevista_devolucao", nullable = false)
    private LocalDate dataPrevistaDevolucao;

    @Column(name = "data_devolucao")
    private LocalDate dataDevolucao;

    @Column(nullable = false)
    private double multa;

    protected Emprestimo() {
        // exigido pelo JPA
    }

    public Emprestimo(Usuario usuario, Livro livro,
                      LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao) {
        this.usuario = usuario;
        this.livro = livro;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
    }

    public Emprestimo(int id, Usuario usuario, Livro livro,
                      LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao) {
        this(usuario, livro, dataEmprestimo, dataPrevistaDevolucao);
        this.id = id;
    }

    public Integer getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Livro getLivro() { return livro; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public LocalDate getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public double getMulta() { return multa; }

    public boolean estaAtivo() {
        return dataDevolucao == null;
    }

    public long diasDeAtraso(LocalDate referencia) {
        long dias = ChronoUnit.DAYS.between(dataPrevistaDevolucao, referencia);
        return Math.max(dias, 0);
    }

    public boolean estaEmAtraso(LocalDate hoje) {
        return estaAtivo() && diasDeAtraso(hoje) > 0;
    }

    public void registrarDevolucao(LocalDate data, double multa) {
        this.dataDevolucao = data;
        this.multa = multa;
    }
}
