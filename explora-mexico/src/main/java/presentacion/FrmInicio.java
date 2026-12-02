package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Pantalla de inicio de sesión (diseño "Inicio" de Figma).
 * <p>
 * Fondo verde claro con el saludo de bienvenida, los campos de usuario y
 * contraseña, el botón Explorar y el acceso como invitado.
 * </p>
 */
public class FrmInicio extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JLabel lblMensaje;

    /**
     * Crea la pantalla y deja los campos vacíos.
     */
    public FrmInicio() {
        configurarVentana();
        inicializarComponentes();
    }

    /**
     * Configura título, tamaño y cierre de la ventana.
     */
    private void configurarVentana() {
        setTitle("Conociendo México");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 620);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /**
     * Arma la pantalla: todo va centrado sobre el fondo verde claro.
     */
    private void inicializarComponentes() {
        JPanel fondo = new JPanel();
        fondo.setLayout(new BoxLayout(fondo, BoxLayout.Y_AXIS));
        fondo.setBackground(Estilos.VERDE_CLARO);
        fondo.setBorder(new EmptyBorder(50, 20, 20, 20));
        setContentPane(fondo);

        JLabel titulo = new JLabel("¡Bienvenido!");
        titulo.setFont(Estilos.fuenteManuscrita(52));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo1 = crearSubtitulo("En este viaje, aprenderás de la gran biodiversidad que");
        JLabel subtitulo2 = crearSubtitulo("hay en el país de México");

        txtUsuario = new JTextField();
        Estilos.estilizarCampo(txtUsuario);
        txtContrasena = new JPasswordField();
        Estilos.estilizarCampo(txtContrasena);

        lblMensaje = new JLabel(" ");
        lblMensaje.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMensaje.setForeground(Estilos.ERROR);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnExplorar = Estilos.crearBoton("Explorar", Estilos.NARANJA);
        btnExplorar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnExplorar.addActionListener(e -> iniciarSesion());
        getRootPane().setDefaultButton(btnExplorar);

        JButton btnInvitado = Estilos.crearBotonEnlace("Ingresar como invitado", Color.WHITE);
        btnInvitado.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnInvitado.addActionListener(e -> entrarComoInvitado());

        JButton btnCrear = Estilos.crearBotonEnlace("Crear cuenta", Color.WHITE);
        btnCrear.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCrear.addActionListener(e -> abrirRegistro());

        fondo.add(titulo);
        fondo.add(Estilos.espacio(12));
        fondo.add(subtitulo1);
        fondo.add(subtitulo2);
        fondo.add(Estilos.espacio(40));
        fondo.add(txtUsuario);
        fondo.add(Estilos.crearEtiqueta("Usuario"));
        fondo.add(Estilos.espacio(8));
        fondo.add(txtContrasena);
        fondo.add(Estilos.crearEtiqueta("Contraseña"));
        fondo.add(Estilos.espacio(4));
        fondo.add(lblMensaje);
        fondo.add(Estilos.espacio(8));
        fondo.add(btnExplorar);
        fondo.add(Estilos.espacio(14));
        fondo.add(btnInvitado);
        fondo.add(btnCrear);
    }

    /**
     * Crea una línea del subtítulo de bienvenida (blanca, serif y centrada).
     *
     * @param texto texto de la línea
     * @return etiqueta lista para agregar
     */
    private JLabel crearSubtitulo(String texto) {
        JLabel linea = new JLabel(texto);
        linea.setFont(Estilos.fuenteSerif(Font.BOLD, 18));
        linea.setForeground(Color.WHITE);
        linea.setAlignmentX(Component.CENTER_ALIGNMENT);
        return linea;
    }

    /**
     * Revisa los datos y, si son correctos, abre el mapa.
     */
    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            lblMensaje.setText("Escribe tu usuario y contraseña.");
            return;
        }
        if (ControladorMediator.getInstancia().iniciarSesion(usuario, contrasena)) {
            ControladorMediator.getInstancia().mostrarVentana(new FrmMapa());
        } else {
            lblMensaje.setText("Usuario o contraseña incorrectos.");
            txtContrasena.setText("");
        }
    }

    /**
     * Entra sin cuenta, solo para consultar.
     */
    private void entrarComoInvitado() {
        ControladorMediator.getInstancia().iniciarComoInvitado();
        ControladorMediator.getInstancia().mostrarVentana(new FrmMapa());
    }

    /**
     * Abre la pantalla para crear una cuenta.
     */
    private void abrirRegistro() {
        ControladorMediator.getInstancia().mostrarVentana(new FrmRegistro());
    }

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args no se usa
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(()
                -> ControladorMediator.getInstancia().mostrarVentana(new FrmInicio()));
    }
}
