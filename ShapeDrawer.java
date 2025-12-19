import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class ShapeDrawer extends JComponent {
    private Player.Shape shape;
    private Color color;
    private int size;
    
    public ShapeDrawer(Player.Shape shape, Color color, int size) {
        this.shape = shape;
        this.color = color;
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }
    
    public static String getShapeSymbol(Player.Shape shape) {
        switch (shape) {
            case STAR: return "★";
            case HEART: return "♥";
            case MOON: return "☽";
            case DIAMOND: return "◆";
            case CRESCENT: return "☾";
            case QUATREFOIL: return "✿";
            default: return "?";
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        
        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 50));
        drawShape(g2d, centerX + 2, centerY + 2);
        
        // Draw main shape
        g2d.setColor(color);
        drawShape(g2d, centerX, centerY);
    }
    
    private void drawShape(Graphics2D g2d, int cx, int cy) {
        switch (shape) {
            case STAR:
                drawStar(g2d, cx, cy, size / 2);
                break;
            case HEART:
                drawHeart(g2d, cx, cy, size / 2);
                break;
            case MOON:
                drawMoon(g2d, cx, cy, size / 2);
                break;
            case DIAMOND:
                drawDiamond(g2d, cx, cy, size / 2);
                break;
            case CRESCENT:
                drawCrescent(g2d, cx, cy, size / 2);
                break;
            case QUATREFOIL:
                drawQuatrefoil(g2d, cx, cy, size / 2);
                break;
        }
    }
    
    private void drawStar(Graphics2D g2d, int cx, int cy, int radius) {
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];
        
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 2 + (2 * Math.PI * i / 10);
            int r = (i % 2 == 0) ? radius : radius / 2;
            xPoints[i] = cx + (int) (r * Math.cos(angle));
            yPoints[i] = cy - (int) (r * Math.sin(angle));
        }
        
        g2d.fillPolygon(xPoints, yPoints, 10);
    }
    
    private void drawHeart(Graphics2D g2d, int cx, int cy, int size) {
        GeneralPath heart = new GeneralPath();
        heart.moveTo(cx, cy + size / 4);
        heart.curveTo(cx, cy, cx - size / 2, cy - size / 2, cx - size, cy);
        heart.curveTo(cx - size, cy + size / 4, cx - size / 2, cy + size / 2, cx, cy + size);
        heart.curveTo(cx + size / 2, cy + size / 2, cx + size, cy + size / 4, cx + size, cy);
        heart.curveTo(cx + size / 2, cy - size / 2, cx, cy, cx, cy + size / 4);
        g2d.fill(heart);
    }
    
    private void drawMoon(Graphics2D g2d, int cx, int cy, int radius) {
        Ellipse2D outer = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2);
        Ellipse2D inner = new Ellipse2D.Double(cx - radius / 2, cy - radius, radius * 2, radius * 2);
        Area moon = new Area(outer);
        moon.subtract(new Area(inner));
        g2d.fill(moon);
    }
    
    private void drawDiamond(Graphics2D g2d, int cx, int cy, int size) {
        int[] xPoints = {cx, cx + size, cx, cx - size};
        int[] yPoints = {cy - size, cy, cy + size, cy};
        g2d.fillPolygon(xPoints, yPoints, 4);
    }
    
    private void drawCrescent(Graphics2D g2d, int cx, int cy, int radius) {
        Ellipse2D outer = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2);
        Ellipse2D inner = new Ellipse2D.Double(cx - radius / 3, cy - radius, radius * 1.7, radius * 2);
        Area crescent = new Area(outer);
        crescent.subtract(new Area(inner));
        g2d.fill(crescent);
    }
    
    private void drawQuatrefoil(Graphics2D g2d, int cx, int cy, int radius) {
        Area quatrefoil = new Area();
        int offset = radius / 2;
        quatrefoil.add(new Area(new Ellipse2D.Double(cx - offset - radius / 2, cy - radius / 2, radius, radius)));
        quatrefoil.add(new Area(new Ellipse2D.Double(cx + offset - radius / 2, cy - radius / 2, radius, radius)));
        quatrefoil.add(new Area(new Ellipse2D.Double(cx - radius / 2, cy - offset - radius / 2, radius, radius)));
        quatrefoil.add(new Area(new Ellipse2D.Double(cx - radius / 2, cy + offset - radius / 2, radius, radius)));
        g2d.fill(quatrefoil);
    }
}