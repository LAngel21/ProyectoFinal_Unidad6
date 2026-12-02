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
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class PrestamosDevoluciones extends JFrame {

    private JTextField txtCodigoBarras;
    private JButton btnBuscar;
    private JLabel lblTituloLibro;
    private JLabel lblAutorCategoria;
    private JLabel lblEstadoLibro;

    private JComboBox<String> cmbLectores;
    private JSpinner spnDias;
    private JTextField txtObservaciones;

    private JButton btnPrestar;
    private JButton btnDevolver;
    private JButton btnLimpiar;
    private JButton btnVolver;

    private JTable tblPrestamosActivos;
    private DefaultTableModel modeloTabla;

    public PrestamosDevoluciones() {
        inicializarComponentes();
        cargarLectores();
        cargarPrestamosActivos();
        txtCodigoBarras.requestFocusInWindow();
    }

    private void inicializarComponentes() {
        setTitle("Préstamos y Devoluciones - Lector de Código de Barras");
        setSize(860, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 242, 245));

        JPanel header = new JPanel();
        header.setLayout(null);
        header.setBackground(new Color(20, 45, 90));
        header.setBounds(0, 0, 860, 55);

        JLabel lblEncabezado = new JLabel("CONTROL DE PRÉSTAMOS Y DEVOLUCIONES (ESCÁNER DE CÓDIGO DE BARRAS)", SwingConstants.CENTER);
        lblEncabezado.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblEncabezado.setForeground(Color.WHITE);
        lblEncabezado.setBounds(20, 12, 820, 30);
        header.add(lblEncabezado);
        panel.add(header);

        JLabel lblEscaner = new JLabel("1. Escanear Código de Barras del Libro:");
        lblEscaner.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEscaner.setForeground(new Color(20, 45, 90));
        lblEscaner.setBounds(25, 70, 280, 25);
        panel.add(lblEscaner);

        txtCodigoBarras = new JTextField();
        txtCodigoBarras.setFont(new Font("Consolas", Font.BOLD, 16));
        txtCodigoBarras.setBorder(BorderFactory.createLineBorder(new Color(20, 45, 90), 2));
        txtCodigoBarras.setBounds(25, 98, 280, 35);
        txtCodigoBarras.addActionListener(e -> buscarLibroPorCodigo());
        panel.add(txtCodigoBarras);

        btnBuscar = new JButton("Buscar Código");
        btnBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBuscar.setBackground(new Color(30, 65, 125));
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFocusPainted(false);
        btnBuscar.setBounds(315, 98, 130, 35);
        btnBuscar.addActionListener(e -> buscarLibroPorCodigo());
        panel.add(btnBuscar);

        JPanel cardLibro = new JPanel();
        cardLibro.setLayout(null);
        cardLibro.setBackground(Color.WHITE);
        cardLibro.setBorder(BorderFactory.createTitledBorder("Datos del Ejemplar Escaneado"));
        cardLibro.setBounds(25, 145, 420, 135);

        lblTituloLibro = new JLabel("Título: [Esperando lectura de código...]");
        lblTituloLibro.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTituloLibro.setBounds(15, 25, 390, 25);
        cardLibro.add(lblTituloLibro);

        lblAutorCategoria = new JLabel("Autor / Categoría: -");
        lblAutorCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAutorCategoria.setBounds(15, 58, 390, 25);
        cardLibro.add(lblAutorCategoria);

        lblEstadoLibro = new JLabel("Estado: SIN CONSULTAR");
        lblEstadoLibro.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEstadoLibro.setForeground(Color.DARK_GRAY);
        lblEstadoLibro.setBounds(15, 92, 390, 25);
        cardLibro.add(lblEstadoLibro);

        panel.add(cardLibro);

        JPanel cardOperacion = new JPanel();
        cardOperacion.setLayout(null);
        cardOperacion.setBackground(Color.WHITE);
        cardOperacion.setBorder(BorderFactory.createTitledBorder("2. Datos de Operación (Préstamo / Devolución)"));
        cardOperacion.setBounds(465, 70, 365, 210);

        JLabel lblLector = new JLabel("Lector (Matrícula - Nombre):");
        lblLector.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLector.setBounds(15, 25, 250, 22);
        cardOperacion.add(lblLector);

        cmbLectores = new JComboBox<>();
        cmbLectores.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbLectores.setBounds(15, 48, 335, 30);
        cardOperacion.add(cmbLectores);

        JLabel lblDias = new JLabel("Días de préstamo:");
        lblDias.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDias.setBounds(15, 88, 130, 22);
        cardOperacion.add(lblDias);

        spnDias = new JSpinner(new SpinnerNumberModel(7, 1, 30, 1));
        spnDias.setFont(new Font("Segoe UI", Font.BOLD, 13));
        spnDias.setBounds(15, 110, 80, 28);
        cardOperacion.add(spnDias);

        JLabel lblObs = new JLabel("Observaciones:");
        lblObs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblObs.setBounds(110, 88, 150, 22);
        cardOperacion.add(lblObs);

        txtObservaciones = new JTextField("Préstamo en mostrador");
        txtObservaciones.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtObservaciones.setBounds(110, 110, 240, 28);
        cardOperacion.add(txtObservaciones);

        btnPrestar = new JButton("Registrar Préstamo");
        btnPrestar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnPrestar.setBackground(new Color(25, 115, 65));
        btnPrestar.setForeground(Color.WHITE);
        btnPrestar.setEnabled(false);
        btnPrestar.setBounds(15, 155, 160, 36);
        btnPrestar.addActionListener(e -> registrarPrestamo());
        cardOperacion.add(btnPrestar);

        btnDevolver = new JButton("Registrar Devolución");
        btnDevolver.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDevolver.setBackground(new Color(180, 95, 20));
        btnDevolver.setForeground(Color.WHITE);
        btnDevolver.setEnabled(false);
        btnDevolver.setBounds(190, 155, 160, 36);
        btnDevolver.addActionListener(e -> registrarDevolucion());
        cardOperacion.add(btnDevolver);

        panel.add(cardOperacion);

        JLabel lblTabla = new JLabel("Préstamos Activos Pendientes de Devolución:");
        lblTabla.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTabla.setForeground(new Color(20, 45, 90));
        lblTabla.setBounds(25, 295, 350, 25);
        panel.add(lblTabla);

        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Código Barras", "Libro", "Matrícula", "Lector", "Fecha Límite", "Días Retraso"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPrestamosActivos = new JTable(modeloTabla);
        tblPrestamosActivos.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(tblPrestamosActivos);
        scroll.setBounds(25, 325, 805, 195);
        panel.add(scroll);

        btnLimpiar = new JButton("Limpiar / Nueva Lectura");
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLimpiar.setBackground(new Color(90, 100, 115));
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setBounds(25, 535, 190, 35);
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        panel.add(btnLimpiar);

        btnVolver = new JButton("Cerrar Ventana");
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVolver.setBackground(new Color(160, 45, 45));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setBounds(680, 535, 150, 35);
        btnVolver.addActionListener(e -> this.dispose());
        panel.add(btnVolver);

        add(panel);
    }

    private void cargarLectores() {
        cmbLectores.removeAllItems();
        String sql = "select matricula, nombre_completo, estatus from lectores order by nombre_completo";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbLectores.addItem(rs.getString("matricula") + " - " + rs.getString("nombre_completo") + " [" + rs.getString("estatus") + "]");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar lectores: " + e.getMessage());
        }
    }

    private void buscarLibroPorCodigo() {
        String codigo = txtCodigoBarras.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escanea o escribe un código de barras.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String call = "{call sp_buscar_libro_codigo(?, ?)}";
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall(call)) {

            cs.setString(1, codigo);
            cs.registerOutParameter(2, Types.BOOLEAN);

            boolean tieneResultados = cs.execute();
            boolean encontrado = cs.getBoolean(2);

            if (encontrado && tieneResultados) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        String titulo = rs.getString("titulo");
                        String autor = rs.getString("autor");
                        String categoria = rs.getString("categoria");
                        String pasillo = rs.getString("ubicacion_pasillo");
                        String estado = rs.getString("estado");

                        lblTituloLibro.setText("Título: " + titulo);
                        lblAutorCategoria.setText("Autor: " + autor + " | Cat: " + categoria + " (" + pasillo + ")");
                        lblEstadoLibro.setText("Estado actual: " + estado);

                        if ("DISPONIBLE".equalsIgnoreCase(estado)) {
                            lblEstadoLibro.setForeground(new Color(25, 115, 65));
                            btnPrestar.setEnabled(true);
                            btnDevolver.setEnabled(false);
                        } else if ("PRESTADO".equalsIgnoreCase(estado)) {
                            lblEstadoLibro.setForeground(new Color(180, 95, 20));
                            btnPrestar.setEnabled(false);
                            btnDevolver.setEnabled(true);
                        } else {
                            lblEstadoLibro.setForeground(Color.RED);
                            btnPrestar.setEnabled(false);
                            btnDevolver.setEnabled(false);
                        }
                    }
                }
            } else {
                lblTituloLibro.setText("Título: NO ENCONTRADO");
                lblAutorCategoria.setText("Autor / Categoría: -");
                lblEstadoLibro.setText("Estado: Código no registrado en la base de datos");
                lblEstadoLibro.setForeground(Color.RED);
                btnPrestar.setEnabled(false);
                btnDevolver.setEnabled(false);
                JOptionPane.showMessageDialog(this, "No se encontró ningún libro con el código: " + codigo, "Sin resultados", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar código: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarPrestamo() {
        String codigo = txtCodigoBarras.getText().trim();
        if (cmbLectores.getSelectedItem() == null) {
            return;
        }
        String seleccion = cmbLectores.getSelectedItem().toString();
        String matricula = seleccion.split(" - ")[0].trim();
        int dias = (int) spnDias.getValue();
        String obs = txtObservaciones.getText().trim();

        String call = "{call sp_registrar_prestamo(?, ?, ?, ?, ?)}";
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall(call)) {

            cs.setString(1, codigo);
            cs.setString(2, matricula);
            cs.setInt(3, Sesion.idUsuario);
            cs.setInt(4, dias);
            cs.setString(5, obs);

            cs.execute();
            JOptionPane.showMessageDialog(this, "Préstamo registrado correctamente.", "Operación Exitosa", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarPrestamosActivos();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Operación Rechazada por Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarDevolucion() {
        String codigo = txtCodigoBarras.getText().trim();

        String call = "{call sp_registrar_devolucion(?, ?, ?)}";
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall(call)) {

            cs.setString(1, codigo);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.registerOutParameter(3, Types.VARCHAR);

            cs.execute();
            int diasRetraso = cs.getInt(2);
            String mensaje = cs.getString(3);

            int tipoAlerta = (diasRetraso > 0) ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE;
            JOptionPane.showMessageDialog(this, mensaje, "Resultado de Devolución", tipoAlerta);

            limpiarFormulario();
            cargarPrestamosActivos();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al Devolver", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarPrestamosActivos() {
        modeloTabla.setRowCount(0);
        String sql = "select p.id_prestamo, l.codigo_barras, l.titulo, lec.matricula, lec.nombre_completo, " +
                     "p.fecha_limite, fn_dias_retraso(p.id_prestamo) as retraso " +
                     "from prestamos p " +
                     "inner join libros l on p.id_libro = l.id_libro " +
                     "inner join lectores lec on p.id_lector = lec.id_lector " +
                     "where p.fecha_devolucion is null " +
                     "order by retraso desc, p.fecha_limite asc";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modeloTabla.addRow(new Object[]{
                    rs.getInt("id_prestamo"),
                    rs.getString("codigo_barras"),
                    rs.getString("titulo"),
                    rs.getString("matricula"),
                    rs.getString("nombre_completo"),
                    rs.getDate("fecha_limite"),
                    rs.getInt("retraso") + " días"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar tabla de préstamos: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtCodigoBarras.setText("");
        lblTituloLibro.setText("Título: [Esperando lectura de código...]");
        lblAutorCategoria.setText("Autor / Categoría: -");
        lblEstadoLibro.setText("Estado: SIN CONSULTAR");
        lblEstadoLibro.setForeground(Color.DARK_GRAY);
        btnPrestar.setEnabled(false);
        btnDevolver.setEnabled(false);
        txtCodigoBarras.requestFocusInWindow();
    }
}