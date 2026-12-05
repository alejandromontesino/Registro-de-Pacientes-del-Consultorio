package estructuras;

import modelo.Paciente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de la lista enlazada simple ordenada.
 * No requieren base de datos ni interfaz gráfica.
 */
class ListaPacienteTest {

    private ListaPaciente lista;

    @BeforeEach
    void setUp() {
        lista = new ListaPaciente();
    }

    // ============================================================
    // UTILIDAD: crear pacientes de prueba
    // ============================================================
    private Paciente paciente(int historia, String carnet, String nombre,
                              String primerApellido, String segundoApellido,
                              String grupo, String manzana,
                              LocalDate fechaUltimaConsulta) {
        Paciente p = new Paciente();
        p.setNumHistoria(historia);
        p.setCarnet(carnet);
        p.setNombre(nombre);
        p.setPrimerApellido(primerApellido);
        p.setSegundoApellido(segundoApellido);
        p.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        p.setSexo("M");
        p.setDireccion("Calle 1");
        p.setManzana(manzana);
        p.setGrupoDispensarial(grupo);
        p.setFechaUltimaConsulta(fechaUltimaConsulta);
        p.setNumConsultorio(1);
        p.setActivo(true);
        return p;
    }

    // ============================================================
    // CASO 1: LISTA VACÍA
    // ============================================================
    @Test
    @DisplayName("Lista vacía: esVacia, conteo, búsquedas y eliminación")
    void listaVacia() {
        assertTrue(lista.esVacia(), "La lista debe empezar vacía");
        assertEquals(0, lista.conteo(), "El conteo debe ser 0");
        assertNull(lista.getHead(), "La cabeza debe ser null");
        assertNull(lista.buscarCarnet("12345678901"), "Buscar en vacía devuelve null");
        assertNull(lista.buscarHistoria(1001), "Buscar historia en vacía devuelve null");
        assertFalse(lista.eliminar(1001), "Eliminar en vacía devuelve false");
    }

    // ============================================================
    // CASO 2: UN SOLO ELEMENTO
    // ============================================================
    @Test
    @DisplayName("Un solo elemento: insertar, buscar, eliminar y quedar vacía")
    void unSoloElemento() {
        Paciente p = paciente(1001, "85010112345", "Ana",
                "Álvarez", "Pérez", "I", "M1", LocalDate.now().minusDays(10));

        NodoPaciente nodo = lista.addPaciente(p);

        assertNotNull(nodo, "El nodo insertado no debe ser null");
        assertFalse(lista.esVacia(), "La lista no debe estar vacía");
        assertEquals(1, lista.conteo(), "Debe haber 1 paciente");
        assertSame(nodo, lista.getHead(), "El nodo insertado debe ser la cabeza");
        assertNull(nodo.getNext(), "El siguiente del único nodo debe ser null");

        assertSame(p, lista.buscarCarnet("85010112345"), "Buscar por carné encuentra al paciente");
        assertSame(p, lista.buscarHistoria(1001), "Buscar por historia encuentra al paciente");

        assertTrue(lista.eliminar(1001), "Eliminar el único elemento devuelve true");
        assertTrue(lista.esVacia(), "La lista queda vacía tras eliminar");
        assertEquals(0, lista.conteo(), "El conteo vuelve a 0");
    }

    // ============================================================
    // CASO 3: INSERCIÓN ORDENADA (cabeza, medio, final)
    // ============================================================
    @Test
    @DisplayName("Inserción ordenada: cabeza, medio y final")
    void insercionOrdenada() {
        // Insertamos en orden no alfabético para forzar los tres casos
        lista.addPaciente(paciente(1002, "90020223456", "Luis",
                "Díaz", "Hernández", "III", "M1", LocalDate.now().minusDays(140)));
        lista.addPaciente(paciente(1003, "95030334567", "Pedro",
                "Rodríguez", "Gil", "II", "M2", LocalDate.now().minusDays(50)));
        lista.addPaciente(paciente(1001, "85010112345", "Ana",
                "Álvarez", "Pérez", "I", "M1", LocalDate.now().minusDays(30)));
        lista.addPaciente(paciente(1004, "00040445678", "María",
                "Fernández", "Rosales", "II", "M2", LocalDate.now().minusDays(10)));

        // Orden esperado: Álvarez, Díaz, Fernández, Rodríguez
        NodoPaciente actual = lista.getHead();
        assertEquals("Álvarez", actual.getInfo().getPrimerApellido());
        actual = actual.getNext();
        assertEquals("Díaz", actual.getInfo().getPrimerApellido());
        actual = actual.getNext();
        assertEquals("Fernández", actual.getInfo().getPrimerApellido());
        actual = actual.getNext();
        assertEquals("Rodríguez", actual.getInfo().getPrimerApellido());
        assertNull(actual.getNext(), "El último nodo debe apuntar a null");
    }

