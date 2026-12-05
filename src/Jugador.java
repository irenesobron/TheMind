//IRENE SOBRON TROYA

package src;

import java.io.DataOutputStream;

public class Jugador {
    private String id;
    private String nombre;
    private DataOutputStream out;

    public Jugador(String id, String nombre, DataOutputStream out) {
        this.id = id;
        this.nombre = nombre;
        this.out = out;
    }

    public DataOutputStream getOut() {
        return this.out;
    }

    public String getId() {
        return this.id;
    }

    public String getNombre() {
        return this.nombre;
    }
}
