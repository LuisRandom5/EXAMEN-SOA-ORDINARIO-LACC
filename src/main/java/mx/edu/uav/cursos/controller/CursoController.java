package mx.edu.uav.cursos.controller;

import mx.edu.uav.cursos.entity.Curso;
import mx.edu.uav.cursos.repository.CursoRepository; // Importante: Importar el repositorio
import mx.edu.uav.cursos.service.CursoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/cursos")
@CrossOrigin(origins = "*") // Agregado para evitar problemas con el HTML local
public class CursoController {

  @Autowired
  private CursoService cursoService;

  @Autowired
  private CursoRepository cursoRepository; // Necesario para la búsqueda específica del examen

  @PostMapping
  public ResponseEntity<Curso> registrarCurso(@RequestBody Curso curso) {
    try {
      Curso nuevoCurso = cursoService.registrarCurso(curso);
      return ResponseEntity.ok(nuevoCurso);
    } catch (IllegalStateException e) {
      return ResponseEntity.badRequest().body(null);
    }
  }

  @PutMapping("/{id}")
  public ResponseEntity<Curso> editarCurso(@PathVariable Long id, @RequestBody Curso curso) {
    return cursoService.editarCurso(id, curso)
      .map(ResponseEntity::ok)
      .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping
  public ResponseEntity<List<Curso>> listarCursos() {
    return ResponseEntity.ok(cursoService.listarTodos());
  }

  // --- NUEVO ENDPOINT REQUERIDO POR EL EXAMEN ---
  // "Editar un curso por su nombre o fecha (primero debes buscar el curso)"
  @GetMapping("/buscar")
  public ResponseEntity<List<Curso>> buscarCursos(@RequestParam String query) {
    // Intentamos ver si el query es una fecha, si no, buscamos por nombre
    LocalDate fecha = null;
    try {
      fecha = LocalDate.parse(query);
    } catch (Exception e) {
      // No es fecha, ignoramos
    }

    List<Curso> resultados = cursoRepository.findByNombreOrFechaInicio(query, fecha);
    return ResponseEntity.ok(resultados);
  }
}
