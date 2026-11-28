package src;

import java.io.IOException;
import java.util.*;

public class Partida {
    private int id;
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
        if(! terminada) {
            this.jugadores.add(j);
            if (this.jugadores.size() == 4) {
                enviar_a_todos("COMIENZA LA PARTIDA");
                this.comenzarPartida();
            }
        }
        else{
            enviar("FIN", j);
        }
    }

    public void comenzarPartida() throws IOException {
        this.nivel = 1;
        this.vidas = 3;
        this.jugarNivel();
    }

    public void jugarNivel() throws IOException {

        Collections.shuffle(this.baraja);
        int j = 0;
        for (int i = 0; i < 4; i++) {
            this.manos.get(i).clear();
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

    private void enviar(String msg, Jugador j) {
        try {
            j.getOut().writeBytes(msg + "\n");
            j.getOut().flush();
        }
        catch(IOException e){
            e.printStackTrace();
        }
    }

    private void enviar_a_todos(String msg){
        for(Jugador j: this.jugadores){
            enviar(msg, j);
        }
    }

    //Es necesario que el jugador contenga esa carta. Esto se comprueba en el cliente y asi nos evitamos llamadas con el servidor
    public synchronized void jugarCarta(Jugador j, int carta) throws IOException {
        boolean error = false;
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

            for(i = 0; i<4; i++ ){
                for(int c: this.manos.get(i))
                {
                    if(c < carta)
                    {
                        error = true;
                        break;
                    }
                }
            }

            if(error)
            {
                enviar_a_todos("ERROR_JUEGO");
                this.vidas -= 1;
                if(this.vidas == 0){
                    this.terminada = true;
                    enviar_a_todos("GAMEOVER");
                    enviar_a_todos("FIN");
                }
                else{
                    jugarNivel();
                }
            }
            else if(manosVacias()){
                this.vidas = 3;
                this.nivel ++;
                if (this.nivel == 11) {
                    this.terminada = true;
                    enviar_a_todos("VICTORIA");
                    enviar_a_todos("FIN");
                }
                else{
                    jugarNivel();
                }
            }
        }
    }

    private boolean manosVacias(){
        for(int i = 0; i < 4; i++){
            if(! this.manos.get(i).isEmpty()){
                return false;
            }
        }
        return true;
    }

    public synchronized void clienteCaido(Jugador j) {
        if(!this.terminada) {
            this.jugadores.remove(j);
            enviar_a_todos("FIN");
            this.terminada = true;
        }
    }

    public boolean getTerminada(){
        return this.terminada;
    }

}
