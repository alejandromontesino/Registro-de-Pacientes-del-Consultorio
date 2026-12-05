package modelo;

public class Consultorio {
    private int numConsultorio;
    private String policlinico;
    private String medicoResponsable;
    private String enfermeraResponsable;

    public Consultorio() {
    }

    public Consultorio(int numConsultorio, String policlinico, String medicoResponsable, String enfermeraResponsable) {
        this.numConsultorio = numConsultorio;
        this.policlinico = policlinico;
        this.medicoResponsable = medicoResponsable;
        this.enfermeraResponsable = enfermeraResponsable;
    }

    // Getters y Setters
    public int getNumConsultorio() { return numConsultorio; }
    public void setNumConsultorio(int numConsultorio) { this.numConsultorio = numConsultorio; }

    public String getPoliclinico() { return policlinico; }
    public void setPoliclinico(String policlinico) { this.policlinico = policlinico; }

    public String getMedicoResponsable() { return medicoResponsable; }
    public void setMedicoResponsable(String medicoResponsable) { this.medicoResponsable = medicoResponsable; }

    public String getEnfermeraResponsable() { return enfermeraResponsable; }
    public void setEnfermeraResponsable(String enfermeraResponsable) { this.enfermeraResponsable = enfermeraResponsable; }

    @Override
    public String toString() {
        return "Consultorio " + numConsultorio + " - " + policlinico;
    }
}