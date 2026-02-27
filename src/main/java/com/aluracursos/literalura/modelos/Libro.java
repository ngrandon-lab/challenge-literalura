package com.aluracursos.literalura.modelos;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.*;

import java.util.List;
import java.util.OptionalInt;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(unique = true)
    private String titulo;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "libros_autores",
            joinColumns = @JoinColumn(name = "libro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id")
    )
    private List<Autor> autores;

    private String idioma;
    private int numDeDescargas;

    public Libro() {}

    public Libro(DatosLibro datosLibro, List<Autor> autores){
        this.titulo = datosLibro.titulo();
        this.autores = autores;
        this.idioma = datosLibro.idiomas().get(0);
        this.numDeDescargas = OptionalInt.of(Integer.valueOf(datosLibro.numDeDescargas())).orElse(0);
    }

    @Override
    public String toString() {
        return  "titulo='" + titulo +
                ", autor=" + autores +
                ", idiomas='" + idioma +
                ", numDeDescargas=" + numDeDescargas;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public List<Autor> getAutores() {
        return autores;
    }

    public void setAutores(List<Autor> autores) {
        this.autores = autores;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }

    public int getNumDeDescargas() {
        return numDeDescargas;
    }

    public void setNumDeDescargas(int numDeDescargas) {
        this.numDeDescargas = numDeDescargas;
    }
}

