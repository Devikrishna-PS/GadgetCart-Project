package shoppingcart;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.Icon;

/**
 * Draws a product's picture as a circular thumbnail.
 * If Product.getImagePath() points to a real, readable image file on disk
 * (relative to the project's working directory, e.g. "images/iphone_16_pro.jpg"),
 * that photo is shown, cropped into a circle.
 * Otherwise it falls back to the emoji icon on a soft-colored circle,
 * so the app always looks complete even before you add your own photos.
 */
public class ProductIcon implements Icon {

    private final int size;
    private final String emoji;
    private BufferedImage photo; // null if no valid photo found

    public ProductIcon(Product product, int size) {
        this.size = size;
        this.emoji = product.getIcon() == null ? "\uD83D\uDCE6" : product.getIcon();
        String path = product.getImagePath();
        if (path != null && !path.isBlank()) {
            try {
                File f = new File(path);
                if (f.exists() && f.isFile()) {
                    photo = ImageIO.read(f);
                }
            } catch (Exception ignored) {
                photo = null; // any problem reading it -> just use the emoji fallback
            }
        }
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        Ellipse2D circle = new Ellipse2D.Float(x, y, size, size);

        if (photo != null) {
            g2.setClip(circle);
            // scale + center-crop the photo to fill the circle
            int pw = photo.getWidth(), ph = photo.getHeight();
            double scale = Math.max((double) size / pw, (double) size / ph);
            int drawW = (int) Math.ceil(pw * scale);
            int drawH = (int) Math.ceil(ph * scale);
            int dx = x + (size - drawW) / 2;
            int dy = y + (size - drawH) / 2;
            g2.drawImage(photo, dx, dy, drawW, drawH, null);
            g2.setClip(null);
            g2.setColor(new Color(0, 0, 0, 25));
            g2.draw(circle);
        } else {
            g2.setColor(new Color(0xF0, 0xEE, 0xFD));
            g2.fill(circle);
            g2.setFont(UITheme.FONT_ICON_XL.deriveFont((float) (size * 0.5)));
            g2.setColor(UITheme.TEXT_DARK);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int tx = x + (size - fm.stringWidth(emoji)) / 2;
            int ty = y + (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(emoji, tx, ty);
        }
        g2.dispose();
    }

    @Override public int getIconWidth() { return size; }
    @Override public int getIconHeight() { return size; }
}
