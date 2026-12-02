package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

/**
 * Colores, fuentes y componentes con el estilo visual de la aplicación
 * (tomados del diseño de Figma "conociendo-mexico").
 * <p>
 * Todas las pantallas usan esta clase para verse igual. Si se quiere cambiar
 * la paleta, basta con modificar las constantes de aquí.
 * </p>
 * Clase de utilidad: no se instancia, solo se usan sus métodos estáticos.
 */
public final class Estilos {

    /** Verde oscuro de la barra superior (#417748). */
    public static final Color VERDE_BARRA = new Color(0x41, 0x77, 0x48);

    /** Verde claro del fondo de la pantalla de inicio (#9BCBA2). */
    public static final Color VERDE_CLARO = new Color(0x9B, 0xCB, 0xA2);

    /** Verde medio del fondo de crear cuenta (#709D7C). */
    public static final Color VERDE_FORM = new Color(0x70, 0x9D, 0x7C);

    /** Verde del botón de crear cuenta (#009951). */
    public static final Color VERDE_BOTON = new Color(0x00, 0x99, 0x51);

    /** Naranja de los botones y de la barra de desplazamiento (#FF9E42). */
    public static final Color NARANJA = new Color(0xFF, 0x9E, 0x42);

    /** Amarillo de los botones secundarios (#FFC943). */
    public static final Color AMARILLO = new Color(0xFF, 0xC9, 0x43);

    /** Durazno de fondo de las pantallas de contenido (#FFCEA0). */
    public static final Color DURAZNO = new Color(0xFF, 0xCE, 0xA0);

    /** Durazno oscuro de las pantallas de listas (#E9B780). */
    public static final Color DURAZNO_OSCURO = new Color(0xE9, 0xB7, 0x80);

    /** Naranja del menú lateral de la región (#E8A25C). */
    public static final Color MENU_LATERAL = new Color(0xE8, 0xA2, 0x5C);

    /** Gris del borde de los campos de texto (#757575). */
    public static final Color BORDE_CAMPO = new Color(0x75, 0x75, 0x75);

    /** Azul de la región Norte (#3DADFF). */
    public static final Color REGION_NORTE = new Color(0x3D, 0xAD, 0xFF);

    /** Verde de la región Centro (#66D575). */
    public static final Color REGION_CENTRO = new Color(0x66, 0xD5, 0x75);

    /** Morado de la región Sur (#874FFF). */
    public static final Color REGION_SUR = new Color(0x87, 0x4F, 0xFF);

    /** Amarillo de la región Península (#FFC943). */
    public static final Color REGION_PENINSULA = new Color(0xFF, 0xC9, 0x43);

    /** Verde muy oscuro de los bordes de la barra y del menú (#1A3B22). */
    public static final Color VERDE_BORDE = new Color(0x1A, 0x3B, 0x22);

    /** Verde grisáceo del menú de navegación (#8BB18F). */
    public static final Color MENU_VERDE = new Color(0x8B, 0xB1, 0x8F);

    /** Casi negro para los textos. */
    public static final Color TEXTO = new Color(30, 25, 20);

    /** Rojo para mensajes de error. */
    public static final Color ERROR = new Color(0xB0, 0x2A, 0x2A);

    private Estilos() {
    }

    /**
     * Devuelve una fuente con letra de imprenta tipo serif (como en el diseño).
     *
     * @param estilo  Font.PLAIN, Font.BOLD, etc.
     * @param tamanio tamaño de la letra
     * @return fuente serif
     */
    public static Font fuenteSerif(int estilo, int tamanio) {
        return new Font("Serif", estilo, tamanio);
    }

