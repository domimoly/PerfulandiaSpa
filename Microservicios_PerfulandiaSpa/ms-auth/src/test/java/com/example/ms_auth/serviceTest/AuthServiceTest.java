package com.example.ms_auth.serviceTest;

import com.example.ms_auth.dto.AuthResponse;
import com.example.ms_auth.dto.RegisterRequest;
import com.example.ms_auth.model.RefreshToken;
import com.example.ms_auth.model.Usuario;
import com.example.ms_auth.repository.RefreshTokenRepository;
import com.example.ms_auth.repository.UsuarioRepository;
import com.example.ms_auth.security.JwtUtil;
import com.example.ms_auth.service.AuthService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepo;

    @Mock
    private RefreshTokenRepository refreshRepo;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService service;

    @Test
    void deberiaRegistrarSiempreComoUser() {

        RegisterRequest req = new RegisterRequest();
        req.setUsername("domi");
        req.setPassword("clave");

        when(jwtUtil.generarToken("domi", "ROLE_USER")).thenReturn("token");

        AuthResponse res = service.register(req);

        assertEquals("token", res.getAccessToken());
        verify(usuarioRepo).save(argThat(u -> "ROLE_USER".equals(u.getRole())));
    }

    @Test
    void deberiaRenovarSesionConRefreshVigente() {

        Usuario user = new Usuario();
        user.setUsername("domi");
        user.setRole("ROLE_USER");

        when(refreshRepo.findByToken("abc")).thenReturn(Optional.of(refresh(60_000)));
        when(usuarioRepo.findByUsername("domi")).thenReturn(Optional.of(user));
        when(jwtUtil.generarToken("domi", "ROLE_USER")).thenReturn("nuevo");

        AuthResponse res = service.refresh("abc");

        assertEquals("nuevo", res.getAccessToken());
        assertEquals("abc", res.getRefreshToken());
    }

    @Test
    void deberiaRechazarRefreshVencido() {

        when(refreshRepo.findByToken("abc")).thenReturn(Optional.of(refresh(-60_000)));

        assertThrows(BadCredentialsException.class, () -> service.refresh("abc"));
        verify(jwtUtil, never()).generarToken(any(), any());
    }

    @Test
    void deberiaRechazarRefreshDesconocido() {

        when(refreshRepo.findByToken("abc")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> service.refresh("abc"));
    }

    private RefreshToken refresh(long milisegundos) {
        RefreshToken rt = new RefreshToken();
        rt.setToken("abc");
        rt.setUsername("domi");
        rt.setExpiryDate(new Date(System.currentTimeMillis() + milisegundos));
        return rt;
    }
}
