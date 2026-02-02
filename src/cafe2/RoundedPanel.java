package cafe2; // เปลี่ยนเป็นชื่อ package ของคุณ

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.io.Serializable;

/**
 * Custom JPanel with rounded corners - JavaBean Component
 */
public class RoundedPanel extends JPanel implements Serializable {
    
   private int arcWidth = 15;
    private int arcHeight = 15;
    private Color borderColor = new Color(255, 255, 255, 100); // ขาวใส
    private int borderThickness = 1;
    private boolean shadowEnabled = true;
    
    // Glass Effect Properties
    private boolean glassEffect = true;
    private int glassOpacity = 80; // 0-255 (80 = ค่อนข้างใส)
    private Color glassColor = new Color(255, 255, 255, 50); // ขาวใสมาก
    private boolean blurEnabled = true;
    private int blurRadius = 10;
    private GlassStyle glassStyle = GlassStyle.LIGHT;
    
    // Gradient properties
    private boolean gradientEnabled = true;
    private Color gradientStartColor = new Color(255, 255, 255, 40);
    private Color gradientEndColor = new Color(255, 255, 255, 10);
    private GradientDirection gradientDirection = GradientDirection.DIAGONAL_DOWN;
    
    public enum GlassStyle {
        LIGHT("สว่าง"),
        DARK("เข้ม"),
        COLORED("สี"),
        FROSTED("แก้วฝ้า");
        
        private String displayName;
        
