package com.universidad.estudiantes.repository;

import com.universidad.estudiantes.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    // JOIN FETCH para traer cursos junto con el estudiante (evita N+1)
    @Query("SELECT DISTINCT e FROM Estudiante e LEFT JOIN FETCH e.cursos")
    List<Estudiante> findAllConCursos();

        @Query("SELECT DISTINCT e FROM Estudiante e LEFT JOIN FETCH e.cursos " +
            "WHERE LOWER(e.nombre) LIKE LOWER(CONCAT('%', :criterio, '%')) " +
            "OR LOWER(e.apellido) LIKE LOWER(CONCAT('%', :criterio, '%')) " +
            "OR LOWER(e.correo) LIKE LOWER(CONCAT('%', :criterio, '%'))")
        List<Estudiante> buscarConCursos(@Param("criterio") String criterio);

    @Query("SELECT DISTINCT e FROM Estudiante e LEFT JOIN FETCH e.cursos WHERE e.id = :id")
    Optional<Estudiante> findByIdConCursos(@Param("id") Long id);

    boolean existsByCorreo(String correo);
}
