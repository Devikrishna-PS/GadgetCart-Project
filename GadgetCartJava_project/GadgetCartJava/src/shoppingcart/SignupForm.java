package shoppingcart;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class SignupForm extends JFrame {

    private JTextField nameField, emailField, phoneField;
    private JPasswordField passwordField, confirmField;

    public SignupForm() {
        setTitle("GadgetCart - Sign Up");
        setSize(460, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        RoundedPanel card = new RoundedPanel(24);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(380, 480));
        card.setBorder(new EmptyBorder(28, 32, 28, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        int y = 0;

        JLabel title = new JLabel("Create your account");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.TEXT_DARK);
        gbc.gridy = y++; gbc.insets = new Insets(0, 0, 14, 0); card.add(title, gbc);
        gbc.insets = new Insets(6, 0, 6, 0);

        gbc.gridy = y++; card.add(label("Full Name"), gbc);
        nameField = field(); gbc.gridy = y++; card.add(nameField, gbc);

        gbc.gridy = y++; card.add(label("Email"), gbc);
        emailField = field(); gbc.gridy = y++; card.add(emailField, gbc);

        gbc.gridy = y++; card.add(label("Phone"), gbc);
        phoneField = field(); gbc.gridy = y++; card.add(phoneField, gbc);

        gbc.gridy = y++; card.add(label("Password"), gbc);
        passwordField = new JPasswordField(); stylize(passwordField);
        gbc.gridy = y++; card.add(passwordField, gbc);

        gbc.gridy = y++; card.add(label("Confirm Password"), gbc);
        confirmField = new JPasswordField(); stylize(confirmField);
        gbc.gridy = y++; card.add(confirmField, gbc);

        RoundedButton signupBtn = new RoundedButton("Sign Up", UITheme.PRIMARY_ACCENT);
        signupBtn.setPreferredSize(new Dimension(0, 42));
        signupBtn.addActionListener(e -> doSignup());
        gbc.insets = new Insets(18, 0, 8, 0);
        gbc.gridy = y++; card.add(signupBtn, gbc);

        RoundedButton backBtn = new RoundedButton("Back to Login", UITheme.TEXT_MUTED);
        backBtn.setPreferredSize(new Dimension(0, 36));
        backBtn.addActionListener(e -> { new LoginForm().setVisible(true); dispose(); });
        gbc.insets = new Insets(4, 0, 0, 0);
        gbc.gridy = y++; card.add(backBtn, gbc);

        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        stylize(f);
        return f;
    }

    private void stylize(JTextField f) {
        f.setFont(UITheme.FONT_BODY);
        f.setPreferredSize(new Dimension(0, 36));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(4, 10, 4, 10)));
    }

    private void doSignup() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String pwd = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.",
                    "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pwd.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection con = DBConnection.getConnection();
        if (con == null) return;
        String sql = "INSERT INTO users (full_name, email, password, phone, role) VALUES (?, ?, ?, ?, 'CUSTOMER')";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, pwd);
            ps.setString(4, phone);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Account created! Please log in.");
            new LoginForm().setVisible(true);
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not create account:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
