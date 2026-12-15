package com.alfajores.backend.service;


import com.alfajores.backend.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        AdminRepository adminRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Optional<String> autenticar(String usuario, String password) {
        return adminRepository.findByUsuario(usuario)
                .filter(admin -> passwordEncoder.matches(password, admin.getPassword()))
                .map(admin -> jwtService.generarToken(admin.getUsuario()));
    }
}