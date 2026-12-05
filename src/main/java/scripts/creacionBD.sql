DROP TABLE IF EXISTS consulta CASCADE;
DROP TABLE IF EXISTS paciente CASCADE;
DROP TABLE IF EXISTS consultorio CASCADE;

CREATE TABLE consultorio (
num_Consultorio SERIAL PRIMARY KEY,
policlinico VARCHAR(100) NOT NULL,
medico_responsable VARCHAR(100) NOT NULL,
enfermera_responsable VARCHAR(100) NOT NULL);

CREATE TABLE paciente(
num_historia INTEGER PRIMARY KEY,
carnet VARCHAR(11) NOT NULL UNIQUE,
nombre VARCHAR(50) NOT NULL,
primer_apellido VARCHAR(50) NOT NULL,
segundo_apellido VARCHAR(50),
fecha_nacimiento DATE NOT NULL,
sexo CHAR(1) NOT NULL CHECK(sexo IN('M','F')),
direccion VARCHAR(200) NOT NULL,
manzana VARCHAR(20) NOT NULL,
grupo_dispensarial VARCHAR(3) NOT NULL CHECK(grupo_dispensarial in ('I','II','III','IV')),
fecha_ultima_Consulta DATE,
activo BOOLEAN DEFAULT TRUE NOT NULL,
motivo_baja VARCHAR(50) CHECK(motivo_baja IN('Cambio de domicilio','Fallecimiento')),
fecha_baja DATE,
num_consultorio INTEGER NOT NULL REFERENCES Consultorio(Num_Consultorio),
CONSTRAINT chk_baja_coherente CHECK (
    (activo = TRUE  AND motivo_baja IS NULL AND fecha_baja IS NULL) OR
    (activo = FALSE AND motivo_baja IS NOT NULL AND fecha_baja IS NOT NULL)
)
);

CREATE TABLE consulta(
numero SERIAL PRIMARY KEY,
num_historia INTEGER NOT NULL REFERENCES paciente(num_historia),
fecha DATE NOT NULL,
tipo VARCHAR(30) NOT NULL CHECK(tipo IN ('Consulta en el local','Visita de terreno')),
motivo VARCHAR(100) NOT NULL,
observaciones TEXT NULL
);

CREATE INDEX idx_paciente_carnet    ON paciente(carnet);
CREATE INDEX idx_paciente_manzana   ON paciente(manzana);
CREATE INDEX idx_paciente_grupo     ON paciente(grupo_dispensarial);
CREATE INDEX idx_consulta_paciente  ON consulta(num_historia);
CREATE INDEX idx_consulta_fecha     ON consulta(fecha);
