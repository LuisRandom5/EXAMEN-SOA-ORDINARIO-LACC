package mx.edu.uav.cursos.repository;

import mx.edu.uav.cursos.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    /**
     * Lógica de búsqueda solicitada: encontrar cursos por nombre o por fecha de inicio.
     * Se puede usar para verificar si un curso ya existe antes de una operación.
     *
     * @param nombre Nombre del curso a buscar.
     * @param fechaInicio Fecha de inicio a buscar.
     * @return Una lista de cursos que coinciden con los criterios.
     */
    List<Curso> findByNombreOrFechaInicio(String nombre, LocalDate fechaInicio);

    /**
     * Búsqueda por nombre para validaciones.
     */
    Optional<Curso> findByNombre(String nombre);
}
