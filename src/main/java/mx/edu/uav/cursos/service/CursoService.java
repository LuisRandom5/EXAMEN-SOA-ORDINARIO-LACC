package mx.edu.uav.cursos.service;

import mx.edu.uav.cursos.entity.Curso;
import mx.edu.uav.cursos.repository.CursoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CursoService {

    @Autowired
    private CursoRepository cursoRepository;

    @Transactional
    public Curso registrarCurso(Curso curso) {
        // Opcional: añadir validación para no duplicar cursos por nombre
        if (cursoRepository.findByNombre(curso.getNombre()).isPresent()) {
            throw new IllegalStateException("Ya existe un curso con el nombre: " + curso.getNombre());
        }
        return cursoRepository.save(curso);
    }

    @Transactional
    public Optional<Curso> editarCurso(Long id, Curso cursoActualizado) {
        return cursoRepository.findById(id)
                .map(cursoExistente -> {
                    cursoExistente.setNombre(cursoActualizado.getNombre());
                    cursoExistente.setFecha_inicio(cursoActualizado.getFecha_inicio());
                    cursoExistente.setCreditos(cursoActualizado.getCreditos());
                    return cursoRepository.save(cursoExistente);
                });
    }

    @Transactional(readOnly = true)
    public List<Curso> listarTodos() {
        return cursoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Curso> obtenerPorId(Long id) {
        return cursoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Curso> buscarCursos(String query) {
        return cursoRepository.searchByNombreOrFecha(query);
    }
}
