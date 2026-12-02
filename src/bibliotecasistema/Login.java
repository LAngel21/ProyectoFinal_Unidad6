/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bibliotecasistema;

/**
 *
 * @author luisz
 */
import java.awt.Color;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class Login extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JButton btnSalir;

    public Login() {
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Sistema de Biblioteca - Inicio de Sesión");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 242, 245));

        JLabel lblTitulo = new JLabel("GESTIÓN DE BIBLIOTECA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(20, 45, 90));
        lblTitulo.setBounds(30, 20, 350, 30);
        panel.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel("Inicia sesión con tus credenciales", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitulo.setForeground(Color.DARK_GRAY);
        lblSubtitulo.setBounds(30, 50, 350, 20);
        panel.add(lblSubtitulo);

        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsuario.setBounds(50, 90, 100, 25);
        panel.add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 185, 195)),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        txtUsuario.setBounds(50, 115, 310, 32);
        panel.add(txtUsuario);

        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassword.setBounds(50, 155, 100, 25);
        panel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 185, 195)),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        txtPassword.setBounds(50, 180, 310, 32);
        txtPassword.addActionListener(e -> iniciarSesion());
        panel.add(txtPassword);

        btnIngresar = new JButton("Ingresar");
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnIngresar.setBackground(new Color(20, 45, 90));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBounds(50, 230, 145, 35);
        btnIngresar.addActionListener(e -> iniciarSesion());
        panel.add(btnIngresar);

        btnSalir = new JButton("Salir");
        btnSalir.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSalir.setBackground(new Color(100, 110, 125));
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setFocusPainted(false);
        btnSalir.setBounds(215, 230, 145, 35);
        btnSalir.addActionListener(e -> System.exit(0));
        panel.add(btnSalir);

        add(panel);
    }

    private void iniciarSesion() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa usuario y contraseña.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "select id_usuario, usuario, nombre_completo, rol, estatus from usuarios where usuario = ? and contrasena = ?";

        try (Connection cn = Conexion.conectar()) {
            if (cn == null) {
                return;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, user);
                ps.setString(2, Conexion.sha256(pass));

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        if (!"ACTIVO".equalsIgnoreCase(rs.getString("estatus"))) {
                            JOptionPane.showMessageDialog(this, "Tu cuenta está INACTIVA. Contacta al administrador.", "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        Sesion.idUsuario = rs.getInt("id_usuario");
                        Sesion.usuario = rs.getString("usuario");
                        Sesion.nombreCompleto = rs.getString("nombre_completo");
                        Sesion.rol = rs.getString("rol");

                        new Menu().setVisible(true);
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de acceso", JOptionPane.ERROR_MESSAGE);
                        txtPassword.setText("");
                        txtPassword.requestFocus();
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error SQL: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
    }
}