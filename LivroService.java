import java.util.List;
import java.util.Optional;

public class LivroService {

    private final LivroRepository repository;

    public LivroService(LivroRepository repository) {
        this.repository = repository;
    }

    // Cadastra um novo livro, verificando se o ISBN já existe
    public Livro cadastrarLivro(String titulo, String autor, String isbn, int anoPublicacao) {
        String isbnLimpo = isbn != null ? isbn.trim().replaceAll("-", "") : "";

        Optional<Livro> existente = repository.buscarPorIsbn(isbnLimpo);
        if (existente.isPresent()) {
            throw new IllegalArgumentException("Já existe um livro cadastrado com o ISBN: " + isbn);
        }

        Livro novoLivro = new Livro(titulo, autor, isbnLimpo, anoPublicacao);
        return repository.salvar(novoLivro);
    }

    // Lista todos os livros cadastrados
    public List<Livro> listarLivros() {
        return repository.listarTodos();
    }

    // Busca um livro pelo ID
    public Livro buscarLivroPorId(int id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Livro com ID " + id + " não encontrado."));
    }

    // Atualiza título, autor e ano de um livro existente
    public Livro atualizarLivro(int id, String novoTitulo, String novoAutor, int novoAno) {
        Livro livro = buscarLivroPorId(id);

        livro.setTitulo(novoTitulo);
        livro.setAutor(novoAutor);
        livro.setAnoPublicacao(novoAno);

        boolean atualizado = repository.atualizar(livro);
        if (!atualizado) {
            throw new IllegalStateException("Erro ao atualizar o livro com ID " + id);
        }
        return livro;
    }

    // Remove um livro pelo ID
    public void removerLivro(int id) {
        // Verifica se o livro existe antes de tentar remover
        buscarLivroPorId(id);

        boolean removido = repository.deletar(id);
        if (!removido) {
            throw new IllegalStateException("Erro ao remover o livro com ID " + id);
        }
    }

    // Marca um livro como indisponível
    public Livro marcarComoIndisponivel(int id) {
        Livro livro = buscarLivroPorId(id);

        if (!livro.isDisponivel()) {
            throw new IllegalStateException("O livro '" + livro.getTitulo() + "' já está indisponível.");
        }

        livro.setDisponivel(false);
        repository.atualizar(livro);
        return livro;
    }

    // Marca um livro como disponível
    public Livro marcarComoDisponivel(int id) {
        Livro livro = buscarLivroPorId(id);

        if (livro.isDisponivel()) {
            throw new IllegalStateException("O livro '" + livro.getTitulo() + "' já está disponível.");
        }

        livro.setDisponivel(true);
        repository.atualizar(livro);
        return livro;
    }

    // Retorna a quantidade total de livros
    public int contarLivros() {
        return repository.contar();
    }
}
