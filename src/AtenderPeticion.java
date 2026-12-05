//IRENE SOBRON TROYA
package src;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class AtenderPeticion implements Runnable {
    private final Socket socket;
    private final Partida partida;
    private final String id_jugador;
    private Jugador jugador;

    public AtenderPeticion(Socket socket, Partida partida, String id_jugador) {
        this.socket = socket;
        this.partida = partida;
        this.id_jugador = id_jugador;
    }

    // Atiende a un cliente: saluda, recibe su nombre y procesa las cartas que juega.
    public void run() {
        try (DataInputStream in = new DataInputStream(this.socket.getInputStream());
             DataOutputStream out = new DataOutputStream(this.socket.getOutputStream())) {
            out.writeBytes("Bienvenido a THE MIND\n");
            out.writeBytes("Jugadores conectados : " + this.id_jugador.split("")[1] + "/4\n");
            out.flush();

            String nombre = in.readLine();

            this.jugador = new Jugador(this.id_jugador, nombre, out);
            this.partida.aniadirJugador(jugador);

            String linea = in.readLine();
            while (linea != null && !linea.equals("DESCONECTAR")) {
                this.partida.jugarCarta(jugador, Integer.parseInt(linea));
                linea = in.readLine();
            }
        } catch (IOException e) {
            System.out.println("Conexion perdida con " + this.id_jugador);
        } finally {
            try {
                this.socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            this.partida.clienteCaido(this.jugador);
        }

    }
}
