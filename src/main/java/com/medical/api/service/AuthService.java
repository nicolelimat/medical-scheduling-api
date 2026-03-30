package com.medical.api.service;

import com.medical.api.domain.dto.CadastroUsuarioRequest;
import com.medical.api.domain.dto.LoginRequest;
import com.medical.api.domain.dto.LoginResponse;
import com.medical.api.domain.entity.Usuario;
import com.medical.api.repository.UsuarioRepository;
import com.medical.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder; // a senha nunca é salva em texto puro
    private final JwtService jwtService; // gera token e extrai dados do token
    private final AuthenticationManager authenticationManager; // valida login, faz o trabalho pesado de buscar o usuário pelo email, comparar a senha com o hash e lança exceção se inválido ou token se passar.

    public void cadastrar(CadastroUsuarioRequest request) {
        if (usuarioRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        var usuario = new Usuario();
        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setSenha(passwordEncoder.encode(request.senha())); // criptografa a senha
        usuario.setRole(request.role());

        usuarioRepository.save(usuario);
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );

        var usuario = usuarioRepository.findByEmail(request.email()).orElseThrow();
        var token = jwtService.generateToken(usuario);
        return new LoginResponse(token);
    }
}