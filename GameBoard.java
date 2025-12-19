import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.Queue;

public class GameBoard extends JFrame {
    private JPanel boardPanel;
    private JButton rollDiceButton;
    private JLabel currentPlayerLabel;
    private JPanel dicePanel;
    private JLabel diceLabel;
    private JLabel messageLabel;
    
    private Queue<Player> playerQueue;
    private ArrayList<Player> allPlayers;
    private Player currentPlayer;
    private Random random;

    private static final int MIN_POINT_NODES = 4;private static final int MAX_POINT_NODES = 7;
    
    private ArrayList<GraphNode> nodes;
    private HashSet<String> usedCombinations;
    
    private static final int TOTAL_NODES = 30;
    private static final int[] PRIME_NUMBERS = {2, 3, 5};
    
    private Timer animationTimer;
    private int animationStep;
    private int targetPosition;
    private boolean isAnimating;
    private boolean usedShortcutThisTurn;

    private JButton playButton;
    private JPanel scorePanel;

    public GameBoard(ArrayList<Player> playerList) {
        playerQueue = new LinkedList<>();
        allPlayers = new ArrayList<>(playerList);
        random = new Random();
        usedCombinations = new HashSet<>();
        nodes = new ArrayList<>();
        isAnimating = false;
        
        // Initialize player queue
        for (Player player : allPlayers) {
            playerQueue.offer(player);
        }
        
        if (!playerQueue.isEmpty()) {
            currentPlayer = playerQueue.peek();
        }
        
        // Play background music
        AudioManager.getInstance().playBackgroundMusic("default");
        
        setTitle("Adventure Path - Board Game");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(248, 250, 252));
        
        createNodes();
        generateRandomNodePoints();
        createMainUI();
        
        // Set current player name
        if (currentPlayer != null) {
            currentPlayerLabel.setText(currentPlayer.getName());
            rollDiceButton.setEnabled(true);
        }
        
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void createNodes() {
        int centerX = 500;
        int centerY = 350;
        int radiusX = 380;
        int radiusY = 260;
        
        // Create all nodes first
        for (int i = 0; i < TOTAL_NODES; i++) {
            double progress = i / (double) (TOTAL_NODES - 1);
            double angle = progress * 3 * Math.PI - Math.PI / 2;
            double spiral = 0.25 + Math.pow(progress, 0.55) * 0.75;
            
            int x = centerX + (int) (radiusX * spiral * Math.cos(angle));
            int y = centerY + (int) (radiusY * spiral * Math.sin(angle));
            
            GraphNode node = new GraphNode(i, new Point(x, y));
            nodes.add(node);
        }
        
        // Add normal edges between consecutive nodes
        for (int i = 0; i < TOTAL_NODES - 1; i++) {
            nodes.get(i).addEdge(new GraphNode.Edge(nodes.get(i + 1), false));
        }

        generateRandomShortcuts();
    }
    
    private void createNodesWithShortcuts() {
        nodes.clear();
        Random rand = new Random();

        // 1️⃣ Buat node
        for (int i = 0; i < TOTAL_NODES; i++) {
            nodes.add(new GraphNode(i));
        }

        // 2️⃣ Buat edge default (ke node berikutnya)
        for (int i = 0; i < TOTAL_NODES - 1; i++) {
            nodes.get(i).addEdge(new GraphNode.Edge(nodes.get(i + 1), false));
        }

        // 3️⃣ Generate shortcut secara acak
        for (int i = 0; i < TOTAL_NODES - 1; i++) {
            if (rand.nextDouble() < 0.25) { // 25% kemungkinan shortcut
                int targetIndex = i + 1 + rand.nextInt(TOTAL_NODES - i - 1); // target selalu di depan
                nodes.get(i).addEdge(new GraphNode.Edge(nodes.get(targetIndex), true));
            }
        }

        // 4️⃣ Opsional: debug, lihat shortcut yang dibuat
        nodes.forEach(n -> n.getEdges().forEach(e -> {
            if (e.isShortcut()) {
                System.out.println("Shortcut: Node " + n.getId() + " -> Node " + e.getTarget().getId());
            }
        }));
    }


