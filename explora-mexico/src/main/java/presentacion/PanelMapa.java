package presentacion;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Panel que dibuja el mapa de México dividido en regiones.
 * <p>
 * Usa dos imágenes del mismo tamaño: el contorno del mapa (lo que se ve) y una
 * máscara invisible donde cada región tiene un valor distinto (1 = Norte,
 * 2 = Centro, 3 = Sur, 4 = Península). Con la máscara se sabe sobre qué región
 * está el mouse, se resalta con su color y se detecta el clic.
 * </p>
 */
public class PanelMapa extends JPanel {

    /** Nombres de las regiones; la posición 0 no se usa. */
    public static final String[] REGIONES = {"", "Región Norte", "Región Centro", "Región Sur", "Región Península"};

    private static final Color[] COLORES = {null, Estilos.REGION_NORTE, Estilos.REGION_CENTRO,
        Estilos.REGION_SUR, Estilos.REGION_PENINSULA};

    private static final String RUTA_CONTORNO = "/imagenes/mapa_regiones.png";
    private static final String RUTA_MASCARA = "/imagenes/mapa_regiones_mascara.png";

    private BufferedImage contorno;
    private BufferedImage mascara;
    private final BufferedImage[] resaltados = new BufferedImage[5];

    /** Posición del mapa dentro del panel. */
    private final int mapaX;
    private final int mapaY;

    /** Región resaltada: 0 = ninguna. */
    private int regionResaltada = 0;

    private Consumer<String> alSeleccionarRegion;

    /**
     * Crea el panel y carga las imágenes.
     *
     * @param mapaX posición horizontal del mapa dentro del panel
     * @param mapaY posición vertical del mapa dentro del panel
     */
    public PanelMapa(int mapaX, int mapaY) {
        this.mapaX = mapaX;
        this.mapaY = mapaY;
        setBackground(Estilos.DURAZNO);
        setLayout(null);
        cargarImagenes();
        crearResaltados();
        agregarEventosMouse();
    }

    /**
     * Indica qué hacer cuando el usuario hace clic en una región.
     *
     * @param accion recibe el nombre de la región, por ejemplo "Región Norte"
     */
    public void setAlSeleccionarRegion(Consumer<String> accion) {
        this.alSeleccionarRegion = accion;
    }

    /**
     * Resalta una región con su color. Se usa también desde la leyenda.
     *
     * @param region 1 Norte, 2 Centro, 3 Sur, 4 Península, 0 ninguna
     */
    public void resaltarRegion(int region) {
        if (region != regionResaltada) {
            regionResaltada = region;
            repaint();
        }
    }

    /**
     * Carga el contorno y la máscara desde resources.
     */
    private void cargarImagenes() {
        try {
            URL urlContorno = getClass().getResource(RUTA_CONTORNO);
            URL urlMascara = getClass().getResource(RUTA_MASCARA);
            if (urlContorno != null && urlMascara != null) {
                contorno = ImageIO.read(urlContorno);
                mascara = ImageIO.read(urlMascara);
            }
        } catch (IOException ex) {
            contorno = null;
            mascara = null;
        }
    }

    /**
     * Prepara una imagen de color por cada región, con la forma de la máscara.
     */
    private void crearResaltados() {
        if (mascara == null) {
            return;
        }
        for (int region = 1; region <= 4; region++) {
            BufferedImage img = new BufferedImage(mascara.getWidth(), mascara.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            int color = (COLORES[region].getRGB() & 0x00FFFFFF) | 0xFF000000;
            for (int y = 0; y < mascara.getHeight(); y++) {
                for (int x = 0; x < mascara.getWidth(); x++) {
                    if (regionEn(x, y) == region) {
                        img.setRGB(x, y, color);
                    }
                }
            }
            resaltados[region] = img;
        }
    }

    /**
     * Dice a qué región pertenece un punto de la imagen.
     *
     * @param x posición horizontal dentro de la imagen
     * @param y posición vertical dentro de la imagen
     * @return 1 a 4 si es una región, 0 si es fuera del mapa
     */
    private int regionEn(int x, int y) {
        if (mascara == null || x < 0 || y < 0 || x >= mascara.getWidth() || y >= mascara.getHeight()) {
            return 0;
        }
        int pixel = mascara.getRGB(x, y);
        if ((pixel >>> 24) == 0) {
            return 0;
        }
        return ((pixel >> 16) & 0xFF) / 50;
    }

    /**
     * Escucha el mouse: resalta la región bajo el cursor y abre la región al
     * hacer clic.
     */
    private void agregarEventosMouse() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int region = regionEn(e.getX() - mapaX, e.getY() - mapaY);
                resaltarRegion(region);
                setCursor(region > 0 ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                setToolTipText(region > 0 ? REGIONES[region] : null);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                resaltarRegion(0);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int region = regionEn(e.getX() - mapaX, e.getY() - mapaY);
                if (region > 0 && alSeleccionarRegion != null) {
                    alSeleccionarRegion.accept(REGIONES[region]);
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        if (regionResaltada > 0 && resaltados[regionResaltada] != null) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
            g2.drawImage(resaltados[regionResaltada], mapaX, mapaY, null);
            g2.setComposite(AlphaComposite.SrcOver);
        }
        if (contorno != null) {
            g2.drawImage(contorno, mapaX, mapaY, null);
        }

        g2.setColor(Estilos.TEXTO);
        g2.setFont(Estilos.fuenteSerif(Font.PLAIN, 14));
        g2.drawString("Haz clic en cualquier región para explorar", 105, getHeight() - 30);
        g2.dispose();
    }
}
