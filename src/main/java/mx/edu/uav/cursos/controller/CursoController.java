package mx.edu.uav.cursos.controller;

import mx.edu.uav.cursos.entity.Curso;
import mx.edu.uav.cursos.service.CursoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cursos")
public class CursoController {

    @Autowired
    private CursoService cursoService;

    @PostMapping
    public ResponseEntity<Curso> registrarCurso(@RequestBody Curso curso) {
        try {
            Curso nuevoCurso = cursoService.registrarCurso(curso);
            return ResponseEntity.ok(nuevoCurso);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(null); // O un objeto de error más específico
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
        List<Curso> cursos = cursoService.listarTodos();
        return ResponseEntity.ok(cursos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Curso> obtenerCursoPorId(@PathVariable Long id) {
        return cursoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Curso>> buscarCursos(@RequestParam("query") String query) {
        List<Curso> cursos = cursoService.buscarCursos(query);
        return ResponseEntity.ok(cursos);
    }
}
