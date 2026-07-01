package com.reservas.sistema_reservas;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class ReservaController {

    private final ReservaRepository reservaRepository;
    private final SalaRepository salaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EquipamientoRepository equipamientoRepository;

    public ReservaController(ReservaRepository reservaRepository,
                             SalaRepository salaRepository,
                             UsuarioRepository usuarioRepository,
                             EquipamientoRepository equipamientoRepository) {
        this.reservaRepository = reservaRepository;
        this.salaRepository = salaRepository;
        this.usuarioRepository = usuarioRepository;
        this.equipamientoRepository = equipamientoRepository;
    }

    @PostMapping("/reservas")
    public ResponseEntity<?> crear(@RequestBody Reserva reserva) {
        return guardarReserva(reserva, null);
    }

    @PutMapping("/reservas/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Reserva datos) {
        Reserva reservaExistente = reservaRepository.findById(id).orElse(null);

        if (reservaExistente == null) {
            return ResponseEntity.notFound().build();
        }

        datos.setId(id);

        if (datos.getUsuario() == null || datos.getUsuario().getId() == null) {
            datos.setUsuario(reservaExistente.getUsuario());
        }

        return guardarReserva(datos, id);
    }

    private ResponseEntity<?> guardarReserva(Reserva reserva, Long reservaIdEditando) {
        if (reserva.getSala() == null || reserva.getSala().getId() == null) {
            return ResponseEntity.badRequest().body("Debe seleccionar una sala");
        }

        if (reserva.getUsuario() == null || reserva.getUsuario().getId() == null) {
            return ResponseEntity.badRequest().body("Usuario no válido");
        }

        Sala sala = salaRepository.findById(reserva.getSala().getId()).orElse(null);

        if (sala == null) {
            return ResponseEntity.badRequest().body("La sala seleccionada no existe");
        }

        if (!sala.isDisponible()) {
            return ResponseEntity.badRequest().body("La sala seleccionada no se encuentra disponible");
        }

        Usuario usuario = usuarioRepository.findById(reserva.getUsuario().getId()).orElse(null);

        if (usuario == null) {
            return ResponseEntity.badRequest().body("El usuario no existe");
        }

        if (reserva.getFecha() == null || reserva.getHoraInicio() == null || reserva.getHoraFin() == null) {
            return ResponseEntity.badRequest().body("Debe completar fecha, hora de inicio y hora de término");
        }

        if (!reserva.getHoraFin().isAfter(reserva.getHoraInicio())) {
            return ResponseEntity.badRequest().body("La hora de término debe ser mayor que la hora de inicio");
        }

        List<Reserva> reservasSuperpuestas;

        if (reservaIdEditando == null) {
            reservasSuperpuestas = reservaRepository.buscarReservasSuperpuestas(
                    sala.getId(),
                    reserva.getFecha(),
                    reserva.getHoraInicio(),
                    reserva.getHoraFin()
            );
        } else {
            reservasSuperpuestas = reservaRepository.buscarReservasSuperpuestasEditando(
                    reservaIdEditando,
                    sala.getId(),
                    reserva.getFecha(),
                    reserva.getHoraInicio(),
                    reserva.getHoraFin()
            );
        }

        if (!reservasSuperpuestas.isEmpty()) {
            return ResponseEntity.badRequest().body("Ya existe una reserva para esa sala en el horario seleccionado");
        }

        reserva.setSala(sala);
        reserva.setUsuario(usuario);

        if (reserva.getEquipamientos() != null && !reserva.getEquipamientos().isEmpty()) {
            List<Long> idsEquipamiento = reserva.getEquipamientos()
                    .stream()
                    .map(Equipamiento::getId)
                    .toList();

            Set<Long> idsDisponiblesEnSala = sala.getEquipamientos()
                    .stream()
                    .map(Equipamiento::getId)
                    .collect(Collectors.toSet());

            boolean existeEquipoNoDisponibleEnSala = idsEquipamiento
                    .stream()
                    .anyMatch(id -> !idsDisponiblesEnSala.contains(id));

            if (existeEquipoNoDisponibleEnSala) {
                return ResponseEntity.badRequest().body("Uno o más equipamientos no están disponibles para la sala seleccionada");
            }

            List<Equipamiento> equipamientos = equipamientoRepository.findAllById(idsEquipamiento);

            if (equipamientos.size() != idsEquipamiento.size()) {
                return ResponseEntity.badRequest().body("Uno o más equipamientos seleccionados no existen");
            }

            reserva.setEquipamientos(equipamientos);
        } else {
            reserva.setEquipamientos(new ArrayList<>());
        }

        Reserva guardada = reservaRepository.save(reserva);
        return ResponseEntity.ok(guardada);
    }

    @GetMapping("/reservas")
    public List<Reserva> obtener(@RequestParam(required = false) Long usuarioId) {
        if (usuarioId != null) {
            return reservaRepository.findByUsuarioId(usuarioId);
        }

        return reservaRepository.findAll();
    }

    @DeleteMapping("/reservas/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (!reservaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        reservaRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
