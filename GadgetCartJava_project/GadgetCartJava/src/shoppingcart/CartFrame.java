package shoppingcart;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class CartFrame extends JDialog {

    private final User currentUser;
    private final MainDashboard parent;
    private JPanel itemsPanel;
    private JLabel totalLabel;
    private List<CartItem> cartItems = new ArrayList<>();

    public CartFrame(User user, MainDashboard parent) {
        super(parent, "Your Cart", true);
        this.currentUser = user;
        this.parent = parent;
        setSize(520, 620);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("\uD83D\uDED2  Your Cart");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        title.setBorder(new EmptyBorder(16, 20, 8, 20));
        add(title, BorderLayout.NORTH);

        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(UITheme.BACKGROUND);
        itemsPanel.setBorder(new EmptyBorder(0, 20, 0, 20));
        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BACKGROUND);
        add(scroll, BorderLayout.CENTER);

        add(buildFooter(), BorderLayout.SOUTH);
        loadCart();
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                new EmptyBorder(14, 20, 16, 20)));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        JLabel totalCaption = new JLabel("Total");
        totalCaption.setFont(UITheme.FONT_BODY);
        totalCaption.setForeground(UITheme.TEXT_MUTED);
        totalLabel = new JLabel("\u20B90.00");
        totalLabel.setFont(UITheme.FONT_TITLE);
        totalLabel.setForeground(UITheme.PRIMARY_ACCENT);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalRow.add(totalCaption, BorderLayout.WEST);
        totalRow.add(totalLabel, BorderLayout.EAST);
        footer.add(totalRow);
        footer.add(Box.createVerticalStrut(12));

        RoundedButton checkoutBtn = new RoundedButton("Proceed to Checkout", UITheme.PRIMARY_ACCENT);
        checkoutBtn.setPreferredSize(new Dimension(0, 44));
        checkoutBtn.setAlignmentX(0.5f);
        checkoutBtn.addActionListener(e -> {
            if (cartItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty.", "Empty Cart",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            new CheckoutFrame(currentUser, this, cartItems).setVisible(true);
        });
        footer.add(checkoutBtn);
        return footer;
    }

    public void loadCart() {
        cartItems.clear();
        itemsPanel.removeAll();
        String sql = "SELECT c.id AS cart_id, c.quantity, p.id, p.name, p.category_id, cat.name AS cname, "
                   + "p.price, p.stock, p.description, p.icon, p.image_path, p.rating FROM cart c "
                   + "JOIN products p ON c.product_id = p.id "
                   + "LEFT JOIN categories cat ON p.category_id = cat.id WHERE c.user_id = ?";
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product(rs.getInt("id"), rs.getString("name"),
                            rs.getInt("category_id"), rs.getString("cname"), rs.getDouble("price"),
                            rs.getInt("stock"), rs.getString("description"), rs.getString("icon"),
                            rs.getString("image_path"), rs.getDouble("rating"));
                    cartItems.add(new CartItem(p, rs.getInt("quantity")));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load cart:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        if (cartItems.isEmpty()) {
            JLabel empty = new JLabel("Your cart is empty. Go add some gadgets!");
            empty.setFont(UITheme.FONT_BODY);
            empty.setForeground(UITheme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(30, 0, 0, 0));
            itemsPanel.add(empty);
        } else {
            for (CartItem item : cartItems) {
                itemsPanel.add(buildRow(item));
                itemsPanel.add(Box.createVerticalStrut(10));
            }
        }
        updateTotal();
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private RoundedPanel buildRow(CartItem item) {
        RoundedPanel row = new RoundedPanel(14);
        row.setLayout(new BorderLayout(10, 0));
        row.setMaximumSize(new Dimension(460, 76));
        row.setPreferredSize(new Dimension(460, 76));
        row.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel icon = new JLabel(new ProductIcon(item.getProduct(), 48));
        row.add(icon, BorderLayout.WEST);

        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(item.getProduct().getName());
        name.setFont(UITheme.FONT_HEADING);
        JLabel price = new JLabel(item.getProduct().getFormattedPrice() + " x " + item.getQuantity()
                + "  =  " + String.format("\u20B9%,.2f", item.getSubtotal()));
        price.setFont(UITheme.FONT_SMALL);
        price.setForeground(UITheme.TEXT_MUTED);
        mid.add(name);
        mid.add(price);
        row.add(mid, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        controls.setOpaque(false);
        JButton minus = smallBtn("-");
        JButton plus = smallBtn("+");
        JButton remove = smallBtn("\u2715");
        remove.setForeground(UITheme.DANGER);
        minus.addActionListener(e -> updateQuantity(item, item.getQuantity() - 1));
        plus.addActionListener(e -> updateQuantity(item, item.getQuantity() + 1));
        remove.addActionListener(e -> updateQuantity(item, 0));
        controls.add(minus);
        controls.add(plus);
        controls.add(remove);
        row.add(controls, BorderLayout.EAST);

        return row;
    }

    private JButton smallBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(UITheme.FONT_BODY);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(30, 30));
        return b;
    }

    private void updateQuantity(CartItem item, int newQty) {
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try {
            if (newQty <= 0) {
                String sql = "DELETE FROM cart WHERE user_id=? AND product_id=?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, currentUser.getId());
                    ps.setInt(2, item.getProduct().getId());
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE cart SET quantity=? WHERE user_id=? AND product_id=?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, newQty);
                    ps.setInt(2, currentUser.getId());
                    ps.setInt(3, item.getProduct().getId());
                    ps.executeUpdate();
                }
            }
            loadCart();
            parent.refreshCartBadge();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not update cart:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) total += item.getSubtotal();
        totalLabel.setText(String.format("\u20B9%,.2f", total));
    }
}
