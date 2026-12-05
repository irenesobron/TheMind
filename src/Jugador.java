//IRENE SOBRON TROYA

package src;

import java.io.DataOutputStream;

public class Jugador {
    private String id;
    private String nombre;
    private DataOutputStream out;

    // Guarda el id, el nombre y el flujo de salida del jugador
    public Jugador(String id, String nombre, DataOutputStream out) {
        this.id = id;
        this.nombre = nombre;
        this.out = out;
    }

    // Devuelve el DataOutputStream del jugador
    public DataOutputStream getOut() {
        return this.out;
    }

    // Devuelve el id del jugador (J1..J4)
    public String getId() {
        return this.id;
    }

    // Devuelve el nombre del jugador
    public String getNombre() {
        return this.nombre;
    }
}
