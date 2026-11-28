package src;

import java.io.IOException;
import java.util.*;

public class Partida {
    public int id;
    private List<List<Integer>> manos;
    private int nivel;
    private int vidas;
    private List<Integer> baraja;
    private List<Jugador> jugadores;
    private boolean terminada;

    public Partida(int id){
        this.id=id;
        this.baraja = new ArrayList<>();
        for(int i = 1; i<=100; i++)
        {
            this.baraja.add(i);
        }
        manos = new ArrayList<>();
        for(int i = 0; i< 4; i++)
        {
            this.manos.add(new ArrayList<>());
        }
        this.jugadores = new ArrayList<>();
        this.terminada = false;
    }

    public synchronized void aniadirJugador(Jugador j) throws IOException {
        this.jugadores.add(j);
        if(this.jugadores.size()==4){
            enviar_a_todos("COMIENZA LA PARTIDA");
            this.comenzarPartida();
        }
    }

    public void comenzarPartida() throws IOException {
        this.nivel = 2;
        this.jugarNivel();
    }

    public void jugarNivel() throws IOException {
        this.vidas = 3;
        Collections.shuffle(this.baraja);
        int j = 0;
        for (int i = 0; i < 4; i++) {
            for (int x = 0; x < this.nivel; x++) {
                this.manos.get(i).add(this.baraja.get(j));
                j++;
            }
            Collections.sort(this.manos.get(i));
        }
        enviar_a_todos("NIVEL " + this.nivel + " VIDAS " + this.vidas);
        for (Jugador jug : this.jugadores) {
            enviar("MANO " + this.manos.get(Integer.valueOf(jug.getId().split("")[1]) - 1).toString(), jug);
        }
    }

    private void enviar(String msg, Jugador j) throws IOException {
        j.getOut().writeBytes(msg + "\n");
        j.getOut().flush();
    }

    private void enviar_a_todos(String msg) throws IOException{
        for(Jugador j: this.jugadores){
            enviar(msg, j);
        }
    }

    //Es necesario que el jugador contenga esa carta. Esto se comprueba en el cliente y asi nos evitamos llamadas con el servidor
    public synchronized void JugarCarta(Jugador j, int carta) throws IOException {
        if(! this.terminada)
        {
            int i = 0;
            for(int c: this.manos.get(Integer.parseInt(j.getId().split("")[1]) -1))
            {
                if(c == carta){
                    this.manos.get(Integer.parseInt(j.getId().split("")[1]) -1).remove(i);
                    break;
                }
                i++;
            }
            enviar_a_todos("JUGADA " + j.getNombre() + " " + carta);

        }
    }

}
