package cafe2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.Serializable;

public class ModernCoffeeButton extends JButton implements Serializable {

    // Basic Properties
    private int cornerRadius = 12;
    private boolean shadowEnabled = true;
    private boolean hoverAnimation = true;
    private boolean clickAnimation = true;

    // Color Scheme Properties
    private CoffeeTheme coffeeTheme = CoffeeTheme.ESPRESSO;
    private Color baseColor = new Color(101, 67, 33); // สีกาแฟเอสเพรสโซ
    private Color hoverColor = new Color(139, 92, 48); // สีกาแฟอ่อน
    private Color pressedColor = new Color(62, 39, 20); // สีกาแฟเข้ม
    private Color textColor = Color.WHITE;
    private Color disabledColor = new Color(180, 180, 180);

    // Animation Properties
    private boolean isHovered = false;
    private boolean isPressed = false;
    private float hoverProgress = 0f;
    private Timer animationTimer;

    // Icon Properties
    private String iconText = "";
    private Font iconFont = new Font("Segoe UI Symbol", Font.PLAIN, 16);

    public enum CoffeeTheme {
        ESPRESSO("เอสเพรสโซ", new Color(101, 67, 33), new Color(139, 92, 48), new Color(62, 39, 20)),
        LATTE("ลาเต้", new Color(160, 132, 104), new Color(188, 164, 138), new Color(123, 101, 78)),
        CAPPUCCINO("คาปูชิโน", new Color(139, 115, 85), new Color(168, 145, 117), new Color(111, 92, 68)),
        MOCHA("มอคคา", new Color(92, 51, 23), new Color(123, 69, 31), new Color(62, 34, 15)),
        AMERICANO("อเมริกาโน", new Color(72, 48, 24), new Color(96, 64, 32), new Color(48, 32, 16)),
        MACCHIATO("มาคิอาโต้", new Color(184, 142, 91), new Color(210, 168, 117), new Color(158, 122, 78)),
        GREEN("เขียวชาเขียว", new Color(34, 139, 34), new Color(50, 163, 50), new Color(25, 111, 25)),
        SUCCESS("สำเร็จ", new Color(34, 197, 94), new Color(59, 213, 113), new Color(22, 163, 74)),
        WARNING("เตือน", new Color(245, 158, 11), new Color(251, 191, 36), new Color(217, 119, 6)),
        DANGER("อันตราย", new Color(239, 68, 68), new Color(248, 113, 113), new Color(220, 38, 38)),
        INFO("ข้อมูล", new Color(59, 130, 246), new Color(96, 165, 250), new Color(37, 99, 235)),
        DARK("เข้ม", new Color(55, 65, 81), new Color(75, 85, 99), new Color(31, 41, 55));

        private String displayName;
        private Color base, hover, pressed;

        CoffeeTheme(String displayName, Color base, Color hover, Color pressed) {
            this.displayName = displayName;
            this.base = base;
            this.hover = hover;
            this.pressed = pressed;
        }

        @Override
        public String toString() {
            return displayName;
        }

        public Color getBase() {
            return base;
        }

        public Color getHover() {
            return hover;
        }

        public Color getPressed() {
            return pressed;
        }
    }

    public ModernCoffeeButton() {
        super();
        initializeButton();
        setupEventListeners();
        updateTheme();
    }

    public ModernCoffeeButton(String text) {
        super(text);
        initializeButton();
        setupEventListeners();
        updateTheme();
    }