    /**
     * Devuelve una fuente cursiva tipo manuscrita para los títulos.
     * <p>
     * Busca una fuente manuscrita instalada en el equipo; si no hay ninguna,
     * usa una serif en cursiva.
     * </p>
     *
     * @param tamanio tamaño de la letra
     * @return fuente manuscrita o serif cursiva
     */
    public static Font fuenteManuscrita(int tamanio) {
        String[] candidatas = {"Segoe Script", "Brush Script MT", "Lucida Handwriting", "Comic Sans MS"};
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String candidata : candidatas) {
            for (String instalada : instaladas) {
                if (instalada.equalsIgnoreCase(candidata)) {
                    return new Font(candidata, Font.PLAIN, tamanio);
                }
            }
        }
        return new Font("Serif", Font.ITALIC, tamanio);
    }

    /**
     * Crea la barra verde de arriba, con el nombre de la aplicación.
     *
     * @return panel con el nombre "Conociendo Mexico"
     */
    public static JPanel crearBarraSuperior() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setBackground(VERDE_BARRA);
        barra.setBorder(new EmptyBorder(10, 20, 10, 20));
        barra.add(crearMarca());
        return barra;
    }

    /**
     * Crea la etiqueta con el nombre de la aplicación: "Conociendo" en
     * manuscrita y "México" en serif.
     *
     * @return etiqueta blanca lista para agregar
     */
    public static JLabel crearMarca() {
        JLabel marca = new JLabel("Conociendo México");
        marca.setFont(fuenteManuscrita(17));
        marca.setForeground(Color.WHITE);
        return marca;
    }

    /**
     * Crea un botón de color sólido con letra blanca.
     *
     * @param texto texto del botón
     * @param fondo color de fondo
     * @return botón con el estilo de la aplicación
     */
    public static JButton crearBoton(String texto, Color fondo) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(fuenteSerif(Font.BOLD, 15));
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(180, 34));
        boton.setMaximumSize(new Dimension(180, 34));
        return boton;
    }

    /**
     * Crea un botón que solo muestra texto, como un enlace.
     *
     * @param texto texto del botón
     * @param color color de la letra
     * @return botón sin fondo ni borde
     */
    public static JButton crearBotonEnlace(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setForeground(color);
        boton.setFont(new Font("SansSerif", Font.BOLD, 14));
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /**
     * Da el estilo del diseño a un campo de texto o de contraseña:
     * fondo blanco y borde gris grueso.
     *
     * @param campo campo que se va a modificar
     */
    public static void estilizarCampo(JTextComponent campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_CAMPO, 3),
                new EmptyBorder(2, 6, 2, 6)));
        campo.setPreferredSize(new Dimension(180, 36));
        campo.setMaximumSize(new Dimension(180, 36));
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    /**
     * Crea la etiqueta que va debajo de cada campo (blanca y centrada).
     *
     * @param texto texto de la etiqueta
     * @return etiqueta serif blanca
     */
    public static JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuenteSerif(Font.PLAIN, 15));
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
        return etiqueta;
    }

    /**
     * Crea un texto solo para leer.
     * <p>
     * Usa una etiqueta (JLabel) en lugar de un campo de texto, así no tiene
     * cursor, no se puede seleccionar y no parece editable. El texto se acomoda
     * solo al ancho indicado.
     * </p>
     *
     * @param texto   contenido; los saltos de línea se respetan
     * @param ancho   ancho en pixeles en el que se acomoda el texto
     * @param tamanio tamaño de la letra
     * @return etiqueta con el texto
     */
    public static JLabel crearTextoLectura(String texto, int ancho, int tamanio) {
        String contenido = texto == null ? "" : texto;
        contenido = contenido.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");

        JLabel etiqueta = new JLabel("<html><table width='" + ancho + "' cellpadding='0' cellspacing='0'><tr><td>"
                + contenido + "</td></tr></table></html>");
        etiqueta.setFont(new Font("SansSerif", Font.PLAIN, tamanio));
        etiqueta.setForeground(TEXTO);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiqueta.setVerticalAlignment(JLabel.TOP);
        return etiqueta;
    }

    /**
     * Carga una imagen de resources y la ajusta al ancho indicado,
     * conservando su proporción.
     *
     * @param ruta  ruta dentro de resources, por ejemplo "/imagenes/mapa_mexico.png"
     * @param ancho ancho final en pixeles
     * @return la imagen, o null si no se encontró el archivo
     */
    public static ImageIcon cargarImagen(String ruta, int ancho) {
        URL url = Estilos.class.getResource(ruta);
        if (url == null) {
            return null;
        }
        Image imagen = new ImageIcon(url).getImage().getScaledInstance(ancho, -1, Image.SCALE_SMOOTH);
        return new ImageIcon(imagen);
    }

    /**
     * Crea un espacio vertical transparente.
     *
     * @param alto alto en pixeles
     * @return componente vacío
     */
    public static Component espacio(int alto) {
        return javax.swing.Box.createRigidArea(new Dimension(0, alto));
    }
}
