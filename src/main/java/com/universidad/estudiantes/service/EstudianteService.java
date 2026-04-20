package com.universidad.estudiantes.service;

import com.universidad.estudiantes.model.Estudiante;
import com.universidad.estudiantes.repository.EstudianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepo;

    public EstudianteService(EstudianteRepository estudianteRepo) {
        this.estudianteRepo = estudianteRepo;
    }

    public List<Estudiante> listarTodos() {
        return estudianteRepo.findAllConCursos();
    }

    public List<Estudiante> listarTodos(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return listarTodos();
        }
        return estudianteRepo.buscarConCursos(criterio.trim());
    }

    public Estudiante buscarPorId(Long id) {
        return estudianteRepo.findByIdConCursos(id)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado: " + id));
    }

    @Transactional
    public Estudiante guardar(Estudiante estudiante) {
        return estudianteRepo.save(estudiante);
    }

    @Transactional
    public void eliminar(Long id) {
        Estudiante e = buscarPorId(id);
        // Limpiar la relación en el lado propietario antes de eliminar
        e.getCursos().forEach(c -> c.getEstudiantes().remove(e));
        estudianteRepo.delete(e);
    }
}
