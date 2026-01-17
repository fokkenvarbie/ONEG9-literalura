package br.com.alura.literalura.repository;

import br.com.alura.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface RepositorioAutor extends JpaRepository<Autor, Long> {
    Optional<Autor> findByNomeContainingIgnoreCase(String nome);
    @Query("SELECT a FROM Autor a WHERE a.nascimento <= :ano AND (a.falecimento IS NULL OR a.falecimento >= :ano)")
    List<Autor> buscarAutoresVivosNoAno(Integer ano);
}