package presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import dto.UsuarioDTO;

/**
 * Pantalla del mapa de México por regiones (diseño "Mapa" de Figma).
 * <p>
 * Arriba tiene la barra verde con el botón de menú y la leyenda de regiones
 * (Norte, Centro, Sur y Península). Al centro está el mapa: al pasar el mouse
 * se resalta la región y al hacer clic se abre su información. El botón de
 * menú muestra u oculta el menú lateral.
 * </p>
 */
public class FrmMapa extends JFrame {

    private static final int ANCHO = 1040;
    private static final int ALTO_BARRA = 48;
    private static final int ALTO_CENTRO = 451;
    private static final int ANCHO_MENU = 235;

    private PanelMapa panelMapa;
    private JPanel panelMenu;

    /**
     * Crea la pantalla con el menú oculto.
     */
    public FrmMapa() {
        configurarVentana();
        inicializarComponentes();
    }

    /**
     * Configura título, tamaño y cierre de la ventana.
     */
    private void configurarVentana() {
        setTitle("Conociendo México - Mapa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setPreferredSize(new Dimension(ANCHO, ALTO_BARRA + ALTO_CENTRO));
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Arma la pantalla: barra superior arriba y el mapa con el menú encima.
     */
    private void inicializarComponentes() {
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(crearBarraSuperior(), BorderLayout.NORTH);

        // El mapa va en la capa de abajo y el menú lateral en la de arriba
        JLayeredPane capas = new JLayeredPane();
        capas.setPreferredSize(new Dimension(ANCHO, ALTO_CENTRO));

        panelMapa = new PanelMapa(272, 33);
        panelMapa.setBounds(0, 0, ANCHO, ALTO_CENTRO);
        panelMapa.setAlSeleccionarRegion(this::abrirRegion);

        panelMenu = crearMenuLateral();
        panelMenu.setBounds(0, 2, ANCHO_MENU, ALTO_CENTRO - 2);
        panelMenu.setVisible(false);

        capas.add(panelMapa, JLayeredPane.DEFAULT_LAYER);
        capas.add(panelMenu, JLayeredPane.PALETTE_LAYER);
        getContentPane().add(capas, BorderLayout.CENTER);
    }

    // ---------------------------------------------------------------- barra superior

    /**
     * Crea la barra verde con el botón de menú, el nombre de la aplicación y
     * la leyenda de regiones.
     *
     * @return panel de la barra superior
     */
    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(null);
        barra.setBackground(Estilos.VERDE_BARRA);
        barra.setPreferredSize(new Dimension(ANCHO, ALTO_BARRA));
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Estilos.VERDE_BORDE));

        JButton btnMenu = new JButton(new IconoMenu());
        btnMenu.setBounds(8, 4, 44, 38);
        btnMenu.setContentAreaFilled(false);
        btnMenu.setBorderPainted(false);
        btnMenu.setFocusPainted(false);
        btnMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMenu.addActionListener(e -> panelMenu.setVisible(!panelMenu.isVisible()));
        barra.add(btnMenu);

        JLabel marca = Estilos.crearMarca();
        marca.setBounds(63, 12, 200, 24);
        barra.add(marca);

