package src;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.*;

public class Partida {
    public int id;
    private List<List<Integer>> manos;
    private int nivel;
    private int vidas;
    private List<Integer> baraja;
    private List<Jugador> jugadores;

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
    }

    public void aniadirJugador(Jugador j) throws IOException {
        this.jugadores.add(j);
        if(this.jugadores.size()==4){
            for(Jugador jug: this.jugadores){
                jug.getOut().writeBytes("COMIENZA LA PARTIDA \n");
                jug.getOut().flush();
            }
            this.comenzarPartida();
        }
    }

    public void comenzarPartida() throws IOException {
        this.nivel = 1;
        this.jugarNivel();
    }

    public void jugarNivel() throws IOException {
        this.vidas = 3;
        Collections.shuffle(this.baraja);
        int j = 0;
        for(int i = 0; i < 4; i++){
            for(int x = 0; x < this.nivel; x++) {
                this.manos.get(i).add(this.baraja.get(j));
                j++;
            }
            Collections.sort(this.manos.get(i));
        }
        for(Jugador jug: this.jugadores){
            jug.getOut().writeBytes("NIVEL " + this.nivel + " VIDAS " + this.vidas+ "\n");
            jug.getOut().flush();
            jug.getOut().writeBytes("MANO " + this.manos.get(Integer.valueOf(jug.getId().split("")[1])-1).toString() + "\n");
            jug.getOut().flush();
        }

    }


}
