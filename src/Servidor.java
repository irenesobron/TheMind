//IRENE SOBRON TROYA
package src;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servidor {
    // Acepta clientes y los agrupa de 4 en 4 en partidas, cada uno en su hilo
    public static void main(String [] args){
        int num_partida = 0;
        ExecutorService pool = Executors.newCachedThreadPool();
        try (ServerSocket server = new ServerSocket(6666))
        {
            while(true)
            {
                num_partida++;
                Partida p = new Partida(num_partida, new Date(System.currentTimeMillis()));
                int asignados = 0;

                while(asignados < 4)
                {
                    Socket s = server.accept();
                    if (p.getTerminada()) {
                        num_partida++;
                        p = new Partida(num_partida, new Date(System.currentTimeMillis()));
                        asignados = 0;
                    }

                    asignados++;
                    pool.execute(new AtenderPeticion(s, p, "J"+asignados));
                }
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
