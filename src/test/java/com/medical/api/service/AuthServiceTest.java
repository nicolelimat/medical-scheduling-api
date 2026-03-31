package com.medical.api.service;

import com.medical.api.domain.dto.CadastroUsuarioRequest;
import com.medical.api.domain.dto.LoginRequest;
import com.medical.api.domain.entity.Usuario;
import com.medical.api.domain.enums.Role;
import com.medical.api.repository.UsuarioRepository;
import com.medical.api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(UUID.randomUUID());
        usuario.setNome("Admin");
        usuario.setEmail("admin@medical.com");
        usuario.setSenha("hashed_senha");
        usuario.setRole(Role.ADMIN);
    }

    @Test
    @DisplayName("deve cadastrar usuário com sucesso quando email não tiver sido cadastrado antes")
    void deveCadastrarComSucesso() {
        var request = new CadastroUsuarioRequest(
                "Admin", "admin@medical.com", "123456", Role.ADMIN
        );

        when(usuarioRepository.findByEmail(request.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.senha())).thenReturn("hashed_senha");
        when(usuarioRepository.save(any())).thenReturn(usuario);

        assertThatNoException().isThrownBy(() -> authService.cadastrar(request));

        verify(passwordEncoder, times(1)).encode("123456");
        verify(usuarioRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("deve lançar exceção quando email já está cadastrado")
    void deveLancarExcecaoQuandoEmailJaExiste() {
        var request = new CadastroUsuarioRequest(
                "Admin", "admin@medical.com", "123456", Role.ADMIN
        );

        when(usuarioRepository.findByEmail(request.email())).thenReturn(Optional.of(usuario));

        assertThatThrownBy(() -> authService.cadastrar(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email já cadastrado");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve retornar token ao fazer login com credenciais válidas")
    void deveRetornarTokenNoLogin() {
        var request = new LoginRequest("admin@medical.com", "123456");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(usuarioRepository.findByEmail(request.email())).thenReturn(Optional.of(usuario));
        when(jwtService.generateToken(usuario)).thenReturn("token.jwt.gerado");

        var response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("token.jwt.gerado");
        verify(jwtService, times(1)).generateToken(usuario);
    }

    @Test
    @DisplayName("deve lançar exceção quando login falha por credenciais inválidas")
    void deveLancarExcecaoQuandoCredenciaisInvalidas() {
        var request = new LoginRequest("admin@medical.com", "senha_errada");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Credenciais inválidas"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Credenciais inválidas");

        verify(jwtService, never()).generateToken(any());
    }

    @Test
    @DisplayName("não deve salvar senha em texto puro")
    void naoDeveSalvarSenhaEmTextoPuro() {
        var request = new CadastroUsuarioRequest(
                "Admin", "novo@medical.com", "senha_pura", Role.ADMIN
        );

        when(usuarioRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha_pura")).thenReturn("$2a$hash");
        when(usuarioRepository.save(any())).thenAnswer(i -> { // estado interno, verifica se salvou o mockado
            Usuario u = i.getArgument(0);
            assertThat(u.getSenha()).isEqualTo("$2a$hash");
            assertThat(u.getSenha()).isNotEqualTo("senha_pura");
            return u;
        });

        authService.cadastrar(request);

        verify(passwordEncoder).encode("senha_pura");
    }
}