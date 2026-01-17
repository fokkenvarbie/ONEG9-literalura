package br.com.alura.literalura.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "livros")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "livro_idiomas", joinColumns = @JoinColumn(name = "livro_id"))
    @Column(name = "idioma")
    private List<String> idiomas = new ArrayList<>();

    private Integer downloads;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "autor_id")
    private Autor autor;

    public Livro() {}

    public Livro(String titulo, List<String> idiomas, Integer downloads) {
        this.titulo = titulo;
        this.idiomas = idiomas != null ? idiomas : new ArrayList<>();
        this.downloads = downloads;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public List<String> getIdiomas() { return idiomas; }
    public Integer getDownloads() { return downloads; }
    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }

    @Override
    public String toString() {
        return titulo + " | idiomas: " + idiomas + " | downloads: " + downloads +
                (autor != null ? "\n  Autor: " + autor.getNome() +
                        " | Nascimento: " + (autor.getNascimento() != null ? autor.getNascimento() : "desconhecido") +
                        " | Falecimento: " + (autor.getFalecimento() != null ? autor.getFalecimento() : "desconhecido") : "");
    }
}