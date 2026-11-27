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
        int num_partida = 0;
        ExecutorService pool = Executors.newCachedThreadPool();
        try (ServerSocket server = new ServerSocket(6666))
        {
            while(true)
            {
                num_partida++;
                Partida p = new Partida(num_partida);

                Socket s1 = server.accept();
                pool.execute(new AtenderPeticion(s1, p, "J1"));
                Socket s2 = server.accept();
                pool.execute(new AtenderPeticion(s2, p, "J2"));
                Socket s3 = server.accept();
                pool.execute(new AtenderPeticion(s3, p, "J3"));
                Socket s4 = server.accept();
                pool.execute(new AtenderPeticion(s4, p, "J4"));
            }
        }
        catch(IOException e){
            e.printStackTrace();
        }
        finally
        {
            pool.shutdown();
        }

    }
}
