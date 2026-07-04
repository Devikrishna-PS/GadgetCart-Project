package shoppingcart;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class CheckoutFrame extends JDialog {

    private final User currentUser;
    private final CartFrame cartFrame;
    private final List<CartItem> items;
    private JTextArea addressArea;
    private JComboBox<String> paymentBox;

    public CheckoutFrame(User user, CartFrame cartFrame, List<CartItem> items) {
        super(cartFrame, "Checkout", true);
        this.currentUser = user;
        this.cartFrame = cartFrame;
        this.items = items;
        setSize(460, 500);
        setLocationRelativeTo(cartFrame);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        RoundedPanel card = new RoundedPanel(20);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(400, 420));
        card.setBorder(new EmptyBorder(24, 26, 24, 26));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        int y = 0;

        JLabel title = new JLabel("Complete your order");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.TEXT_DARK);
        gbc.gridy = y++; gbc.insets = new Insets(0, 0, 14, 0); card.add(title, gbc);
        gbc.insets = new Insets(6, 0, 6, 0);

        double runningTotal = 0;
        for (CartItem it : items) runningTotal += it.getSubtotal();
        final double total = runningTotal;
        JLabel totalLabel = new JLabel("Order Total: " + String.format("\u20B9%,.2f", total));
        totalLabel.setFont(UITheme.FONT_PRICE);
        totalLabel.setForeground(UITheme.PRIMARY_ACCENT);
        gbc.gridy = y++; gbc.insets = new Insets(0, 0, 14, 0); card.add(totalLabel, gbc);
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel addrLabel = new JLabel("Delivery Address");
        addrLabel.setFont(UITheme.FONT_SMALL);
        addrLabel.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = y++; card.add(addrLabel, gbc);

        addressArea = new JTextArea(4, 20);
        addressArea.setFont(UITheme.FONT_BODY);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(8, 8, 8, 8)));
        gbc.gridy = y++; card.add(addressArea, gbc);

        JLabel payLabel = new JLabel("Payment Method");
        payLabel.setFont(UITheme.FONT_SMALL);
        payLabel.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = y++; gbc.insets = new Insets(14, 0, 6, 0); card.add(payLabel, gbc);
        gbc.insets = new Insets(6, 0, 6, 0);

        paymentBox = new JComboBox<>(new String[]{"Credit / Debit Card", "UPI", "Net Banking", "Cash on Delivery"});
        paymentBox.setFont(UITheme.FONT_BODY);
        gbc.gridy = y++; card.add(paymentBox, gbc);

        RoundedButton placeOrderBtn = new RoundedButton("Place Order", UITheme.SUCCESS);
        placeOrderBtn.setPreferredSize(new Dimension(0, 44));
        placeOrderBtn.addActionListener(e -> placeOrder(total));
        gbc.gridy = y++; gbc.insets = new Insets(20, 0, 0, 0); card.add(placeOrderBtn, gbc);

        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);
    }

    private void placeOrder(double total) {
        String address = addressArea.getText().trim();
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a delivery address.",
                    "Missing Address", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String payment = (String) paymentBox.getSelectedItem();

        Connection con = DBConnection.getConnection();
        if (con == null) return;
        try {
            con.setAutoCommit(false);
            int orderId;
            String orderSql = "INSERT INTO orders (user_id, total_amount, address, payment_method, status) "
                             + "VALUES (?, ?, ?, ?, 'Placed')";
            try (PreparedStatement ps = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, currentUser.getId());
                ps.setDouble(2, total);
                ps.setString(3, address);
                ps.setString(4, payment);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    orderId = keys.getInt(1);
                }
            }

            String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                for (CartItem item : items) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, item.getProduct().getId());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getProduct().getPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            try (PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE user_id=?")) {
                ps.setInt(1, currentUser.getId());
                ps.executeUpdate();
            }

            con.commit();
            con.setAutoCommit(true);

            JOptionPane.showMessageDialog(this,
                    "\uD83C\uDF89 Order #" + orderId + " placed successfully!\nThank you for shopping with GadgetCart.",
                    "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);

            cartFrame.loadCart();
            dispose();
        } catch (SQLException e) {
            try { con.rollback(); con.setAutoCommit(true); } catch (SQLException ignored) {}
            JOptionPane.showMessageDialog(this, "Order failed:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
