package com.medical.api.domain.entity;

import com.medical.api.domain.enums.StatusAgendamento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "agendamentos")
public class Agendamento {

   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   private UUID id;

   @ManyToOne // muitos agendamentos para um mesmo médico
   @JoinColumn(name = "medico_id", nullable = false )
   private Medico medico;

   @ManyToOne // muitos agendamentos para um mesmo paciente
   @JoinColumn(name = "paciente_id", nullable = false)
   private Paciente paciente;

   @Column(name = "data_hora", nullable = false)
   private LocalDateTime dataHora;

   @Enumerated(EnumType.STRING)
   @Column(nullable = false)
   private StatusAgendamento status;

   @Column(name = "motivo_cancelamento")
   private String motivoCancelamento;
}