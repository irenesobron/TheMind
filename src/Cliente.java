package src;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Cliente {
    public static void main(String [] args){

        try(Socket socket = new Socket("localhost", 6666);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            Writer w = new OutputStreamWriter(out);)
        {
            String linea   = in .readLine();
            System.out.println(linea + "\n");
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }


    }
}
