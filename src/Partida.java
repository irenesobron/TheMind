//IRENE SOBRON TROYA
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
    private String resultado;
    private Date fecha_inicio;
    private Date fecha_fin;

    // Prepara la baraja, las 4 manos y la lista de jugadores
    public Partida(int id, Date fecha_inicio) {
        this.id = id;
        this.fecha_inicio = fecha_inicio;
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

    // Getters: id, nivel, vidas, resultado, jugadores y fechas.
    public int getId(){
        return this.id;
    }

    public int getNivel(){
        return this.nivel;
    }

    public int getVidas(){
        return this.vidas;
    }

    public String getResultado(){
        return this.resultado;
    }

    public List<Jugador> getJugadores(){
        return this.jugadores;
    }

    public Date getFecha_inicio(){
        return this.fecha_inicio;
    }

    public Date getFecha_fin(){
        return this.fecha_fin;
    }

    // Añade un jugador y empieza la partida al llegar a 4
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

    // Inicia en nivel 1 con 3 vidas
    public void comenzarPartida() throws IOException {
        this.nivel = 1;
        this.vidas = 3;
        this.jugarNivel();
    }
    // Baraja, reparte las cartas del nivel y las envía a cada jugador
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

    // Envía un mensaje a un solo jugador
    private void enviar(String msg, Jugador j) {
        try {
            j.getOut().writeBytes(msg + "\n");
            j.getOut().flush();
        }
        catch(IOException e){
            e.printStackTrace();
        }
    }

    // Envía un mensaje a todos los jugadores
    private void enviar_a_todos(String msg){
        for(Jugador j: this.jugadores){
            enviar(msg, j);
        }
    }

    // Procesa una carta jugada, pasa de nivel o termina la partida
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
                    this.fecha_fin = new Date(System.currentTimeMillis());
                    this.terminada = true;
                    this.resultado = "GAMEOVER";

                    enviar_a_todos("GAMEOVER");
                    enviar_a_todos("FIN");
                    HistorialXML.guardarPartida(this);
                }
                else{
                    jugarNivel();
                }
            }
            else if(manosVacias()){
                this.nivel ++;
                if (this.nivel == 11) {
                    this.nivel --;
                    this.fecha_fin = new Date(System.currentTimeMillis());
                    this.terminada = true;
                    this.resultado = "VICTORIA";
                    enviar_a_todos("VICTORIA");
                    enviar_a_todos("FIN");
                    HistorialXML.guardarPartida(this);
                }
                else{
                    this.vidas = 3;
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

    // Termina la partida cuando un cliente se desconecta
    public synchronized void clienteCaido(Jugador j) {
        if(!this.terminada) {
            this.jugadores.remove(j);
            if(j!= null){enviar_a_todos(j.getNombre() + " ha abandonado la partida");}
            enviar_a_todos("FIN");
            this.terminada = true;
        }
    }

    public boolean getTerminada(){
        return this.terminada;
    }
}
