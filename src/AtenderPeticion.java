package src;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class AtenderPeticion implements Runnable {
    private Socket socket;
    private Partida partida;
    private String id;

    public AtenderPeticion(Socket socket, Partida partida, String id) {
        this.socket = socket;
        this.partida = partida;
        this.id = id;
    }

    public void run() {
        try(DataInputStream in = new DataInputStream(this.socket.getInputStream());
            DataOutputStream out = new DataOutputStream(this.socket.getOutputStream()))
        {
            out.writeBytes("Bienvenido a THE MIND\n");
            out.writeBytes("Jugadores conectados : " + this.id.split("")[1] + "/4\n");
            out.flush();


        }
        catch(IOException e){
            e.printStackTrace();
        }
        finally
        {
         try{
             this.socket.close();
         }
         catch(IOException e){
             e.printStackTrace();
         }
        }
    }
}
