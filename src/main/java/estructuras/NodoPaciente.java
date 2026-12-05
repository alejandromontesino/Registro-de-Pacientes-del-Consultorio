package estructuras;

import modelo.Paciente;

public class NodoPaciente {

    Paciente info;
    NodoPaciente next;

    public NodoPaciente(Paciente info){
        this.info = info;
        this.next = null;
    }

    public Paciente getInfo() {
        return info;
    }

    public void setInfo(Paciente info) {
        this.info = info;
    }

    public NodoPaciente getNext() {
        return next;
    }

    public void setNext(NodoPaciente next) {
        this.next = next;
    }
}
