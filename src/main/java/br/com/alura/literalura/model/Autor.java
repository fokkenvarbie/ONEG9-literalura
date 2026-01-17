package br.com.alura.literalura.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "autores")
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private Integer nascimento;
    private Integer falecimento;

    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Livro> livros = new ArrayList<>();

    public Autor() {}

    public Autor(String nome, Integer nascimento, Integer falecimento) {
        this.nome = nome;
        this.nascimento = nascimento;
        this.falecimento = falecimento;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Integer getNascimento() { return nascimento; }
    public Integer getFalecimento() { return falecimento; }
    public List<Livro> getLivros() { return livros; }

    @Override
    public String toString() {
        return nome +
                " | Nascimento: " + (nascimento != null ? nascimento : "desconhecido") +
                " | Falecimento: " + (falecimento != null ? falecimento : "desconhecido");
    }
}