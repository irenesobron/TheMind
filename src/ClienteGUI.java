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

    public ClienteGUI(String nombre) {
        super("The Mind - " + nombre);

        //Ventana
        log.setEditable(false);
        setLayout(new BorderLayout());
        add(lblEstado, BorderLayout.NORTH);
        add(new JScrollPane(log), BorderLayout.CENTER);
        add(panelMano, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                desconectar();
                dispose();
                System.exit(0);
            }
        });
        setVisible(true);

        try {
            socket = new Socket("localhost", 6666);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
            out.writeBytes(nombre + "\n");     // el servidor lo lee tras la bienvenida
            out.flush();
        } catch (IOException e) {
            lblEstado.setText("No se pudo conectar con el servidor");
            return;
        }

        Thread lector = new Thread(this::leer);
        lector.setDaemon(true);
        lector.start();
    }

    private void leer() {
        try {
            String linea;
            while ((linea = in.readLine()) != null && !linea.equals("FIN")) {
                procesar(linea);
            }
        } catch (IOException e) {
            // conexion cerrada
        }
        SwingUtilities.invokeLater(this::terminar);
    }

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
        String cartas = linea.replace("MANO", "").replace("[", "").replace("]", "").trim();
        if (!cartas.isEmpty()) {
            for (String c : cartas.split(",\\s*")) {
                JButton boton = new JButton(c);
                boton.addActionListener(e -> jugar(c, boton));
                panelMano.add(boton);
            }
        }
        panelMano.revalidate();
        panelMano.repaint();
    }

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

    private void terminar() {
        log.append("Partida terminada.\n");
        lblEstado.setText("Partida terminada");
        panelMano.removeAll();
        panelMano.revalidate();
        panelMano.repaint();
        desconectar();
    }

    private void desconectar() {
        try {
            if (out != null) {
                out.writeBytes("DESCONECTAR\n");
                out.flush();
            }
            if (socket != null) socket.close();
        } catch (IOException e) {
            // conexion cerrada
        }
    }

    public static void main(String[] args) {
        String nombre = JOptionPane.showInputDialog(null, "Introduce tu nombre:");
        if (nombre == null || nombre.trim().isEmpty()) return;
        final String n = nombre.trim();
        SwingUtilities.invokeLater(() -> new ClienteGUI(n));
    }
}
