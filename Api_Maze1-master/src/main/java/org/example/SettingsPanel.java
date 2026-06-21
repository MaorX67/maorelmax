package org.example;

import org.json.JSONObject;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class SettingsPanel extends JPanel {
    private JTextField widthField;
    private JTextField heightField;
    private MazeWindow parentWindow;
    //    ----------------------------------------
    // נתונים מהשרת
    private String wallCellColor;
    private String pathColor;
    private boolean drawGrid;
    private String gridColor;
    private int animationDelayMs;
    //    ----------------------------
    private JLabel wallColorLabel;
    private JLabel pathColorLabel;
    private JLabel drawGridLabel;
    private JLabel gridColorLabel;
    private JLabel animationDelayLabel;
    //    ----------------------------

    public SettingsPanel(MazeWindow parent) {
        this.parentWindow = parent;


        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBackground(AppConfig.BACKGROUND_COLOR);
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 2. יצירת פאנל עליון לקלט (Width/Height)
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(AppConfig.BACKGROUND_COLOR); // שקיפות לפאנל


        this.widthField = new JTextField("30", 5);
        this.heightField = new JTextField("30", 5);

        inputPanel.add(new JLabel("Width:"));
        inputPanel.add(widthField);
        inputPanel.add(new JLabel("Height:"));
        inputPanel.add(heightField);

        JButton btnGetMaze = new JButton("GET MAZE");
        inputPanel.add(btnGetMaze);
        addActionListener(btnGetMaze);

        this.add(inputPanel);
        createLabelsPanel();
        fetchConfig();
    }

    private void addActionListener(JButton btnGetMaze){
        btnGetMaze.addActionListener(e -> {
            int width = 30;
            int height = 30;

            try {

                width = Integer.parseInt(widthField.getText());
                height = Integer.parseInt(heightField.getText());

                if (width < 5 || width > 100 || height < 5 || height > 100){
                    width = 30;
                    height = 30;
                }


            } catch (NumberFormatException ex) {
                // אם המשתמש הקליד אותיות במקום מספרים, זה יקפוץ לפה ונשאר עם 30x30
                System.out.println("Invalid input! Defaulting to 30x30.");
            }

            // שולחים את המידע לחלון הראשי כדי שיתחיל את המשחק!
            System.out.println("Starting maze with width: " + width + ", height: " + height);
            parentWindow.showGame(width, height,this);
        });
    }

    private void createLabelsPanel(){
        JPanel labelsPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        // אתחול התוויות שיוצגו למשתמש
        wallColorLabel = new JLabel("Wall Color: ");
        wallColorLabel.setFont(AppConfig.MAIN_FONT);
        pathColorLabel = new JLabel("Path Color: ");
        pathColorLabel.setFont(AppConfig.MAIN_FONT);
        drawGridLabel = new JLabel("Draw Grid: ");
        drawGridLabel.setFont(AppConfig.MAIN_FONT);
        gridColorLabel = new JLabel("Grid Color: ");
        gridColorLabel.setFont(AppConfig.MAIN_FONT);
        animationDelayLabel = new JLabel("Animation Delay: ");
        animationDelayLabel.setFont(AppConfig.MAIN_FONT);

        // הוספת התוויות לפאנל
        labelsPanel.add(wallColorLabel);
        labelsPanel.add(pathColorLabel);
        labelsPanel.add(drawGridLabel);
        labelsPanel.add(gridColorLabel);
        labelsPanel.add(animationDelayLabel);

        JPanel refreshPanel = new JPanel();
        JButton btnRefresh = new JButton("Refresh Config");
        refreshPanel.add(btnRefresh);
        this.add(labelsPanel);
        this.add(refreshPanel);

        btnRefresh.addActionListener(e -> {
            System.out.println("Refreshing config...");
            fetchConfig();
        });
    }

    public void fetchConfig() {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://backend-qcf9.onrender.com/fm1/get-render-config"))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String responseBody = response.body();
//            ----------------------
            JSONObject jsonConfig = new JSONObject(responseBody);

            System.out.println("Got response from server: " + jsonConfig.toString());
            this.wallCellColor = jsonConfig.getString("wallCellColor");
            this.pathColor = jsonConfig.getString("pathColor");
            this.gridColor = jsonConfig.getString("gridColor");
            this.drawGrid = jsonConfig.getBoolean("drawGrid");
            this.animationDelayMs = jsonConfig.getInt("animationDelayMs");
            SwingUtilities.invokeLater(() -> {
                wallColorLabel.setText("Wall Color: " + this.wallCellColor);
                pathColorLabel.setText("Path Color: " + this.pathColor);
                gridColorLabel.setText("Grid Color: " + this.gridColor);
                drawGridLabel.setText("Draw Grid: " + this.drawGrid);
                animationDelayLabel.setText("Animation Delay: " + this.animationDelayMs + "ms");
            });

        } catch (Exception e) {
            System.out.println("Error fetching config: " + e.getMessage());
        }
    }

    public JTextField getWidthField() {
        return widthField;
    }

    public int getAnimationDelayMs() {
        return animationDelayMs;
    }

    public String getGridColor() {
        return gridColor;
    }

    public boolean getDrawGrid() {
        return drawGrid;
    }

    public String getPathColor() {
        return pathColor;
    }

    public String getWallCellColor() {
        return wallCellColor;
    }

    public JTextField getHeightField() {
        return heightField;
    }

    public void setWidthField(JTextField widthField) {
        this.widthField = widthField;
    }

    public void setHeightField(JTextField heightField) {
        this.heightField = heightField;
    }

    public void setWallCellColor(String wallCellColor) {
        this.wallCellColor = wallCellColor;
    }

    public void setPathColor(String pathColor) {
        this.pathColor = pathColor;
    }

    public void setDrawGrid(boolean drawGrid) {
        this.drawGrid = drawGrid;
    }

    public void setGridColor(String gridColor) {
        this.gridColor = gridColor;
    }

    public void setAnimationDelayMs(int animationDelayMs) {
        this.animationDelayMs = animationDelayMs;
    }
}