package com.example.ms_auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.ms_auth.model.Usuario;
import com.example.ms_auth.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AdminInicial implements CommandLineRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Value("${admin.password}")
    private String password;

    // La cuenta admin toma su contraseña del .env
    @Override
    public void run(String... args) {
        if (password.isBlank()) return;

        Usuario admin = repo.findByUsername("admin").orElseGet(Usuario::new);
        admin.setUsername("admin");
        admin.setPassword(encoder.encode(password));
        admin.setRole("ROLE_ADMIN");
        repo.save(admin);
    }
}
