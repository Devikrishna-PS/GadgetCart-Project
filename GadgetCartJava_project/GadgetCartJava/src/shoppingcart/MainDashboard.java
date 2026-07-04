package shoppingcart;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class MainDashboard extends JFrame {

    private final User currentUser;
    private JPanel gridPanel;
    private JTextField searchField;
    private JLabel cartBadge;
    private String activeCategory = "All";
    private List<Product> allProducts = new ArrayList<>();

    public MainDashboard(User user) {
        this.currentUser = user;
        setTitle("GadgetCart - " + user.getFullName());
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);

        loadProducts();
    }

    // ---------------- TOP BAR ----------------
    private JPanel buildTopBar() {
        GradientPanel top = new GradientPanel(UITheme.PRIMARY_DARK, new Color(0x24, 0x26, 0x3B));
        top.setPreferredSize(new Dimension(0, 70));
        top.setLayout(new BorderLayout());
        top.setBorder(new EmptyBorder(0, 24, 0, 24));

        JLabel logo = new JLabel("\uD83D\uDED2 GadgetCart");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        top.add(logo, BorderLayout.WEST);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER));
        center.setOpaque(false);
        searchField = new JTextField(30);
        searchField.setFont(UITheme.FONT_BODY);
        searchField.setPreferredSize(new Dimension(360, 36));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1, true),
                new EmptyBorder(4, 12, 4, 12)));
        searchField.putClientProperty("JTextField.placeholderText", "Search gadgets...");
        searchField.addActionListener(e -> refreshGrid());
        center.add(searchField);
        JButton searchBtn = new JButton("Search");
        styleGhostButton(searchBtn);
        searchBtn.addActionListener(e -> refreshGrid());
        center.add(searchBtn);
        top.add(center, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        JLabel hello = new JLabel("Hi, " + currentUser.getFullName().split(" ")[0]);
        hello.setForeground(Color.WHITE);
        hello.setFont(UITheme.FONT_SMALL);
        right.add(hello);

        if (currentUser.isAdmin()) {
            RoundedButton adminBtn = new RoundedButton("Admin Panel", UITheme.ACCENT_CYAN);
            adminBtn.setPreferredSize(new Dimension(130, 38));
            adminBtn.addActionListener(e -> new AdminPanel(currentUser).setVisible(true));
            right.add(adminBtn);
        }

        RoundedButton cartBtn = new RoundedButton("\uD83D\uDED2 Cart", UITheme.PRIMARY_ACCENT);
        cartBtn.setPreferredSize(new Dimension(100, 38));
        cartBtn.addActionListener(e -> new CartFrame(currentUser, this).setVisible(true));
        cartBadge = new JLabel("0");
        cartBadge.setOpaque(true);
        cartBadge.setBackground(UITheme.DANGER);
        cartBadge.setForeground(Color.WHITE);
        cartBadge.setFont(UITheme.FONT_SMALL);
        cartBadge.setHorizontalAlignment(SwingConstants.CENTER);
        cartBadge.setPreferredSize(new Dimension(20, 20));

        JPanel cartWrap = new JPanel(null);
        cartWrap.setOpaque(false);
        cartWrap.setPreferredSize(new Dimension(100, 38));
        cartBtn.setBounds(0, 0, 100, 38);
        cartBadge.setBounds(78, -6, 22, 22);
        cartWrap.add(cartBadge);
        cartWrap.add(cartBtn);
        right.add(cartWrap);

        RoundedButton logoutBtn = new RoundedButton("Logout", UITheme.TEXT_MUTED);
        logoutBtn.setPreferredSize(new Dimension(90, 38));
        logoutBtn.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
        right.add(logoutBtn);

        top.add(right, BorderLayout.EAST);
        return top;
    }

    private void styleGhostButton(JButton b) {
        b.setFocusPainted(false);
        b.setBackground(new Color(255, 255, 255, 30));
        b.setForeground(Color.WHITE);
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
    }

    // ---------------- SIDEBAR ----------------
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 16, 20, 16));

        JLabel header = new JLabel("CATEGORIES");
        header.setFont(UITheme.FONT_SMALL);
        header.setForeground(UITheme.TEXT_MUTED);
        header.setAlignmentX(0f);
        sidebar.add(header);
        sidebar.add(Box.createVerticalStrut(10));

        String[][] categories = {
            {"All", "\uD83D\uDECD\uFE0F"}, {"Smartphones", "\uD83D\uDCF1"}, {"Laptops", "\uD83D\uDCBB"},
            {"Smartwatches", "\u231A"}, {"Audio", "\uD83C\uDFA7"}, {"Gaming", "\uD83C\uDFAE"},
            {"Cameras", "\uD83D\uDCF7"}, {"Smart Home", "\uD83C\uDFE0"}, {"Accessories", "\uD83D\uDD0C"}
        };

        for (String[] cat : categories) {
            JButton catBtn = new JButton(cat[1] + "  " + cat[0]);
            catBtn.setHorizontalAlignment(SwingConstants.LEFT);
            catBtn.setFont(UITheme.FONT_BODY);
            catBtn.setFocusPainted(false);
            catBtn.setBorderPainted(false);
            catBtn.setContentAreaFilled(false);
            catBtn.setForeground(UITheme.TEXT_DARK);
            catBtn.setAlignmentX(0f);
            catBtn.setMaximumSize(new Dimension(200, 36));
            catBtn.setBorder(new EmptyBorder(8, 10, 8, 10));
            catBtn.addActionListener(e -> {
                activeCategory = cat[0];
                refreshGrid();
            });
            sidebar.add(catBtn);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    // ---------------- CONTENT ----------------
    private JScrollPane buildContentArea() {
        gridPanel = new JPanel(new GridLayout(0, 4, 18, 18));
        gridPanel.setBackground(UITheme.BACKGROUND);
        gridPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(UITheme.BACKGROUND);
        return scroll;
    }

    // ---------------- DATA ----------------
    private void loadProducts() {
        allProducts.clear();
        String sql = "SELECT p.id, p.name, p.category_id, c.name AS category_name, p.price, "
                   + "p.stock, p.description, p.icon, p.image_path, p.rating FROM products p "
                   + "LEFT JOIN categories c ON p.category_id = c.id ORDER BY p.id";
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                allProducts.add(new Product(
                        rs.getInt("id"), rs.getString("name"), rs.getInt("category_id"),
                        rs.getString("category_name"), rs.getDouble("price"), rs.getInt("stock"),
                        rs.getString("description"), rs.getString("icon"), rs.getString("image_path"),
                        rs.getDouble("rating")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load products:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        refreshGrid();
        refreshCartBadge();
    }

    public void refreshGrid() {
        gridPanel.removeAll();
        String query = searchField.getText().trim().toLowerCase();
        for (Product p : allProducts) {
            boolean matchesCategory = activeCategory.equals("All") || activeCategory.equals(p.getCategoryName());
            boolean matchesSearch = query.isEmpty() || p.getName().toLowerCase().contains(query);
            if (matchesCategory && matchesSearch) {
                gridPanel.add(new ProductCard(p, this::addToCart));
            }
        }
        if (gridPanel.getComponentCount() == 0) {
            JLabel empty = new JLabel("No products found.", SwingConstants.CENTER);
            empty.setFont(UITheme.FONT_HEADING);
            empty.setForeground(UITheme.TEXT_MUTED);
            gridPanel.setLayout(new BorderLayout());
            gridPanel.add(empty, BorderLayout.CENTER);
        } else {
            gridPanel.setLayout(new GridLayout(0, 4, 18, 18));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void addToCart(Product product) {
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        String sql = "INSERT INTO cart (user_id, product_id, quantity) VALUES (?, ?, 1) "
                   + "ON CONFLICT(user_id, product_id) DO UPDATE SET quantity = quantity + 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getId());
            ps.setInt(2, product.getId());
            ps.executeUpdate();
            refreshCartBadge();
            JOptionPane.showMessageDialog(this, product.getName() + " added to cart!",
                    "Added", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not add to cart:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshCartBadge() {
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        String sql = "SELECT COALESCE(SUM(quantity),0) AS total FROM cart WHERE user_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) cartBadge.setText(String.valueOf(rs.getInt("total")));
            }
        } catch (SQLException e) {
            // silently ignore badge refresh failure
        }
    }
}
