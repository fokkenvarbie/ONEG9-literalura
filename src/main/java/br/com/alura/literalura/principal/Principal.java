package br.com.alura.literalura.principal;

import br.com.alura.literalura.model.DadosAutor;
import br.com.alura.literalura.model.DadosLivro;
import br.com.alura.literalura.model.Resposta;
import br.com.alura.literalura.model.Autor;
import br.com.alura.literalura.model.Livro;
import br.com.alura.literalura.repository.RepositorioAutor;
import br.com.alura.literalura.repository.RepositorioLivro;
import br.com.alura.literalura.service.ConsultaAPI;
import br.com.alura.literalura.service.ConverteDados;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {

    private final Scanner leitura = new Scanner(System.in);
    private final ConsultaAPI api = new ConsultaAPI();
    private final ConverteDados conversor = new ConverteDados();

    private static final String ENDERECO = "https://gutendex.com/books/?search=";

    private final RepositorioLivro livroRepo;
    private final RepositorioAutor autorRepo;

    public Principal(RepositorioLivro livroRepo, RepositorioAutor autorRepo) {
        this.livroRepo = livroRepo;
        this.autorRepo = autorRepo;
    }

    public void exibeMenu() {
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("""
                    *** Catálogo de livros ***
                    
                    1 - Buscar livro por título
                    2 - Listar livros
                    3 - Listar autores
                    4 - Estatísticas: quantidade de livros por idioma
                    5 - Listar autores vivos em determinado ano
                    6 - Top 10 downloads
                    0 - Sair
                    """);

            opcao = leitura.nextInt();
            leitura.nextLine();

            switch (opcao) {
                case 1 -> buscarLivro();
                case 2 -> listarLivros();
                case 3 -> listarAutores();
                case 4 -> estatisticaLivrosPorIdioma();
                case 5 -> listarAutoresVivos();
                case 6 -> listarTop10Livros();
                case 0 -> System.out.println("Saindo...");
                default -> System.out.println("Opção inválida!");
            }
        }
    }

    private void buscarLivro() {
        System.out.println("Digite o título do livro:");
        String titulo = leitura.nextLine();

        if (livroRepo.findByTituloContainingIgnoreCase(titulo).isPresent()) {
            System.out.println("Livro já cadastrado!");
            return;
        }

        String json = api.obterDados(ENDERECO + titulo.replace(" ", "%20"));
        Resposta resposta = conversor.obterDados(json, Resposta.class);

        if (resposta.results().isEmpty()) {
            System.out.println("Nenhum resultado encontrado na API.");
            return;
        }

        DadosLivro dados = resposta.results().get(0);
        DadosAutor dadosAutor = dados.autores().get(0);

        Autor autor = autorRepo.findByNomeContainingIgnoreCase(dadosAutor.name())
                .orElseGet(() -> new Autor(dadosAutor.name(), dadosAutor.birth_year(), dadosAutor.death_year()));

        Livro livro = new Livro(dados.titulo(), dados.idiomas(), dados.downloads());

        livro.setAutor(autor);

        autorRepo.save(autor);
        livroRepo.save(livro);

        System.out.println("Livro salvo com sucesso:");
        System.out.println(livro);
        System.out.println("Autor: " + autor);
    }

    private void listarLivros() {
        List<Livro> livros = livroRepo.findAll();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }
        livros.forEach(livro -> {
            System.out.println(livro);
            System.out.println("  Autor: " + livro.getAutor());
        });
    }

    private void listarAutores() {
        List<Autor> autores = autorRepo.findAll();
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor cadastrado.");
            return;
        }
        autores.forEach(autor -> {
            System.out.println(autor);
            autor.getLivros().forEach(livro ->
                    System.out.println("  - " + livro.getTitulo())
            );
        });
    }

    private void estatisticaLivrosPorIdioma() {
        List<Livro> livros = livroRepo.findAll();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }

        Map<String, Long> contagemIdiomas = livros.stream()
                .flatMap(l -> l.getIdiomas().stream())
                .collect(Collectors.groupingBy(i -> i, Collectors.counting()));

        System.out.println("Quantidade de livros por idioma:");
        contagemIdiomas.forEach((idioma, qtd) ->
                System.out.println(idioma + ": " + qtd + " livro(s)")
        );
    }

    private void listarAutoresVivos() {
        System.out.println("Digite o ano para filtrar autores vivos:");
        int ano = leitura.nextInt();
        leitura.nextLine();

        List<Autor> vivos = autorRepo.findAll().stream()
                .filter(a -> (a.getNascimento() == null || a.getNascimento() <= ano) &&
                        (a.getFalecimento() == null || a.getFalecimento() > ano))
                .toList();

        if (vivos.isEmpty()) {
            System.out.println("Nenhum autor vivo encontrado nesse ano.");
            return;
        }

        System.out.println("Autores vivos no ano " + ano + ":");
        vivos.forEach(System.out::println);
    }

    private void listarTop10Livros() {
        List<Livro> top10 = livroRepo.findTop10ByOrderByDownloadsDesc();
        if (top10.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }
        System.out.println("Top 10 livros por downloads:");
        top10.forEach(livro -> {
            System.out.println(livro);
        });
    }
}