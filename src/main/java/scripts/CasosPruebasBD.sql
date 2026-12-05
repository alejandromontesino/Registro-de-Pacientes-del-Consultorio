-- =========================================================
-- Datos de prueba
-- Proyecto: Consultorio Médico de la Familia
-- =========================================================

-- Limpieza (permite reejecutar el script)
TRUNCATE TABLE consulta RESTART IDENTITY CASCADE;
TRUNCATE TABLE paciente RESTART IDENTITY CASCADE;
TRUNCATE TABLE consultorio RESTART IDENTITY CASCADE;

-- =========================================================
-- 1. CONSULTORIO
-- =========================================================
INSERT INTO consultorio (num_consultorio, policlinico, medico_responsable, enfermera_responsable)
VALUES (1, 'Policlínico Central', 'Dr. Juan Méndez', 'Enf. María López');

-- =========================================================
-- 2. PACIENTES
-- =========================================================

-- Álvarez Pérez (grupo I, control al día: 30 días < 365)
INSERT INTO paciente (num_historia, carnet, nombre, primer_apellido, segundo_apellido,
                      fecha_nacimiento, sexo, direccion, manzana, grupo_dispensarial,
                      fecha_ultima_consulta, num_consultorio)
VALUES (1001, '85010112345', 'Ana', 'Álvarez', 'Pérez',
        '1985-01-01', 'F', 'Calle 1 #10', 'M1', 'I',
        CURRENT_DATE - INTERVAL '30 days', 1);

-- Díaz Hernández (grupo III, última consulta hace 140 días → VENCIDO: 140 > 121)
INSERT INTO paciente (num_historia, carnet, nombre, primer_apellido, segundo_apellido,
                      fecha_nacimiento, sexo, direccion, manzana, grupo_dispensarial,
                      fecha_ultima_consulta, num_consultorio)
VALUES (1002, '90020223456', 'Luis', 'Díaz', 'Hernández',
        '1990-02-02', 'M', 'Calle 2 #20', 'M1', 'III',
        CURRENT_DATE - INTERVAL '140 days', 1);

-- Rodríguez Gil (grupo II, control al día: 50 días < 182)
INSERT INTO paciente (num_historia, carnet, nombre, primer_apellido, segundo_apellido,
                      fecha_nacimiento, sexo, direccion, manzana, grupo_dispensarial,
                      fecha_ultima_consulta, num_consultorio)
VALUES (1003, '95030334567', 'Pedro', 'Rodríguez', 'Gil',
        '1995-03-03', 'M', 'Calle 3 #30', 'M2', 'II',
        CURRENT_DATE - INTERVAL '50 days', 1);

-- Fernández Rosales (grupo II, control al día: 10 días < 182)
INSERT INTO paciente (num_historia, carnet, nombre, primer_apellido, segundo_apellido,
                      fecha_nacimiento, sexo, direccion, manzana, grupo_dispensarial,
                      fecha_ultima_consulta, num_consultorio)
VALUES (1004, '00040445678', 'María', 'Fernández', 'Rosales',
        '2000-04-04', 'F', 'Calle 4 #40', 'M2', 'II',
        CURRENT_DATE - INTERVAL '10 days', 1);

-- Paciente sin consultas (caso límite)
INSERT INTO paciente (num_historia, carnet, nombre, primer_apellido, segundo_apellido,
                      fecha_nacimiento, sexo, direccion, manzana, grupo_dispensarial,
                      fecha_ultima_consulta, num_consultorio)
VALUES (1005, '05050556789', 'Carlos', 'Suárez', 'López',
        '2005-05-05', 'M', 'Calle 5 #50', 'M3', 'I',
        NULL, 1);

-- =========================================================
-- 3. CONSULTAS
-- =========================================================
INSERT INTO consulta (num_historia, fecha, tipo, motivo, observaciones)
VALUES (1001, CURRENT_DATE - INTERVAL '30 days',
        'Consulta en el local', 'Control anual', 'Sin novedades');

INSERT INTO consulta (num_historia, fecha, tipo, motivo, observaciones)
VALUES (1002, CURRENT_DATE - INTERVAL '140 days',
        'Visita de terreno', 'Control de hipertensión', 'Presión elevada');

INSERT INTO consulta (num_historia, fecha, tipo, motivo, observaciones)
VALUES (1003, CURRENT_DATE - INTERVAL '50 days',
        'Consulta en el local', 'Control semestral', 'Estable');

INSERT INTO consulta (num_historia, fecha, tipo, motivo, observaciones)
VALUES (1004, CURRENT_DATE - INTERVAL '10 days',
        'Consulta en el local', 'Revisión', 'Sin novedades');

-- =========================================================
-- 4. BAJA DE UN PACIENTE (válida)
-- =========================================================
-- Fernández Rosales deja el área (cambio de domicilio)
UPDATE paciente
SET activo = FALSE,
    motivo_baja = 'Cambio de domicilio',
    fecha_baja = CURRENT_DATE - INTERVAL '5 days'
WHERE num_historia = 1004;