    private void initializeButton() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);

        // Default font สำหรับข้อความไทย
        setFont(new Font("Tahoma", Font.BOLD, 14));

        // Animation Timer
        animationTimer = new Timer(10, e -> {
            if (isHovered && hoverProgress < 1f) {
                hoverProgress = Math.min(1f, hoverProgress + 0.1f);
                repaint();
            } else if (!isHovered && hoverProgress > 0f) {
                hoverProgress = Math.max(0f, hoverProgress - 0.1f);
                repaint();
            }
        });
    }

    private void setupEventListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled() && hoverAnimation) {
                    isHovered = true;
                    animationTimer.start();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoverAnimation) {
                    isHovered = false;
                    animationTimer.start();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled() && clickAnimation) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (clickAnimation) {
                    isPressed = false;
                    repaint();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // สร้าง button shape
        RoundRectangle2D buttonShape = new RoundRectangle2D.Float(0, 0, width, height, cornerRadius, cornerRadius);

        if (isEnabled()) {
            paintEnabledButton(g2d, buttonShape, width, height);
        } else {
            paintDisabledButton(g2d, buttonShape, width, height);
        }

        // วาดข้อความและไอคอน
        paintText(g2d, width, height);

        g2d.dispose();
    }

    private void paintEnabledButton(Graphics2D g2d, RoundRectangle2D buttonShape, int width, int height) {
        // คำนวณสีปัจจุบันจาก animation
        Color currentColor;
        if (isPressed) {
            currentColor = pressedColor;
        } else {
            currentColor = interpolateColor(baseColor, hoverColor, hoverProgress);
        }

        // วาด shadow
        if (shadowEnabled) {
            paintShadow(g2d, width, height);
        }

        // วาด gradient background
        paintGradientBackground(g2d, buttonShape, currentColor, width, height);

        // วาด highlight เมื่อ hover
        if (hoverProgress > 0) {
            paintHoverHighlight(g2d, buttonShape, width, height);
        }

        // วาด border บางๆ
        paintBorder(g2d, buttonShape);
    }

    private void paintDisabledButton(Graphics2D g2d, RoundRectangle2D buttonShape, int width, int height) {
        g2d.setColor(disabledColor);
        g2d.fill(buttonShape);

        g2d.setColor(disabledColor.darker());
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(buttonShape);
    }

    private void paintShadow(Graphics2D g2d, int width, int height) {
        int shadowOffset = isPressed ? 1 : 3;
        int shadowBlur = isPressed ? 3 : 8;

        for (int i = 0; i < shadowBlur; i++) {
            int alpha = Math.max(5, 40 - (i * 4));
            g2d.setColor(new Color(0, 0, 0, alpha));
            g2d.fillRoundRect(i + shadowOffset, i + shadowOffset,
                    width - (i * 2), height - (i * 2),
                    cornerRadius + i, cornerRadius + i);
        }
    }

    private void paintGradientBackground(Graphics2D g2d, RoundRectangle2D buttonShape, Color currentColor, int width, int height) {
        // Gradient สำหรับ depth
        Color lightColor = brightenColor(currentColor, 0.2f);
        Color darkColor = darkenColor(currentColor, 0.1f);

        GradientPaint gradient = new GradientPaint(
                0, 0, lightColor,
                0, height, darkColor
        );

        g2d.setPaint(gradient);
        g2d.fill(buttonShape);
    }

    private void paintHoverHighlight(Graphics2D g2d, RoundRectangle2D buttonShape, int width, int height) {
        // Overlay highlight
        int alpha = (int) (30 * hoverProgress);
        g2d.setColor(new Color(255, 255, 255, alpha));
        g2d.fill(buttonShape);

        // Top highlight
        RoundRectangle2D highlight = new RoundRectangle2D.Float(
                1, 1, width - 2, height / 3f, cornerRadius - 1, cornerRadius - 1
        );

        alpha = (int) (50 * hoverProgress);
        GradientPaint highlightGradient = new GradientPaint(
                0, 1, new Color(255, 255, 255, alpha),
                0, height / 3f, new Color(255, 255, 255, 0)
        );

        g2d.setPaint(highlightGradient);
        g2d.fill(highlight);
    }

    private void paintBorder(Graphics2D g2d, RoundRectangle2D buttonShape) {
        Color borderColor = isPressed
                ? darkenColor(baseColor, 0.3f)
                : interpolateColor(darkenColor(baseColor, 0.2f), brightenColor(hoverColor, 0.1f), hoverProgress);

        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(buttonShape);
    }

    private void paintText(Graphics2D g2d, int width, int height) {
        // ตั้งค่าสีข้อความ
        if (isEnabled()) {
            g2d.setColor(textColor);
        } else {
            g2d.setColor(textColor.darker());
        }

        String text = getText();
        if (text != null && !text.isEmpty()) {
            // วาดข้อความหลัก
            g2d.setFont(getFont());
            FontMetrics fm = g2d.getFontMetrics();

            int textX = (width - fm.stringWidth(text)) / 2;
            int textY = (height + fm.getAscent() - fm.getDescent()) / 2;

            // Text shadow สำหรับ depth
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.drawString(text, textX + 1, textY + 1);

            // ข้อความจริง
            g2d.setColor(isEnabled() ? textColor : textColor.darker());
            g2d.drawString(text, textX, textY);
        }

        // วาดไอคอน (ถ้ามี)
        if (!iconText.isEmpty()) {
            g2d.setFont(iconFont);
            FontMetrics iconFm = g2d.getFontMetrics();
            int iconX = 10;
            int iconY = (height + iconFm.getAscent() - iconFm.getDescent()) / 2;
            g2d.drawString(iconText, iconX, iconY);
        }
    }

    // Helper methods สำหรับสี
    private Color interpolateColor(Color c1, Color c2, float progress) {
        int red = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * progress);
        int green = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * progress);
        int blue = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * progress);
        return new Color(red, green, blue);
    }

    private Color brightenColor(Color color, float factor) {
        int red = Math.min(255, (int) (color.getRed() * (1 + factor)));
        int green = Math.min(255, (int) (color.getGreen() * (1 + factor)));
        int blue = Math.min(255, (int) (color.getBlue() * (1 + factor)));
        return new Color(red, green, blue);
    }

    private Color darkenColor(Color color, float factor) {
        int red = Math.max(0, (int) (color.getRed() * (1 - factor)));
        int green = Math.max(0, (int) (color.getGreen() * (1 - factor)));
        int blue = Math.max(0, (int) (color.getBlue() * (1 - factor)));
        return new Color(red, green, blue);
    }

    private void updateTheme() {
        if (coffeeTheme != null) {
            baseColor = coffeeTheme.getBase();
            hoverColor = coffeeTheme.getHover();
            pressedColor = coffeeTheme.getPressed();
            repaint();
        }
    }

    // Getters and Setters
    public int getCornerRadius() {
        return cornerRadius;
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public boolean isShadowEnabled() {
        return shadowEnabled;
    }

    public void setShadowEnabled(boolean shadowEnabled) {
        this.shadowEnabled = shadowEnabled;
        repaint();
    }

    public boolean isHoverAnimation() {
        return hoverAnimation;
    }

    public void setHoverAnimation(boolean hoverAnimation) {
        this.hoverAnimation = hoverAnimation;
    }

    public boolean isClickAnimation() {
        return clickAnimation;
    }

    public void setClickAnimation(boolean clickAnimation) {
        this.clickAnimation = clickAnimation;
    }

    public CoffeeTheme getCoffeeTheme() {
        return coffeeTheme;
    }

    public void setCoffeeTheme(CoffeeTheme coffeeTheme) {
        this.coffeeTheme = coffeeTheme;
        updateTheme();
    }

    public Color getBaseColor() {
        return baseColor;
    }

    public void setBaseColor(Color baseColor) {
        this.baseColor = baseColor;
        repaint();
    }

    public Color getHoverColor() {
        return hoverColor;
    }

    public void setHoverColor(Color hoverColor) {
        this.hoverColor = hoverColor;
        repaint();
    }

    public Color getPressedColor() {
        return pressedColor;
    }

    public void setPressedColor(Color pressedColor) {
        this.pressedColor = pressedColor;
        repaint();
    }

    public Color getTextColor() {
        return textColor;
    }

    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        repaint();
    }

    public String getIconText() {
        return iconText;
    }

    public void setIconText(String iconText) {
        this.iconText = iconText;
        repaint();
    }

    // Helper methods สำหรับธีม
    public void setEspressoTheme() {
        setCoffeeTheme(CoffeeTheme.ESPRESSO);
    }

    public void setLatteTheme() {
        setCoffeeTheme(CoffeeTheme.LATTE);
    }

    public void setCappuccinoTheme() {
        setCoffeeTheme(CoffeeTheme.CAPPUCCINO);
    }

    public void setMochaTheme() {
        setCoffeeTheme(CoffeeTheme.MOCHA);
    }

    public void setAmericanoTheme() {
        setCoffeeTheme(CoffeeTheme.AMERICANO);
    }

    public void setMacchiatoTheme() {
        setCoffeeTheme(CoffeeTheme.MACCHIATO);
    }

    public void setSuccessTheme() {
        setCoffeeTheme(CoffeeTheme.SUCCESS);
    }

    public void setWarningTheme() {
        setCoffeeTheme(CoffeeTheme.WARNING);
    }

    public void setDangerTheme() {
        setCoffeeTheme(CoffeeTheme.DANGER);
    }

    public void setInfoTheme() {
        setCoffeeTheme(CoffeeTheme.INFO);
    }


}
