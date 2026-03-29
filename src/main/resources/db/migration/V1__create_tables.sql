CREATE TABLE usuarios (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          nome VARCHAR(100) NOT NULL,
                          email VARCHAR(100) NOT NULL UNIQUE,
                          senha VARCHAR(255) NOT NULL,
                          role VARCHAR(20) NOT NULL
);

CREATE TABLE medicos (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         usuario_id UUID NOT NULL REFERENCES usuarios(id),
                         crm VARCHAR(20) NOT NULL UNIQUE,
                         especialidade VARCHAR(100) NOT NULL
);

CREATE TABLE pacientes (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           usuario_id UUID NOT NULL REFERENCES usuarios(id),
                           cpf VARCHAR(14) NOT NULL UNIQUE
);

CREATE TABLE agendamentos (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              medico_id UUID NOT NULL REFERENCES medicos(id),
                              paciente_id UUID NOT NULL REFERENCES pacientes(id),
                              data_hora TIMESTAMP NOT NULL,
                              status VARCHAR(20) NOT NULL DEFAULT 'AGENDADO',
                              motivo_cancelamento TEXT
);

CREATE INDEX idx_agendamentos_medico ON agendamentos(medico_id);
CREATE INDEX idx_agendamentos_paciente ON agendamentos(paciente_id);
CREATE INDEX idx_agendamentos_data ON agendamentos(data_hora);