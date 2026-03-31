package com.medical.api.controller;

import com.medical.api.domain.dto.AgendamentoRequest;
import com.medical.api.domain.dto.AgendamentoResponse;
import com.medical.api.domain.dto.CancelamentoRequest;
import com.medical.api.domain.enums.StatusAgendamento;
import com.medical.api.service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_PACIENTE', 'ROLE_ADMIN')")
    public ResponseEntity<AgendamentoResponse> agendar(@RequestBody @Valid AgendamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agendamentoService.agendar(request));
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyAuthority('ROLE_PACIENTE', 'ROLE_MEDICO', 'ROLE_ADMIN')")
    public ResponseEntity<AgendamentoResponse> cancelar(
            @PathVariable UUID id,
            @RequestBody @Valid CancelamentoRequest request) {
        return ResponseEntity.ok(agendamentoService.cancelar(id, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEDICO', 'ROLE_ADMIN')")
    public ResponseEntity<List<AgendamentoResponse>> listar(
            @RequestParam(required = false) UUID medicoId,
            @RequestParam(required = false) UUID pacienteId,
            @RequestParam(required = false) StatusAgendamento status) {
        return ResponseEntity.ok(agendamentoService.listar(medicoId, pacienteId, status)); // specification
    }
}