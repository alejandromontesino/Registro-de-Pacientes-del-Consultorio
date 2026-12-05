package estructuras;

public class Nodo<T> {
    T info;
    String infoAccion;
    Nodo<T> next;

    public Nodo(T info, String infoAccion){
        this.infoAccion = infoAccion;
        this.info = info;
        this.next = null;
    }

    public String getInfoAccion() {
        return infoAccion;
    }

    public void setInfoAccion(String infoAccion) {
        this.infoAccion = infoAccion;
    }

    public T getInfo() {
        return info;
    }

    public void setInfo(T info) {
        this.info = info;
    }

    public Nodo<T> getNext() {
        return next;
    }

    public void setNext(Nodo<T> next) {
        this.next = next;
    }
}
