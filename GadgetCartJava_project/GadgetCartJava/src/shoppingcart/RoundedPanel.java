package shoppingcart;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** A JPanel with rounded corners and a subtle drop shadow, used as a "card". */
public class RoundedPanel extends JPanel {

    private final int arc;
    private final Color bg;
    private final boolean shadow;

    public RoundedPanel(int arc) {
        this(arc, UITheme.CARD_BG, true);
    }

    public RoundedPanel(int arc, Color bg, boolean shadow) {
        this.arc = arc;
        this.bg = bg;
        this.shadow = shadow;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (shadow) {
            g2.setColor(new Color(0, 0, 0, 18));
            g2.fillRoundRect(3, 5, w - 6, h - 6, arc, arc);
        }
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w - (shadow ? 4 : 0), h - (shadow ? 6 : 0), arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
