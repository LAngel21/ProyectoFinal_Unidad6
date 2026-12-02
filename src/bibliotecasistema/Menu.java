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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class Menu extends JFrame {

    private JButton btnPrestamos;
    private JButton btnLibros;
    private JButton btnReportes;
    private JButton btnCerrarSesion;

    public Menu() {
        inicializarComponentes();
        aplicarPermisosPorRol();
    }

    private void inicializarComponentes() {
        setTitle("Sistema de Gestión de Biblioteca - Menú Principal");
        setSize(520, 410);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 242, 245));

        JPanel header = new JPanel();
        header.setLayout(null);
        header.setBackground(new Color(20, 45, 90));
        header.setBounds(0, 0, 520, 80);

        JLabel lblTitulo = new JLabel("PANEL PRINCIPAL DE BIBLIOTECA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setBounds(20, 12, 480, 28);
        header.add(lblTitulo);

        String infoUsuario ="Rol: " + Sesion.rol;
        JLabel lblSesion = new JLabel(infoUsuario, SwingConstants.CENTER);
        lblSesion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSesion.setForeground(new Color(200, 220, 255));
        lblSesion.setBounds(20, 44, 480, 22);
        header.add(lblSesion);

        panel.add(header);

        btnPrestamos = crearBotonMenu("Préstamos y Devoluciones (Lector de Barras)", 110);
        btnPrestamos.addActionListener(e -> new PrestamosDevoluciones().setVisible(true));
        panel.add(btnPrestamos);

        btnLibros = crearBotonMenu("Gestión de Catálogo de Libros", 170);
        btnLibros.addActionListener(e -> new Libros().setVisible(true));
        panel.add(btnLibros);

        btnReportes = crearBotonMenu("Reportes Avanzados y Auditoría", 230);
        btnReportes.addActionListener(e -> new Reportes().setVisible(true));
        panel.add(btnReportes);

        btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCerrarSesion.setBackground(new Color(160, 45, 45));
        btnCerrarSesion.setForeground(Color.WHITE);
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.setBounds(160, 305, 200, 38);
        btnCerrarSesion.addActionListener(e -> {
            new Login().setVisible(true);
            this.dispose();
        });
        panel.add(btnCerrarSesion);

        add(panel);
    }

    private JButton crearBotonMenu(String texto, int y) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(30, 65, 125));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(15, 35, 75)));
        btn.setBounds(75, y, 370, 44);
        return btn;
    }

    private void aplicarPermisosPorRol() {
        String rol = (Sesion.rol != null) ? Sesion.rol.toUpperCase() : "";

        switch (rol) {
            case "ADMIN":
                btnPrestamos.setEnabled(true);
                btnLibros.setEnabled(true);
                btnReportes.setEnabled(true);
                break;

            case "BIBLIOTECARIO":
                btnPrestamos.setEnabled(true);
                btnLibros.setEnabled(false);
                btnLibros.setText("Gestión de Libros");
                btnReportes.setEnabled(true);
                break;

            case "CONSULTA":
                btnPrestamos.setEnabled(false);
                btnPrestamos.setText("Préstamos y Devoluciones");
                btnLibros.setEnabled(false);
                btnLibros.setText("Gestión de Libros");
                btnReportes.setEnabled(true);
                break;

            default:
                btnPrestamos.setEnabled(false);
                btnLibros.setEnabled(false);
                btnReportes.setEnabled(false);
                break;
        }
    }
}