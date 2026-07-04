package shoppingcart;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class LoginForm extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginForm() {
        setTitle("GadgetCart - Login");
        setSize(920, 560);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildBrandPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);
    }

    private JPanel buildBrandPanel() {
        GradientPanel panel = new GradientPanel(UITheme.PRIMARY_ACCENT, UITheme.ACCENT_CYAN);
        panel.setPreferredSize(new Dimension(360, 0));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.insets = new Insets(8, 40, 8, 40);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel logo = new JLabel("\uD83D\uDED2 GadgetCart");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("<html><div style='text-align:center;width:220px;'>"
                + "Today's hottest gadgets, delivered to your door.</div></html>");
        tagline.setFont(UITheme.FONT_BODY);
        tagline.setForeground(new Color(255, 255, 255, 220));
        tagline.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel emoji = new JLabel("\uD83D\uDCF1\uD83D\uDCBB\u2328\uFE0F\uD83C\uDFA7");
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        panel.add(logo);
        panel.add(emoji);
        panel.add(tagline);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        RoundedPanel card = new RoundedPanel(24);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(380, 380));
        card.setBorder(new EmptyBorder(30, 36, 30, 36));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        int y = 0;

        JLabel title = new JLabel("Welcome back");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        gbc.gridy = y++; card.add(title, gbc);

        JLabel sub = new JLabel("Login to continue shopping");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = y++; gbc.insets = new Insets(0, 0, 18, 0); card.add(sub, gbc);

        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridy = y++; card.add(fieldLabel("Email"), gbc);
        emailField = styledField();
        gbc.gridy = y++; card.add(emailField, gbc);

        gbc.gridy = y++; card.add(fieldLabel("Password"), gbc);
        passwordField = new JPasswordField();
        stylize(passwordField);
        gbc.gridy = y++; card.add(passwordField, gbc);

        RoundedButton loginBtn = new RoundedButton("Log In", UITheme.PRIMARY_ACCENT);
        loginBtn.setPreferredSize(new Dimension(0, 42));
        loginBtn.addActionListener(e -> doLogin());
        gbc.insets = new Insets(20, 0, 8, 0);
        gbc.gridy = y++; card.add(loginBtn, gbc);

        JLabel signupLink = new JLabel("<html><center>New here? <span style='color:#6C5CE7;'><b>Create an account</b></span></center></html>");
        signupLink.setHorizontalAlignment(SwingConstants.CENTER);
        signupLink.setFont(UITheme.FONT_SMALL);
        signupLink.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        signupLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                new SignupForm().setVisible(true);
                dispose();
            }
        });
        gbc.insets = new Insets(6, 0, 0, 0);
        gbc.gridy = y++; card.add(signupLink, gbc);

        JLabel hint = new JLabel("<html><center><i>Admin demo login:<br>admin@gadgetcart.com / admin123</i></center></html>");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_MUTED);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(14, 0, 0, 0);
        gbc.gridy = y++; card.add(hint, gbc);

        wrapper.add(card);
        return wrapper;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        stylize(f);
        return f;
    }

    private void stylize(JTextField f) {
        f.setFont(UITheme.FONT_BODY);
        f.setPreferredSize(new Dimension(0, 38));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(4, 10, 4, 10)));
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String pwd = new String(passwordField.getPassword());
        if (email.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.",
                    "Missing info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Connection con = DBConnection.getConnection();
        if (con == null) return;
        String sql = "SELECT id, full_name, email, phone, role FROM users WHERE email=? AND password=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, pwd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User(rs.getInt("id"), rs.getString("full_name"),
                            rs.getString("email"), rs.getString("phone"), rs.getString("role"));
                    JOptionPane.showMessageDialog(this, "Welcome, " + user.getFullName() + "!");
                    new MainDashboard(user).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid email or password.",
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
