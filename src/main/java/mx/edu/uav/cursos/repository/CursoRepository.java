package mx.edu.uav.cursos.repository;

import mx.edu.uav.cursos.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    List<Curso> findByNombreOrFechaInicio(String nombre, LocalDate fechaInicio);

    @Query("SELECT c FROM Curso c WHERE lower(c.nombre) LIKE lower(concat('%', :query, '%')) OR DATE_FORMAT(c.fecha_inicio, '%Y-%m-%d') = :query")
    List<Curso> searchByNombreOrFecha(@Param("query") String query);

    Optional<Curso> findByNombre(String nombre);
}
