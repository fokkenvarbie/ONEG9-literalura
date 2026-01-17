package br.com.alura.literalura;

import br.com.alura.literalura.principal.Principal;
import br.com.alura.literalura.repository.RepositorioAutor;
import br.com.alura.literalura.repository.RepositorioLivro;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LiteraluraApplication {

    public static void main(String[] args) {
        SpringApplication.run(LiteraluraApplication.class, args);
    }

    @Bean
    CommandLineRunner run(RepositorioLivro livroRepo, RepositorioAutor autorRepo) {
        return args -> {
            Principal principal = new Principal(livroRepo, autorRepo);
            principal.exibeMenu();
        };
    }
}