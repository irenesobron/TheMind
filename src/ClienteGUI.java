//IRENE SOBRON TROYA
package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;


public class ClienteGUI extends JFrame {
    private final JLabel lblEstado = new JLabel("Conectando...");
    private final JTextArea log = new JTextArea(15, 40);
    private final JPanel panelMano = new JPanel(new FlowLayout());

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private boolean desconectado = false;

    public ClienteGUI(String nombre) {
        super("The Mind - " + nombre);

        //Ventana
        log.setEditable(false);
        setLayout(new BorderLayout());
        add(lblEstado, BorderLayout.NORTH);
        add(new JScrollPane(log), BorderLayout.CENTER);
        add(panelMano, BorderLayout.SOUTH);
        pack();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                desconectar();
                dispose();
                System.exit(0);
            }
        });
        this.setVisible(true);

        try {
            socket = new Socket("localhost", 6666);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
            out.writeBytes(nombre + "\n");
            out.flush();
        } catch (IOException e) {
            lblEstado.setText("No se pudo conectar con el servidor");
            return;
        }

        Thread lector = new Thread(){
            public void run(){
                try {
                    String linea = in.readLine();
                    while (linea != null && !linea.equals("FIN"))
                    {
                        procesar(linea);
                        linea = in.readLine();
                    }

                }
                catch(IOException e){
                    e.printStackTrace();

                }
                SwingUtilities.invokeLater(() -> terminar());
            }
        };
        lector.setDaemon(true);
        lector.start();
    }

    // Muestra la línea en el log y actualiza el estado o la mano según su tip
    private void procesar(String linea) {
        SwingUtilities.invokeLater(() -> {
            log.append(linea + "\n");
            log.setCaretPosition(log.getDocument().getLength());

            String[] p = linea.split(" ");
            if (p[0].equals("NIVEL") && p.length >= 4) {
                lblEstado.setText("Nivel " + p[1] + "   |   Vidas " + p[3]);
            } else if (p[0].equals("MANO")) {
                actualizarMano(linea);
            }
        });
    }


    private void actualizarMano(String linea) {
        panelMano.removeAll();
        linea = linea.replace("[", "");
        linea =  linea.replace("]", "");
        linea =  linea.replace(",", "");

        String[] partes = linea.split(" ");
        for (int i = 1; i < partes.length; i++) {
            String c = partes[i];
            JButton boton = new JButton(c);
            boton.addActionListener(e -> jugar(c, boton));
            panelMano.add(boton);
        }
        panelMano.revalidate();
        panelMano.repaint();
    }

    // Envía la carta al servidor y quita su botón
    private void jugar(String carta, JButton boton) {
        try {
            out.writeBytes(carta + "\n");
            out.flush();
            panelMano.remove(boton);
            panelMano.revalidate();
            panelMano.repaint();
        } catch (IOException e) {
            log.append("Error al enviar la carta\n");
        }
    }

    // Deja la ventana en "Partida terminada" y se desconecta
    private void terminar() {
        log.append("Partida terminada.\n");
        lblEstado.setText("Partida terminada");
        panelMano.removeAll();
        panelMano.revalidate();
        panelMano.repaint();
        desconectar();
    }

    private void desconectar() {
        if (desconectado) return;
        desconectado = true;
        try {
            if (out != null) {
                out.writeBytes("DESCONECTAR\n");
                out.flush();
            }
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // Pide el nombre y abre la ventana
    public static void main(String[] args) {
        String nombre = JOptionPane.showInputDialog(null, "Introduce tu nombre:");
        if (nombre == null || nombre.trim().isEmpty()) return;
        SwingUtilities.invokeLater(() -> new ClienteGUI(nombre));
    }
}