    private void generateRandomShortcuts() {
        Random rand = new Random();
        int shortcutCount = 5;

        HashSet<Integer> usedFrom = new HashSet<>();

        for (int i = 0; i < shortcutCount; i++) {
            int from;
            int to;

            do {
                from = rand.nextInt(TOTAL_NODES - 10) + 1;
            } while (usedFrom.contains(from));

            to = from + rand.nextInt(5) + 5;
            if (to >= TOTAL_NODES) continue;

            usedFrom.add(from);
            nodes.get(from).addEdge(new GraphNode.Edge(nodes.get(to), true));
        }
    }


  private void generateRandomNodePoints() {
        for (GraphNode n : nodes) {
            n.clearPoint();
        }

        Random rand = new Random();

        // jumlah node yang punya poin (misal 20%)
        int pointNodeCount = rand.nextInt(MAX_POINT_NODES - MIN_POINT_NODES + 1) + MIN_POINT_NODES;


        HashSet<Integer> usedIndexes = new HashSet<>();

        for (int i = 0; i < pointNodeCount; i++) {
            int index;
            do {
                index = rand.nextInt(TOTAL_NODES - 2) + 1; 
            } while (usedIndexes.contains(index));

            usedIndexes.add(index);

            int value = rand.nextInt(91) + 10; // 10–100
            nodes.get(index).setPointValue(value); 
        }
    }


    private void addShortcut(int from, int to) {
        if (from < nodes.size() && to < nodes.size()) {
            nodes.get(from).addEdge(new GraphNode.Edge(nodes.get(to), true));
        }
    }
    
    private void createMainUI() {
        // Left panel - Game info
        JPanel leftPanel = createLeftPanel();
        add(leftPanel, BorderLayout.WEST);
        
        // Center - Board
        boardPanel = new BoardPanel();
        add(boardPanel, BorderLayout.CENTER);
        //add(createBottomPanel(), BorderLayout.SOUTH);
        scorePanel = createScorePanel();
        add(scorePanel, BorderLayout.EAST);
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(255, 255, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 230, 240)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        panel.setPreferredSize(new Dimension(300, 0));
        
        // Title with icon effect
        JLabel titleLabel = new JLabel("🎲 Adventure Path");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(30, 58, 138));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Roll & Race to Victory");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitleLabel);
        panel.add(Box.createVerticalStrut(35));
        
        // Current Player Section with gradient-like effect
        JPanel playerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(239, 246, 255),
                    0, getHeight(), new Color(219, 234, 254)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        playerPanel.setLayout(new BoxLayout(playerPanel, BoxLayout.Y_AXIS));
        playerPanel.setOpaque(false);
        playerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        playerPanel.setMaximumSize(new Dimension(260, 110));
        
        JLabel cpLabel = new JLabel("CURRENT PLAYER");
        cpLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        cpLabel.setForeground(new Color(71, 85, 105));
        cpLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        currentPlayerLabel = new JLabel("-");
        currentPlayerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        currentPlayerLabel.setForeground(new Color(30, 58, 138));
        currentPlayerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        playerPanel.add(cpLabel);
        playerPanel.add(Box.createVerticalStrut(8));
        playerPanel.add(currentPlayerLabel);
        
        panel.add(playerPanel);
        panel.add(Box.createVerticalStrut(30));
        
