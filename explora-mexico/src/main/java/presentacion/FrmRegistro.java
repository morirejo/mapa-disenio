package presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Pantalla para crear una cuenta de estudiante (diseño "crear usuario" de Figma).
 * <p>
 * Pide correo, nombre de usuario y contraseña. Revisa los datos antes de
 * guardar y, si todo sale bien, regresa a la pantalla de inicio de sesión.
 * </p>
 */
public class FrmRegistro extends JFrame {

    private JTextField txtCorreo;
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JLabel lblMensaje;

    /**
     * Crea la pantalla con los campos vacíos.
     */
    public FrmRegistro() {
        configurarVentana();
        inicializarComponentes();
    }

    /**
     * Configura título, tamaño y cierre de la ventana.
     */
    private void configurarVentana() {
        setTitle("Conociendo México - Crear cuenta");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 500);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /**
     * Arma la pantalla: icono de usuario, tres campos y el botón de crear cuenta.
     */
    private void inicializarComponentes() {
        JPanel fondo = new JPanel();
        fondo.setLayout(new BoxLayout(fondo, BoxLayout.Y_AXIS));
        fondo.setBackground(Estilos.VERDE_FORM);
        fondo.setBorder(new EmptyBorder(30, 20, 20, 20));
        setContentPane(fondo);

        txtCorreo = new JTextField();
        Estilos.estilizarCampo(txtCorreo);
        txtUsuario = new JTextField();
        Estilos.estilizarCampo(txtUsuario);
        txtContrasena = new JPasswordField();
        Estilos.estilizarCampo(txtContrasena);

        lblMensaje = new JLabel(" ");
        lblMensaje.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMensaje.setForeground(Color.WHITE);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnCrear = Estilos.crearBoton("crear cuenta", Estilos.VERDE_BOTON);
        btnCrear.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCrear.addActionListener(e -> crearCuenta());
        getRootPane().setDefaultButton(btnCrear);

        JButton btnVolver = Estilos.crearBotonEnlace("Ya tengo cuenta, volver", Color.WHITE);
        btnVolver.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVolver.addActionListener(e -> volver());

        fondo.add(new IconoUsuario());
        fondo.add(Estilos.espacio(18));
        fondo.add(txtCorreo);
        fondo.add(Estilos.crearEtiqueta("correo"));
        fondo.add(Estilos.espacio(8));
        fondo.add(txtUsuario);
        fondo.add(Estilos.crearEtiqueta("Nombre de Usuario"));
        fondo.add(Estilos.espacio(8));
        fondo.add(txtContrasena);
        fondo.add(Estilos.crearEtiqueta("Contraseña"));
        fondo.add(Estilos.espacio(4));
        fondo.add(lblMensaje);
        fondo.add(Estilos.espacio(6));
        fondo.add(btnCrear);
        fondo.add(Estilos.espacio(10));
        fondo.add(btnVolver);
    }

    /**
     * Revisa los datos y guarda la cuenta.
     */
    private void crearCuenta() {
        String correo = txtCorreo.getText().trim();
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        String error = validar(correo, usuario, contrasena);
        if (error != null) {
            lblMensaje.setText(error);
            return;
        }

        boolean ok = ControladorMediator.getInstancia().registrarEstudiante(usuario, correo, contrasena);
        if (ok) {
            JOptionPane.showMessageDialog(this, "¡Cuenta creada! Ya puedes iniciar sesión.");
            volver();
        } else {
            lblMensaje.setText("No se pudo crear la cuenta. Prueba con otro usuario.");
        }
    }

    /**
     * Revisa que los datos del formulario sean correctos.
     *
     * @param correo     correo electrónico
     * @param usuario    nombre de usuario
     * @param contrasena contraseña
     * @return mensaje del primer error encontrado, o null si todo está bien
     */
    private String validar(String correo, String usuario, String contrasena) {
        if (correo.isEmpty() || usuario.isEmpty() || contrasena.isEmpty()) {
            return "Llena todos los campos.";
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            return "Escribe un correo válido.";
        }
        if (contrasena.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        return null;
    }

    /**
     * Regresa a la pantalla de inicio de sesión.
     */
    private void volver() {
        ControladorMediator.getInstancia().mostrarVentana(new FrmInicio());
    }

    /**
     * Dibuja el icono de persona que va arriba del formulario.
     */
    private static class IconoUsuario extends JComponent {

        IconoUsuario() {
            setPreferredSize(new Dimension(60, 60));
            setMaximumSize(new Dimension(60, 60));
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(30, 30, 30));
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(20, 4, 20, 20);
            java.awt.geom.Path2D.Float cuerpo = new java.awt.geom.Path2D.Float();
            cuerpo.moveTo(6, 56);
            cuerpo.lineTo(6, 46);
            cuerpo.quadTo(6, 34, 18, 34);
            cuerpo.lineTo(42, 34);
            cuerpo.quadTo(54, 34, 54, 46);
            cuerpo.lineTo(54, 56);
            cuerpo.closePath();
            g2.draw(cuerpo);
            g2.dispose();
        }
    }
}
