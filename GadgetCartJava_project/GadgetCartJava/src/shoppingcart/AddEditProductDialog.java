package shoppingcart;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Used for both creating a new product (productId == null) and editing an existing one. */
public class AddEditProductDialog extends JDialog {

    private final Integer productId;
    private JTextField nameField, priceField, stockField, iconField, ratingField, imagePathField;
    private JTextArea descArea;
    private JComboBox<String> categoryBox;
    private Map<String, Integer> categoryMap = new LinkedHashMap<>();

    public AddEditProductDialog(AdminPanel owner, Integer productId) {
        super(owner, productId == null ? "Add Product" : "Edit Product", true);
        this.productId = productId;
        setSize(460, 620);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(UITheme.BACKGROUND);

        RoundedPanel card = new RoundedPanel(20);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(22, 26, 22, 26));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        int y = 0;

        JLabel title = new JLabel(productId == null ? "Add New Product" : "Edit Product");
        title.setFont(UITheme.FONT_HEADING);
        gbc.gridy = y++; gbc.insets = new Insets(0, 0, 12, 0); card.add(title, gbc);
        gbc.insets = new Insets(5, 0, 5, 0);

        gbc.gridy = y++; card.add(label("Product Name"), gbc);
        nameField = textField(); gbc.gridy = y++; card.add(nameField, gbc);

        gbc.gridy = y++; card.add(label("Category"), gbc);
        loadCategories();
        categoryBox = new JComboBox<>(categoryMap.keySet().toArray(new String[0]));
        categoryBox.setFont(UITheme.FONT_BODY);
        gbc.gridy = y++; card.add(categoryBox, gbc);

        gbc.gridy = y++; card.add(label("Price (\u20B9)"), gbc);
        priceField = textField(); gbc.gridy = y++; card.add(priceField, gbc);

        gbc.gridy = y++; card.add(label("Stock"), gbc);
        stockField = textField(); gbc.gridy = y++; card.add(stockField, gbc);

        gbc.gridy = y++; card.add(label("Icon (emoji, e.g. \uD83D\uDCF1)"), gbc);
        iconField = textField(); gbc.gridy = y++; card.add(iconField, gbc);

        gbc.gridy = y++; card.add(label("Photo file path (optional, e.g. images/my_product.jpg)"), gbc);
        imagePathField = textField(); gbc.gridy = y++; card.add(imagePathField, gbc);

        gbc.gridy = y++; card.add(label("Rating (0-5)"), gbc);
        ratingField = textField(); gbc.gridy = y++; card.add(ratingField, gbc);

        gbc.gridy = y++; card.add(label("Description"), gbc);
        descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = y++; card.add(descArea, gbc);

        RoundedButton saveBtn = new RoundedButton(productId == null ? "Add Product" : "Save Changes",
                UITheme.PRIMARY_ACCENT);
        saveBtn.setPreferredSize(new Dimension(0, 42));
        saveBtn.addActionListener(e -> save());
        gbc.gridy = y++; gbc.insets = new Insets(16, 0, 0, 0); card.add(saveBtn, gbc);

        setLayout(new java.awt.BorderLayout());
        add(card, java.awt.BorderLayout.CENTER);

        if (productId != null) loadExisting();
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    private JTextField textField() {
        JTextField f = new JTextField();
        f.setFont(UITheme.FONT_BODY);
        f.setPreferredSize(new Dimension(0, 34));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true), new EmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private void loadCategories() {
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try (PreparedStatement ps = con.prepareStatement("SELECT id, name FROM categories ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) categoryMap.put(rs.getString("name"), rs.getInt("id"));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load categories:\n" + e.getMessage());
        }
    }

    private void loadExisting() {
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        String sql = "SELECT p.*, c.name AS cname FROM products p LEFT JOIN categories c ON p.category_id=c.id WHERE p.id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nameField.setText(rs.getString("name"));
                    priceField.setText(String.valueOf(rs.getDouble("price")));
                    stockField.setText(String.valueOf(rs.getInt("stock")));
                    iconField.setText(rs.getString("icon"));
                    imagePathField.setText(rs.getString("image_path"));
                    ratingField.setText(String.valueOf(rs.getDouble("rating")));
                    descArea.setText(rs.getString("description"));
                    categoryBox.setSelectedItem(rs.getString("cname"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load product:\n" + e.getMessage());
        }
    }

    private void save() {
        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String stockStr = stockField.getText().trim();
        String icon = iconField.getText().trim();
        String imagePath = imagePathField.getText().trim();
        String ratingStr = ratingField.getText().trim();
        String desc = descArea.getText().trim();
        String category = (String) categoryBox.getSelectedItem();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty() || category == null) {
            JOptionPane.showMessageDialog(this, "Please fill in name, price, stock and category.",
                    "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double price;
        int stock;
        double rating;
        try {
            price = Double.parseDouble(priceStr);
            stock = Integer.parseInt(stockStr);
            rating = ratingStr.isEmpty() ? 4.5 : Double.parseDouble(ratingStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price, stock and rating must be numbers.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int categoryId = categoryMap.get(category);
        if (icon.isEmpty()) icon = "\uD83D\uDCE6";

        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try {
            if (productId == null) {
                String sql = "INSERT INTO products (name, category_id, price, stock, description, icon, image_path, rating) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setInt(2, categoryId);
                    ps.setDouble(3, price);
                    ps.setInt(4, stock);
                    ps.setString(5, desc);
                    ps.setString(6, icon);
                    ps.setString(7, imagePath.isEmpty() ? null : imagePath);
                    ps.setDouble(8, rating);
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE products SET name=?, category_id=?, price=?, stock=?, description=?, icon=?, image_path=?, rating=? WHERE id=?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setInt(2, categoryId);
                    ps.setDouble(3, price);
                    ps.setInt(4, stock);
                    ps.setString(5, desc);
                    ps.setString(6, icon);
                    ps.setString(7, imagePath.isEmpty() ? null : imagePath);
                    ps.setDouble(8, rating);
                    ps.setInt(9, productId);
                    ps.executeUpdate();
                }
            }
            JOptionPane.showMessageDialog(this, "Product saved successfully.");
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not save product:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
