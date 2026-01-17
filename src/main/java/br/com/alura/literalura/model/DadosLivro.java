package br.com.alura.literalura.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DadosLivro(
        Integer id,
        @JsonProperty("title") String titulo,
        @JsonProperty("languages") List<String> idiomas,
        @JsonProperty("download_count") Integer downloads,
        @JsonProperty("authors") List<DadosAutor> autores
) {}