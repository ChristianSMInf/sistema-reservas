package com.reservas.sistema_reservas;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final ReservaRepository reservaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             ReservaRepository reservaRepository,
                             PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.reservaRepository = reservaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll()
                .stream()
                .map(usuario -> new UsuarioDTO(
                        usuario.getId(),
                        usuario.getUsername(),
                        usuario.getRol()
                ))
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Usuario datos) {
        if (datos.getUsername() == null || datos.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Debe ingresar el nombre de usuario");
        }

        if (datos.getPassword() == null || datos.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Debe ingresar una contraseña");
        }

        if (datos.getRol() == null ||
                (!datos.getRol().equals("ADMIN") && !datos.getRol().equals("USER"))) {
            return ResponseEntity.badRequest().body("Rol no válido");
        }

        Optional<Usuario> existente = usuarioRepository.findByUsername(datos.getUsername());

        if (existente.isPresent()) {
            return ResponseEntity.badRequest().body("El usuario ya existe");
        }

        Usuario nuevo = new Usuario();
        nuevo.setUsername(datos.getUsername().trim());
        nuevo.setPassword(passwordEncoder.encode(datos.getPassword()));
        nuevo.setRol(datos.getRol());

        Usuario guardado = usuarioRepository.save(nuevo);

        return ResponseEntity.ok(new UsuarioDTO(
                guardado.getId(),
                guardado.getUsername(),
                guardado.getRol()
        ));
    }

    @PutMapping("/{id}/rol")
    public ResponseEntity<?> actualizarRol(@PathVariable Long id, @RequestBody Usuario datos) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        if (datos.getRol() == null ||
                (!datos.getRol().equals("ADMIN") && !datos.getRol().equals("USER"))) {
            return ResponseEntity.badRequest().body("Rol no válido");
        }

        usuario.setRol(datos.getRol());

        Usuario actualizado = usuarioRepository.save(usuario);

        return ResponseEntity.ok(new UsuarioDTO(
                actualizado.getId(),
                actualizado.getUsername(),
                actualizado.getRol()
        ));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        reservaRepository.deleteByUsuarioId(id);
        usuarioRepository.delete(usuario);

        return ResponseEntity.ok().build();
    }

    public record UsuarioDTO(Long id, String username, String rol) {}
}
