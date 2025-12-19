import java.awt.*;

public class Player {
    public enum Shape {
        STAR, HEART, MOON, DIAMOND, CRESCENT, QUATREFOIL
    }
    
    public enum PlayerColor {
        PINK(new Color(255, 105, 180)),
        BLUE(new Color(65, 105, 225)),
        GREEN(new Color(34, 139, 34)),
        PURPLE(new Color(138, 43, 226)),
        BROWN(new Color(139, 69, 19));
        
        private final Color color;
        
        PlayerColor(Color color) {
            this.color = color;
        }
        
        public Color getColor() {
            return color;
        }
    }
    
    private String name;
    private int position;
    private Shape shape;
    private PlayerColor color;
    private int totalPoints;
    
    public Player(String name) {
        this.name = name;
        this.position = 0;
        this.totalPoints = 0;
    }
    
    public Player(String name, Shape shape, PlayerColor color) {
        this.name = name;
        this.position = 0;
        this.shape = shape;
        this.color = color;
        this.totalPoints = 0;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getPosition() {
        return position;
    }
    
    public void setPosition(int position) {
        this.position = position;
    }
    
    public Shape getShape() {
        return shape;
    }
    
    public void setShape(Shape shape) {
        this.shape = shape;
    }
    
    public PlayerColor getColor() {
        return color;
    }
    
    public void setColor(PlayerColor color) {
        this.color = color;
    }
    
    public int getTotalPoints() {
        return totalPoints;
    }
    
    public void addPoints(int points) {
        this.totalPoints += points;
    }
    
    public void resetPoints() {
        this.totalPoints = 0;
    }
    
    @Override
    public String toString() {
        return name + " (Position: " + position + ", Points: " + totalPoints + ")";
    }
}