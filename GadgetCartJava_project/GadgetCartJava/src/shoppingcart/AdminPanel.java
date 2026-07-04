package shoppingcart;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

public class AdminPanel extends JFrame {

    private final User admin;
    private DefaultTableModel productModel;
    private DefaultTableModel orderModel;
    private JTable productTable;

    public AdminPanel(User admin) {
        this.admin = admin;
        setTitle("GadgetCart - Admin Panel");
        setSize(980, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("\uD83D\uDEE0\uFE0F  Admin Panel");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        title.setBorder(new EmptyBorder(16, 20, 8, 20));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BODY);
        tabs.addTab("Products", buildProductTab());
        tabs.addTab("Orders", buildOrdersTab());
        add(tabs, BorderLayout.CENTER);

        loadProducts();
        loadOrders();
    }

    // ---------------- PRODUCTS TAB ----------------
    private JPanel buildProductTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(10, 20, 20, 20));
        panel.setBackground(UITheme.BACKGROUND);

        String[] cols = {"ID", "Name", "Category", "Price", "Stock", "Rating"};
        productModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(productModel);
        productTable.setRowHeight(28);
        productTable.setFont(UITheme.FONT_BODY);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        RoundedButton addBtn = new RoundedButton("+ Add Product", UITheme.SUCCESS);
        addBtn.setPreferredSize(new Dimension(150, 38));
        addBtn.addActionListener(e -> {
            new AddEditProductDialog(this, null).setVisible(true);
            loadProducts();
        });

        RoundedButton editBtn = new RoundedButton("Edit Selected", UITheme.PRIMARY_ACCENT);
        editBtn.setPreferredSize(new Dimension(140, 38));
        editBtn.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a product to edit.");
                return;
            }
            int id = (int) productModel.getValueAt(row, 0);
            new AddEditProductDialog(this, id).setVisible(true);
            loadProducts();
        });

        RoundedButton deleteBtn = new RoundedButton("Delete Selected", UITheme.DANGER);
        deleteBtn.setPreferredSize(new Dimension(150, 38));
        deleteBtn.addActionListener(e -> deleteSelectedProduct());

        btnRow.add(addBtn);
        btnRow.add(editBtn);
        btnRow.add(deleteBtn);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 20, 20, 20));
        panel.setBackground(UITheme.BACKGROUND);

        String[] cols = {"Order ID", "Customer", "Total", "Payment", "Status", "Date"};
        orderModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable orderTable = new JTable(orderModel);
        orderTable.setRowHeight(28);
        orderTable.setFont(UITheme.FONT_BODY);
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        return panel;
    }

    public void loadProducts() {
        productModel.setRowCount(0);
        String sql = "SELECT p.id, p.name, c.name AS cat, p.price, p.stock, p.rating "
                   + "FROM products p LEFT JOIN categories c ON p.category_id=c.id ORDER BY p.id";
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("name"), rs.getString("cat"),
                        String.format("\u20B9%,.2f", rs.getDouble("price")),
                        rs.getInt("stock"), rs.getDouble("rating")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load products:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadOrders() {
        orderModel.setRowCount(0);
        String sql = "SELECT o.id, u.full_name, o.total_amount, o.payment_method, o.status, o.order_date "
                   + "FROM orders o JOIN users u ON o.user_id=u.id ORDER BY o.id DESC";
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orderModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("full_name"),
                        String.format("\u20B9%,.2f", rs.getDouble("total_amount")),
                        rs.getString("payment_method"), rs.getString("status"), rs.getTimestamp("order_date")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load orders:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product to delete.");
            return;
        }
        int id = (int) productModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this product permanently?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadProducts();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not delete (it may be part of past orders):\n"
                    + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
