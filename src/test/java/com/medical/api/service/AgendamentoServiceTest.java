package com.medical.api.service;

import com.medical.api.domain.dto.AgendamentoRequest;
import com.medical.api.domain.dto.CancelamentoRequest;
import com.medical.api.domain.entity.Agendamento;
import com.medical.api.domain.entity.Medico;
import com.medical.api.domain.entity.Paciente;
import com.medical.api.domain.entity.Usuario;
import com.medical.api.domain.enums.Role;
import com.medical.api.domain.enums.StatusAgendamento;
import com.medical.api.repository.AgendamentoRepository;
import com.medical.api.repository.MedicoRepository;
import com.medical.api.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // inicializa os mocks sem subir o Spring
class AgendamentoServiceTest {

    @Mock // cria um objeto falso de dependência
    private AgendamentoRepository agendamentoRepository;
    @Mock
    private MedicoRepository medicoRepository;
    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks // cria o service real e injeta os mocks nele
    private AgendamentoService agendamentoService;

    private Medico medico;
    private Paciente paciente;
    private UUID medicoId;
    private UUID pacienteId;

    @BeforeEach // executa antes de cada teste para montar o estado inicial limpo
    void setUp() {
        medicoId = UUID.randomUUID();
        pacienteId = UUID.randomUUID();

        var usuarioMedico = new Usuario();
        usuarioMedico.setNome("Dra. Ana");
        usuarioMedico.setEmail("ana@medical.com");
        usuarioMedico.setSenha("hash");
        usuarioMedico.setRole(Role.MEDICO);

        var usuarioPaciente = new Usuario();
        usuarioPaciente.setNome("João");
        usuarioPaciente.setEmail("joao@medical.com");
        usuarioPaciente.setSenha("hash");
        usuarioPaciente.setRole(Role.PACIENTE);

        medico = new Medico();
        medico.setId(medicoId);
        medico.setUsuario(usuarioMedico);
        medico.setCrm("CRM-123");
        medico.setEspecialidade("Clínica Geral");

        paciente = new Paciente();
        paciente.setId(pacienteId);
        paciente.setUsuario(usuarioPaciente);
        paciente.setCpf("123.456.789-00");
    }

    @Test
    @DisplayName("deve criar agendamento com sucesso quando não há conflito de horário")
    void deveAgendarComSucesso() {
        var request = new AgendamentoRequest(medicoId, pacienteId,
                LocalDateTime.now().plusDays(1));

        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(agendamentoRepository.findAll(ArgumentMatchers.<Specification<Agendamento>>any()))
                .thenReturn(List.of());
        when(agendamentoRepository.save(any())).thenAnswer(i -> {
            Agendamento a = i.getArgument(0);
            a.setId(UUID.randomUUID());
            return a;
        });

        var response = agendamentoService.agendar(request);

        assertThat(response).isNotNull(); // valida o resultado
        assertThat(response.status()).isEqualTo(StatusAgendamento.AGENDADO);
        assertThat(response.nomeMedico()).isEqualTo("Dra. Ana");
        verify(agendamentoRepository, times(1)).save(any()); // valida o comportamento, verifica se foi executado x vezes
    }

    @Test
    @DisplayName("deve lançar exceção quando há conflito de horário")
    void deveLancarExcecaoQuandoHaConflito() {
        var dataHora = LocalDateTime.now().plusDays(1);
        var request = new AgendamentoRequest(medicoId, pacienteId, dataHora);

        var agendamentoExistente = new Agendamento();
        agendamentoExistente.setMedico(medico);
        agendamentoExistente.setDataHora(dataHora);
        agendamentoExistente.setStatus(StatusAgendamento.AGENDADO);

        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(agendamentoRepository.findAll(ArgumentMatchers.<Specification<Agendamento>>any()))
                .thenReturn(List.of(agendamentoExistente));
        assertThatThrownBy(() -> agendamentoService.agendar(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Médico já possui agendamento neste horário");

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve cancelar agendamento com sucesso")
    void deveCancelarComSucesso() {
        var id = UUID.randomUUID();
        var agendamento = new Agendamento();
        agendamento.setId(id);
        agendamento.setMedico(medico);
        agendamento.setPaciente(paciente);
        agendamento.setDataHora(LocalDateTime.now().plusDays(1));
        agendamento.setStatus(StatusAgendamento.AGENDADO);

        when(agendamentoRepository.findById(id)).thenReturn(Optional.of(agendamento));
        when(agendamentoRepository.save(any())).thenReturn(agendamento);

        var response = agendamentoService.cancelar(id, new CancelamentoRequest("Motivo teste"));

        assertThat(response.status()).isEqualTo(StatusAgendamento.CANCELADO);
        verify(agendamentoRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("deve lançar exceção ao tentar cancelar agendamento já cancelado")
    void deveLancarExcecaoAoCancelarAgendamentoJaCancelado() {
        var id = UUID.randomUUID();
        var agendamento = new Agendamento();
        agendamento.setId(id);
        agendamento.setStatus(StatusAgendamento.CANCELADO);

        when(agendamentoRepository.findById(id)).thenReturn(Optional.of(agendamento));

        assertThatThrownBy(() -> agendamentoService.cancelar(id, new CancelamentoRequest("Motivo")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Apenas agendamentos ativos podem ser cancelados");

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve lançar exceção quando médico não encontrado")
    void deveLancarExcecaoQuandoMedicoNaoEncontrado() {
        var request = new AgendamentoRequest(medicoId, pacienteId,
                LocalDateTime.now().plusDays(1));

        when(medicoRepository.findById(medicoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> agendamentoService.agendar(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Médico não encontrado");
    }
}