        barra.add(crearItemLeyenda("Norte", Estilos.REGION_NORTE, 1, 348));
        barra.add(crearItemLeyenda("Centro", Estilos.REGION_CENTRO, 2, 462));
        barra.add(crearItemLeyenda("Sur", Estilos.REGION_SUR, 3, 595));
        barra.add(crearItemLeyenda("Península", Estilos.REGION_PENINSULA, 4, 709));
        return barra;
    }

    /**
     * Crea un elemento de la leyenda: círculo de color y nombre de la región.
     * Al pasar el mouse resalta la región en el mapa y al hacer clic la abre.
     *
     * @param nombre nombre que se muestra
     * @param color  color de la región
     * @param region número de región (1 a 4)
     * @param x      posición horizontal en la barra
     * @return etiqueta lista para agregar
     */
    private JLabel crearItemLeyenda(String nombre, Color color, int region, int x) {
        JLabel item = new JLabel(nombre, new IconoCirculo(color), SwingConstants.LEFT);
        item.setIconTextGap(12);
        item.setFont(Estilos.fuenteSerif(Font.PLAIN, 17));
        item.setForeground(Color.WHITE);
        item.setBounds(x, 8, 130, 32);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panelMapa.resaltarRegion(region);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panelMapa.resaltarRegion(0);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                abrirRegion(PanelMapa.REGIONES[region]);
            }
        });
        return item;
    }

    // ---------------------------------------------------------------- menú lateral

    /**
     * Crea el menú lateral con Perfil, Inicio, Organizaciones, Experiencias,
     * Quizz y, si el usuario es administrador, Administrar. Abajo va el botón
     * para regresar al inicio de sesión.
     *
     * @return panel del menú
     */
    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel(null);
        menu.setBackground(Estilos.MENU_VERDE);
        menu.setBorder(BorderFactory.createLineBorder(Estilos.VERDE_BORDE, 3));

        String[] opciones = {"Perfil", "Inicio", "Organizaciones", "Experiencias", "Quizz"};
        int y = 2;
        for (String opcion : opciones) {
            menu.add(crearOpcionMenu(opcion, y));
            y += 58;
        }
        if (ControladorMediator.getInstancia().esAdministrador()) {
            menu.add(crearOpcionMenu("Administrar", y));
        }

        JButton btnRegresar = new JButton("regresar", new IconoSalir());
        btnRegresar.setBounds(20, ALTO_CENTRO - 2 - 55, 190, 40);
        btnRegresar.setHorizontalAlignment(SwingConstants.LEFT);
        btnRegresar.setIconTextGap(8);
        btnRegresar.setHorizontalTextPosition(SwingConstants.RIGHT);
        btnRegresar.setForeground(Color.WHITE);
        btnRegresar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnRegresar.setContentAreaFilled(false);
        btnRegresar.setBorderPainted(false);
        btnRegresar.setFocusPainted(false);
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegresar.addActionListener(e -> cerrarSesion());
        menu.add(btnRegresar);
        return menu;
    }

    /**
     * Crea un botón del menú lateral.
     *
     * @param texto texto de la opción
     * @param y     posición vertical dentro del menú
     * @return botón con borde verde oscuro y letra cursiva
     */
    private JButton crearOpcionMenu(String texto, int y) {
        JButton boton = new JButton(texto);
        boton.setBounds(0, y, ANCHO_MENU - 6, 58);
        boton.setBackground(Estilos.MENU_VERDE);
        boton.setForeground(Color.WHITE);
        boton.setFont(Estilos.fuenteSerif(Font.ITALIC, 20));
        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(Estilos.VERDE_BORDE, 3));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.addActionListener(e -> elegirOpcionMenu(texto));
        return boton;
    }

    /**
     * Hace lo que corresponde a cada opción del menú.
     *
     * @param opcion texto de la opción elegida
     */
    private void elegirOpcionMenu(String opcion) {
        switch (opcion) {
            case "Perfil":
                mostrarPerfil();
                break;
            case "Inicio":
                panelMenu.setVisible(false);
                break;
            case "Administrar":
                ControladorMediator.getInstancia().mostrarVentana(new FrmAdmin());
                break;
            default:
                JOptionPane.showMessageDialog(this,
                        "Elige una región del mapa para ver sus " + opcion.toLowerCase() + ".");
                panelMenu.setVisible(false);
        }
    }

    /**
     * Muestra los datos del usuario que inició sesión.
     */
    private void mostrarPerfil() {
        UsuarioDTO usuario = ControladorMediator.getInstancia().getUsuarioActual();
        String texto = "Sin sesión";
        if (usuario != null) {
            texto = "Usuario: " + usuario.getNombreUsuario()
                    + "\nTipo de cuenta: " + usuario.getRolUsuario();
            if (usuario.getPuntuacionQuizzes() != null) {
                texto += "\nPuntuación en quizzes: " + usuario.getPuntuacionQuizzes();
            }
        }
        JOptionPane.showMessageDialog(this, texto, "Perfil", JOptionPane.PLAIN_MESSAGE);
    }

    // ---------------------------------------------------------------- acciones

    /**
     * Abre la pantalla de información de una región.
     * Si el menú está abierto, solo lo cierra.
     *
     * @param nombreRegion nombre de la región, por ejemplo "Región Norte"
     */
    private void abrirRegion(String nombreRegion) {
        if (panelMenu.isVisible()) {
            panelMenu.setVisible(false);
            return;
        }
        ControladorMediator.getInstancia().seleccionarEstado(nombreRegion);
        ControladorMediator.getInstancia().mostrarVentana(new FrmEstadoDetalle());
    }

    /**
     * Regresa a la pantalla de inicio de sesión.
     */
    private void cerrarSesion() {
        ControladorMediator.getInstancia().mostrarVentana(new FrmInicio());
    }

    // ---------------------------------------------------------------- iconos dibujados

    /**
     * Icono de las tres rayas del botón de menú.
     */
    private static class IconoMenu implements Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(new Color(30, 30, 30));
            for (int i = 0; i < 3; i++) {
                g.fillRect(x, y + i * 8, 40, 3);
            }
        }

        @Override
        public int getIconWidth() {
            return 40;
        }

        @Override
        public int getIconHeight() {
            return 19;
        }
    }

    /**
     * Círculo de color de la leyenda.
     */
    private static class IconoCirculo implements Icon {

        private final Color color;

        IconoCirculo(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, 32, 32);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 32;
        }

        @Override
        public int getIconHeight() {
            return 32;
        }
    }

    /**
     * Icono verde de "salir" (corchete con flecha) del botón regresar.
     */
    private static class IconoSalir implements Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Estilos.VERDE_BOTON);
            g2.setStroke(new java.awt.BasicStroke(3f));
            g2.drawPolyline(new int[]{x + 9, x, x, x + 9}, new int[]{y, y, y + 24, y + 24}, 4);
            g2.drawLine(x + 6, y + 12, x + 26, y + 12);
            g2.drawPolyline(new int[]{x + 19, x + 26, x + 19}, new int[]{y + 5, y + 12, y + 19}, 3);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 28;
        }

        @Override
        public int getIconHeight() {
            return 26;
        }
    }
}
