-- =========================================================
-- Consultas de reportes
-- Proyecto: Consultorio Médico de la Familia
-- =========================================================

-- ---------------------------------------------------------
-- 1. Listado de pacientes con control vencido según su grupo
--    (frecuencias: I=365, II=182, III=121, IV=182 días)
-- ---------------------------------------------------------
SELECT
    p.num_historia,
    p.primer_apellido || ' ' || COALESCE(p.segundo_apellido, '') || ', ' || p.nombre AS paciente,
    p.grupo_dispensarial,
    p.fecha_ultima_consulta,
    (CURRENT_DATE - p.fecha_ultima_consulta) AS dias_sin_consulta,
    CASE p.grupo_dispensarial
        WHEN 'I'   THEN 365
        WHEN 'II'  THEN 182
        WHEN 'III' THEN 121
        WHEN 'IV'  THEN 182
    END AS frecuencia_dias
FROM paciente p
WHERE p.activo = TRUE
  AND p.fecha_ultima_consulta IS NOT NULL
  AND (CURRENT_DATE - p.fecha_ultima_consulta) >
      CASE p.grupo_dispensarial
          WHEN 'I'   THEN 365
          WHEN 'II'  THEN 182
          WHEN 'III' THEN 121
          WHEN 'IV'  THEN 182
      END
ORDER BY p.grupo_dispensarial, dias_sin_consulta DESC;

-- ---------------------------------------------------------
-- 2. Cantidad de pacientes por grupo dispensarial
-- ---------------------------------------------------------
SELECT
    grupo_dispensarial,
    COUNT(*) AS cantidad
FROM paciente
WHERE activo = TRUE
GROUP BY grupo_dispensarial
ORDER BY grupo_dispensarial;

-- ---------------------------------------------------------
-- 3. Cantidad de pacientes por manzana
-- ---------------------------------------------------------
SELECT
    manzana,
    COUNT(*) AS cantidad
FROM paciente
WHERE activo = TRUE
GROUP BY manzana
ORDER BY manzana;

-- ---------------------------------------------------------
-- 4. Listado alfabético de pacientes de una manzana dada
--    (ejemplo: 'M1'; parametrizable)
-- ---------------------------------------------------------
SELECT
    num_historia,
    primer_apellido,
    segundo_apellido,
    nombre,
    grupo_dispensarial,
    fecha_ultima_consulta
FROM paciente
WHERE activo = TRUE
  AND manzana = 'M1'
ORDER BY primer_apellido ASC, segundo_apellido ASC, nombre ASC;

-- ---------------------------------------------------------
-- 5. Búsqueda de paciente por carné
-- ---------------------------------------------------------
SELECT *
FROM paciente
WHERE carnet = '90020223456';

-- ---------------------------------------------------------
-- 6. Búsqueda de paciente por número de historia
-- ---------------------------------------------------------
SELECT *
FROM paciente
WHERE num_historia = 1002;

-- ---------------------------------------------------------
-- 7. Historial de consultas de un paciente (orden cronológico inverso)
-- ---------------------------------------------------------
SELECT
    numero,
    fecha,
    tipo,
    motivo,
    observaciones
FROM consulta
WHERE num_historia = 1002
ORDER BY fecha DESC;

-- ---------------------------------------------------------
-- 8. Pacientes sin consulta registrada (caso límite)
-- ---------------------------------------------------------
SELECT
    num_historia,
    primer_apellido || ' ' || COALESCE(segundo_apellido, '') || ', ' || nombre AS paciente,
    grupo_dispensarial,
    manzana
FROM paciente
WHERE activo = TRUE
  AND fecha_ultima_consulta IS NULL
ORDER BY primer_apellido, segundo_apellido, nombre;

-- ---------------------------------------------------------
-- 9. Pacientes dados de baja con su motivo
-- ---------------------------------------------------------
SELECT
    num_historia,
    primer_apellido || ' ' || COALESCE(segundo_apellido, '') || ', ' || nombre AS paciente,
    motivo_baja,
    fecha_baja
FROM paciente
WHERE activo = FALSE
ORDER BY fecha_baja DESC;