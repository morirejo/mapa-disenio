/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion;

import dto.EstadoDTO;
import dto.ONGDTO;
import dto.QuizDTO;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Experiencia;
import model.Pregunta;
import model.Respuesta;

public class FrmAdmin extends JFrame {

    private final ControladorMediator mediator;
    private JComboBox<String> cmbRegiones;

    // Campos Pestaña ONGs
    private JTextField txtNombreOng;
    private JTextField txtContactoOng;
    private JTextArea txtDescOng;

    // Campos Pestaña Quizzes
    private JTextField txtTituloQuiz;
    private JTextField txtPregunta;
    private JTextField txtOpcionCorrecta;
    private JTextField txtOpcion2;
    private JTextField txtOpcion3;
    private JLabel lblContadorPreguntas;
    private final List<Pregunta> preguntasTemporales = new ArrayList<>();

    // Campos Pestaña Moderar Experiencias
    private DefaultListModel<String> modeloListaExp;
    private JList<String> listaExperiencias;

    public FrmAdmin() {
        this.mediator = ControladorMediator.getInstancia();
        configurarVentana();
        inicializarComponentes();
        cargarExperienciasDeRegion();
    }

    private void configurarVentana() {
        setTitle("Explora México - Panel de Administrador");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        JPanel pnlPrincipal = new JPanel(new BorderLayout(15, 15));
        pnlPrincipal.setBackground(new Color(245, 248, 242));
        pnlPrincipal.setBorder(new EmptyBorder(0, 0, 15, 0));
        setContentPane(pnlPrincipal);

        // --- BARRA SUPERIOR ---
        JPanel pnlSuperior = new JPanel(new BorderLayout());
        pnlSuperior.setBackground(new Color(34, 78, 44));
        pnlSuperior.setBorder(new EmptyBorder(14, 25, 14, 25));

        JLabel lblTitulo = new JLabel("PANEL DE ADMINISTRACIÓN");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);

        JButton btnVolverMapa = new JButton("← Volver al Mapa");
        btnVolverMapa.setBackground(new Color(235, 115, 45));
        btnVolverMapa.setForeground(Color.WHITE);
        btnVolverMapa.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnVolverMapa.setFocusPainted(false);
        btnVolverMapa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolverMapa.addActionListener(e -> mediator.mostrarVentana(new FrmMapa()));

        pnlSuperior.add(lblTitulo, BorderLayout.WEST);
        pnlSuperior.add(btnVolverMapa, BorderLayout.EAST);
        pnlPrincipal.add(pnlSuperior, BorderLayout.NORTH);

