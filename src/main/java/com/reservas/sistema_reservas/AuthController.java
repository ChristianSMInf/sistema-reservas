package com.reservas.sistema_reservas;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private PasswordEncoder encoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Usuario user) {

        Optional<Usuario> existente =
                usuarioRepo.findByUsername(user.getUsername());

        if (existente.isPresent()) {
            return ResponseEntity
                    .badRequest()
                    .body("El usuario ya existe");
        }

        user.setPassword(
                encoder.encode(user.getPassword())
        );

        Usuario guardado = usuarioRepo.save(user);

        return ResponseEntity.ok(guardado);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario user) {

        Optional<Usuario> u =
                usuarioRepo.findByUsername(user.getUsername());

        if (u.isPresent()
                && encoder.matches(
                user.getPassword(),
                u.get().getPassword())) {

            return ResponseEntity.ok(u.get());
        }

        return ResponseEntity
                .badRequest()
                .body("Credenciales inválidas");
    }
}