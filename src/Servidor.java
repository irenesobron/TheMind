package src;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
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
                Socket s2 = server.accept();
                Socket s3 = server.accept();
                Socket s4 = server.accept();

                pool.execute(new AtenderPeticion(s1));
                pool.execute(new AtenderPeticion(s2));
                pool.execute(new AtenderPeticion(s3));
                pool.execute(new AtenderPeticion(s4));
            }
        }
        catch(IOException e){
            e.printStackTrace();
            pool.shutdown();
        }

    }
}
