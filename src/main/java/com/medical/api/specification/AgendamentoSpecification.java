package com.medical.api.specification;

import com.medical.api.domain.entity.Agendamento;
import com.medical.api.domain.enums.StatusAgendamento;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.UUID;

public class AgendamentoSpecification {

    public static Specification<Agendamento> porMedico(UUID medicoId) {
        return (root, query, cb) -> medicoId == null ? null
                : cb.equal(root.get("medico").get("id"), medicoId);
    }

    public static Specification<Agendamento> porPaciente(UUID pacienteId) {
        return (root, query, cb) -> pacienteId == null ? null
                : cb.equal(root.get("paciente").get("id"), pacienteId);
    }

    public static Specification<Agendamento> porStatus(StatusAgendamento status) {
        return (root, query, cb) -> status == null ? null
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Agendamento> noIntervalo(LocalDateTime inicio, LocalDateTime fim) {
        return (root, query, cb) ->
                cb.between(root.get("dataHora"), inicio, fim);
    }
}