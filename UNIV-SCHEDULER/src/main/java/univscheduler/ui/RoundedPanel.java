package univscheduler.ui;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {
    private int radius;
    private Color bgColor;
    private boolean hasShadow;

    public RoundedPanel(int radius, Color bgColor) {
        this(radius, bgColor, false);
    }

    public RoundedPanel(int radius, Color bgColor, boolean hasShadow) {
        this.radius = radius;
        this.bgColor = bgColor;
        this.hasShadow = hasShadow;
        setOpaque(false);
        if (hasShadow) setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 8));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (hasShadow) {
            g2.setColor(new Color(0, 0, 0, 20));
            g2.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4, radius, radius);
        }
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, hasShadow ? getWidth() - 8 : getWidth(), hasShadow ? getHeight() - 8 : getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}
