package com.medical.api.domain.dto;

import com.medical.api.domain.entity.Agendamento;
import com.medical.api.domain.enums.StatusAgendamento;

import java.time.LocalDateTime;
import java.util.UUID;

public record AgendamentoResponse(
        UUID id,
        String nomeMedico,
        String nomePaciente,
        LocalDateTime dataHora,
        StatusAgendamento status
) {
    public static AgendamentoResponse from(Agendamento agendamento) { // from é um factory method que converte uma entidade em um DTO
        return new AgendamentoResponse(
                agendamento.getId(),
                agendamento.getMedico().getUsuario().getNome(),
                agendamento.getPaciente().getUsuario().getNome(),
                agendamento.getDataHora(),
                agendamento.getStatus()
        );
    }
}