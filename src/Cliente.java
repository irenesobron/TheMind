package src;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
    public static void main(String [] args){

        try(Socket socket = new Socket("localhost", 6666);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());)
        {
            Scanner sc = new Scanner(System.in);

            //Bienvenida al juego
            System.out.println(in.readLine());
            System.out.println(in.readLine());

            //Enviar el nombre del jugador
            System.out.print("Introduce tu nombre: ");

            out.writeBytes(sc.nextLine() + "\n");
            out.flush();

            //Bucle de partida
                //Leer todo lo que envia el servidor
            Thread leer = new Thread(){
                public void run(){
                    try {
                        String linea = in.readLine();
                        while (linea != null && !linea.equals("FIN"))
                        {
                            System.out.println(linea);
                            linea = in.readLine();
                        }
                    }
                    catch(IOException e){
                        e.printStackTrace();
                    }
                }
            };
            leer.setDaemon(true); // Para que cuando termine el main termine este
            leer.start();

                //Escribir lo que hay en el teclado
            while(sc.hasNextLine()){
                out.writeBytes(sc.nextLine() + "\n");
                out.flush();
            }

        }
        catch(IOException e)
        {
            e.printStackTrace();
        }


    }
}
