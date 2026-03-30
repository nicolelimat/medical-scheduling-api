package com.medical.api.domain.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelamentoRequest(@NotBlank String motivo) {}