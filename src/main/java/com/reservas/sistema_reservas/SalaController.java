package com.reservas.sistema_reservas;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/salas")
public class SalaController {

    private final SalaRepository salaRepository;
    private final EquipamientoRepository equipamientoRepository;

    public SalaController(SalaRepository salaRepository,
                          EquipamientoRepository equipamientoRepository) {
        this.salaRepository = salaRepository;
        this.equipamientoRepository = equipamientoRepository;
    }

    @GetMapping
    public List<Sala> listarSalas() {
        return salaRepository.findAll();
    }

    @GetMapping("/{id}/equipamientos")
    public ResponseEntity<?> listarEquipamientosDeSala(@PathVariable Long id) {
        Optional<Sala> salaOptional = salaRepository.findById(id);

        if (salaOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(salaOptional.get().getEquipamientos());
    }

    @PostMapping
    public ResponseEntity<?> crearSala(@RequestBody Sala sala) {
        String error = validarDatosSala(sala);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        sala.setNombre(sala.getNombre().trim());
        sala.setDescripcion(sala.getDescripcion().trim());
        sala.setEquipamientos(new HashSet<>());

        Sala guardada = salaRepository.save(sala);
        return ResponseEntity.ok(guardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarSala(@PathVariable Long id, @RequestBody Sala datos) {
        Optional<Sala> salaOptional = salaRepository.findById(id);

        if (salaOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String error = validarDatosSala(datos);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        Sala sala = salaOptional.get();
        sala.setNombre(datos.getNombre().trim());
        sala.setDescripcion(datos.getDescripcion().trim());
        sala.setCapacidad(datos.getCapacidad());
        sala.setDisponible(datos.isDisponible());

        return ResponseEntity.ok(salaRepository.save(sala));
    }

    private String validarDatosSala(Sala sala) {
        if (sala.getNombre() == null || sala.getNombre().trim().isEmpty()) {
            return "Debe ingresar el nombre de la sala";
        }

        if (sala.getDescripcion() == null || sala.getDescripcion().trim().isEmpty()) {
            return "Debe ingresar la descripción de la sala";
        }

        if (sala.getCapacidad() <= 0) {
            return "La capacidad debe ser mayor que cero";
        }

        return null;
    }

    @PutMapping("/{id}/equipamientos")
    @Transactional
    public ResponseEntity<?> actualizarEquipamientosSala(@PathVariable Long id,
                                                         @RequestBody List<Long> idsEquipamientos) {
        Optional<Sala> salaOptional = salaRepository.findById(id);

        if (salaOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (idsEquipamientos == null) {
            return ResponseEntity.badRequest().body("Debe enviar la lista de equipamientos");
        }

        List<Equipamiento> equipamientos = equipamientoRepository.findAllById(idsEquipamientos);

        if (equipamientos.size() != idsEquipamientos.size()) {
            return ResponseEntity.badRequest().body("Uno o más equipamientos no existen");
        }

        Sala sala = salaOptional.get();
        Set<Equipamiento> nuevosEquipamientos = new HashSet<>(equipamientos);
        sala.setEquipamientos(nuevosEquipamientos);

        return ResponseEntity.ok(salaRepository.save(sala));
    }

    @PatchMapping("/{id}/disponibilidad")
    public ResponseEntity<?> cambiarDisponibilidad(@PathVariable Long id,
                                                   @RequestParam boolean disponible) {
        Optional<Sala> salaOptional = salaRepository.findById(id);

        if (salaOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Sala sala = salaOptional.get();
        sala.setDisponible(disponible);

        return ResponseEntity.ok(salaRepository.save(sala));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarSala(@PathVariable Long id) {
        if (!salaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        salaRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
