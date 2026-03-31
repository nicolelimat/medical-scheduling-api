package com.medical.api.controller;

import com.medical.api.domain.dto.CadastroUsuarioRequest;
import com.medical.api.domain.dto.LoginRequest;
import com.medical.api.domain.dto.LoginResponse;
import com.medical.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/cadastro")
    public ResponseEntity<Void> cadastrar(@RequestBody @Valid CadastroUsuarioRequest request) {
        authService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).build(); // 201 created sem body
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request)); // 200 com body (token de autenticação)
    }
}