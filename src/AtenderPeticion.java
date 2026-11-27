package src;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class AtenderPeticion implements Runnable {
    private Socket socket;

    public AtenderPeticion(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try(DataInputStream in = new DataInputStream(this.socket.getInputStream());
            DataOutputStream out = new DataOutputStream(this.socket.getOutputStream()))
        {
            out.writeBytes("HOLA\n");
            in.readLine();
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