        // --- SELECTOR DE REGIÓN ---
        JPanel pnlSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 8));
        pnlSelector.setOpaque(false);

        JLabel lblRegion = new JLabel("Seleccionar Región a administrar:");
        lblRegion.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblRegion.setForeground(new Color(34, 78, 44));

        cmbRegiones = new JComboBox<>(new String[]{
            "Región Norte", "Región Centro", "Región Sur", "Región Península"
        });
        cmbRegiones.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cmbRegiones.setPreferredSize(new Dimension(220, 32));
        cmbRegiones.addActionListener(e -> cargarExperienciasDeRegion());

        pnlSelector.add(lblRegion);
        pnlSelector.add(cmbRegiones);

        // --- CONTENEDOR CENTRAL CON PESTAÑAS ---
        JPanel pnlCentro = new JPanel(new BorderLayout(0, 10));
        pnlCentro.setOpaque(false);
        pnlCentro.setBorder(new EmptyBorder(0, 25, 0, 25));
        pnlCentro.add(pnlSelector, BorderLayout.NORTH);

        JTabbedPane tabsAdmin = new JTabbedPane();
        tabsAdmin.setFont(new Font("SansSerif", Font.BOLD, 14));

        tabsAdmin.addTab("Registrar ONG", crearPanelOng());
        tabsAdmin.addTab("Crear Quiz", crearPanelQuiz());
        tabsAdmin.addTab("Moderar Experiencias", crearPanelExperiencias());

        pnlCentro.add(tabsAdmin, BorderLayout.CENTER);
        pnlPrincipal.add(pnlCentro, BorderLayout.CENTER);
    }

    private JPanel crearPanelOng() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNombreOng = new JTextField(25);
        txtContactoOng = new JTextField(25);
        txtDescOng = new JTextArea(4, 25);
        txtDescOng.setLineWrap(true);
        txtDescOng.setWrapStyleWord(true);

        gbc.gridx = 0; gbc.gridy = 0;
        pnl.add(new JLabel("Nombre de la ONG:"), gbc);
        gbc.gridx = 1;
        pnl.add(txtNombreOng, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pnl.add(new JLabel("Contacto (Correo / Web / Tel):"), gbc);
        gbc.gridx = 1;
        pnl.add(txtContactoOng, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pnl.add(new JLabel("Descripción de su labor:"), gbc);
        gbc.gridx = 1;
        pnl.add(new JScrollPane(txtDescOng), gbc);

        JButton btnGuardarOng = new JButton("Guardar ONG en la Región");
        btnGuardarOng.setBackground(new Color(60, 110, 71));
        btnGuardarOng.setForeground(Color.WHITE);
        btnGuardarOng.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnGuardarOng.setPreferredSize(new Dimension(240, 38));
        btnGuardarOng.addActionListener(e -> accionGuardarOng());

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        pnl.add(btnGuardarOng, gbc);

        return pnl;
    }

    private JPanel crearPanelQuiz() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(15, 40, 15, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTituloQuiz = new JTextField(25);
        txtPregunta = new JTextField(25);
        txtOpcionCorrecta = new JTextField(25);
        txtOpcion2 = new JTextField(25);
        txtOpcion3 = new JTextField(25);
        lblContadorPreguntas = new JLabel("Preguntas agregadas al quiz: 0");
        lblContadorPreguntas.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblContadorPreguntas.setForeground(new Color(60, 110, 71));

        gbc.gridx = 0; gbc.gridy = 0; pnl.add(new JLabel("Título del Quiz:"), gbc);
        gbc.gridx = 1; pnl.add(txtTituloQuiz, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnl.add(new JLabel("Enunciado de la pregunta:"), gbc);
        gbc.gridx = 1; pnl.add(txtPregunta, gbc);

        gbc.gridx = 0; gbc.gridy = 2; pnl.add(new JLabel("Respuesta Correcta:"), gbc);
        gbc.gridx = 1; pnl.add(txtOpcionCorrecta, gbc);

        gbc.gridx = 0; gbc.gridy = 3; pnl.add(new JLabel("Opción Incorrecta 1:"), gbc);
        gbc.gridx = 1; pnl.add(txtOpcion2, gbc);

        gbc.gridx = 0; gbc.gridy = 4; pnl.add(new JLabel("Opción Incorrecta 2:"), gbc);
        gbc.gridx = 1; pnl.add(txtOpcion3, gbc);

        gbc.gridx = 1; gbc.gridy = 5; pnl.add(lblContadorPreguntas, gbc);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBotones.setBackground(Color.WHITE);

        JButton btnAddPregunta = new JButton("+ Agregar Pregunta");
        btnAddPregunta.setBackground(new Color(52, 118, 138));
        btnAddPregunta.setForeground(Color.WHITE);
        btnAddPregunta.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAddPregunta.addActionListener(e -> accionAgregarPregunta());

        JButton btnGuardarQuiz = new JButton("Publicar Quiz Completo");
        btnGuardarQuiz.setBackground(new Color(235, 115, 45));
        btnGuardarQuiz.setForeground(Color.WHITE);
        btnGuardarQuiz.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnGuardarQuiz.addActionListener(e -> accionPublicarQuiz());

        pnlBotones.add(btnAddPregunta);
        pnlBotones.add(btnGuardarQuiz);

        gbc.gridx = 1; gbc.gridy = 6;
        pnl.add(pnlBotones, gbc);

        return pnl;
    }

    private JPanel crearPanelExperiencias() {
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(15, 25, 15, 25));

        modeloListaExp = new DefaultListModel<>();
        listaExperiencias = new JList<>(modeloListaExp);
        listaExperiencias.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JButton btnEliminarExp = new JButton("Eliminar Experiencia Seleccionada");
        btnEliminarExp.setBackground(new Color(185, 55, 55));
        btnEliminarExp.setForeground(Color.WHITE);
        btnEliminarExp.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnEliminarExp.addActionListener(e -> accionEliminarExperiencia());

        JPanel pnlSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlSur.setBackground(Color.WHITE);
        pnlSur.add(btnEliminarExp);

        pnl.add(new JLabel("Experiencias registradas en la región seleccionada:"), BorderLayout.NORTH);
        pnl.add(new JScrollPane(listaExperiencias), BorderLayout.CENTER);
        pnl.add(pnlSur, BorderLayout.SOUTH);

        return pnl;
    }

    private void accionGuardarOng() {
        String region = (String) cmbRegiones.getSelectedItem();
        if (txtNombreOng.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Escribe el nombre de la ONG.");
            return;
        }
        mediator.seleccionarEstado(region);
        ONGDTO ong = new ONGDTO();
        ong.setNombreONG(txtNombreOng.getText().trim());
        ong.setContacto(txtContactoOng.getText().trim());
        ong.setDescripcionONG(txtDescOng.getText().trim());

        mediator.agregarONG(region, ong);
        JOptionPane.showMessageDialog(this, "ONG registrada correctamente en " + region + ".");
        txtNombreOng.setText("");
        txtContactoOng.setText("");
        txtDescOng.setText("");
    }

    private void accionAgregarPregunta() {
        if (txtPregunta.getText().isBlank() || txtOpcionCorrecta.getText().isBlank()
                || txtOpcion2.getText().isBlank() || txtOpcion3.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Llena el enunciado y las 3 opciones.");
            return;
        }

        Pregunta p = new Pregunta();
        p.setEnunciado(txtPregunta.getText().trim());

        Respuesta r = new Respuesta();
        String correcta = txtOpcionCorrecta.getText().trim();
        r.setEnunciado(correcta);
        r.setOpciones(Arrays.asList(
                correcta,
                txtOpcion2.getText().trim(),
                txtOpcion3.getText().trim()
        ));
        p.setRespuestaCorrecta(r);

        preguntasTemporales.add(p);
        lblContadorPreguntas.setText("Preguntas agregadas al quiz: " + preguntasTemporales.size());

        txtPregunta.setText("");
        txtOpcionCorrecta.setText("");
        txtOpcion2.setText("");
        txtOpcion3.setText("");
    }

    private void accionPublicarQuiz() {
        String region = (String) cmbRegiones.getSelectedItem();
        if (txtTituloQuiz.getText().isBlank() || preguntasTemporales.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un título y agrega al menos una pregunta.");
            return;
        }
        mediator.seleccionarEstado(region);
        QuizDTO quiz = new QuizDTO();
        quiz.setTituloQuiz(txtTituloQuiz.getText().trim());
        quiz.setPreguntas(new ArrayList<>(preguntasTemporales));

        mediator.registrarQuizEnEstado(region, quiz);
        JOptionPane.showMessageDialog(this, "Quiz publicado en " + region + ".");

        preguntasTemporales.clear();
        txtTituloQuiz.setText("");
        lblContadorPreguntas.setText("Preguntas agregadas al quiz: 0");
    }

    private void cargarExperienciasDeRegion() {
        if (cmbRegiones == null || modeloListaExp == null) return;
        String region = (String) cmbRegiones.getSelectedItem();
        EstadoDTO estado = mediator.seleccionarEstado(region);
        modeloListaExp.clear();

        if (estado != null && estado.getExperiencias() != null) {
            for (Experiencia exp : estado.getExperiencias()) {
                modeloListaExp.addElement(exp.getNombreExperiencia() + " - " + exp.getDescripcionExperiencia());
            }
        }
    }

    private void accionEliminarExperiencia() {
        int index = listaExperiencias.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una experiencia de la lista para eliminar.");
            return;
        }
        String region = (String) cmbRegiones.getSelectedItem();
        mediator.eliminarExperiencia(region, index);
        cargarExperienciasDeRegion();
        JOptionPane.showMessageDialog(this, "Experiencia eliminada.");
    }
}