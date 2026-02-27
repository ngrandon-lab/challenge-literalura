package com.aluracursos.literalura.repository;

import com.aluracursos.literalura.modelos.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Implementación para la opción 2 de busqueda de libro
    Optional<Libro> findByTituloContainsIgnoreCase(String nombreLibro);

    // Implementación para la opción 5 de mostrar libros por idioma en Base de Datos
    List<Libro> findByIdioma(String idioma);

    // Implementación para la opción 6 de mostrar Top 5 de libros más descargados y registrados en Base de Datos
    List<Libro> findTop5ByOrderByNumDeDescargasDesc();
}
