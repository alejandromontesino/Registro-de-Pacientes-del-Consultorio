package gestorServicios;

import modelo.Paciente;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Accion {
    public enum Tipo { INSERTAR, MODIFICAR, ELIMINAR }

    private Tipo tipo;
    private Paciente paciente;
    private LocalDateTime fechaHora;

    public Accion(Tipo tipo, Paciente paciente) {
        this.tipo = tipo;
        this.paciente = paciente;
        this.fechaHora = LocalDateTime.now();
    }

    public Tipo getTipo() { return tipo; }
    public Paciente getPaciente() { return paciente; }

    public String getFechaHoraFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return fechaHora.format(formatter);
    }

    @Override
    public String toString() {
        return tipo + " - Paciente: " + paciente.getNombreCompleto() +
                " (Carnet: " + paciente.getCarnet() + ") | " + getFechaHoraFormateada();
    }
}