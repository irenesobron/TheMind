package src;

import java.util.*;

public class Partida {
    public int id;
    private List<List<Integer>> manos;
    private int nivel;
    private int vidas;
    private List<Integer> baraja = new List<>() {
    };

    public Partida(int id){
        this.id=id;
        for(int i = 0; i<=100; i++)
        {
            this.baraja.add(i);
        }
        Collections.shuffle(this.baraja);
    }

    public void comenzarPartida(){
        while(this.vidas != 0)
        {
            jugarNivel();
        }
    }

    public void jugarNivel(){
        Random random = new Random();

    }
}
