package sgb.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "livros")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, length = 150)
    private String autor;

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(name = "exemplares_disponiveis", nullable = false)
    private int exemplaresDisponiveis;

    protected Livro() {
        // exigido pelo JPA
    }

    public Livro(String titulo, String autor, String isbn, int exemplaresDisponiveis) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.exemplaresDisponiveis = exemplaresDisponiveis;
    }

    public Livro(int id, String titulo, String autor, String isbn, int exemplaresDisponiveis) {
        this(titulo, autor, isbn, exemplaresDisponiveis);
        this.id = id;
    }

    public Integer getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIsbn() { return isbn; }
    public int getExemplaresDisponiveis() { return exemplaresDisponiveis; }

    public boolean temExemplarDisponivel() {
        return exemplaresDisponiveis > 0;
    }

    public void retirarExemplar() {
        if (!temExemplarDisponivel()) {
            throw new IllegalStateException("Livro sem exemplares disponiveis");
        }
        exemplaresDisponiveis--;
    }

    public void devolverExemplar() {
        exemplaresDisponiveis++;
    }
}
