/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion;

import dto.EstadoDTO;
import dto.ExperienciaDTO;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Experiencia;
import model.Fauna;
import model.Flora;
import model.ONG;

public class FrmEstadoDetalle extends JFrame {

    private final ControladorMediator mediator;
    private EstadoDTO regionActual;

    private JLabel lblTituloRegion;
    private JPanel pnlListaContenido;
    private JPanel pnlBarraAccionesDerecha;
    private String seccionActual = "Información";

    // Paleta tomada del diseño de Figma (ver clase Estilos)
    private final Color COLOR_BARRA_VERDE = Estilos.VERDE_BARRA;
    private final Color COLOR_MENU_LATERAL = Estilos.MENU_LATERAL;
    private final Color COLOR_FONDO_DURAZNO = Estilos.DURAZNO;
    private final Color COLOR_TARJETA = Estilos.DURAZNO_OSCURO;

    public FrmEstadoDetalle() {
        this.mediator = ControladorMediator.getInstancia();
        this.regionActual = mediator.getEstadoActual();
        configurarVentana();
        inicializarComponentes();
        mostrarSeccion("Información");
    }

    private void configurarVentana() {
        setTitle("Conociendo México - Detalle de Región");
        setSize(960, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        JPanel pnlPrincipal = new JPanel(new BorderLayout());
        setContentPane(pnlPrincipal);

        // --- BARRA SUPERIOR VERDE ---
        JPanel pnlSuperior = new JPanel(new BorderLayout());
        pnlSuperior.setBackground(COLOR_BARRA_VERDE);
        pnlSuperior.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblBrand = new JLabel("Conociendo México");
        lblBrand.setFont(Estilos.fuenteManuscrita(17));
        lblBrand.setForeground(Color.WHITE);

        pnlSuperior.add(lblBrand, BorderLayout.WEST);
        pnlPrincipal.add(pnlSuperior, BorderLayout.NORTH);

        // --- PANEL IZQUIERDO (MENÚ LATERAL DEL STORYBOARD) ---
        JPanel pnlIzquierdo = new JPanel(new BorderLayout());
        pnlIzquierdo.setBackground(COLOR_MENU_LATERAL);
        pnlIzquierdo.setPreferredSize(new Dimension(235, 560));
        pnlIzquierdo.setBorder(new EmptyBorder(25, 22, 20, 15));

        String nombreReg = regionActual != null ? regionActual.getNombreEstado().toUpperCase() : "REGIÓN";
        lblTituloRegion = new JLabel("<html>" + nombreReg.replace(" ", "<br>") + "</html>");
        lblTituloRegion.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTituloRegion.setForeground(new Color(30, 25, 20));
        pnlIzquierdo.add(lblTituloRegion, BorderLayout.NORTH);

        // Opciones del menú vertical
        JPanel pnlMenu = new JPanel();
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setOpaque(false);
        pnlMenu.setBorder(new EmptyBorder(45, 0, 0, 0));

        String[] secciones = {"Información", "Animales", "Plantas", "Experiencias", "Organizaciones", "Quizzes"};
        for (String sec : secciones) {
            JButton btnSec = crearBotonMenu(sec);
            btnSec.addActionListener(e -> {
                if ("Quizzes".equals(sec)) {
                    mediator.mostrarVentana(new FrmQuiz());
                } else {
                    mostrarSeccion(sec);
                }
            });
            pnlMenu.add(btnSec);
            pnlMenu.add(Box.createRigidArea(new Dimension(0, 14)));
        }
        pnlIzquierdo.add(pnlMenu, BorderLayout.CENTER);

        // Botón regresar abajo a la izquierda
        JButton btnRegresar = new JButton("← regresar");
        btnRegresar.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnRegresar.setForeground(new Color(30, 50, 30));
        btnRegresar.setContentAreaFilled(false);
        btnRegresar.setBorderPainted(false);
        btnRegresar.setHorizontalAlignment(SwingConstants.LEFT);
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegresar.addActionListener(e -> mediator.mostrarVentana(new FrmMapa()));
        pnlIzquierdo.add(btnRegresar, BorderLayout.SOUTH);

        pnlPrincipal.add(pnlIzquierdo, BorderLayout.WEST);

        // --- PANEL DERECHO COLOR DURAZNO ---
        JPanel pnlDerecho = new JPanel(new BorderLayout(0, 10));
        pnlDerecho.setBackground(COLOR_FONDO_DURAZNO);
        pnlDerecho.setBorder(new EmptyBorder(20, 25, 15, 25));

        pnlListaContenido = new JPanel();
        pnlListaContenido.setLayout(new BoxLayout(pnlListaContenido, BoxLayout.Y_AXIS));
        pnlListaContenido.setBackground(COLOR_FONDO_DURAZNO);

        JScrollPane scroll = new JScrollPane(pnlListaContenido);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COLOR_FONDO_DURAZNO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setUI(crearEstiloBarraDesplazamiento());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(16, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));

        pnlBarraAccionesDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBarraAccionesDerecha.setOpaque(false);

        pnlDerecho.add(scroll, BorderLayout.CENTER);
        pnlDerecho.add(pnlBarraAccionesDerecha, BorderLayout.SOUTH);
        pnlPrincipal.add(pnlDerecho, BorderLayout.CENTER);
    }

