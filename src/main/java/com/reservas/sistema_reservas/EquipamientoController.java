package com.reservas.sistema_reservas;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/equipamientos")
public class EquipamientoController {

    private final EquipamientoRepository equipamientoRepository;
    private final SalaRepository salaRepository;

    public EquipamientoController(EquipamientoRepository equipamientoRepository,
                                  SalaRepository salaRepository) {
        this.equipamientoRepository = equipamientoRepository;
        this.salaRepository = salaRepository;
    }

    @GetMapping
    public List<Equipamiento> listar() {
        return equipamientoRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Equipamiento equipamiento) {
        if (equipamiento.getNombre() == null || equipamiento.getNombre().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Debe ingresar el nombre del equipamiento");
        }

        Equipamiento guardado = equipamientoRepository.save(equipamiento);
        return ResponseEntity.ok(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Equipamiento datos) {
        Optional<Equipamiento> equipamientoOptional = equipamientoRepository.findById(id);

        if (equipamientoOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Equipamiento equipamiento = equipamientoOptional.get();
        equipamiento.setNombre(datos.getNombre());
        equipamiento.setDescripcion(datos.getDescripcion());

        return ResponseEntity.ok(equipamientoRepository.save(equipamiento));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        Optional<Equipamiento> equipamientoOptional = equipamientoRepository.findById(id);

        if (equipamientoOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Equipamiento equipamiento = equipamientoOptional.get();

        List<Sala> salas = salaRepository.findAll();

        salas.forEach(sala -> {
            sala.getEquipamientos().removeIf(e -> e.getId().equals(id));
        });

        salaRepository.saveAll(salas);

        equipamientoRepository.delete(equipamiento);
        return ResponseEntity.ok().build();
    }
}