    // ============================================================
    // CASO 4: EJEMPLO DEL ENUNCIADO (Fernández entre Díaz y Rodríguez)
    // ============================================================
    @Test
    @DisplayName("Ejemplo del enunciado: Fernández queda entre Díaz y Rodríguez")
    void ejemploEnunciado() {
        lista.addPaciente(paciente(1001, "85010112345", "Ana",
                "Álvarez", "Pérez", "I", "M1", LocalDate.now().minusDays(30)));
        lista.addPaciente(paciente(1002, "90020223456", "Luis",
                "Díaz", "Hernández", "III", "M1", LocalDate.now().minusDays(140)));
        lista.addPaciente(paciente(1003, "95030334567", "Pedro",
                "Rodríguez", "Gil", "II", "M2", LocalDate.now().minusDays(50)));

        NodoPaciente nuevo = lista.addPaciente(paciente(1004, "00040445678", "María",
                "Fernández", "Rosales", "II", "M2", LocalDate.now().minusDays(10)));

        // El nodo anterior debe ser Díaz y el siguiente Rodríguez
        NodoPaciente actual = lista.getHead();
        while (actual.getNext() != nuevo) {
            actual = actual.getNext();
        }
        assertEquals("Díaz", actual.getInfo().getPrimerApellido(),
                "El anterior a Fernández debe ser Díaz");
        assertEquals("Rodríguez", nuevo.getNext().getInfo().getPrimerApellido(),
                "El siguiente a Fernández debe ser Rodríguez");
    }

    // ============================================================
    // CASO 5: DUPLICADOS (carné e historia)
    // ============================================================
    @Test
    @DisplayName("Duplicados: carné e historia lanzan IllegalArgumentException")
    void duplicados() {
        Paciente p1 = paciente(1001, "85010112345", "Ana",
                "Álvarez", "Pérez", "I", "M1", LocalDate.now());
        lista.addPaciente(p1);

        // Mismo carné, distinta historia
        Paciente mismoCarnet = paciente(1002, "85010112345", "Otro",
                "Pérez", "Gómez", "I", "M1", LocalDate.now());
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> lista.addPaciente(mismoCarnet));
        assertTrue(ex1.getMessage().toLowerCase().contains("carné"));

