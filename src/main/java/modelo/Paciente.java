package modelo;

import java.time.LocalDate;

public class Paciente {
    private int numHistoria;
    private String carnet;
    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private LocalDate fechaNacimiento;
    private String sexo; // "M" o "F"
    private String direccion;
    private String manzana;
    private String grupoDispensarial;
    private LocalDate fechaUltimaConsulta;
    private boolean activo;
    private String motivoBaja;
    private LocalDate fechaBaja;
    private int numConsultorio;

    public Paciente() {
        this.activo = true;
    }

    public Paciente(int numHistoria, String carnet, String nombre, String primerApellido, String segundoApellido,
                    LocalDate fechaNacimiento, String sexo, String direccion, String manzana,
                    String grupoDispensarial, LocalDate fechaUltimaConsulta, int numConsultorio) {
        this.numHistoria = numHistoria;
        this.carnet = carnet;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.direccion = direccion;
        this.manzana = manzana;
        this.grupoDispensarial = grupoDispensarial;
        this.fechaUltimaConsulta = fechaUltimaConsulta;
        this.numConsultorio = numConsultorio;
        this.activo = true;
    }

    public String getNombreCompleto() {
        String segundo = (segundoApellido != null) ? segundoApellido : "";
        return (primerApellido + " " + segundo + ", " + nombre).trim();
    }

    /**
     * Devuelve una copia independiente del paciente.
     * Útil para guardar el estado anterior y poder deshacer una modificación.
     */
    public Paciente copiar() {
        Paciente copia = new Paciente();
        copia.numHistoria = this.numHistoria;
        copia.carnet = this.carnet;
        copia.nombre = this.nombre;
        copia.primerApellido = this.primerApellido;
        copia.segundoApellido = this.segundoApellido;
        copia.fechaNacimiento = this.fechaNacimiento;
        copia.sexo = this.sexo;
        copia.direccion = this.direccion;
        copia.manzana = this.manzana;
        copia.grupoDispensarial = this.grupoDispensarial;
        copia.fechaUltimaConsulta = this.fechaUltimaConsulta;
        copia.activo = this.activo;
        copia.motivoBaja = this.motivoBaja;
        copia.fechaBaja = this.fechaBaja;
        copia.numConsultorio = this.numConsultorio;
        return copia;
    }

    // --- Getters y Setters ---

    public int getNumHistoria() { return numHistoria; }
    public void setNumHistoria(int numHistoria) { this.numHistoria = numHistoria; }

    public String getCarnet() { return carnet; }
    public void setCarnet(String carnet) { this.carnet = carnet; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPrimerApellido() { return primerApellido; }
    public void setPrimerApellido(String primerApellido) { this.primerApellido = primerApellido; }

    public String getSegundoApellido() { return segundoApellido; }
    public void setSegundoApellido(String segundoApellido) { this.segundoApellido = segundoApellido; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getManzana() { return manzana; }
    public void setManzana(String manzana) { this.manzana = manzana; }

    public String getGrupoDispensarial() { return grupoDispensarial; }
    public void setGrupoDispensarial(String grupoDispensarial) { this.grupoDispensarial = grupoDispensarial; }

    public LocalDate getFechaUltimaConsulta() { return fechaUltimaConsulta; }
    public void setFechaUltimaConsulta(LocalDate fechaUltimaConsulta) { this.fechaUltimaConsulta = fechaUltimaConsulta; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getMotivoBaja() { return motivoBaja; }
    public void setMotivoBaja(String motivoBaja) { this.motivoBaja = motivoBaja; }

    public LocalDate getFechaBaja() { return fechaBaja; }
    public void setFechaBaja(LocalDate fechaBaja) { this.fechaBaja = fechaBaja; }

    public int getNumConsultorio() { return numConsultorio; }
    public void setNumConsultorio(int numConsultorio) { this.numConsultorio = numConsultorio; }
}