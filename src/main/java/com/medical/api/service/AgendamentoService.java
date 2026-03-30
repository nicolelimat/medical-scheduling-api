package com.medical.api.service;

import com.medical.api.domain.dto.AgendamentoRequest;
import com.medical.api.domain.dto.AgendamentoResponse;
import com.medical.api.domain.dto.CancelamentoRequest;
import com.medical.api.domain.entity.Agendamento;
import com.medical.api.domain.enums.StatusAgendamento;
import com.medical.api.repository.AgendamentoRepository;
import com.medical.api.repository.MedicoRepository;
import com.medical.api.repository.PacienteRepository;
import com.medical.api.specification.AgendamentoSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;

    @Transactional // garante que se qualquer coisa falhar no meio do método, o banco volta ao estado anterior
    public AgendamentoResponse agendar(AgendamentoRequest request) {
        var medico = medicoRepository.findById(request.medicoId())
                .orElseThrow(() -> new IllegalArgumentException("Médico não encontrado"));

        var paciente = pacienteRepository.findById(request.pacienteId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado"));

        validarConflitoHorario(request.medicoId(), request.dataHora());

        var agendamento = new Agendamento();
        agendamento.setMedico(medico);
        agendamento.setPaciente(paciente);
        agendamento.setDataHora(request.dataHora());
        agendamento.setStatus(StatusAgendamento.AGENDADO);

        return AgendamentoResponse.from(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public AgendamentoResponse cancelar(UUID id, CancelamentoRequest request) {
        var agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado"));

        if (agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw new IllegalStateException("Apenas agendamentos ativos podem ser cancelados");
        }

        agendamento.setStatus(StatusAgendamento.CANCELADO);
        agendamento.setMotivoCancelamento(request.motivo());

        return AgendamentoResponse.from(agendamentoRepository.save(agendamento));
    }

    public List<AgendamentoResponse> listar(UUID medicoId, UUID pacienteId, StatusAgendamento status) {
        Specification<Agendamento> spec = Specification
                .where(AgendamentoSpecification.porMedico(medicoId))
                .and(AgendamentoSpecification.porPaciente(pacienteId))
                .and(AgendamentoSpecification.porStatus(status));

        return agendamentoRepository.findAll(spec)
                .stream()
                .map(AgendamentoResponse::from)
                .toList();
    }

    private void validarConflitoHorario(UUID medicoId, LocalDateTime dataHora) {
        // regra de negócio para validação de conflito de horário utilizando uma janela de 30 minutos
        LocalDateTime inicio = dataHora.minusMinutes(30);
        LocalDateTime fim = dataHora.plusMinutes(30);

        Specification<Agendamento> spec = Specification
                .where(AgendamentoSpecification.porMedico(medicoId))
                .and(AgendamentoSpecification.porStatus(StatusAgendamento.AGENDADO))
                .and(AgendamentoSpecification.noIntervalo(inicio, fim));

        if (!agendamentoRepository.findAll(spec).isEmpty()) {
            throw new IllegalStateException("Médico já possui agendamento neste horário");
        }
    }
}