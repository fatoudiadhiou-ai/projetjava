package univscheduler.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ModernButton extends JButton {
    private Color baseColor;
    private Color hoverColor;
    private Color pressColor;
    private Color currentColor;
    private int radius = 8;

    public ModernButton(String text, Color baseColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = baseColor.brighter();
        this.pressColor = baseColor.darker();
        this.currentColor = baseColor;
        setup();
    }

    public ModernButton(String text) {
        this(text, new Color(25, 82, 157));
    }

    private void setup() {
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width + 20, 36));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { currentColor = hoverColor; repaint(); }
            @Override public void mouseExited(MouseEvent e)  { currentColor = baseColor;  repaint(); }
            @Override public void mousePressed(MouseEvent e) { currentColor = pressColor; repaint(); }
            @Override public void mouseReleased(MouseEvent e){ currentColor = hoverColor; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? currentColor : Color.LIGHT_GRAY);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }

    public static ModernButton danger(String text) {
        return new ModernButton(text, new Color(220, 53, 69));
    }

    public static ModernButton success(String text) {
        return new ModernButton(text, new Color(40, 167, 69));
    }

    public static ModernButton secondary(String text) {
        ModernButton btn = new ModernButton(text, new Color(108, 117, 125));
        return btn;
    }

    public static ModernButton warning(String text) {
        return new ModernButton(text, new Color(255, 140, 0));
    }
}
