import java.util.List;
import java.util.Scanner;

public class LivroController {

    private final LivroService service;
    private final Scanner scanner;

    public LivroController(LivroService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // Método principal — inicia o loop do menu
    public void executar() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE GESTÃO DE LIVROS        ║");
        System.out.println("╚══════════════════════════════════════╝");

        int opcao;
        do {
            exibirMenu();
            opcao = lerInteiro("Escolha uma opção: ");
            processarOpcao(opcao);
        } while (opcao != 0);
    }

    // Exibe o menu principal
    private void exibirMenu() {
        System.out.println("\n=== MENU PRINCIPAL ===");
        System.out.println("1. Cadastrar Livro");
        System.out.println("2. Listar Todos os Livros");
        System.out.println("3. Buscar Livro por ID");
        System.out.println("4. Atualizar Livro");
        System.out.println("5. Marcar como Indisponível");
        System.out.println("6. Marcar como Disponível");
        System.out.println("7. Remover Livro");
        System.out.println("0. Sair");
        System.out.println("──────────────────────");
    }

    // Direciona para o método correto conforme a opção
    private void processarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> cadastrarLivro();
            case 2 -> listarLivros();
            case 3 -> buscarLivroPorId();
            case 4 -> atualizarLivro();
            case 5 -> marcarComoIndisponivel();
            case 6 -> marcarComoDisponivel();
            case 7 -> removerLivro();
            case 0 -> System.out.println("\nEncerrando o sistema. Até logo!");
            default -> System.out.println("\n[ERRO] Opção inválida. Tente novamente.");
        }
    }

    // ──────────────────────────────────────────────
    // 1. Cadastrar Livro
    // ──────────────────────────────────────────────
    private void cadastrarLivro() {
        System.out.println("\n── CADASTRAR LIVRO ──");
        try {
            String titulo = lerTexto("Título: ");
            String autor  = lerTexto("Autor: ");
            String isbn   = lerTexto("ISBN (13 dígitos, com ou sem hífens): ");
            int ano       = lerInteiro("Ano de Publicação (1500-2025): ");

            Livro livro = service.cadastrarLivro(titulo, autor, isbn, ano);
            System.out.println("\n[SUCESSO] Livro cadastrado com ID " + livro.getId() + "!");
            exibirLivro(livro);
        } catch (Exception e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    // 2. Listar Todos os Livros
    // ──────────────────────────────────────────────
    private void listarLivros() {
        System.out.println("\n── LISTA DE LIVROS ──");
        List<Livro> livros = service.listarLivros();

        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }

        System.out.println("Total: " + service.contarLivros() + " livro(s)\n");
        System.out.printf("%-5s %-35s %-25s %-17s %-6s %-12s%n",
                "ID", "Título", "Autor", "ISBN", "Ano", "Disponível");
        System.out.println("─".repeat(105));

        for (Livro l : livros) {
            System.out.printf("%-5d %-35s %-25s %-17s %-6d %-12s%n",
                    l.getId(),
                    truncar(l.getTitulo(), 34),
                    truncar(l.getAutor(), 24),
                    l.getIsbnFormatado(),
                    l.getAnoPublicacao(),
                    l.isDisponivel() ? "Sim" : "Não");
        }
    }

    // ──────────────────────────────────────────────
    // 3. Buscar Livro por ID
    // ──────────────────────────────────────────────
    private void buscarLivroPorId() {
        System.out.println("\n── BUSCAR LIVRO POR ID ──");
        try {
            int id = lerInteiro("ID do livro: ");
            Livro livro = service.buscarLivroPorId(id);
            System.out.println("\n[ENCONTRADO]");
            exibirLivro(livro);
        } catch (Exception e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    // 4. Atualizar Livro
    // ──────────────────────────────────────────────
    private void atualizarLivro() {
        System.out.println("\n── ATUALIZAR LIVRO ──");
        try {
            int id = lerInteiro("ID do livro a atualizar: ");

            // Exibe dados atuais para referência
            Livro atual = service.buscarLivroPorId(id);
            System.out.println("\nDados atuais:");
            exibirLivro(atual);

            System.out.println("\nDigite os novos dados (deixe em branco para manter o atual):");

            String novoTitulo = lerTextoOpcional("Novo Título [" + atual.getTitulo() + "]: ");
            String novoAutor  = lerTextoOpcional("Novo Autor  [" + atual.getAutor()  + "]: ");
            String anoStr     = lerTextoOpcional("Novo Ano    [" + atual.getAnoPublicacao() + "]: ");

            // Mantém valores atuais se o usuário não digitar nada
            if (novoTitulo.isEmpty()) novoTitulo = atual.getTitulo();
            if (novoAutor.isEmpty())  novoAutor  = atual.getAutor();
            int novoAno = anoStr.isEmpty() ? atual.getAnoPublicacao() : Integer.parseInt(anoStr.trim());

            Livro atualizado = service.atualizarLivro(id, novoTitulo, novoAutor, novoAno);
            System.out.println("\n[SUCESSO] Livro atualizado!");
            exibirLivro(atualizado);
        } catch (NumberFormatException e) {
            System.out.println("\n[ERRO] Ano inválido. Digite apenas números.");
        } catch (Exception e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    // 5. Marcar como Indisponível
    // ──────────────────────────────────────────────
    private void marcarComoIndisponivel() {
        System.out.println("\n── MARCAR COMO INDISPONÍVEL ──");
        try {
            int id = lerInteiro("ID do livro: ");
            Livro livro = service.marcarComoIndisponivel(id);
            System.out.println("[SUCESSO] '" + livro.getTitulo() + "' marcado como indisponível.");
        } catch (Exception e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    // 6. Marcar como Disponível
    // ──────────────────────────────────────────────
    private void marcarComoDisponivel() {
        System.out.println("\n── MARCAR COMO DISPONÍVEL ──");
        try {
            int id = lerInteiro("ID do livro: ");
            Livro livro = service.marcarComoDisponivel(id);
            System.out.println("[SUCESSO] '" + livro.getTitulo() + "' marcado como disponível.");
        } catch (Exception e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    // 7. Remover Livro
    // ──────────────────────────────────────────────
    private void removerLivro() {
        System.out.println("\n── REMOVER LIVRO ──");
        try {
            int id = lerInteiro("ID do livro a remover: ");

            // Mostra o livro antes de confirmar
            Livro livro = service.buscarLivroPorId(id);
            exibirLivro(livro);

            String confirmacao = lerTexto("\nTem certeza que deseja remover este livro? (s/n): ");
            if (confirmacao.equalsIgnoreCase("s")) {
                service.removerLivro(id);
                System.out.println("[SUCESSO] Livro removido com sucesso.");
            } else {
                System.out.println("[INFO] Remoção cancelada.");
            }
        } catch (Exception e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    // Métodos auxiliares
    // ──────────────────────────────────────────────

    private void exibirLivro(Livro l) {
        System.out.println("  ┌─────────────────────────────────────┐");
        System.out.printf("  │ ID         : %-23d│%n", l.getId());
        System.out.printf("  │ Título     : %-23s│%n", truncar(l.getTitulo(), 23));
        System.out.printf("  │ Autor      : %-23s│%n", truncar(l.getAutor(), 23));
        System.out.printf("  │ ISBN       : %-23s│%n", l.getIsbnFormatado());
        System.out.printf("  │ Ano        : %-23d│%n", l.getAnoPublicacao());
        System.out.printf("  │ Disponível : %-23s│%n", l.isDisponivel() ? "Sim" : "Não");
        System.out.println("  └─────────────────────────────────────┘");
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        String entrada = scanner.nextLine().trim();
        while (entrada.isEmpty()) {
            System.out.print("[AVISO] Campo obrigatório. " + mensagem);
            entrada = scanner.nextLine().trim();
        }
        return entrada;
    }

    private String lerTextoOpcional(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("[AVISO] Digite apenas números inteiros.");
            }
        }
    }

    private String truncar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() > max ? texto.substring(0, max - 1) + "…" : texto;
    }
}
