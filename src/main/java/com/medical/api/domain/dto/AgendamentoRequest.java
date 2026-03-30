package com.medical.api.domain.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record AgendamentoRequest(
        @NotNull UUID medicoId,
        @NotNull UUID pacienteId,
        @NotNull @Future LocalDateTime dataHora
) {}