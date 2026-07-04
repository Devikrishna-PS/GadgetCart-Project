package shoppingcart;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Card widget for a single product: icon badge, name, rating, price, add-to-cart button. */
public class ProductCard extends RoundedPanel {

    public interface AddToCartListener {
        void onAdd(Product product);
    }

    public ProductCard(Product product, AddToCartListener listener) {
        super(18);
        setLayout(new BorderLayout(0, 6));
        setPreferredSize(new Dimension(220, 260));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // Icon badge - shows a real photo if available, else the emoji fallback
        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        iconWrap.setOpaque(false);
        JLabel iconBadge = new JLabel(new ProductIcon(product, 76));
        iconBadge.setPreferredSize(new Dimension(76, 76));
        iconBadge.setHorizontalAlignment(SwingConstants.CENTER);
        iconBadge.setVerticalAlignment(SwingConstants.CENTER);
        iconWrap.add(iconBadge);
        add(iconWrap, BorderLayout.NORTH);

        // Middle info
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new javax.swing.BoxLayout(info, javax.swing.BoxLayout.Y_AXIS));

        JLabel name = new JLabel("<html><div style='text-align:center;width:170px;'>"
                + product.getName() + "</div></html>");
        name.setFont(UITheme.FONT_HEADING);
        name.setForeground(UITheme.TEXT_DARK);
        name.setAlignmentX(0.5f);
        name.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel category = new JLabel(product.getCategoryName(), SwingConstants.CENTER);
        category.setFont(UITheme.FONT_SMALL);
        category.setForeground(UITheme.TEXT_MUTED);
        category.setAlignmentX(0.5f);

        JLabel rating = new JLabel(starString(product.getRating()) + "  " + product.getRating(),
                SwingConstants.CENTER);
        rating.setFont(UITheme.FONT_SMALL);
        rating.setForeground(new Color(0xF3, 0x9C, 0x12));
        rating.setAlignmentX(0.5f);

        JLabel price = new JLabel(product.getFormattedPrice(), SwingConstants.CENTER);
        price.setFont(UITheme.FONT_PRICE);
        price.setForeground(UITheme.PRIMARY_ACCENT);
        price.setAlignmentX(0.5f);

        JLabel stock = new JLabel(product.getStock() > 0
                ? "In stock (" + product.getStock() + ")" : "Out of stock", SwingConstants.CENTER);
        stock.setFont(UITheme.FONT_SMALL);
        stock.setForeground(product.getStock() > 0 ? UITheme.SUCCESS : UITheme.DANGER);
        stock.setAlignmentX(0.5f);

        info.add(name);
        info.add(javax.swing.Box.createVerticalStrut(2));
        info.add(category);
        info.add(javax.swing.Box.createVerticalStrut(4));
        info.add(rating);
        info.add(javax.swing.Box.createVerticalStrut(4));
        info.add(price);
        info.add(javax.swing.Box.createVerticalStrut(2));
        info.add(stock);
        add(info, BorderLayout.CENTER);

        RoundedButton addBtn = new RoundedButton(
                product.getStock() > 0 ? "Add to Cart" : "Unavailable",
                product.getStock() > 0 ? UITheme.PRIMARY_ACCENT : UITheme.TEXT_MUTED);
        addBtn.setPreferredSize(new Dimension(0, 36));
        addBtn.setEnabled(product.getStock() > 0);
        addBtn.addActionListener(e -> listener.onAdd(product));
        add(addBtn, BorderLayout.SOUTH);
    }

    private String starString(double rating) {
        int full = (int) Math.round(rating);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < full ? "\u2605" : "\u2606");
        return sb.toString();
    }
}