        GlassStyle(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public enum GradientDirection {
        VERTICAL("แนวตั้ง"),
        HORIZONTAL("แนวนอน"), 
        DIAGONAL_UP("เฉียงขึ้น"),
        DIAGONAL_DOWN("เฉียงลง"),
        RADIAL("วงกลม");
        
        private String displayName;
        
        GradientDirection(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public RoundedPanel() {
        super();
        setOpaque(false);
        setBackground(new Color(255, 255, 255, 20)); // โปร่งใสมาก
        updateGlassStyle();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        
        int width = getWidth();
        int height = getHeight();
        
        // สร้าง rounded rectangle shape
        RoundRectangle2D roundRect = new RoundRectangle2D.Float(0, 0, width, height, arcWidth, arcHeight);
        
        if (glassEffect) {
            paintGlassEffect(g2d, roundRect, width, height);
        } else {
            // วาดแบบปกติ
            paintNormalBackground(g2d, roundRect, width, height);
        }
        
        g2d.dispose();
        super.paintComponent(g);
    }
    
    private void paintGlassEffect(Graphics2D g2d, RoundRectangle2D roundRect, int width, int height) {
        // 1. วาด shadow ก่อน
        if (shadowEnabled) {
            paintSoftShadow(g2d, width, height);
        }
        
        // 2. วาด main glass background
        if (gradientEnabled) {
            Paint gradient = createGlassGradient(width, height);
            g2d.setPaint(gradient);
        } else {
            g2d.setColor(new Color(glassColor.getRed(), glassColor.getGreen(), 
                                 glassColor.getBlue(), glassOpacity));
        }
        g2d.fill(roundRect);
        
        // 3. วาด highlight (แสงสะท้อน)
        paintGlassHighlight(g2d, roundRect, width, height);
        
        // 4. วาด border
        paintGlassBorder(g2d, width, height);
        
        // 5. วาด inner glow (แสงข้างใน)
        if (glassStyle == GlassStyle.FROSTED) {
            paintInnerGlow(g2d, roundRect, width, height);
        }
    }
    
    private void paintNormalBackground(Graphics2D g2d, RoundRectangle2D roundRect, int width, int height) {
        if (shadowEnabled) {
            paintSoftShadow(g2d, width, height);
        }
        
        if (gradientEnabled) {
            Paint gradient = createGradientPaint(width, height);
            g2d.setPaint(gradient);
        } else {
            g2d.setColor(getBackground());
        }
        g2d.fill(roundRect);
        
        if (borderThickness > 0) {
            g2d.setColor(borderColor);
            g2d.setStroke(new BasicStroke(borderThickness));
            g2d.draw(new RoundRectangle2D.Float(borderThickness/2f, borderThickness/2f, 
                    width - borderThickness, height - borderThickness, arcWidth, arcHeight));
        }
    }
    
    private void paintSoftShadow(Graphics2D g2d, int width, int height) {
        // Multi-layer shadow for soft blur effect
        for (int i = 0; i < 8; i++) {
            int offset = i + 1;
            int alpha = Math.max(5, 40 - (i * 4));
            g2d.setColor(new Color(0, 0, 0, alpha));
            g2d.fillRoundRect(offset, offset, width - offset, height - offset, 
                            arcWidth + i, arcHeight + i);
        }
    }
    
    private void paintGlassHighlight(Graphics2D g2d, RoundRectangle2D roundRect, int width, int height) {
        // Top highlight (แสงบนสุด)
        int highlightHeight = height / 3;
        RoundRectangle2D highlight = new RoundRectangle2D.Float(1, 1, width - 2, highlightHeight, 
                                                               arcWidth - 2, arcHeight - 2);
        
        GradientPaint highlightGradient = new GradientPaint(
            0, 0, new Color(255, 255, 255, 60),
            0, highlightHeight, new Color(255, 255, 255, 5)
        );
        
        g2d.setPaint(highlightGradient);
        g2d.fill(highlight);
    }
    
    private void paintGlassBorder(Graphics2D g2d, int width, int height) {
        if (borderThickness > 0) {
            g2d.setColor(borderColor);
            g2d.setStroke(new BasicStroke(borderThickness));
            g2d.drawRoundRect(borderThickness/2, borderThickness/2, 
                            width - borderThickness, height - borderThickness, 
                            arcWidth, arcHeight);
        }
    }
    
    private void paintInnerGlow(Graphics2D g2d, RoundRectangle2D roundRect, int width, int height) {
        // Inner border glow
        for (int i = 0; i < 3; i++) {
            int alpha = 20 - (i * 5);
            g2d.setColor(new Color(255, 255, 255, alpha));
            g2d.setStroke(new BasicStroke(i + 1));
            g2d.drawRoundRect(i + 1, i + 1, width - (i * 2) - 2, height - (i * 2) - 2, 
                            arcWidth - i, arcHeight - i);
        }
    }
    
    private Paint createGlassGradient(int width, int height) {
        Color start = new Color(gradientStartColor.getRed(), gradientStartColor.getGreen(),
                              gradientStartColor.getBlue(), Math.min(glassOpacity + 20, 255));
        Color end = new Color(gradientEndColor.getRed(), gradientEndColor.getGreen(),
                            gradientEndColor.getBlue(), Math.max(glassOpacity - 30, 10));
        
        switch (gradientDirection) {
            case VERTICAL:
                return new GradientPaint(0, 0, start, 0, height, end);
            case HORIZONTAL:
                return new GradientPaint(0, 0, start, width, 0, end);
            case DIAGONAL_UP:
                return new GradientPaint(0, height, start, width, 0, end);
            case DIAGONAL_DOWN:
                return new GradientPaint(0, 0, start, width, height, end);
            case RADIAL:
                Point2D center = new Point2D.Float(width / 2f, height / 2f);
                float radius = Math.max(width, height) / 2f;
                return new RadialGradientPaint(center, radius, 
                    new float[]{0f, 1f}, new Color[]{start, end});
            default:
                return new GradientPaint(0, 0, start, 0, height, end);
        }
    }
    
    private Paint createGradientPaint(int width, int height) {
        switch (gradientDirection) {
            case VERTICAL:
                return new GradientPaint(0, 0, gradientStartColor, 0, height, gradientEndColor);
            case HORIZONTAL:
                return new GradientPaint(0, 0, gradientStartColor, width, 0, gradientEndColor);
            case DIAGONAL_UP:
                return new GradientPaint(0, height, gradientStartColor, width, 0, gradientEndColor);
            case DIAGONAL_DOWN:
                return new GradientPaint(0, 0, gradientStartColor, width, height, gradientEndColor);
            case RADIAL:
                Point2D center = new Point2D.Float(width / 2f, height / 2f);
                float radius = Math.max(width, height) / 2f;
                return new RadialGradientPaint(center, radius, 
                    new float[]{0f, 1f}, new Color[]{gradientStartColor, gradientEndColor});
            default:
                return new GradientPaint(0, 0, gradientStartColor, 0, height, gradientEndColor);
        }
    }
    
    private void updateGlassStyle() {
        switch (glassStyle) {
            case LIGHT:
                glassColor = new Color(255, 255, 255, 50);
                borderColor = new Color(255, 255, 255, 120);
                gradientStartColor = new Color(255, 255, 255, 60);
                gradientEndColor = new Color(255, 255, 255, 20);
                break;
                
            case DARK:
                glassColor = new Color(0, 0, 0, 40);
                borderColor = new Color(255, 255, 255, 80);
                gradientStartColor = new Color(255, 255, 255, 40);
                gradientEndColor = new Color(0, 0, 0, 20);
                break;
                
            case COLORED:
                glassColor = new Color(59, 130, 246, 60); // น้ำเงิน
                borderColor = new Color(147, 197, 253, 100);
                gradientStartColor = new Color(147, 197, 253, 50);
                gradientEndColor = new Color(59, 130, 246, 20);
                break;
                
            case FROSTED:
                glassColor = new Color(248, 250, 252, 80);
                borderColor = new Color(229, 231, 235, 150);
                gradientStartColor = new Color(255, 255, 255, 70);
                gradientEndColor = new Color(243, 244, 246, 40);
                break;
        }
        repaint();
    }
    
    // Getters and Setters
    public int getArcWidth() { return arcWidth; }
    public void setArcWidth(int arcWidth) {
        this.arcWidth = arcWidth;
        repaint();
    }
    
    public int getArcHeight() { return arcHeight; }
    public void setArcHeight(int arcHeight) {
        this.arcHeight = arcHeight;
        repaint();
    }
    
    public Color getBorderColor() { return borderColor; }
    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }
    
    public int getBorderThickness() { return borderThickness; }
    public void setBorderThickness(int borderThickness) {
        this.borderThickness = borderThickness;
        repaint();
    }
    
    public boolean isShadowEnabled() { return shadowEnabled; }
    public void setShadowEnabled(boolean shadowEnabled) {
        this.shadowEnabled = shadowEnabled;
        repaint();
    }
    
    public boolean isGlassEffect() { return glassEffect; }
    public void setGlassEffect(boolean glassEffect) {
        this.glassEffect = glassEffect;
        repaint();
    }
    
    public int getGlassOpacity() { return glassOpacity; }
    public void setGlassOpacity(int glassOpacity) {
        this.glassOpacity = Math.max(0, Math.min(255, glassOpacity));
        repaint();
    }
    
    public Color getGlassColor() { return glassColor; }
    public void setGlassColor(Color glassColor) {
        this.glassColor = glassColor;
        repaint();
    }
    
    public GlassStyle getGlassStyle() { return glassStyle; }
    public void setGlassStyle(GlassStyle glassStyle) {
        this.glassStyle = glassStyle;
        updateGlassStyle();
    }
    
    public boolean isGradientEnabled() { return gradientEnabled; }
    public void setGradientEnabled(boolean gradientEnabled) {
        this.gradientEnabled = gradientEnabled;
        repaint();
    }
    
    public Color getGradientStartColor() { return gradientStartColor; }
    public void setGradientStartColor(Color gradientStartColor) {
        this.gradientStartColor = gradientStartColor;
        repaint();
    }
    
    public Color getGradientEndColor() { return gradientEndColor; }
    public void setGradientEndColor(Color gradientEndColor) {
        this.gradientEndColor = gradientEndColor;
        repaint();
    }
    
    public GradientDirection getGradientDirection() { return gradientDirection; }
    public void setGradientDirection(GradientDirection gradientDirection) {
        this.gradientDirection = gradientDirection;
        repaint();
    }
    
    // Helper methods
    public void setLightGlass() { setGlassStyle(GlassStyle.LIGHT); }
    public void setDarkGlass() { setGlassStyle(GlassStyle.DARK); }
    public void setColoredGlass() { setGlassStyle(GlassStyle.COLORED); }
    public void setFrostedGlass() { setGlassStyle(GlassStyle.FROSTED); }
}