        // Dice Panel with modern styling
        dicePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Inner shadow effect
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 18, 18);
            }
        };
        dicePanel.setPreferredSize(new Dimension(150, 150));
        dicePanel.setMaximumSize(new Dimension(150, 150));
        dicePanel.setBackground(Color.WHITE);
        dicePanel.setLayout(new GridBagLayout());
        dicePanel.setOpaque(false);
        
        diceLabel = new JLabel("?");
        diceLabel.setFont(new Font("Segoe UI", Font.BOLD, 80));
        diceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dicePanel.add(diceLabel);
        
        JPanel diceContainer = new JPanel();
        diceContainer.setLayout(new FlowLayout(FlowLayout.CENTER));
        diceContainer.setBackground(Color.WHITE);
        diceContainer.add(dicePanel);
        
        panel.add(diceContainer);
        panel.add(Box.createVerticalStrut(25));
        
        // Roll Dice Button with hover effect
        rollDiceButton = new JButton("🎲 Roll Dice") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(29, 78, 216));
                } else if (getModel().isRollover() && isEnabled()) {
                    g2d.setColor(new Color(37, 99, 235));
                } else {
                    g2d.setColor(getBackground());
                }
                
                if (!isEnabled()) {
                    g2d.setColor(new Color(203, 213, 225));
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                super.paintComponent(g);
            }
        };
        rollDiceButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        rollDiceButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollDiceButton.setEnabled(false);
        rollDiceButton.setFocusPainted(false);
        rollDiceButton.setBorderPainted(false);
        rollDiceButton.setContentAreaFilled(false);
        rollDiceButton.setBackground(new Color(59, 130, 246));
        rollDiceButton.setForeground(Color.WHITE);
        rollDiceButton.setPreferredSize(new Dimension(200, 50));
        rollDiceButton.setMaximumSize(new Dimension(200, 50));
        rollDiceButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rollDiceButton.addActionListener(e -> rollDice());
        
        panel.add(rollDiceButton);
        panel.add(Box.createVerticalStrut(25));
        
        // Message Label with icon
        messageLabel = new JLabel("<html><center>🎲 Ready to roll!<br>Good luck!</center></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        messageLabel.setForeground(new Color(100, 116, 139));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setMaximumSize(new Dimension(260, 80));
        
        panel.add(messageLabel);
        panel.add(Box.createVerticalGlue());
        
        // Info box at bottom
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(254, 252, 232));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(250, 204, 21, 100), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        infoPanel.setMaximumSize(new Dimension(260, 100));
        
        JLabel infoTitle = new JLabel("⚡ Pro Tip");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoTitle.setForeground(new Color(133, 77, 14));
        infoTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel infoText = new JLabel("<html><center>Start from prime positions<br>to unlock shortcuts!</center></html>");
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoText.setForeground(new Color(161, 98, 7));
        infoText.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        infoPanel.add(infoTitle);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(infoText);
        
        panel.add(infoPanel);
        panel.add(Box.createVerticalStrut(20));
        
        return panel;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        panel.setBackground(new Color(248, 250, 252));
        
        playButton = new JButton("🎮 Start Game") {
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
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 15, 15);
                
                super.paintComponent(g);
            }
        };
        playButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        playButton.setFocusPainted(false);
        playButton.setBorderPainted(false);
        playButton.setContentAreaFilled(false);
        playButton.setForeground(Color.WHITE);
        playButton.setPreferredSize(new Dimension(220, 55));
        playButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        playButton.addActionListener(e -> showPlayerSetupDialog());
        
        panel.add(playButton);
        return panel;
    }

    private JPanel createScorePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(241, 245, 249));
        panel.setBorder(BorderFactory.createTitledBorder("🏆 Scoreboard"));
        panel.setPreferredSize(new Dimension(180, 0));

        updateScorePanel(panel);

        panel.add(Box.createVerticalStrut(20));

        JButton resetButton = new JButton("Reset Game");
        resetButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetButton.setFocusPainted(false);
        resetButton.setBackground(new Color(239, 68, 68));
        resetButton.setForeground(Color.WHITE);
        resetButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        resetButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Reset game?\nAll points and progress will be lost.",
                "Confirm Reset",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                resetGame();
            }
        });

        panel.add(resetButton);


        JButton homeBtn = new JButton("🏠 Home");
        homeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        homeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        homeBtn.setFocusPainted(false);
        homeBtn.setBackground(new Color(59, 130, 246));
        homeBtn.setForeground(Color.WHITE);
        homeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        homeBtn.addActionListener(e -> {
            dispose();               // tutup GameBoard
            new WelcomeScreen();     // balik ke Welcome Screen
        });

        panel.add(Box.createVerticalStrut(10));
        panel.add(homeBtn);
        
        return panel;

    }


    private void updateScorePanel(JPanel panel) {
        panel.removeAll();

        allPlayers.stream()
            .sorted((a, b) -> Integer.compare(b.getTotalPoints(), a.getTotalPoints()))
            .forEach(p -> {
                JLabel label = new JLabel(
                    p.getName() + " : " + p.getTotalPoints() + " pts"
                );
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                panel.add(label);
            });

        panel.revalidate();
        panel.repaint();
    }
   
    private void showPlayerSetupDialog() {
        JDialog dialog = new JDialog(this, "Game Setup", true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.setSize(550, 500);
        dialog.getContentPane().setBackground(new Color(250, 250, 255));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(new Color(250, 250, 255));
        
        // Title
        JLabel titleLabel = new JLabel("Setup Players");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(50, 50, 100));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        
        // Number of players
        JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        countPanel.setBackground(new Color(250, 250, 255));
        
        JLabel countLabel = new JLabel("Number of players:");
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(2, 2, 6, 1);
        JSpinner playerCountSpinner = new JSpinner(spinnerModel);
        playerCountSpinner.setFont(new Font("Arial", Font.PLAIN, 14));
        ((JSpinner.DefaultEditor) playerCountSpinner.getEditor()).getTextField().setEditable(false);
        
        countPanel.add(countLabel);
        countPanel.add(playerCountSpinner);
        
        contentPanel.add(countPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        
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
                JPanel playerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
                playerPanel.setBackground(i % 2 == 0 ? new Color(245, 245, 250) : Color.WHITE);
                
                JLabel playerLabel = new JLabel("Player " + i);
                playerLabel.setFont(new Font("Arial", Font.BOLD, 13));
                playerLabel.setPreferredSize(new Dimension(70, 25));
                
                JTextField nameField = new JTextField(12);
                nameField.setFont(new Font("Arial", Font.PLAIN, 13));
                nameFields.add(nameField);
                
                JComboBox<String> shapeBox = new JComboBox<>();
                shapeBox.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, 
                            int index, boolean isSelected, boolean cellHasFocus) {
                        JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);
                        label.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
                        return label;
                    }
                });
                
                for (Player.Shape s : Player.Shape.values()) {
                    shapeBox.addItem(ShapeDrawer.getShapeSymbol(s));
                }
                shapeBox.insertItemAt("Shape", 0);
                shapeBox.setSelectedIndex(0);
                shapeBox.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
                shapeComboBoxes.add(shapeBox);
                
                JComboBox<String> colorBox = new JComboBox<>();
                for (Player.PlayerColor c : Player.PlayerColor.values()) {
                    colorBox.addItem(c.name());
                }
                colorBox.insertItemAt("Color", 0);
                colorBox.setSelectedIndex(0);
                colorBox.setFont(new Font("Arial", Font.PLAIN, 13));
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
        scrollPane.setPreferredSize(new Dimension(500, 280));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 220), 1));
        
        contentPanel.add(scrollPane);
        
        // Done button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        buttonPanel.setBackground(new Color(250, 250, 255));
        
        JButton doneButton = new JButton("Start Game");
        doneButton.setFont(new Font("Arial", Font.BOLD, 16));
        doneButton.setFocusPainted(false);
        doneButton.setBackground(new Color(50, 200, 100));
        doneButton.setForeground(Color.WHITE);
        doneButton.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        doneButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        doneButton.addActionListener(e -> {
            allPlayers.clear();
            playerQueue.clear();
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
                    JOptionPane.showMessageDialog(dialog,
                        "Player " + (i + 1) + ": " + ShapeDrawer.getShapeSymbol(shape) + " " + color +
                        " is already taken!\nPlease choose different.",
                        "Duplicate Selection",
                        JOptionPane.WARNING_MESSAGE);
                    hasConflict = true;
                    break;
                }
                
                tempUsed.add(combination);
                Player player = new Player(name, shape, color);
                allPlayers.add(player);
            }
            
            if (!hasConflict) {
                usedCombinations.addAll(tempUsed);
                
                for (Player player : allPlayers) {
                    playerQueue.offer(player);
                }
                
                if (!playerQueue.isEmpty()) {
                    currentPlayer = playerQueue.peek();
                    currentPlayerLabel.setText(currentPlayer.getName());
                    rollDiceButton.setEnabled(true);
                    playButton.setEnabled(false);
                    messageLabel.setText("<html><center>Roll the dice to move!</center></html>");
                }
                
                boardPanel.repaint();
                dialog.dispose();
            }
        });
        
        buttonPanel.add(doneButton);
        
        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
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
    
    private boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2 || n == 3 || n == 5 || n == 7 || n == 11 || n == 13 || 
            n == 17 || n == 19 || n == 23 || n == 29) return true;
        return false;
    }
    
    private void rollDice() {
        if (isAnimating) return;
        
        rollDiceButton.setEnabled(false);
        isAnimating = true;
        
        // Play roll dice sound
        AudioManager.getInstance().playSound("roll");
        
        int diceValue = random.nextInt(6) + 1;
        
        Color diceColor;
        boolean isGreen;
        if (random.nextDouble() < 0.7) {
            diceColor = new Color(34, 197, 94);
            isGreen = true;
        } else {
            diceColor = new Color(239, 68, 68);
            isGreen = false;
            
            // Play "boo" sound when getting red dice
            AudioManager.getInstance().playSound("boo");
        }
        
        // Animate dice roll
        Timer diceRollTimer = new Timer(100, null);
        final int[] rollCount = {0};
        diceRollTimer.addActionListener(e -> {
            if (rollCount[0] < 8) {
                diceLabel.setText(String.valueOf(random.nextInt(6) + 1));
                rollCount[0]++;
            } else {
                diceRollTimer.stop();
                diceLabel.setText(String.valueOf(diceValue));
                diceLabel.setForeground(Color.WHITE);
                dicePanel.setBackground(diceColor);
                dicePanel.repaint();
                
                // Start movement animation
                if (currentPlayer != null) {
                    int currentPos = currentPlayer.getPosition();
                    int steps = isGreen ? diceValue : -diceValue;
                    
                    boolean useShortcut = false;
                    int shortcutTarget = -1;
                    
                    // Check if current position is prime (BEFORE moving)
                    if (isPrime(currentPos + 1)) { // +1 because position is 0-indexed but nodes are 1-indexed
                        // Calculate target position after normal movement
                        int tempTarget = currentPos + steps;
                        tempTarget = Math.max(0, Math.min(TOTAL_NODES - 1, tempTarget));
                        
                        // Check if target position or any position in path has a shortcut
                        GraphNode targetNode = nodes.get(tempTarget);
                        for (GraphNode.Edge edge : targetNode.getEdges()) {
                            if (edge.isShortcut()) {
                                useShortcut = true;
                                shortcutTarget = edge.getTarget().getId();
                                messageLabel.setText("<html><center>⚡ SHORTCUT ACTIVATED!<br>" +
                                    "Starting from prime position " + (currentPos + 1) + "!</center></html>");
                                break;
                            }
                        }
                        
                        // If no shortcut at target, check nodes along the path
                        if (!useShortcut) {
                            int start = Math.min(currentPos, tempTarget);
                            int end = Math.max(currentPos, tempTarget);
                            
                            for (int i = start; i <= end && !useShortcut; i++) {
                                GraphNode node = nodes.get(i);
                                for (GraphNode.Edge edge : node.getEdges()) {
                                    if (edge.isShortcut()) {
                                        useShortcut = true;
                                        shortcutTarget = edge.getTarget().getId();
                                        messageLabel.setText("<html><center>⚡ SHORTCUT FOUND!<br>" +
                                            "From prime position " + (currentPos + 1) + "!</center></html>");
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    
                    if (useShortcut) {
                        usedShortcutThisTurn = true;
                        targetPosition = shortcutTarget;
                        
                        // Play "yay" sound when shortcut activated
                        AudioManager.getInstance().playSound("yay");
                    } else {
                         usedShortcutThisTurn = false;
                        targetPosition = currentPos + steps;
                        targetPosition = Math.max(0, Math.min(TOTAL_NODES - 1, targetPosition));
                        
                        String direction = isGreen ? "forward" : "backward";
                        messageLabel.setText("<html><center>" + currentPlayer.getName() +
                            " moving " + Math.abs(steps) + " " + direction + "!</center></html>");
                    }
                    
                    animationStep = 0;
                    startMovementAnimation();
                } else {
                    finishTurn();
                }

            }
        });
        diceRollTimer.start();
    }
    
    private void startMovementAnimation() {
        if (usedShortcutThisTurn) {
            animateShortcutPath();
        } else {
            animateNormalPath();
        }
    }

    
    private void animateShortcutPath() {
        Timer shortcutTimer = new Timer(50, null);
        final double[] progress = {0.0};
        final int startPos = currentPlayer.getPosition();
        final int endPos = targetPosition;
        
        shortcutTimer.addActionListener(e -> {
            progress[0] += 0.05;
            
            if (progress[0] >= 1.0) {
                shortcutTimer.stop();
                currentPlayer.setPosition(endPos);
                boardPanel.repaint();
                checkWinCondition();
            } else {
                boardPanel.repaint();
            }
        });
        shortcutTimer.start();
    }
    
    private void animateNormalPath() {
        animationTimer = new Timer(300, null);
        animationTimer.addActionListener(e -> {
            int currentPos = currentPlayer.getPosition();
            
            if (currentPos < targetPosition) {
                currentPlayer.setPosition(currentPos + 1);
                // Play move sound for each step
                AudioManager.getInstance().playSound("move");
            } else if (currentPos > targetPosition) {
                currentPlayer.setPosition(currentPos - 1);
                // Play move sound for each step
                AudioManager.getInstance().playSound("move");
            } else {
                animationTimer.stop();
                checkWinCondition();
                return;
            }
            
            boardPanel.repaint();
        });
        animationTimer.start();
    }
    
    private void checkWinCondition() {
        if (currentPlayer.getPosition() >= TOTAL_NODES - 1) {
            Timer winTimer = new Timer(500, e -> {
                ((Timer) e.getSource()).stop();
                showWinnerDialog();
            });
            winTimer.setRepeats(false);
            winTimer.start();
        } else {
            GraphNode node = nodes.get(currentPlayer.getPosition());
                if (node.hasPoint()) {
                    currentPlayer.addPoints(node.getPointValue());
                    updateScorePanel(scorePanel);
                    node.clearPoint();
            }
            finishTurn();
        }
    }
    
    private void showWinnerDialog() {
        // Stop background music and play celebration sound
        AudioManager.getInstance().stopBackgroundMusic();
        AudioManager.getInstance().playSound("celebrate");
        
        JDialog winDialog = new JDialog(this, "🎉 Victory!", true);
        winDialog.setSize(500, 400);
        winDialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(251, 191, 36),
                    0, getHeight(), new Color(245, 158, 11)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Confetti effect
                Random rand = new Random(42);
                for (int i = 0; i < 50; i++) {
                    g2d.setColor(new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255), 150));
                    int x = rand.nextInt(getWidth());
                    int y = rand.nextInt(getHeight());
                    g2d.fillOval(x, y, 10, 10);
                }
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        // Trophy
        JLabel trophyLabel = new JLabel("🏆");
        trophyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 100));
        trophyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Winner text
        JLabel winnerLabel = new JLabel("Winner!");
        winnerLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        winnerLabel.setForeground(Color.WHITE);
        winnerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel leaderboardPanel = new JPanel();
        leaderboardPanel.setOpaque(false);
        leaderboardPanel.setLayout(new BoxLayout(leaderboardPanel, BoxLayout.Y_AXIS));

        allPlayers.stream()
            .sorted((a, b) -> Integer.compare(b.getTotalPoints(), a.getTotalPoints()))
            .forEach(p -> {
                JLabel lbl = new JLabel(
                    p.getName() + " - " + p.getTotalPoints() + " pts"
                );
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
                lbl.setForeground(Color.WHITE);
                leaderboardPanel.add(lbl);
            });

        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(leaderboardPanel);

        
        // Player name with shape
        JPanel playerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        playerPanel.setOpaque(false);
        
        JLabel playerNameLabel = new JLabel(currentPlayer.getName());
        playerNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        playerNameLabel.setForeground(Color.WHITE);
        
        playerPanel.add(playerNameLabel);
        
        // Congratulations message
        JLabel congrats = new JLabel("Congratulations on your victory!");
        congrats.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        congrats.setForeground(new Color(255, 255, 255, 230));
        congrats.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Close button
        JButton closeButton = new JButton("Next Round") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setColor(new Color(220, 220, 255));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(240, 240, 255));
                } else {
                    g2d.setColor(Color.WHITE);
                }

                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };

        JButton resetButton = new JButton("Reset Game");

        JButton homeButton = new JButton("🏠 Home");
        homeButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        homeButton.setFocusPainted(false);
        homeButton.setBorderPainted(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setForeground(Color.WHITE);
        homeButton.setPreferredSize(new Dimension(200, 50));
        homeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        homeButton.addActionListener(e -> {
            winDialog.dispose();
            dispose();               
            new WelcomeScreen(); 
        });


        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setForeground(new Color(245, 158, 11));
        closeButton.setPreferredSize(new Dimension(200, 50));
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> {
            winDialog.dispose();

            startNextRound(); 
        });

        
        resetButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resetButton.setFocusPainted(false);
        resetButton.setBorderPainted(false);
        resetButton.setContentAreaFilled(false);
        resetButton.setForeground(new Color(239, 68, 68));
        resetButton.setPreferredSize(new Dimension(200, 50));
        resetButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        resetButton.addActionListener(e -> {
            winDialog.dispose();
            resetGame();
        });

        contentPanel.add(trophyLabel);
        contentPanel.add(Box.createVerticalStrut(10));

        contentPanel.add(winnerLabel);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(playerPanel);
        contentPanel.add(Box.createVerticalStrut(10));

        contentPanel.add(leaderboardPanel);
        contentPanel.add(Box.createVerticalStrut(15));

        contentPanel.add(congrats);
        contentPanel.add(Box.createVerticalStrut(30));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setOpaque(false);

        buttonPanel.add(homeButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(closeButton);

        contentPanel.add(buttonPanel);
        
        mainPanel.add(contentPanel);
        winDialog.add(mainPanel);
        winDialog.setVisible(true);
    }
    
    private void finishTurn() {
        Player player = playerQueue.poll();
        if (player != null) {
            playerQueue.offer(player);
            currentPlayer = playerQueue.peek();
            currentPlayerLabel.setText(currentPlayer.getName());
        }
        
        isAnimating = false;
        usedShortcutThisTurn = false;
        rollDiceButton.setEnabled(true);
    }
    
    private void resetGame() {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        // Reset posisi pemain & poin
        for (Player p : allPlayers) {
            p.setPosition(0);
            p.resetPoints();
        }

        // Reset node & shortcut / poin node
        nodes.clear();
        createNodes();
        generateRandomNodePoints();
        generateRandomShortcuts();

        // Reset UI
        playerQueue.clear();
        currentPlayer = null;
        playerQueue.addAll(allPlayers);
        currentPlayer = playerQueue.peek();

        currentPlayerLabel.setText("-");
        diceLabel.setText("?");
        dicePanel.setBackground(Color.WHITE);
        rollDiceButton.setEnabled(true);
        playButton.setEnabled(false);
        messageLabel.setText("<html><center>💡 Click Play to start<br>your adventure!</center></html>");

        isAnimating = false;
        usedShortcutThisTurn = false;
        targetPosition = 0;

        updateScorePanel(scorePanel);
        boardPanel.repaint();
    }
    
    private void startNextRound() {
        // stop animasi kalau masih jalan
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        // reset posisi pion (TAPI poin TETAP)
        for (Player p : allPlayers) {
            p.setPosition(0);
        }

        createNodesWithShortcuts();
        
        generateRandomNodePoints();    // poin node baru
        generateRandomShortcuts();     // shortcut path BARU (INI YANG KAMU KELUHKAN)

        // reset turn
        playerQueue.clear();
        playerQueue.addAll(allPlayers);
        currentPlayer = playerQueue.peek();

        currentPlayerLabel.setText(currentPlayer.getName());
        rollDiceButton.setEnabled(true);
        playButton.setEnabled(true);

        isAnimating = false;
        usedShortcutThisTurn = false;

        messageLabel.setText("<html><center>🎲 New Round! Roll the dice!</center></html>");
        boardPanel.repaint();
    }


    class BoardPanel extends JPanel {
        public BoardPanel() {
            setBackground(new Color(248, 250, 252));
            setPreferredSize(new Dimension(900, 700));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            // Draw edges with improved styling
            for (GraphNode node : nodes) {
                for (GraphNode.Edge edge : node.getEdges()) {
                    Point p1 = node.getPosition();
                    Point p2 = edge.getTarget().getPosition();
                    
                    if (edge.isShortcut()) {
                        // Shortcut edges - dashed golden line
                        g2d.setColor(new Color(251, 191, 36, 200));
                        g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            10.0f, new float[]{15, 10}, 0));
                        
                        // Draw glow effect
                        g2d.setColor(new Color(251, 191, 36, 80));
                        g2d.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            10.0f, new float[]{15, 10}, 0));
                        g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
                        
                        g2d.setColor(new Color(251, 191, 36, 200));
                        g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            10.0f, new float[]{15, 10}, 0));
                        g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
                        
                        // Draw arrow
                        drawArrow(g2d, p1, p2, new Color(251, 191, 36));
                    } else {
                        // Normal edges - gradient blue
                        GradientPaint gp = new GradientPaint(
                            p1.x, p1.y, new Color(147, 197, 253),
                            p2.x, p2.y, new Color(96, 165, 250)
                        );
                        g2d.setPaint(gp);
                        g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
                    }
                }
            }
            
            // Draw nodes with enhanced styling
            for (int i = 0; i < nodes.size(); i++) {
                GraphNode node = nodes.get(i);
                Point p = node.getPosition();
                
                // Node shadow
                g2d.setColor(new Color(0, 0, 0, 40));
                g2d.fillOval(p.x - 24, p.y - 22, 48, 48);
                
                // Node background with gradient
                GradientPaint gp;
                if (i == 0) {
                    gp = new GradientPaint(p.x, p.y - 25, new Color(134, 239, 172),
                        p.x, p.y + 25, new Color(74, 222, 128));
                } else if (i == TOTAL_NODES - 1) {
                    gp = new GradientPaint(p.x, p.y - 25, new Color(253, 224, 71),
                        p.x, p.y + 25, new Color(250, 204, 21));
                } else {
                    gp = new GradientPaint(p.x, p.y - 25, new Color(255, 255, 255),
                        p.x, p.y + 25, new Color(241, 245, 249));
                }
                g2d.setPaint(gp);
                g2d.fillOval(p.x - 25, p.y - 25, 50, 50);
                
                // Node border
                if (i == 0) {
                    g2d.setColor(new Color(22, 163, 74));
                    g2d.setStroke(new BasicStroke(3));
                } else if (i == TOTAL_NODES - 1) {
                    g2d.setColor(new Color(234, 179, 8));
                    g2d.setStroke(new BasicStroke(3));
                } else {
                    g2d.setColor(new Color(148, 163, 184));
                    g2d.setStroke(new BasicStroke(2.5f));
                }
                g2d.drawOval(p.x - 25, p.y - 25, 50, 50);
                
                // Inner highlight
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.fillOval(p.x - 20, p.y - 20, 25, 15);
                
                // Node number
                g2d.setColor(i == 0 || i == TOTAL_NODES - 1 ? 
                    new Color(255, 255, 255) : new Color(51, 65, 85));
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String num = String.valueOf(i + 1);
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(num);
                g2d.drawString(num, p.x - textWidth / 2, p.y + 6);

                if (node.hasPoint()) {
                    g2d.setColor(new Color(234, 88, 12));
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    g2d.drawString(
                        "+" + node.getPointValue(),
                        p.x - 12,
                        p.y - 30
                    );
                }

            }
            
            // Draw players with smooth animation
            for (Player player : allPlayers) {
                int pos = player.getPosition();
                if (pos >= 0 && pos < nodes.size()) {
                    Point p = nodes.get(pos).getPosition();
                    
                    int playerIndex = allPlayers.indexOf(player);
                    int totalPlayers = allPlayers.size();
                    int offset = (playerIndex - totalPlayers / 2) * 18;
                    
                    // Player shadow
                    g2d.setColor(new Color(0, 0, 0, 50));
                    g2d.fillOval(p.x + offset - 17, p.y - 53, 34, 34);
                    
                    ShapeDrawer sd = new ShapeDrawer(
                        player.getShape(),
                        player.getColor().getColor(),
                        40
                    );
                    
                    Graphics2D g2dCopy = (Graphics2D) g2d.create();
                    g2dCopy.translate(p.x + offset - 16, p.y - 55);
                    sd.setSize(32, 32);
                    sd.paint(g2dCopy);
                    g2dCopy.dispose();
                }
            }
        }
        
        private void drawArrow(Graphics2D g2d, Point from, Point to, Color color) {
            double angle = Math.atan2(to.y - from.y, to.x - from.x);
            
            int arrowSize = 12;
            int midX = (from.x + to.x) / 2;
            int midY = (from.y + to.y) / 2;
            
            int x1 = midX - (int) (arrowSize * Math.cos(angle - Math.PI / 6));
            int y1 = midY - (int) (arrowSize * Math.sin(angle - Math.PI / 6));
            int x2 = midX - (int) (arrowSize * Math.cos(angle + Math.PI / 6));
            int y2 = midY - (int) (arrowSize * Math.sin(angle + Math.PI / 6));
            
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(midX, midY, x1, y1);
            g2d.drawLine(midX, midY, x2, y2);
        }
    }
    
    
}