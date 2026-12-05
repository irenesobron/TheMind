package src;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.util.Map;

public class HistorialXML {
    private static File Fichero = new File("historial.xml");
    private static final Object cerrar = new Object();

    public static void guardarPartida(Partida p) {
        synchronized (cerrar) {
            try {
                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                DocumentBuilder db = dbf.newDocumentBuilder();
                Document doc;
                Element raiz;

                if (Fichero.exists() && Fichero.length() > 0) {
                    doc = db.parse(Fichero);
                    raiz = doc.getDocumentElement();
                } else {
                    doc = db.newDocument();
                    raiz = doc.createElement("historial");
                    doc.appendChild(raiz);
                }

                Element partida = doc.createElement("partida");
                partida.setAttribute("id", String.valueOf(p.getId()));

                Element e = doc.createElement("fecha_inicio");
                e.appendChild(doc.createTextNode(p.getFecha_inicio().toString()));
                partida.appendChild(e);

                e = doc.createElement("fecha_fin");
                e.appendChild(doc.createTextNode(p.getFecha_fin().toString()));
                partida.appendChild(e);

                // Los 4 jugadores
                Element jugadores = doc.createElement("jugadores");
                for (Jugador j : p.getJugadores()) {
                    Element jugador = doc.createElement("jugador");
                    jugador.setAttribute("id", j.getId());
                    e = doc.createElement("nombre");
                    e.appendChild(doc.createTextNode(j.getNombre()));
                    jugador.appendChild(e);
                    jugadores.appendChild(jugador);
                }
                partida.appendChild(jugadores);

                e = doc.createElement("resultado");
                e.appendChild(doc.createTextNode(p.getResultado()));
                partida.appendChild(e);

                e = doc.createElement("nivel");
                e.appendChild(doc.createTextNode(String.valueOf(p.getNivel())));
                partida.appendChild(e);

                e = doc.createElement("vidas");
                e.appendChild(doc.createTextNode(String.valueOf(p.getVidas())));
                partida.appendChild(e);

                raiz.appendChild(partida);

                TransformerFactory transformerFactory = TransformerFactory.newInstance();
                Transformer transformer = transformerFactory.newTransformer();
                DOMSource source = new DOMSource(doc);
                StreamResult result = new StreamResult(Fichero);
                transformer.transform(source, result);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}


