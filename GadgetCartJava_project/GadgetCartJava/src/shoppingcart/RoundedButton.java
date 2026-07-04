package shoppingcart;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/** Flat, rounded-corner button used throughout the app for a modern look. */
public class RoundedButton extends JButton {

    private Color base;
    private Color hover;
    private final int arc;

    public RoundedButton(String text, Color baseColor) {
        this(text, baseColor, baseColor.darker(), 16);
    }

    public RoundedButton(String text, Color baseColor, Color hoverColor, int arc) {
        super(text);
        this.base = baseColor;
        this.hover = hoverColor;
        this.arc = arc;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setFont(UITheme.FONT_BODY);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setBackground(hover); repaint(); }
            @Override public void mouseExited(MouseEvent e) { setBackground(base); repaint(); }
        });
        setBackground(base);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getModel().isRollover() ? hover : base);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