        // Misma historia, distinto carné
        Paciente mismaHistoria = paciente(1001, "99999999999", "Otro",
                "Gómez", "Pérez", "I", "M1", LocalDate.now());
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> lista.addPaciente(mismaHistoria));
        assertTrue(ex2.getMessage().toLowerCase().contains("historia"));
    }

    // ============================================================
    // CASO 6: REUBICACIÓN AL MODIFICAR APELLIDOS
    // ============================================================
    @Test
    @DisplayName("Modificar apellidos reubica el nodo en la posición correcta")
    void reubicacionAlModificar() {
        lista.addPaciente(paciente(1001, "85010112345", "Ana",
                "Álvarez", "Pérez", "I", "M1", LocalDate.now()));
        lista.addPaciente(paciente(1002, "90020223456", "Luis",
                "Díaz", "Hernández", "III", "M1", LocalDate.now()));
        lista.addPaciente(paciente(1003, "95030334567", "Pedro",
                "Rodríguez", "Gil", "II", "M2", LocalDate.now()));

        // Cambiamos "Díaz" por "Zamora" → debe ir al final
        Paciente diaz = lista.buscarHistoria(1002);
        diaz.setPrimerApellido("Zamora");
        lista.modificarPaciente(diaz);

        NodoPaciente actual = lista.getHead();
        assertEquals("Álvarez", actual.getInfo().getPrimerApellido());
        actual = actual.getNext();
        assertEquals("Rodríguez", actual.getInfo().getPrimerApellido());
        actual = actual.getNext();
        assertEquals("Zamora", actual.getInfo().getPrimerApellido());
        assertNull(actual.getNext());
    }

    // ============================================================
    // CASO 7: OBTENER VENCIDOS (umbrales 365/182/121/182)
    // ============================================================
    @Test
    @DisplayName("Vencidos: respeta los umbrales por grupo dispensarial")
    void obtenerVencidos() {
        LocalDate hoy = LocalDate.of(2025, 6, 1);

        // Grupo I (365 días): 400 días → vencido
        lista.addPaciente(paciente(1001, "11111111111", "Uno",
                "Grupo", "Uno", "I", "M1", hoy.minusDays(400)));
        // Grupo II (182 días): 100 días → NO vencido
        lista.addPaciente(paciente(1002, "22222222222", "Dos",
                "Grupo", "Dos", "II", "M1", hoy.minusDays(100)));
        // Grupo III (121 días): 140 días → vencido (ejemplo del enunciado)
        lista.addPaciente(paciente(1003, "33333333333", "Tres",
                "Grupo", "Tres", "III", "M2", hoy.minusDays(140)));
        // Grupo IV (182 días): 200 días → vencido
        lista.addPaciente(paciente(1004, "44444444444", "Cuatro",
                "Grupo", "Cuatro", "IV", "M2", hoy.minusDays(200)));
        // Paciente sin consulta → no se considera vencido (criterio actual)
        lista.addPaciente(paciente(1005, "55555555555", "Cinco",
                "Grupo", "Cinco", "I", "M3", null));

        Paciente[] vencidos = lista.obtenerVencidos(hoy);

        assertEquals(3, vencidos.length, "Deben ser 3 vencidos");
        // Verificamos que estén los esperados
        boolean tieneGrupoI = false, tieneGrupoIII = false, tieneGrupoIV = false;
        for (Paciente p : vencidos) {
            switch (p.getNumHistoria()) {
                case 1001 -> tieneGrupoI = true;
                case 1003 -> tieneGrupoIII = true;
                case 1004 -> tieneGrupoIV = true;
            }
        }
        assertTrue(tieneGrupoI, "Grupo I con 400 días debe estar vencido");
        assertTrue(tieneGrupoIII, "Grupo III con 140 días debe estar vencido");
        assertTrue(tieneGrupoIV, "Grupo IV con 200 días debe estar vencido");
    }

    // ============================================================
    // CASO 8: CONTEO POR GRUPO
    // ============================================================
    @Test
    @DisplayName("Conteo por grupo dispensarial")
    void conteoPorGrupo() {
        lista.addPaciente(paciente(1001, "11111111111", "Uno", "A", "A", "I", "M1", null));
        lista.addPaciente(paciente(1002, "22222222222", "Dos", "B", "B", "I", "M1", null));
        lista.addPaciente(paciente(1003, "33333333333", "Tres", "C", "C", "III", "M2", null));
        lista.addPaciente(paciente(1004, "44444444444", "Cuatro", "D", "D", "IV", "M2", null));

        int[] conteos = lista.conteoGrupo();
        assertEquals(2, conteos[0], "Grupo I debe tener 2");
        assertEquals(0, conteos[1], "Grupo II debe tener 0");
        assertEquals(1, conteos[2], "Grupo III debe tener 1");
        assertEquals(1, conteos[3], "Grupo IV debe tener 1");
    }

    // ============================================================
    // CASO 9: MANZANAS DISTINTAS Y CONTEO POR MANZANA
    // ============================================================
    @Test
    @DisplayName("Manzanas distintas y conteo por manzana")
    void manzanas() {
        lista.addPaciente(paciente(1001, "11111111111", "Uno", "A", "A", "I", "M1", null));
        lista.addPaciente(paciente(1002, "22222222222", "Dos", "B", "B", "I", "M1", null));
        lista.addPaciente(paciente(1003, "33333333333", "Tres", "C", "C", "II", "M2", null));
        lista.addPaciente(paciente(1004, "44444444444", "Cuatro", "D", "D", "III", "M3", null));

        String[] manzanas = lista.manzanasDistintas();
        assertEquals(3, manzanas.length, "Deben ser 3 manzanas distintas");

        int[] conteos = lista.conteoPorManzana(manzanas);
        int total = 0;
        for (int c : conteos) total += c;
        assertEquals(4, total, "La suma de conteos debe ser 4");
    }

    // ============================================================
    // CASO 10: BÚSQUEDA POR MANZANA
    // ============================================================
    @Test
    @DisplayName("Búsqueda por manzana devuelve solo los de esa manzana")
    void busquedaManzana() {
        lista.addPaciente(paciente(1001, "11111111111", "Uno", "A", "A", "I", "M1", null));
        lista.addPaciente(paciente(1002, "22222222222", "Dos", "B", "B", "I", "M1", null));
        lista.addPaciente(paciente(1003, "33333333333", "Tres", "C", "C", "II", "M2", null));

        Paciente[] enM1 = lista.busquedaManzanas("M1");
        assertEquals(2, enM1.length, "M1 debe tener 2 pacientes");

        Paciente[] enM2 = lista.busquedaManzanas("M2");
        assertEquals(1, enM2.length, "M2 debe tener 1 paciente");

        Paciente[] enM9 = lista.busquedaManzanas("M9");
        assertEquals(0, enM9.length, "M9 no debe tener pacientes");
    }

    // ============================================================
    // CASO 11: ELIMINAR EN CABEZA, MEDIO Y COLA
    // ============================================================
    @Test
    @DisplayName("Eliminar en cabeza, medio y cola")
    void eliminarEnDistintasPosiciones() {
        lista.addPaciente(paciente(1001, "11111111111", "Uno", "A", "A", "I", "M1", null));
        lista.addPaciente(paciente(1002, "22222222222", "Dos", "B", "B", "I", "M1", null));
        lista.addPaciente(paciente(1003, "33333333333", "Tres", "C", "C", "I", "M1", null));

        // Eliminar cabeza
        assertTrue(lista.eliminar(1001));
        assertEquals("B", lista.getHead().getInfo().getPrimerApellido());

        // Eliminar cola
        assertTrue(lista.eliminar(1003));
        assertEquals("B", lista.getHead().getInfo().getPrimerApellido());
        assertNull(lista.getHead().getNext());

        // Eliminar único restante
        assertTrue(lista.eliminar(1002));
        assertTrue(lista.esVacia());

        // Eliminar inexistente
        assertFalse(lista.eliminar(9999));
    }
}