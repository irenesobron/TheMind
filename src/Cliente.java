//IRENE SOBRON TROYA
package src;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Cliente {
    // Conecta con el servidor, lanza el hilo lector y envía por teclado las cartas jugadas.
    public static void main(String [] args){
        try(Socket socket = new Socket("localhost", 6666);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());)
        {
            Scanner sc = new Scanner(System.in);
            List<String> mano = new ArrayList<>();

            //Bienvenida al juego
            System.out.println(in.readLine());
            System.out.println(in.readLine());

            //Enviar el nombre del jugador
            System.out.print("Introduce tu nombre: ");

            out.writeBytes(sc.nextLine() + "\n");
            out.flush();

            //Bucle de partida
                //Leer lo que envia el servidor
            Thread leer = new Thread(){
                public void run(){
                    try {
                        String linea = in.readLine();
                        while (linea != null && !linea.equals("FIN"))
                        {
                            System.out.println(linea);
                            if(linea.split(" ")[0].equals("MANO")){
                                linea = linea.replace("[", "");
                                linea =  linea.replace("]", "");
                                linea =  linea.replace(",", "");
                                mano.clear();
                                for(int i = 1; i < linea.split(" ").length; i++){
                                    mano.add(linea.split(" ")[i]);
                                }
                            }
                            linea = in.readLine();
                        }
                        System.out.println(linea);
                        out.writeBytes("DESCONECTAR"+"\n");
                    }
                    catch(IOException e){
                        e.printStackTrace();

                    }
                    System.exit(0);
                }
            };
            leer.setDaemon(true); // Para que cuando termine el main termine este hilo
            leer.start();

                //Escribir lo que hay en el teclado
            while(sc.hasNextLine()){
                String linea = sc.nextLine();
                if (mano.contains(linea)) {
                    out.writeBytes(linea + "\n");
                    out.flush();
                } else {
                    System.out.println("No tiene esa carta en su mano");
                }
            }
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }
}
