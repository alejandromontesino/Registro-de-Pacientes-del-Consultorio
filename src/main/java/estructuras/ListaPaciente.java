package estructuras;

import modelo.Paciente;

import java.text.Collator;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class ListaPaciente {
    NodoPaciente head;

    public ListaPaciente() {
        this.head = null;
    }

    public NodoPaciente getHead() {
        return head;
    }

    public void setHead(NodoPaciente head) {
        this.head = head;
    }

    public boolean esVacia() {
        return head == null;
    }

    /**
     * Inserta ordenado por apellidos y nombre.
     * Devuelve el nodo insertado (para poder señalarlo en la vista).
     */
    public NodoPaciente addPaciente(Paciente paciente) {
        if (buscarCarnet(paciente.getCarnet()) != null) {
            throw new IllegalArgumentException("Ya existe un paciente con ese carné");
        }
        if (buscarHistoria(paciente.getNumHistoria()) != null) {
            throw new IllegalArgumentException("Ya existe un paciente con ese número de historia");
        }

        NodoPaciente nuevo = new NodoPaciente(paciente);

        if (head == null || comparar(paciente, head.getInfo()) < 0) {
            nuevo.setNext(head);
            setHead(nuevo);
            return nuevo;
        }

        NodoPaciente temp = head;
        while (temp.getNext() != null && comparar(temp.getNext().getInfo(), paciente) < 0) {
            temp = temp.getNext();
        }
        nuevo.setNext(temp.getNext());
        temp.setNext(nuevo);
        return nuevo;
    }

    public boolean eliminar(int numHistoria) {
        if (head == null) {
            return false;
        }
        if (head.getInfo().getNumHistoria() == numHistoria) {
            head = head.getNext();
            return true;
        }
        NodoPaciente temp = head;
        while (temp.getNext() != null && temp.getNext().getInfo().getNumHistoria() != numHistoria) {
            temp = temp.getNext();
        }
        if (temp.getNext() == null) {
            return false;
        }
        temp.setNext(temp.getNext().getNext());
        return true;
    }

    public void modificarPaciente(Paciente pacienteModificado) {
        if (eliminar(pacienteModificado.getNumHistoria())) {
            addPaciente(pacienteModificado);
        } else {
            throw new IllegalArgumentException("No se pudo modificar: número de historia inexistente");
        }
    }

    public Paciente buscarCarnet(String carnet) {
        NodoPaciente temp = head;
        while (temp != null) {
            if (temp.getInfo().getCarnet().equalsIgnoreCase(carnet)) {
                return temp.getInfo();
            }
            temp = temp.getNext();
        }
        return null;
    }

    public Paciente buscarHistoria(int numHistoria) {
        NodoPaciente temp = head;
        while (temp != null) {
            if (temp.getInfo().getNumHistoria() == numHistoria) {
                return temp.getInfo();
            }
            temp = temp.getNext();
        }
        return null;
    }

    private int comparar(Paciente a, Paciente b) {
        Collator collator = Collator.getInstance(new Locale("es", "ES"));
        return collator.compare(a.getNombreCompleto(), b.getNombreCompleto());
    }

    public int[] conteoGrupo() {
        int[] contadores = new int[4];
        String[] grupos = {"I", "II", "III", "IV"};
        NodoPaciente temp = head;
        while (temp != null) {
            String grupoNodo = temp.getInfo().getGrupoDispensarial();
            for (int i = 0; i < grupos.length; i++) {
                if (grupos[i].equals(grupoNodo)) {
                    contadores[i]++;
                    break;
                }
            }
            temp = temp.getNext();
        }
        return contadores;
    }

    /** Devuelve las manzanas distintas encontradas en la lista. */
    public String[] manzanasDistintas() {
        int total = conteo();
        String[] temp = new String[total];
        int n = 0;
        NodoPaciente actual = head;
        while (actual != null) {
            String m = actual.getInfo().getManzana();
            boolean existe = false;
            for (int i = 0; i < n; i++) {
                if (temp[i].equalsIgnoreCase(m)) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                temp[n++] = m;
            }
            actual = actual.getNext();
        }
        String[] resultado = new String[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = temp[i];
        }
        return resultado;
    }

    /** Devuelve el conteo de pacientes por cada manzana indicada (arreglos paralelos). */
    public int[] conteoPorManzana(String[] manzanas) {
        int[] conteos = new int[manzanas.length];
        NodoPaciente actual = head;
        while (actual != null) {
            String m = actual.getInfo().getManzana();
            for (int i = 0; i < manzanas.length; i++) {
                if (manzanas[i].equalsIgnoreCase(m)) {
                    conteos[i]++;
                    break;
                }
            }
            actual = actual.getNext();
        }
        return conteos;
    }

    public Paciente[] busquedaManzanas(String manzana) {
        int cantidad = 0;
        NodoPaciente temp = head;
        while (temp != null) {
            if (temp.getInfo().getManzana().equalsIgnoreCase(manzana)) {
                cantidad++;
            }
            temp = temp.getNext();
        }

        Paciente[] pacientes = new Paciente[cantidad];
        temp = head;
        int indice = 0;
        while (temp != null) {
            if (temp.getInfo().getManzana().equalsIgnoreCase(manzana)) {
                pacientes[indice++] = temp.getInfo();
            }
            temp = temp.getNext();
        }
        return pacientes;
    }

    public int conteo() {
        int contador = 0;
        NodoPaciente temp = head;
        while (temp != null) {
            contador++;
            temp = temp.getNext();
        }
        return contador;
    }

    private int frecuencia(String grupo) {
        if (grupo == null) {
            return 0;
        }
        return switch (grupo) {
            case "I" -> 365;
            case "II" -> 182;
            case "III" -> 121;
            case "IV" -> 182;
            default -> 0;
        };
    }

    public Paciente[] obtenerVencidos(LocalDate fechaReferencia) {
        int cantidad = 0;
        NodoPaciente temp = head;
        while (temp != null) {
            Paciente p = temp.getInfo();
            if (p.getFechaUltimaConsulta() != null) {
                long dias = ChronoUnit.DAYS.between(p.getFechaUltimaConsulta(), fechaReferencia);
                if (dias > frecuencia(p.getGrupoDispensarial())) {
                    cantidad++;
                }
            }
            temp = temp.getNext();
        }

        Paciente[] vencidos = new Paciente[cantidad];
        temp = head;
        int indice = 0;
        while (temp != null) {
            Paciente p = temp.getInfo();
            if (p.getFechaUltimaConsulta() != null) {
                long dias = ChronoUnit.DAYS.between(p.getFechaUltimaConsulta(), fechaReferencia);
                if (dias > frecuencia(p.getGrupoDispensarial())) {
                    vencidos[indice++] = p;
                }
            }
            temp = temp.getNext();
        }
        return vencidos;
    }
}