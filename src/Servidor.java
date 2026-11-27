package src;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servidor {
    public static void main(String [] args){
        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket server = new ServerSocket(6666))
        {
            while(true)
            {
                Socket s1 = server.accept();

                DataOutputStream out = new DataOutputStream(s1.getOutputStream());
                out.writeBytes("HOLA\n");


            }
        }
        catch(IOException e){
            e.printStackTrace();
            pool.shutdown();
        }

    }
}
