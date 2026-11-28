package src;

import java.io.DataOutputStream;
import java.util.*;

public class Partida {
    public int id;
    private List<List<Integer>> manos;
    private int nivel;
    private int vidas;
    private List<Integer> baraja;
    private List<Jugador> outs;

    public Partida(int id){
        this.id=id;
        this.baraja = new ArrayList<>();
        for(int i = 0; i<=100; i++)
        {
            this.baraja.add(i);
        }
        manos = new ArrayList<>();
        this.outs = new ArrayList<>();
    }

    public void comenzarPartida(){
        while(this.vidas != 0)
        {
            jugarNivel();
        }
    }

    public void jugarNivel(){
        Collections.shuffle(this.baraja);
        int j = 0;
        for(int i = 0; i < 4; i++){
            for(int x = 0; x < this.nivel; x++) {
                this.manos.get(i).add(this.baraja.get(j));
                j++;
            }
        }

    }
}
