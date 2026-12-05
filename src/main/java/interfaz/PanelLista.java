package interfaz;

import estructuras.ListaPaciente;
import estructuras.NodoPaciente;
import gestorServicios.Controlador;
import modelo.Paciente;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PanelLista extends JPanel {

    private Controlador controlador;
    private NodoPaciente nodoAnterior;
    private NodoPaciente nodoNuevo;
    private NodoPaciente nodoSiguiente;

    public PanelLista(Controlador controlador) {
        this.controlador = controlador;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder("Lista enlazada de pacientes"));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ListaPaciente lista = controlador.getLista();
        NodoPaciente actual = lista.getHead();

        if (actual == null) {
            g2.setColor(Color.GRAY);
            g2.drawString("La lista está vacía", 20, 30);
            return;
        }

        int anchoNodo = 180;
        int altoNodo = 80;
        int espacio = 50;
        int x = 20;
        int y = 30;

        NodoPaciente anteriorDibujado = null;

        while (actual != null) {
            if (x + anchoNodo > getWidth() - 20) {
                x = 20;
                y += altoNodo + 50;
            }

            Paciente p = actual.getInfo();

            // Borde: rojo si vencido, negro si no
            if (esVencido(p)) {
                g2.setColor(Color.RED);
                g2.setStroke(new BasicStroke(3));
            } else {
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1));
            }
            g2.drawRect(x, y, anchoNodo, altoNodo);

            // Fondo resaltado según rol
            if (actual == nodoNuevo) {
                g2.setColor(new Color(255, 255, 0, 120));
                g2.fillRect(x, y, anchoNodo, altoNodo);
            } else if (actual == nodoAnterior || actual == nodoSiguiente) {
                g2.setColor(new Color(0, 200, 0, 80));
                g2.fillRect(x, y, anchoNodo, altoNodo);
            }

            g2.setColor(Color.BLACK);
            g2.drawString(p.getPrimerApellido() + " " +
                            (p.getSegundoApellido() != null ? p.getSegundoApellido() : ""),
                    x + 8, y + 20);
            g2.drawString(p.getNombre(), x + 8, y + 38);
            g2.drawString("Grupo: " + p.getGrupoDispensarial(), x + 8, y + 56);
            g2.drawString("Historia: " + p.getNumHistoria(), x + 8, y + 72);

            // Marca entre anterior y nuevo
            if (anteriorDibujado == nodoAnterior && actual == nodoNuevo) {
                g2.setColor(Color.GREEN);
                g2.setStroke(new BasicStroke(4));
                g2.drawLine(x - 10, y - 5, x - 10, y + altoNodo + 5);
            }
            // Marca entre nuevo y siguiente
            if (actual == nodoNuevo) {
                g2.setColor(Color.GREEN);
                g2.setStroke(new BasicStroke(4));
                int xSig = x + anchoNodo + 10;
                g2.drawLine(xSig, y - 5, xSig, y + altoNodo + 5);
            }

            // Flecha al siguiente (si no salta de fila)
            if (actual.getNext() != null && x + anchoNodo + espacio < getWidth() - 20) {
                int xFlecha = x + anchoNodo;
                int yFlecha = y + altoNodo / 2;
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1));
                g2.drawLine(xFlecha, yFlecha, xFlecha + espacio - 5, yFlecha);
                g2.drawLine(xFlecha + espacio - 5, yFlecha, xFlecha + espacio - 15, yFlecha - 5);
                g2.drawLine(xFlecha + espacio - 5, yFlecha, xFlecha + espacio - 15, yFlecha + 5);
            }

            anteriorDibujado = actual;
            x += anchoNodo + espacio;
            actual = actual.getNext();
        }
    }

    /**
     * Usa la regla centralizada en el Controlador (error #3 corregido).
     * Si no hay fecha de última consulta, no se considera vencido.
     */
    private boolean esVencido(Paciente p) {
        if (p.getFechaUltimaConsulta() == null) return false;
        long dias = ChronoUnit.DAYS.between(p.getFechaUltimaConsulta(), LocalDate.now());
        return dias > controlador.frecuenciaGrupo(p.getGrupoDispensarial());
    }

    /** Resalta el nodo insertado y sus vecinos durante 3 segundos. */
    public void resaltar(NodoPaciente anterior, NodoPaciente nuevo, NodoPaciente siguiente) {
        this.nodoAnterior = anterior;
        this.nodoNuevo = nuevo;
        this.nodoSiguiente = siguiente;
        repaint();
        new Timer(3000, e -> {
            nodoAnterior = null;
            nodoNuevo = null;
            nodoSiguiente = null;
            repaint();
        }).start();
    }
}