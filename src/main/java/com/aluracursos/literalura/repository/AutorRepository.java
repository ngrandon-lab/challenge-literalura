package com.aluracursos.literalura.repository;

import com.aluracursos.literalura.modelos.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    Optional<Autor> findByNombre(String nombre);

    @Query("SELECT a FROM Autor a WHERE CAST(a.fechaNacimiento AS integer) <= :anio " +
            "AND (a.fechaFallecimiento IS NULL OR CAST(a.fechaFallecimiento AS integer) >= :anio)")
    List<Autor> findAutoresVivosEnAnio(@Param("anio") int anio);
}
