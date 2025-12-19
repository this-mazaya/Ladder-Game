import javax.swing.*;
import java.awt.*;


public class WelcomeScreen extends JFrame {
    
    public WelcomeScreen() {
        setTitle("Adventure Path - Welcome");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(139, 92, 246),
                    0, getHeight(), new Color(59, 130, 246)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Decorative circles
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillOval(-50, -50, 200, 200);
                g2d.fillOval(getWidth() - 150, -50, 200, 200);
                g2d.fillOval(-100, getHeight() - 150, 250, 250);
                g2d.fillOval(getWidth() - 100, getHeight() - 150, 200, 200);
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        // Title
        JLabel titleLabel = new JLabel("Adventure Path");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 64));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Race to Victory!");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Description
        JLabel descLabel = new JLabel("<html><center>Roll the dice, navigate the path,<br>and use shortcuts to win the race!</center></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descLabel.setForeground(new Color(255, 255, 255, 180));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Start Button
        JButton startButton = new JButton("Start Game") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(5, 150, 105),
                        0, getHeight(), new Color(4, 120, 87));
                    g2d.setPaint(gp);
                } else if (getModel().isRollover()) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(16, 185, 129),
                        0, getHeight(), new Color(5, 150, 105));
                    g2d.setPaint(gp);
                } else {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(34, 197, 94),
                        0, getHeight(), new Color(22, 163, 74));
                    g2d.setPaint(gp);
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Shine effect
                g2d.setColor(new Color(255, 255, 255, 40));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 15, 15);
                
                super.paintComponent(g);
            }
        };
        startButton.setFont(new Font("Segoe UI", Font.BOLD, 28));
        startButton.setFocusPainted(false);
        startButton.setBorderPainted(false);
        startButton.setContentAreaFilled(false);
        startButton.setForeground(Color.WHITE);
        startButton.setPreferredSize(new Dimension(300, 70));
        startButton.setMaximumSize(new Dimension(300, 70));
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> {
            dispose();
            new PlayerSetupScreen();
        });
        
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(subtitleLabel);
        contentPanel.add(Box.createVerticalStrut(40));
        contentPanel.add(descLabel);
        contentPanel.add(Box.createVerticalStrut(60));
        contentPanel.add(startButton);
        
        mainPanel.add(contentPanel);
        add(mainPanel);
        
        setVisible(true);
    }
}