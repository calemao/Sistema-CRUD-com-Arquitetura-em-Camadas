import java.util.Objects;

public class Livro {

    private static int contadorId = 1;

    private int id;
    private String titulo;
    private String autor;
    private String isbn;
    private int anoPublicacao;
    private boolean disponivel;

    // Construtor com validações
    public Livro(String titulo, String autor, String isbn, int anoPublicacao) {
        this.id = contadorId++;
        setTitulo(titulo);
        setAutor(autor);
        setIsbn(isbn);
        setAnoPublicacao(anoPublicacao);
        this.disponivel = true;
    }

    // Getters e Setters com validações

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título não pode ser nulo ou vazio.");
        }
        if (titulo.trim().length() < 3) {
            throw new IllegalArgumentException("Título deve ter no mínimo 3 caracteres.");
        }
        this.titulo = titulo.trim();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("Autor não pode ser nulo ou vazio.");
        }
        if (autor.trim().length() < 3) {
            throw new IllegalArgumentException("Autor deve ter no mínimo 3 caracteres.");
        }
        this.autor = autor.trim();
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN não pode ser nulo ou vazio.");
        }
        String isbnLimpo = isbn.trim().replaceAll("-", "");
        if (!isbnLimpo.matches("\\d{13}")) {
            throw new IllegalArgumentException("ISBN inválido. Deve conter exatamente 13 dígitos.");
        }
        this.isbn = isbnLimpo;
    }

    public int getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setAnoPublicacao(int anoPublicacao) {
        if (anoPublicacao < 1500 || anoPublicacao > 2025) {
            throw new IllegalArgumentException("Ano de publicação deve estar entre 1500 e 2025.");
        }
        this.anoPublicacao = anoPublicacao;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    // Retorna o ISBN no formato XXX-X-XXXX-XXXX-X
    public String getIsbnFormatado() {
        if (isbn == null || isbn.length() != 13) return isbn;
        return isbn.substring(0, 3) + "-" +
               isbn.substring(3, 4) + "-" +
               isbn.substring(4, 8) + "-" +
               isbn.substring(8, 12) + "-" +
               isbn.substring(12);
    }

    @Override
    public String toString() {
        return String.format(
            "Livro{id=%d, titulo='%s', autor='%s', isbn='%s', ano=%d, disponivel=%s}",
            id, titulo, autor, getIsbnFormatado(), anoPublicacao, disponivel ? "Sim" : "Não"
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Livro livro = (Livro) o;
        return id == livro.id || Objects.equals(isbn, livro.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, isbn);
    }

    // Método utilitário para resetar o contador (útil em testes)
    public static void resetarContador() {
        contadorId = 1;
    }
}
