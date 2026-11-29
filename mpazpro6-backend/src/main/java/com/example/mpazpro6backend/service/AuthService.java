package com.example.mpazpro6backend.service;

import com.example.mpazpro6backend.dto.*;
import com.example.mpazpro6backend.model.Usuario;
import com.example.mpazpro6backend.repository.UsuarioRepository;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class AuthService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse login(LoginRequest request) {

        if (request.nombreUsuario() == null ||
            request.clave() == null ||
            request.nombreUsuario().isBlank() ||
            request.clave().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Credenciales obligatorias"
            );
        }

        Usuario usuario = repository
            .findByNombreUsuario(request.nombreUsuario())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
                )
            );

        if (!passwordEncoder.matches(
                request.clave(), usuario.getClave())) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
            );
        }

        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("mpazpro6")
            .issuedAt(ahora)
            .expiresAt(ahora.plusSeconds(3600))
            .subject(usuario.getId())
            .claim("roles", List.of(usuario.getRol().name()))
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        String token = jwtEncoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new LoginResponse(
            token,
            usuario.getId(),
            usuario.getNombreUsuario(),
            usuario.getNombre(),
            usuario.getRol().name(),
            usuario.getCurso()
        );
    }
}