    /**
     * Crea el estilo de la barra de desplazamiento: riel durazno oscuro y
     * control naranja, como en el diseño de Figma.
     *
     * @return interfaz visual para la barra vertical
     */
    private javax.swing.plaf.basic.BasicScrollBarUI crearEstiloBarraDesplazamiento() {
        return new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = Estilos.NARANJA;
                trackColor = Estilos.DURAZNO_OSCURO;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return crearBotonVacio();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return crearBotonVacio();
            }

            private JButton crearBotonVacio() {
                JButton boton = new JButton();
                boton.setPreferredSize(new Dimension(0, 0));
                return boton;
            }
        };
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        Font font = new Font("SansSerif", Font.BOLD, 16);
        Map<TextAttribute, Object> attributes = (Map<TextAttribute, Object>) font.getAttributes();
        attributes.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        btn.setFont(font.deriveFont(attributes));

        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void mostrarSeccion(String seccion) {
        this.seccionActual = seccion;
        this.regionActual = mediator.getEstadoActual();
        pnlListaContenido.removeAll();
        pnlBarraAccionesDerecha.removeAll();

        String nombreRegion = regionActual != null ? regionActual.getNombreEstado() : "Región Norte";

        switch (seccion) {
            case "Información" -> cargarVistaInformacion(nombreRegion);
            case "Animales" -> cargarVistaAnimales(nombreRegion);
            case "Plantas" -> cargarVistaPlantas(nombreRegion);
            case "Experiencias" -> cargarVistaExperiencias(nombreRegion);
            case "Organizaciones" -> cargarVistaOrganizaciones(nombreRegion);
        }

        pnlListaContenido.revalidate();
        pnlListaContenido.repaint();
        pnlBarraAccionesDerecha.revalidate();
        pnlBarraAccionesDerecha.repaint();
    }

    // --- 1. SECCIÓN INFORMACIÓN Y CLIMA (COMO ABAJO A LA IZQUIERDA EN TU IMAGEN) ---
    private void cargarVistaInformacion(String nombreRegion) {
        String[] info = obtenerInfoClimaticaRegion(nombreRegion);

        pnlListaContenido.add(crearBloqueTextoSubrayado("Información", info[0]));
        pnlListaContenido.add(Box.createRigidArea(new Dimension(0, 22)));
        pnlListaContenido.add(crearBloqueTextoSubrayado("Clima", info[1]));
    }

    // --- 2. SECCIÓN ANIMALES (TARJETAS CON FOTO A LA IZQUIERDA Y TEXTO A LA DERECHA) ---
    private void cargarVistaAnimales(String nombreRegion) {
        // Primero muestra los que estén en MongoDB
        if (regionActual != null && regionActual.getFauna() != null && !regionActual.getFauna().isEmpty()) {
            for (Fauna f : regionActual.getFauna()) {
                pnlListaContenido.add(crearTarjetaEspecie(
                        f.getNombreComun() + " (" + f.getNombreCientifico() + ")",
                        f.getDescripcion() + "\nEstado de conservación: " + f.getEstadoConservacion(),
                        f.getUrlImg()
                ));
                pnlListaContenido.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        } else {
            // Datos representativos del storyboard si MongoDB aún está vacío
            for (String[] item : obtenerFaunaPorDefecto(nombreRegion)) {
                pnlListaContenido.add(crearTarjetaEspecie(item[0], item[1], item[2]));
                pnlListaContenido.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }

        // Botón para consultar CONABIO y mostrar la ficha limpia (sin JSON crudo)
        JButton btnConabio = crearBotonSecundario("Buscar ficha en CONABIO (por ID)");
        btnConabio.addActionListener(e -> consultarEspecieLimpiaConabio());
        pnlBarraAccionesDerecha.add(btnConabio);
    }

    // --- 3. SECCIÓN PLANTAS (TARJETAS CON FOTO A LA IZQUIERDA Y TEXTO A LA DERECHA) ---
    private void cargarVistaPlantas(String nombreRegion) {
        if (regionActual != null && regionActual.getFlora() != null && !regionActual.getFlora().isEmpty()) {
            for (Flora fl : regionActual.getFlora()) {
                pnlListaContenido.add(crearTarjetaEspecie(
                        fl.getNombreFlora(),
                        fl.getDescripcion() + "\nHábitat: " + fl.getEstadoHabitat(),
                        fl.getUrlImg()
                ));
                pnlListaContenido.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        } else {
            for (String[] item : obtenerFloraPorDefecto(nombreRegion)) {
                pnlListaContenido.add(crearTarjetaEspecie(item[0], item[1], item[2]));
                pnlListaContenido.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }
    }

    // --- 4. SECCIÓN EXPERIENCIAS ---
    private void cargarVistaExperiencias(String nombreRegion) {
        List<Experiencia> lista = regionActual != null ? regionActual.getExperiencias() : null;
        if (lista == null || lista.isEmpty()) {
            pnlListaContenido.add(crearBloqueTextoSubrayado(
                    "Experiencias en " + nombreRegion,
                    "Aún no hay experiencias compartidas por estudiantes en esta región. ¡Sé el primero en agregar una!"
            ));
        } else {
            for (Experiencia exp : lista) {
                pnlListaContenido.add(crearBloqueTextoSubrayado(exp.getNombreExperiencia(), exp.getDescripcionExperiencia()));
                pnlListaContenido.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }

        JButton btnNuevaExp = crearBotonSecundario("+ Agregar Experiencia");
        btnNuevaExp.addActionListener(e -> agregarExperienciaDialog());
        pnlBarraAccionesDerecha.add(btnNuevaExp);
    }

    // --- 5. SECCIÓN ORGANIZACIONES (ONGs) ---
    private void cargarVistaOrganizaciones(String nombreRegion) {
        List<ONG> ongs = regionActual != null ? regionActual.getOngs() : null;
        if (ongs == null || ongs.isEmpty()) {
            pnlListaContenido.add(crearBloqueTextoSubrayado(
                    "Organizaciones de Conservación",
                    "• Pronatura México — Conservación de ecosistemas prioritarios y especies en riesgo.\nContacto: contacto@pronatura.org.mx\n\n" +
                    "• Fondo Mexicano para la Conservación de la Naturaleza (FMCN)\nContacto: www.fmcn.org"
            ));
        } else {
            for (ONG ong : ongs) {
                pnlListaContenido.add(crearBloqueTextoSubrayado(
                        ong.getNombreONG(),
                        ong.getDescripcionONG() + "\nContacto: " + ong.getContacto()
                ));
                pnlListaContenido.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }
    }

    // --- COMPONENTES VISUALES ESTILO STORYBOARD ---
    private JPanel crearTarjetaEspecie(String titulo, String descripcion, String rutaImagen) {
        JPanel tarjeta = new JPanel(new BorderLayout(18, 0));
        tarjeta.setBackground(COLOR_FONDO_DURAZNO);
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFoto = new JLabel("Sin foto", SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(145, 100));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(COLOR_TARJETA);
        lblFoto.setBorder(BorderFactory.createLineBorder(new Color(186, 134, 78), 1));

        if (rutaImagen != null && !rutaImagen.isBlank()) {
            URL url = getClass().getResource(rutaImagen);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage().getScaledInstance(145, 100, Image.SCALE_SMOOTH);
                lblFoto.setIcon(new ImageIcon(img));
                lblFoto.setText("");
            }
        }

        JPanel pnlTexto = new JPanel();
        pnlTexto.setLayout(new BoxLayout(pnlTexto, BoxLayout.Y_AXIS));
        pnlTexto.setOpaque(false);

        JLabel lblNombre = new JLabel(titulo);
        Font f = new Font("SansSerif", Font.BOLD, 16);
        Map<TextAttribute, Object> attr = (Map<TextAttribute, Object>) f.getAttributes();
        attr.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        lblNombre.setFont(f.deriveFont(attr));
        lblNombre.setForeground(new Color(30, 25, 20));
        lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Texto de solo lectura (JLabel): sin cursor ni selección, no parece editable
        JLabel txtDesc = Estilos.crearTextoLectura(descripcion, 440, 14);

        pnlTexto.add(lblNombre);
        pnlTexto.add(Box.createRigidArea(new Dimension(0, 6)));
        pnlTexto.add(txtDesc);

        tarjeta.add(lblFoto, BorderLayout.WEST);
        tarjeta.add(pnlTexto, BorderLayout.CENTER);
        // El alto de la tarjeta se ajusta al texto
        tarjeta.setMaximumSize(new Dimension(650, tarjeta.getPreferredSize().height));
        return tarjeta;
    }

    private JPanel crearBloqueTextoSubrayado(String titulo, String cuerpo) {
        JPanel bloque = new JPanel();
        bloque.setLayout(new BoxLayout(bloque, BoxLayout.Y_AXIS));
        bloque.setOpaque(false);
        bloque.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(titulo);
        Font f = new Font("SansSerif", Font.BOLD, 18);
        Map<TextAttribute, Object> attr = (Map<TextAttribute, Object>) f.getAttributes();
        attr.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        lblSub.setFont(f.deriveFont(attr));
        lblSub.setForeground(new Color(30, 25, 20));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Texto de solo lectura (JLabel): sin cursor ni selección, no parece editable
        JLabel area = Estilos.crearTextoLectura(cuerpo, 620, 15);

        bloque.add(lblSub);
        bloque.add(Box.createRigidArea(new Dimension(0, 8)));
        bloque.add(area);
        // El alto del bloque se ajusta al texto
        bloque.setMaximumSize(new Dimension(650, bloque.getPreferredSize().height));
        return bloque;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(COLOR_BARRA_VERDE);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // --- CONSULTA LIMPIA A CONABIO (EXTRAE DATOS LEGIBLES DEL JSON) ---
    private void consultarEspecieLimpiaConabio() {
        String idStr = JOptionPane.showInputDialog(this, "Ingresa el ID de especie en EncicloVida (ej. 22694 o 27102):");
        if (idStr == null || idStr.isBlank()) return;

        try {
            Long id = Long.parseLong(idStr.trim());
            String json = mediator.consultarFichaExternaCONABIO(id);
            if (json == null) {
                JOptionPane.showMessageDialog(this, "No se encontró información para ese ID en CONABIO.");
                return;
            }
            String nombreCientifico = extraerCampoJson(json, "NombreCompleto");
            String autoridad = extraerCampoJson(json, "NombreAutoridad");
            String catalogo = extraerCampoJson(json, "Catalogo");
            String fuente = extraerCampoJson(json, "Fuente");

            String fichaLimpia = "Nombre Científico: " + nombreCientifico + "\n"
                    + "Autoridad Taxonómica: " + autoridad + "\n"
                    + "Catálogo Biológico: " + catalogo + "\n"
                    + "Fuente Oficial: " + fuente + " (CONABIO EncicloVida)";

            JOptionPane.showMessageDialog(this, fichaLimpia, "Ficha Taxonómica CONABIO", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa un número válido.");
        }
    }

    private String extraerCampoJson(String json, String campo) {
        Pattern p = Pattern.compile("\"" + campo + "\":\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "No disponible";
    }

    private void agregarExperienciaDialog() {
        if (regionActual == null) return;
        JTextField txtTitulo = new JTextField();
        JTextArea txtDesc = new JTextArea(4, 22);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);

        Object[] form = {"Título:", txtTitulo, "Descripción:", new JScrollPane(txtDesc)};
        if (JOptionPane.showConfirmDialog(this, form, "Agregar Experiencia", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!txtTitulo.getText().isBlank()) {
                ExperienciaDTO dto = new ExperienciaDTO();
                dto.setNombreExperiencia(txtTitulo.getText().trim());
                dto.setDescripcionExperiencia(txtDesc.getText().trim());
                mediator.agregarExperiencia(regionActual.getNombreEstado(), dto);
                mostrarSeccion("Experiencias");
            }
        }
    }

    // --- CONTENIDO DINÁMICO POR REGIÓN (BASADO EN TU STORYBOARD) ---
    private String[] obtenerInfoClimaticaRegion(String region) {
        return switch (region) {
            case "Región Norte" -> new String[]{
                "La Región Norte abarca estados como Sonora, Chihuahua, Baja California, Coahuila, Nuevo León y Tamaulipas. Destaca por sus extensos desiertos (Sonora y Chihuahua), sierras y costas del Mar de Cortés.",
                "Predominantemente seco y extremo, con contrastes marcados: veranos muy calurosos que superan los 40 °C en zonas desérticas e inviernos fríos en la Sierra Madre Occidental."
            };
            case "Región Centro" -> new String[]{
                "Incluye estados del Bajío y Altiplano como Jalisco, Guanajuato, Zacatecas, San Luis Potosí, Querétaro e Hidalgo, caracterizados por valles fértiles y bosques templados.",
                "Clima templado subhúmedo con lluvias en verano y temperaturas agradables durante la mayor parte del año."
            };
            case "Región Sur" -> new String[]{
                "Comprende Oaxaca, Chiapas, Guerrero, Michoacán, Veracruz y Tabasco. Es una de las zonas con mayor biodiversidad biológica y cultural de todo México.",
                "Clima cálido húmedo y subhúmedo con abundantes lluvias, selvas altas, bosques de niebla y sistemas montañosos."
            };
            default -> new String[]{
                "La Península de Yucatán (Campeche, Yucatán y Quintana Roo) se distingue por su plataforma calcárea, cenotes, selvas bajas y el Sistema Arrecifal Mesoamericano.",
                "Clima cálido subhúmedo tropical con influencia marítima del Golfo de México y el Mar Caribe."
            };
        };
    }

    private List<String[]> obtenerFaunaPorDefecto(String region) {
        return switch (region) {
            case "Región Norte" -> List.of(
                new String[]{"Borrego Cimarrón", "Habita en zonas rocosas y montañosas del desierto, y es famoso en la Isla Tiburón y la Sierra del Pinacate.", "/imagenes/borrego.png"},
                new String[]{"Berrendo Sonorense", "Una subespecie en peligro crítico de extinción, muy emblemática del Desierto de Sonora.", "/imagenes/berrendo.png"},
                new String[]{"Jaguar", "Depredador común en distintas zonas de sierra y matorral del norte de México.", "/imagenes/jaguar.png"}
            );
            case "Región Centro" -> List.of(
                new String[]{"Ajolote Mexicano", "Anfibio endémico de los canales de Xochimilco con capacidad única de regeneración.", "/imagenes/ajolote.png"},
                new String[]{"Águila Real", "Ave rapaz emblemática de las zonas montañosas y pastizales del Altiplano Central.", "/imagenes/aguila.png"}
            );
            case "Región Sur" -> List.of(
                new String[]{"Quetzal Mesoamericano", "Ave de plumaje iridiscente que habita en los bosques mesófilos de montaña de Chiapas y Oaxaca.", "/imagenes/quetzal.png"},
                new String[]{"Tapir Centroamericano", "Mamífero herbívoro clave para la dispersión de semillas en las selvas húmedas del sur.", "/imagenes/tapir.png"}
            );
            default -> List.of(
                new String[]{"Flamenco Rosado", "Habita en los humedales y rías costeras de Celestún y Ría Lagartos en Yucatán.", "/imagenes/flamenco.png"},
                new String[]{"Tortuga Carey", "Especie marina protegida que anida en las playas de Campeche y Quintana Roo.", "/imagenes/tortuga.png"}
            );
        };
    }

    private List<String[]> obtenerFloraPorDefecto(String region) {
        return switch (region) {
            case "Región Norte" -> List.of(
                new String[]{"Saguaro", "El cactus columnar más emblemático del Desierto de Sonora; puede superar los 10 metros de altura y vivir más de 150 años.", "/imagenes/saguaro.png"},
                new String[]{"Agave", "Planta suculenta adaptada a zonas áridas; es la base del bacanora, bebida típica de Sonora.", "/imagenes/agave.png"},
                new String[]{"Pitahaya", "Cactácea columnar que produce frutos comestibles muy apreciados tradicionalmente.", "/imagenes/pitahaya.png"}
            );
            case "Región Centro" -> List.of(
                new String[]{"Ahuehuete", "Árbol milenario de ribera considerado el árbol nacional de México.", "/imagenes/ahuehuete.png"},
                new String[]{"Cempasúchil", "Flor nativa de México utilizada tradicionalmente desde la época prehispánica.", "/imagenes/cempasuchil.png"}
            );
            case "Región Sur" -> List.of(
                new String[]{"Ceiba", "Árbol sagrado de las selvas tropicales del sur de México de gran altura y copa frondosa.", "/imagenes/ceiba.png"},
                new String[]{"Orquídea Monja Blanca", "Especie epífita característica de los bosques de niebla de Chiapas.", "/imagenes/orquidea.png"}
            );
            default -> List.of(
                new String[]{"Mangle Rojo", "Ecosistema costero vital que protege las costas de la península contra huracanes.", "/imagenes/mangle.png"},
                new String[]{"Palma Chit", "Palma nativa protegida de las selvas bajas y dunas costeras del Caribe mexicano.", "/imagenes/palma.png"}
            );
        };
    }
}