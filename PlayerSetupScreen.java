import javax.swing.*;
import java.awt.*;
import java.util.*;

public class PlayerSetupScreen extends JFrame {
    private ArrayList<Player> players;
    private HashSet<String> usedCombinations;
    
    public PlayerSetupScreen() {
        players = new ArrayList<>();
        usedCombinations = new HashSet<>();
        
        setTitle("Adventure Path - Setup Players");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 650);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Title Section
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(248, 250, 252));
        
        JLabel titleLabel = new JLabel("Setup Players");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(30, 58, 138));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Choose your characters and colors");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        
        // Player count selection
        JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        countPanel.setBackground(Color.WHITE);
        countPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 2),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel countLabel = new JLabel("Number of players:");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(2, 2, 6, 1);
        JSpinner playerCountSpinner = new JSpinner(spinnerModel);
        playerCountSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        ((JSpinner.DefaultEditor) playerCountSpinner.getEditor()).getTextField().setEditable(false);
        ((JSpinner.DefaultEditor) playerCountSpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);
        playerCountSpinner.setPreferredSize(new Dimension(70, 35));
        
        countPanel.add(countLabel);
        countPanel.add(playerCountSpinner);
        
        // Player setup panel
        JPanel playerSetupPanel = new JPanel();
        playerSetupPanel.setLayout(new BoxLayout(playerSetupPanel, BoxLayout.Y_AXIS));
        playerSetupPanel.setBackground(Color.WHITE);
        
        ArrayList<JTextField> nameFields = new ArrayList<>();
        ArrayList<JComboBox<String>> shapeComboBoxes = new ArrayList<>();
        ArrayList<JComboBox<String>> colorComboBoxes = new ArrayList<>();
        
        Runnable updateFields = () -> {
            playerSetupPanel.removeAll();
            nameFields.clear();
            shapeComboBoxes.clear();
            colorComboBoxes.clear();
            
            int count = (Integer) playerCountSpinner.getValue();
            for (int i = 1; i <= count; i++) {
                JPanel playerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
                playerPanel.setBackground(i % 2 == 0 ? new Color(249, 250, 251) : Color.WHITE);
                playerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                
                JLabel playerLabel = new JLabel("Player " + i);
                playerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                playerLabel.setPreferredSize(new Dimension(80, 30));
                
                JTextField nameField = new JTextField(12);
                nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                nameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
                nameFields.add(nameField);
                
                JComboBox<String> shapeBox = new JComboBox<>();
                shapeBox.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, 
                            int index, boolean isSelected, boolean cellHasFocus) {
                        JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);
                        label.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 24));
                        return label;
                    }
                });
                
                for (Player.Shape s : Player.Shape.values()) {
                    shapeBox.addItem(ShapeDrawer.getShapeSymbol(s));
                }
                shapeBox.insertItemAt("Shape", 0);
                shapeBox.setSelectedIndex(0);
                shapeBox.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
                shapeBox.setPreferredSize(new Dimension(100, 30));
                shapeComboBoxes.add(shapeBox);
                
                JComboBox<String> colorBox = new JComboBox<>();
                for (Player.PlayerColor c : Player.PlayerColor.values()) {
                    colorBox.addItem(c.name());
                }
                colorBox.insertItemAt("Color", 0);
                colorBox.setSelectedIndex(0);
                colorBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                colorBox.setPreferredSize(new Dimension(110, 30));
                colorComboBoxes.add(colorBox);
                
                playerPanel.add(playerLabel);
                playerPanel.add(nameField);
                playerPanel.add(shapeBox);
                playerPanel.add(colorBox);
                playerSetupPanel.add(playerPanel);
            }
            
            playerSetupPanel.revalidate();
            playerSetupPanel.repaint();
        };
        
        playerCountSpinner.addChangeListener(e -> updateFields.run());
        updateFields.run();
        
        JScrollPane scrollPane = new JScrollPane(playerSetupPanel);
        scrollPane.setPreferredSize(new Dimension(650, 320));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 2));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setBackground(new Color(248, 250, 252));
        
        JButton nextButton = new JButton("Start Playing →") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(29, 78, 216));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(37, 99, 235));
                } else {
                    g2d.setColor(new Color(59, 130, 246));
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                super.paintComponent(g);
            }
        };
        nextButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nextButton.setFocusPainted(false);
        nextButton.setBorderPainted(false);
        nextButton.setContentAreaFilled(false);
        nextButton.setForeground(Color.WHITE);
        nextButton.setPreferredSize(new Dimension(220, 50));
        nextButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        nextButton.addActionListener(e -> {
            players.clear();
            usedCombinations.clear();
            
            HashSet<String> tempUsed = new HashSet<>();
            boolean hasConflict = false;
            
            for (int i = 0; i < nameFields.size(); i++) {
                String name = nameFields.get(i).getText().trim();
                if (name.isEmpty()) {
                    name = "Player " + (i + 1);
                }
                
                Player.Shape shape = null;
                Player.PlayerColor color = null;
                
                int shapeIndex = shapeComboBoxes.get(i).getSelectedIndex();
                if (shapeIndex > 0) {
                    shape = Player.Shape.values()[shapeIndex - 1];
                }
                
                int colorIndex = colorComboBoxes.get(i).getSelectedIndex();
                if (colorIndex > 0) {
                    color = Player.PlayerColor.values()[colorIndex - 1];
                }
                
                if (shape == null) {
                    shape = getRandomAvailableShape(tempUsed, color);
                }
                if (color == null) {
                    color = getRandomAvailableColor(tempUsed, shape);
                }
                
                String combination = shape + "_" + color;
                if (tempUsed.contains(combination)) {
                    JOptionPane.showMessageDialog(this,
                        "Player " + (i + 1) + ": " + ShapeDrawer.getShapeSymbol(shape) + " " + color +
                        " is already taken!\nPlease choose different.",
                        "Duplicate Selection",
                        JOptionPane.WARNING_MESSAGE);
                    hasConflict = true;
                    break;
                }
                
                tempUsed.add(combination);
                Player player = new Player(name, shape, color);
                players.add(player);
            }
            
            if (!hasConflict) {
                dispose();
                new GameBoard(players);
            }
        });
        
        buttonPanel.add(nextButton);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(countPanel, BorderLayout.CENTER);
        
        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setBackground(new Color(248, 250, 252));
        centerContainer.add(scrollPane, BorderLayout.CENTER);
        centerContainer.add(buttonPanel, BorderLayout.SOUTH);
        
        mainPanel.add(centerContainer, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private Player.Shape getRandomAvailableShape(HashSet<String> used, Player.PlayerColor color) {
        ArrayList<Player.Shape> available = new ArrayList<>(Arrays.asList(Player.Shape.values()));
        Collections.shuffle(available);
        
        for (Player.Shape shape : available) {
            String combo = shape + "_" + (color != null ? color : "");
            if (!used.contains(combo)) {
                return shape;
            }
        }
        return available.get(0);
    }
    
    private Player.PlayerColor getRandomAvailableColor(HashSet<String> used, Player.Shape shape) {
        ArrayList<Player.PlayerColor> available = new ArrayList<>(Arrays.asList(Player.PlayerColor.values()));
        Collections.shuffle(available);
        
        for (Player.PlayerColor color : available) {
            String combo = (shape != null ? shape : "") + "_" + color;
            if (!used.contains(combo)) {
                return color;
            }
        }
        return available.get(0);
    }
}