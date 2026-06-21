package org.example;
import java.util.LinkedList;
import java.util.Queue;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URI;

public class MazeWindow extends JFrame {
    private String wallCellColor;
    private String pathColor;
    private boolean drawGrid;
    private String gridColor;
    private int animationDelayMs;
    private BufferedImage mazeImage;

    public MazeWindow() {
        SettingsPanel settingsPanel = new SettingsPanel(this);
        this.setTitle("מבוך - פרויקט API");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);

        this.setSize(AppConfig.SETTINGS_WINDOW_WIDTH, AppConfig.SETTINGS_WINDOW_HEIGHT);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
        this.add(settingsPanel);
    }

    public void showGame(int width, int height, SettingsPanel settingsPanel) {
        this.setVisible(false);
        updateInput(settingsPanel);

        String urlString = "https://backend-qcf9.onrender.com/fm1/get-maze-image?width=" + width + "&height=" + height;

        try {
            System.out.println("Downloading maze image from: " + urlString);

            // 4. הורדת התמונה ושמירתה במשתנה שלנו
            this.mazeImage = ImageIO.read(URI.create(urlString).toURL());

            System.out.println("Image downloaded successfully!");
            System.out.println("Image actual width in pixels: " + mazeImage.getWidth());
            createTheGamePanel(width, height);

        } catch (Exception e) {
            System.out.println("Failed to download maze image: " + e.getMessage());
            this.setVisible(true);
        }
    }

    private void updateInput(SettingsPanel settingsPanel) {
        this.wallCellColor = settingsPanel.getWallCellColor();
        this.pathColor = settingsPanel.getPathColor();
        this.gridColor = settingsPanel.getGridColor();
        this.drawGrid = settingsPanel.getDrawGrid();
        this.animationDelayMs = settingsPanel.getAnimationDelayMs();
    }

    private void createTheGamePanel(int width, int height) {
        MazeGame gamePanel = new MazeGame(this.mazeImage, wallCellColor, pathColor, drawGrid, gridColor, animationDelayMs, width, height);
        gamePanel.setPreferredSize(new Dimension(width * AppConfig.CELL_SIZE, height * AppConfig.CELL_SIZE));

        JFrame gameFrame = new JFrame("Maze Game - Play!");
        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setResizable(false);
        //--------------------
        gameFrame.setLayout(new BorderLayout());
        JScrollPane scrollPane = new JScrollPane(gamePanel);
        JButton myButton = createCheckSolutionButton(gamePanel);

        gameFrame.add(myButton, BorderLayout.NORTH);
        gameFrame.add(scrollPane, BorderLayout.CENTER);
        //-------------------
        gameFrame.pack();
        int maxWidth =5000;
        int maxHeight = 1000;
        if (gameFrame.getWidth() > maxWidth || gameFrame.getHeight() > maxHeight) {
            gameFrame.setSize(Math.min(gameFrame.getWidth(), maxWidth), Math.min(gameFrame.getHeight(), maxHeight));
        }
        gameFrame.setLocationRelativeTo(null);
        gameFrame.setVisible(true);
    }

    private JButton createCheckSolutionButton(MazeGame gamePanel) {
        JButton btnCheckSolution = new JButton("Check Solution");
        btnCheckSolution.setFont(AppConfig.MAIN_FONT);

        //מאזין
        btnCheckSolution.addActionListener(e -> {
            System.out.println("Check Solution clicked! Ready for Algorithm.");
            gamePanel.solveMaze();

        });

        return btnCheckSolution;
    }




}