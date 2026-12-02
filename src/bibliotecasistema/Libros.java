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
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class Libros extends JFrame {

    private JTextField txtIdLibro;
    private JTextField txtCodigoBarras;
    private JTextField txtIsbn;
    private JTextField txtTitulo;
    private JTextField txtAutor;
    private JTextField txtEditorial;
    private JTextField txtAnio;
    private JComboBox<String> cmbCategoria;
    private JComboBox<String> cmbEstado;

    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnLimpiar;
    private JButton btnCerrar;

    private JTable tblLibros;
    private DefaultTableModel modeloTabla;

    public Libros() {
        inicializarComponentes();
        cargarCategorias();
        cargarLibros();
        txtCodigoBarras.requestFocusInWindow();
    }

    private void inicializarComponentes() {
        setTitle("Gestión de Catálogo de Libros");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 242, 245));

        JPanel header = new JPanel();
        header.setLayout(null);
        header.setBackground(new Color(20, 45, 90));
        header.setBounds(0, 0, 900, 50);

        JLabel lblEncabezado = new JLabel("ADMINISTRACIÓN DE EJEMPLARES Y CÓDIGOS DE BARRAS", SwingConstants.CENTER);
        lblEncabezado.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblEncabezado.setForeground(Color.WHITE);
        lblEncabezado.setBounds(20, 10, 860, 30);
        header.add(lblEncabezado);
        panel.add(header);

        JPanel form = new JPanel();
        form.setLayout(null);
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Datos del Libro"));
        form.setBounds(20, 65, 850, 215);

        txtIdLibro = new JTextField();
        txtIdLibro.setVisible(false);
        form.add(txtIdLibro);

        JLabel lblCB = new JLabel("Código de Barras (Escanear):");
        lblCB.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCB.setBounds(15, 25, 190, 22);
        form.add(lblCB);

        txtCodigoBarras = new JTextField();
        txtCodigoBarras.setFont(new Font("Consolas", Font.BOLD, 14));
        txtCodigoBarras.setBounds(15, 48, 200, 30);
        txtCodigoBarras.addActionListener(e -> txtIsbn.requestFocus());
        form.add(txtCodigoBarras);

        JLabel lblIsbn = new JLabel("ISBN:");
        lblIsbn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblIsbn.setBounds(230, 25, 120, 22);
        form.add(lblIsbn);

        txtIsbn = new JTextField();
        txtIsbn.setBounds(230, 48, 160, 30);
        form.add(txtIsbn);

        JLabel lblTitulo = new JLabel("Título del Libro:");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setBounds(405, 25, 200, 22);
        form.add(lblTitulo);

        txtTitulo = new JTextField();
        txtTitulo.setBounds(405, 48, 425, 30);
        form.add(txtTitulo);

        JLabel lblAutor = new JLabel("Autor:");
        lblAutor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAutor.setBounds(15, 88, 150, 22);
        form.add(lblAutor);

        txtAutor = new JTextField();
        txtAutor.setBounds(15, 110, 250, 30);
        form.add(txtAutor);

        JLabel lblEditorial = new JLabel("Editorial:");
        lblEditorial.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEditorial.setBounds(280, 88, 150, 22);
        form.add(lblEditorial);

        txtEditorial = new JTextField();
        txtEditorial.setBounds(280, 110, 180, 30);
        form.add(txtEditorial);

        JLabel lblAnio = new JLabel("Año:");
        lblAnio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAnio.setBounds(475, 88, 60, 22);
        form.add(lblAnio);

        txtAnio = new JTextField();
        txtAnio.setBounds(475, 110, 75, 30);
        form.add(txtAnio);

        JLabel lblCat = new JLabel("Categoría:");
        lblCat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCat.setBounds(565, 88, 150, 22);
        form.add(lblCat);

        cmbCategoria = new JComboBox<>();
        cmbCategoria.setBounds(565, 110, 265, 30);
        form.add(cmbCategoria);

        JLabel lblEstado = new JLabel("Estado del Ejemplar:");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEstado.setBounds(15, 155, 140, 25);
        form.add(lblEstado);

        cmbEstado = new JComboBox<>(new String[]{"DISPONIBLE", "PRESTADO", "MANTENIMIENTO", "BAJA"});
        cmbEstado.setBounds(150, 155, 160, 30);
        form.add(cmbEstado);

        btnGuardar = new JButton("Registrar Nuevo");
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.setBackground(new Color(25, 115, 65));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setBounds(340, 153, 150, 34);
        btnGuardar.addActionListener(e -> guardarLibro());
        form.add(btnGuardar);

        btnActualizar = new JButton("Guardar Cambios");
        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnActualizar.setBackground(new Color(30, 65, 125));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setEnabled(false);
        btnActualizar.setBounds(505, 153, 155, 34);
        btnActualizar.addActionListener(e -> actualizarLibro());
        form.add(btnActualizar);

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLimpiar.setBackground(new Color(100, 110, 125));
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setBounds(675, 153, 155, 34);
        btnLimpiar.addActionListener(e -> limpiarCampos());
        form.add(btnLimpiar);

        panel.add(form);

        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Código Barras", "ISBN", "Título", "Autor", "Editorial", "Año", "Categoría", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblLibros = new JTable(modeloTabla);
        tblLibros.setRowHeight(24);
        tblLibros.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblLibros.getSelectedRow() != -1) {
                seleccionarFila();
            }
        });

        JScrollPane scroll = new JScrollPane(tblLibros);
        scroll.setBounds(20, 295, 850, 235);
        panel.add(scroll);

        btnCerrar = new JButton("Cerrar Ventana");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCerrar.setBackground(new Color(160, 45, 45));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setBounds(720, 540, 150, 34);
        btnCerrar.addActionListener(e -> this.dispose());
        panel.add(btnCerrar);

        add(panel);
    }

    private void cargarCategorias() {
        cmbCategoria.removeAllItems();
        String sql = "select id_categoria, nombre from categorias order by id_categoria";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbCategoria.addItem(rs.getInt("id_categoria") + " - " + rs.getString("nombre"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar categorías: " + e.getMessage());
        }
    }

    private void cargarLibros() {
        modeloTabla.setRowCount(0);
        String sql = "select l.id_libro, l.codigo_barras, l.isbn, l.titulo, l.autor, l.editorial, l.anio_publicacion, c.nombre as cat, l.estado " +
                     "from libros l inner join categorias c on l.id_categoria = c.id_categoria order by l.id_libro desc";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{
                    rs.getInt("id_libro"),
                    rs.getString("codigo_barras"),
                    rs.getString("isbn"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("editorial"),
                    rs.getInt("anio_publicacion"),
                    rs.getString("cat"),
                    rs.getString("estado")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al listar libros: " + e.getMessage());
        }
    }

    private void guardarLibro() {
        int idCat = Integer.parseInt(cmbCategoria.getSelectedItem().toString().split(" - ")[0]);
        int anio;
        try {
            anio = Integer.parseInt(txtAnio.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El año debe ser numérico.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "insert into libros (codigo_barras, isbn, titulo, autor, editorial, anio_publicacion, id_categoria, estado) values (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, txtCodigoBarras.getText().trim());
            ps.setString(2, txtIsbn.getText().trim());
            ps.setString(3, txtTitulo.getText().trim());
            ps.setString(4, txtAutor.getText().trim());
            ps.setString(5, txtEditorial.getText().trim());
            ps.setInt(6, anio);
            ps.setInt(7, idCat);
            ps.setString(8, cmbEstado.getSelectedItem().toString());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Libro registrado correctamente en el catálogo.");
            limpiarCampos();
            cargarLibros();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error de Validación / BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarLibro() {
        if (txtIdLibro.getText().isEmpty()) {
            return;
        }
        int idLibro = Integer.parseInt(txtIdLibro.getText());
        int idCat = Integer.parseInt(cmbCategoria.getSelectedItem().toString().split(" - ")[0]);
        int anio = Integer.parseInt(txtAnio.getText().trim());

        String sql = "update libros set codigo_barras = ?, isbn = ?, titulo = ?, autor = ?, editorial = ?, anio_publicacion = ?, id_categoria = ?, estado = ? where id_libro = ?";
        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, txtCodigoBarras.getText().trim());
            ps.setString(2, txtIsbn.getText().trim());
            ps.setString(3, txtTitulo.getText().trim());
            ps.setString(4, txtAutor.getText().trim());
            ps.setString(5, txtEditorial.getText().trim());
            ps.setInt(6, anio);
            ps.setInt(7, idCat);
            ps.setString(8, cmbEstado.getSelectedItem().toString());
            ps.setInt(9, idLibro);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Libro actualizado correctamente (movimiento auditado).");
            limpiarCampos();
            cargarLibros();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al Actualizar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void seleccionarFila() {
        int fila = tblLibros.getSelectedRow();
        txtIdLibro.setText(modeloTabla.getValueAt(fila, 0).toString());
        txtCodigoBarras.setText(modeloTabla.getValueAt(fila, 1).toString());
        txtIsbn.setText(modeloTabla.getValueAt(fila, 2).toString());
        txtTitulo.setText(modeloTabla.getValueAt(fila, 3).toString());
        txtAutor.setText(modeloTabla.getValueAt(fila, 4).toString());
        txtEditorial.setText(modeloTabla.getValueAt(fila, 5).toString());
        txtAnio.setText(modeloTabla.getValueAt(fila, 6).toString());
        cmbEstado.setSelectedItem(modeloTabla.getValueAt(fila, 8).toString());

        btnGuardar.setEnabled(false);
        btnActualizar.setEnabled(true);
    }

    private void limpiarCampos() {
        txtIdLibro.setText("");
        txtCodigoBarras.setText("");
        txtIsbn.setText("");
        txtTitulo.setText("");
        txtAutor.setText("");
        txtEditorial.setText("");
        txtAnio.setText("");
        cmbEstado.setSelectedIndex(0);
        tblLibros.clearSelection();
        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        txtCodigoBarras.requestFocusInWindow();
    }
}