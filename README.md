# Registro de pacientes del Consultorio Médico de la Familia

Aplicación de escritorio en **Java + Swing** para llevar el registro de los pacientes de un Consultorio Médico de la Familia: grupo dispensarial, fecha de la última consulta, controles vencidos, histórico de consultas y bajas del área. Los datos se guardan en **PostgreSQL** (acceso por JDBC) y, en memoria, los pacientes activos se mantienen en una **lista enlazada simple ordenada** implementada desde cero, sin usar las colecciones de `java.util`.

Proyecto del **Equipo 02** · Ejercicio 3.

#### Integrantes

- Katherine Alvarez Amador
- Adrián Jesús Peláez Rodríguez
- Adrián Enrique Reinoso Gómez
- Edgar Guillermo Hernández Domínguez
- Alejandro Javier Montesino Ruiz

---

## Contenido

1. [Funcionalidades](#funcionalidades)
2. [Tecnologías y requisitos](#tecnologías-y-requisitos)
3. [Estructura del proyecto](#estructura-del-proyecto)
4. [Configuración de la base de datos](#configuración-de-la-base-de-datos)
5. [Configuración de la conexión](#configuración-de-la-conexión)
6. [Compilación y ejecución](#compilación-y-ejecución)
7. [Pruebas unitarias](#pruebas-unitarias)
8. [Guía de uso de la interfaz](#guía-de-uso-de-la-interfaz)
9. [Reglas de negocio](#reglas-de-negocio)
10. [La estructura de datos](#la-estructura-de-datos)
11. [Modelo de datos](#modelo-de-datos)
12. [Documentación de análisis y diseño](#documentación-de-análisis-y-diseño)
13. [Solución de problemas](#solución-de-problemas)

---

## Funcionalidades

| Área | Qué permite |
|---|---|
| **Pacientes** | Registrar, buscar por carné, modificar datos personales y dar de baja (por cambio de domicilio o fallecimiento). |
| **Consultas** | Registrar una consulta (en el local o visita de terreno) y ver el histórico de un paciente. Al registrarla se actualiza la fecha de su última consulta. |
| **Lista enlazada** | Vista gráfica de la lista: cada nodo muestra apellidos, grupo dispensarial y n.º de historia. Los nodos con **control vencido** tienen borde rojo. Al registrar un paciente se resalta el nodo nuevo y se marcan sus vecinos. |
| **Reportes** | Pacientes con control vencido, cantidad de pacientes por grupo dispensarial, cantidad por manzana y listado alfabético de una manzana. |
| **Deshacer / historial** | Pila propia (`LinkedStack`) que permite deshacer la última inserción, modificación o baja, y consultar el historial de operaciones de la sesión. |

---

## Tecnologías y requisitos

- **Java 17 o superior** (JDK)
- **Apache Maven 3.8+**
- **PostgreSQL 13+** (probado con PostgreSQL 16)
- Driver JDBC `org.postgresql:postgresql` 42.7.2 y JUnit 5.10.0 (Maven los descarga solo)
- Interfaz gráfica: **Swing** (incluido en el JDK, no requiere instalar nada más)

---

## Estructura del proyecto

```
ProyectoFinal/
├── pom.xml
└── src/
    ├── main/java/
    │   ├── Main.java                      # Punto de entrada
    │   ├── modelo/                        # Entidades del dominio
    │   │   ├── Paciente.java
    │   │   ├── Consulta.java
    │   │   └── Consultorio.java
    │   ├── estructuras/                   # Estructuras de datos propias
    │   │   ├── ListaPaciente.java         # Lista enlazada simple ordenada
    │   │   ├── NodoPaciente.java
    │   │   ├── LinkedStack.java           # Pila enlazada (historial / deshacer)
    │   │   └── Nodo.java
    │   ├── baseDatos/                     # Capa de acceso a datos (JDBC)
    │   │   ├── ConexionBD.java
    │   │   ├── PacienteDAO.java
    │   │   ├── ConsultaDAO.java
    │   │   └── ConsultorioDAO.java
    │   ├── gestorServicios/               # Lógica de aplicación
    │   │   ├── Controlador.java           # Coordina BD + lista en memoria
    │   │   └── Accion.java                # Acción registrada en el historial
    │   ├── interfaz/                      # Interfaz gráfica (Swing)
    │   │   ├── VentanaPrincipal.java
    │   │   ├── PanelPacientes.java
    │   │   ├── DialogoModificarPaciente.java
    │   │   ├── PanelConsultas.java
    │   │   ├── PanelLista.java            # Dibujo de la lista enlazada
    │   │   └── PanelReportes.java
    │   └── scripts/                       # Scripts SQL
    │       ├── creacionBD.sql             # Tablas, claves y restricciones
    │       ├── CasosPruebasBD.sql         # Datos de prueba
    │       └── consultasReportes.sql      # Consultas de los reportes
    └── test/java/estructuras/
        └── ListaPacienteTest.java         # Pruebas JUnit de la lista
```

La arquitectura separa **modelo**, **estructuras de datos**, **acceso a datos** e **interfaz**; la clase `Controlador` es el único punto por el que la interfaz llega a la base de datos y a la lista.

---

## Configuración de la base de datos

1. Asegúrese de que PostgreSQL está en ejecución (puerto `5432` por defecto).
2. Cree la base de datos. El nombre lleva mayúscula inicial, por lo que debe ir **entre comillas dobles**:

   ```bash
   psql -U postgres -c 'CREATE DATABASE "Consultorio"'
   ```

3. Cree las tablas (el script borra y vuelve a crear las tablas del proyecto):

   ```bash
   psql -U postgres -d Consultorio -f src/main/java/scripts/creacionBD.sql
   ```

4. Cargue los datos de prueba (el script vacía las tablas antes de insertar, así que puede ejecutarse varias veces):

   ```bash
   psql -U postgres -d Consultorio -f src/main/java/scripts/CasosPruebasBD.sql
   ```

5. *(Opcional)* Ejecute las consultas de los reportes para comprobar los datos:

   ```bash
   psql -U postgres -d Consultorio -f src/main/java/scripts/consultasReportes.sql
   ```

> En Windows, si `psql` no está en el `PATH`, ejecute los scripts desde **pgAdmin → Query Tool** (abrir el archivo y pulsar ▶).

### Datos de prueba

Los datos de prueba reproducen la situación del enunciado con fechas relativas a `CURRENT_DATE`, de modo que siguen siendo válidos en cualquier día:

| Paciente | Grupo | Última consulta | Estado del control |
|---|---|---|---|
| Álvarez Pérez | I | hace 30 días | Al día (30 ≤ 365) |
| Díaz Hernández | III | hace 140 días | **Vencido** (140 > 121) |
| Rodríguez Gil | II | hace 50 días | Al día (50 ≤ 182) |
| Fernández Rosales | II | hace 10 días | Dada de baja por cambio de domicilio |
| Suárez López | I | sin consultas | No evaluable |

---

## Configuración de la conexión

Los parámetros de conexión están en `src/main/java/baseDatos/ConexionBD.java`:

```java
private static final String URL      = "jdbc:postgresql://localhost:5432/Consultorio";
private static final String USER     = "postgres";
private static final String PASSWORD = "12345";
```

Modifique `URL`, `USER` y `PASSWORD` para que coincidan con su instalación de PostgreSQL (host, puerto, nombre de la base de datos, usuario y contraseña) antes de ejecutar la aplicación.

---

## Compilación y ejecución

Desde la carpeta que contiene el `pom.xml`:

```bash
# Compilar
mvn clean compile

# Ejecutar la aplicación
mvn exec:java
```

También puede abrir el proyecto en **IntelliJ IDEA** (*File → Open* sobre la carpeta con el `pom.xml`) y ejecutar la clase `Main`.

Si la base de datos no está disponible o los datos de conexión son incorrectos, la aplicación muestra un mensaje «Error al conectar con la base de datos» y se cierra.

---

## Pruebas unitarias

```bash
mvn test
```

`ListaPacienteTest` (JUnit 5) no necesita base de datos ni interfaz gráfica y cubre:

- **Lista vacía**: `esVacia`, `conteo`, búsquedas y eliminación sobre una lista sin elementos.
- **Un solo elemento**: insertar, buscar, eliminar y volver a quedar vacía.
- Inserción ordenada en la **cabeza, el medio y el final**.
- El **ejemplo del enunciado**: Fernández Rosales queda entre Díaz Hernández y Rodríguez Gil.
- **Duplicados** de carné y de número de historia.
- **Reubicación** del nodo al modificar los apellidos.
- **Control vencido** respetando los umbrales de cada grupo.
- Conteo por grupo dispensarial y por manzana, y listado por manzana.
- Eliminación en cabeza, medio y cola.

---

## Guía de uso de la interfaz

La ventana principal tiene cuatro pestañas.

### Pacientes
- **Registrar**: complete el formulario y pulse *Registrar*. El número de historia y el carné no pueden repetirse. El carné debe tener 11 caracteres; la fecha de nacimiento se escribe como `AAAA-MM-DD`.
- **Buscar por carné**: escriba el carné y pulse *Buscar por carné*; el formulario se llena con los datos del paciente.
- **Modificar**: abre un diálogo donde se busca al paciente por carné y se editan sus datos personales (el número de historia no se puede cambiar). Si cambian los apellidos, el nodo se recoloca en su posición alfabética.
- **Dar de baja**: indique el número de historia, elija el motivo (*Cambio de domicilio* o *Fallecimiento*) y confirme. El paciente sale de la lista, pero sus consultas se conservan en la base de datos.
- **Deshacer última acción** / **Ver historial**: deshace la última inserción, modificación o baja, o muestra las operaciones realizadas en la sesión.

### Consultas
- Indique el número de historia, la fecha (por defecto, hoy), el tipo (*Consulta en el local* o *Visita de terreno*), el motivo y las observaciones, y pulse *Registrar consulta*. La fecha no puede ser posterior a hoy.
- *Ver historial del paciente* muestra todas sus consultas, de la más reciente a la más antigua.

### Lista enlazada
- Dibuja la lista de pacientes activos en orden alfabético. Cada nodo muestra los apellidos, el nombre, el grupo dispensarial y el número de historia.
- **Borde rojo** = control vencido.
- Al registrar un paciente, su nodo se resalta en amarillo y los nodos vecinos en verde, con marcas verdes en los puntos donde se enlazó.

### Reportes
- *Actualizar reportes* recalcula: **control vencido** (con días transcurridos y frecuencia exigida), **cantidad por grupo** y **cantidad por manzana**.
- *Listar por manzana* muestra, en orden alfabético, los pacientes de la manzana indicada.

---

## Reglas de negocio

| Regla | Dónde se aplica |
|---|---|
| No puede haber dos pacientes con el mismo **carné** ni el mismo **n.º de historia** | BD (`PRIMARY KEY`, `UNIQUE`) y lista en memoria |
| El **grupo dispensarial** solo toma los valores I, II, III o IV | BD (`CHECK`) e interfaz (lista desplegable) |
| El **sexo** es `M` o `F` | BD (`CHECK`) e interfaz |
| La fecha de una **consulta** no puede ser posterior a hoy | `Controlador.registrarConsulta` |
| Al registrar una consulta se **actualiza la fecha de última consulta** del paciente, en una sola transacción | `Controlador.registrarConsulta` |
| La **baja** exige motivo (*Cambio de domicilio* o *Fallecimiento*) y fecha; el paciente deja de estar activo | BD (`CHECK chk_baja_coherente`) y `Controlador.darDeBaja` |
| Las **consultas no se borran** al dar de baja a un paciente: se conserva el histórico | Baja lógica (`activo = FALSE`) |

### Control vencido

Un paciente tiene el control vencido cuando los días transcurridos desde su última consulta **superan** la frecuencia de su grupo:

| Grupo | Corresponde a | Frecuencia mínima | Días permitidos |
|---|---|---|---|
| I | Personas supuestamente sanas | 1 vez al año | 365 |
| II | Personas con riesgo | 2 veces al año | 182 |
| III | Enfermos | 3 veces al año | 121 |
| IV | Discapacidad o secuela | 2 veces al año | 182 |

Los pacientes sin ninguna consulta registrada no se consideran vencidos.

---

## La estructura de datos

`ListaPaciente` es una **lista enlazada simple ordenada** formada por `NodoPaciente`, programada sin ninguna colección de `java.util`. Se ordena por primer apellido, segundo apellido y nombre, con criterio alfabético en español (`java.text.Collator`).

| Operación | Descripción |
|---|---|
| `addPaciente(p)` | Recorre la lista hasta hallar la posición correcta (cabeza, intermedia o final) y enlaza el nuevo nodo. Devuelve el nodo insertado para que la interfaz lo resalte. Nunca inserta sin orden. |
| `eliminar(numHistoria)` | Desenlaza el nodo con ese número de historia. |
| `modificarPaciente(p)` | Elimina y vuelve a insertar el nodo, de modo que se reubica si cambiaron los apellidos. |
| `buscarCarnet(carnet)` / `buscarHistoria(n)` | Búsqueda secuencial. |
| `obtenerVencidos(fecha)` | Pacientes con control vencido respecto a la fecha indicada. |
| `conteoGrupo()` | Cantidad de pacientes en cada grupo (I, II, III, IV). |
| `manzanasDistintas()` / `conteoPorManzana(...)` | Manzanas presentes y cantidad de pacientes de cada una, con arreglos paralelos. |
| `busquedaManzanas(manzana)` | Pacientes de una manzana, ya en orden alfabético. |

Al iniciar, la aplicación carga desde la base de datos los pacientes activos y los inserta uno a uno en la lista. Cada operación de escritura se aplica primero en la base de datos y, si tiene éxito, en la lista.

Además, `LinkedStack` (pila enlazada con `Nodo`) guarda el historial de acciones para la función de deshacer.

---

## Modelo de datos

```
consultorio (1) ────< paciente (1) ────< consulta
```

- **consultorio**: `num_consultorio` (PK), `policlinico`, `medico_responsable`, `enfermera_responsable`.
- **paciente**: `num_historia` (PK), `carnet` (UNIQUE), `nombre`, `primer_apellido`, `segundo_apellido`, `fecha_nacimiento`, `sexo`, `direccion`, `manzana`, `grupo_dispensarial`, `fecha_ultima_consulta`, `activo`, `motivo_baja`, `fecha_baja`, `num_consultorio` (FK).
- **consulta**: `numero` (PK), `num_historia` (FK), `fecha`, `tipo`, `motivo`, `observaciones`.

Los índices cubren las búsquedas por carné, manzana, grupo, paciente y fecha de consulta.

Las consultas SQL de los reportes están en `consultasReportes.sql`: control vencido, pacientes por grupo, pacientes por manzana, listado alfabético por manzana, búsqueda por carné y por historia, histórico de consultas de un paciente, pacientes sin consultas y pacientes dados de baja.

---

## Documentación de análisis y diseño

> Completar antes de la entrega con los archivos reales de la carpeta `docs/`.

| Entregable | Archivo |
|---|---|
| Modelo del dominio | `docs/` *(pendiente)* |
| Requisitos funcionales y no funcionales | `docs/` *(pendiente)* |
| Diagrama de casos de uso y descripción expandida | `docs/` *(pendiente)* |
| Diagrama de clases del diseño | `docs/` *(pendiente)* |
| Diagramas de secuencia (inserción, eliminación, modificación, vencidos) | `docs/` *(pendiente)* |
| Diagrama de estados del paciente | `docs/` *(pendiente)* |
| Modelo entidad-relación y modelo relacional en 3FN | `docs/` *(pendiente)* |

---

## Solución de problemas

| Problema | Causa probable y solución |
|---|---|
| `FATAL: database "consultorio" does not exist` | El nombre es sensible a mayúsculas: cree la base con comillas, `CREATE DATABASE "Consultorio"`. |
| `password authentication failed` | La contraseña de `ConexionBD.java` no coincide con la de su usuario de PostgreSQL. |
| `Connection refused` | PostgreSQL no está en ejecución o usa otro puerto distinto de 5432. |
| `relation "paciente" does not exist` | No se ejecutó `creacionBD.sql` sobre la base `Consultorio`. |
| `release version 22 not supported` / `invalid target release` | Su JDK es anterior a la versión indicada en el `pom.xml`; use un JDK 17 o superior y ajuste `maven.compiler.source/target` en el `pom.xml` a su versión. |
| Caracteres como `Á` o `ñ` se ven mal en la consola | Ejecute `psql` con `PGCLIENTENCODING=UTF8` y guarde los scripts en UTF-8. |
