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
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class Reportes extends JFrame {

    private DefaultTableModel modLibrosSolicitados;
    private DefaultTableModel modPrestamosVencidos;
    private DefaultTableModel modAuditoria;

    public Reportes() {
        inicializarComponentes();
        cargarTodo();
    }

    private void inicializarComponentes() {
        setTitle("Reportes Avanzados y Bitácora de Auditoría");
        setSize(920, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 242, 245));

        JPanel header = new JPanel();
        header.setLayout(null);
        header.setBackground(new Color(20, 45, 90));
        header.setBounds(0, 0, 920, 50);

        JLabel lblEncabezado = new JLabel("REPORTES DE GESTIÓN Y AUDITORÍA DEL SISTEMA", SwingConstants.CENTER);
        lblEncabezado.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblEncabezado.setForeground(Color.WHITE);
        lblEncabezado.setBounds(20, 10, 880, 30);
        header.add(lblEncabezado);
        panel.add(header);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pestanas.setBounds(20, 65, 870, 420);

        modLibrosSolicitados = new DefaultTableModel(
                new Object[]{"Código Barras", "Título", "Autor", "Categoría", "% Disp. Categoría", "Total Préstamos", "Estado"}, 0);
        JTable tblRep1 = new JTable(modLibrosSolicitados);
        tblRep1.setRowHeight(24);
        pestanas.addTab("1. Libros Más Solicitados y Disponibilidad", new JScrollPane(tblRep1));

        modPrestamosVencidos = new DefaultTableModel(
                new Object[]{"ID Préstamo", "Matrícula", "Lector", "Tipo", "Código Barras", "Libro", "Fecha Límite", "Días Retraso", "Estatus"}, 0);
        JTable tblRep2 = new JTable(modPrestamosVencidos);
        tblRep2.setRowHeight(24);
        pestanas.addTab("2. Lectores con Préstamos Activos / Vencidos", new JScrollPane(tblRep2));

        modAuditoria = new DefaultTableModel(
                new Object[]{"ID Mov.", "Tabla", "Operación", "Fecha y Hora", "Usuario MySQL", "Info Anterior", "Info Nueva"}, 0);
        JTable tblAud = new JTable(modAuditoria);
        tblAud.setRowHeight(24);
        pestanas.addTab("3. Auditoría de Cambios", new JScrollPane(tblAud));

        panel.add(pestanas);

        JButton btnActualizar = new JButton("Actualizar Datos");
        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnActualizar.setBackground(new Color(30, 65, 125));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setBounds(20, 498, 170, 35);
        btnActualizar.addActionListener(e -> cargarTodo());
        panel.add(btnActualizar);

        JButton btnCerrar = new JButton("Cerrar Ventana");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCerrar.setBackground(new Color(160, 45, 45));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setBounds(740, 498, 150, 35);
        btnCerrar.addActionListener(e -> this.dispose());
        panel.add(btnCerrar);

        add(panel);
    }

    private void cargarTodo() {
        cargarReporteLibros();
        cargarReporteVencidos();
        cargarAuditoria();
    }

    private void cargarReporteLibros() {
        modLibrosSolicitados.setRowCount(0);
        String sql = "select l.codigo_barras, l.titulo, l.autor, c.nombre as categoria, " +
                     "fn_porcentaje_disponibilidad(c.id_categoria) as disp_pct, " +
                     "count(p.id_prestamo) as total_prestamos, l.estado " +
                     "from libros l " +
                     "inner join categorias c on l.id_categoria = c.id_categoria " +
                     "left join prestamos p on l.id_libro = p.id_libro " +
                     "group by l.id_libro, l.codigo_barras, l.titulo, l.autor, c.id_categoria, c.nombre, l.estado " +
                     "having count(p.id_prestamo) >= 0 " +
                     "order by total_prestamos desc, l.titulo asc";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modLibrosSolicitados.addRow(new Object[]{
                    rs.getString("codigo_barras"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("categoria"),
                    rs.getBigDecimal("disp_pct") + " %",
                    rs.getInt("total_prestamos"),
                    rs.getString("estado")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error en Reporte 1: " + e.getMessage());
        }
    }

    private void cargarReporteVencidos() {
        modPrestamosVencidos.setRowCount(0);
        String sql = "select p.id_prestamo, lec.matricula, lec.nombre_completo as lector, lec.tipo, " +
                     "l.codigo_barras, l.titulo as libro, p.fecha_limite, " +
                     "fn_dias_retraso(p.id_prestamo) as dias_retraso, " +
                     "if(fn_dias_retraso(p.id_prestamo) > 0, 'VENCIDO', 'EN TIEMPO') as estatus " +
                     "from prestamos p " +
                     "inner join lectores lec on p.id_lector = lec.id_lector " +
                     "inner join libros l on p.id_libro = l.id_libro " +
                     "where p.fecha_devolucion is null " +
                     "and exists (select 1 from lectores lec2 where lec2.id_lector = p.id_lector) " +
                     "order by dias_retraso desc, p.fecha_limite asc";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modPrestamosVencidos.addRow(new Object[]{
                    rs.getInt("id_prestamo"),
                    rs.getString("matricula"),
                    rs.getString("lector"),
                    rs.getString("tipo"),
                    rs.getString("codigo_barras"),
                    rs.getString("libro"),
                    rs.getDate("fecha_limite"),
                    rs.getInt("dias_retraso"),
                    rs.getString("estatus")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error en Reporte 2: " + e.getMessage());
        }
    }

    private void cargarAuditoria() {
        modAuditoria.setRowCount(0);
        String sql = "select id_movimiento, tabla_afectada, tipo_operacion, fecha_hora, usuario_responsable, info_anterior, info_nueva " +
                     "from auditoria order by id_movimiento desc";

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modAuditoria.addRow(new Object[]{
                    rs.getInt("id_movimiento"),
                    rs.getString("tabla_afectada"),
                    rs.getString("tipo_operacion"),
                    rs.getTimestamp("fecha_hora"),
                    rs.getString("usuario_responsable"),
                    rs.getString("info_anterior"),
                    rs.getString("info_nueva")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error en Auditoría: " + e.getMessage());
        }
    }
}