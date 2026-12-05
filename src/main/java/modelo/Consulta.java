package modelo;

import java.time.LocalDate;

public class Consulta {
    private int numero;
    private int numHistoria;
    private LocalDate fecha;
    private String tipo;
    private String motivo;
    private String observaciones;

    public Consulta() {
    }

    public Consulta(int numero, int numHistoria, LocalDate fecha, String tipo, String motivo, String observaciones) {
        this.numero = numero;
        this.numHistoria = numHistoria;
        this.fecha = fecha;
        this.tipo = tipo;
        this.motivo = motivo;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public int getNumHistoria() { return numHistoria; }
    public void setNumHistoria(int numHistoria) { this.numHistoria = numHistoria; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}