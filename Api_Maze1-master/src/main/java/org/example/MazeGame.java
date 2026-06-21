package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Queue;
import java.util.List;

public class MazeGame extends JPanel {
    private boolean[][] mazeLogic;
    private int rows; //שורות
    private int columns;  //טורים
    //    ---------------------
    private String wallCellColor;
    private String pathColor;
    private boolean drawGrid;
    private String gridColor;
    private int animationDelayMs;


    public MazeGame(BufferedImage image, String wallColor, String pathColor, boolean grid, String gColor, int delay, int logicWidth, int logicHeight) {

        this.wallCellColor = wallColor;
        this.pathColor = pathColor;
        this.drawGrid = grid;
        this.gridColor = gColor;
        this.animationDelayMs = delay;

        this.columns = logicWidth;
        this.rows = logicHeight;

        this.mazeLogic = new boolean[rows][columns];
        // קריאה לפונקציה שתפענח את התמונה
        parseImageToLogic(image);

        this.setBackground(Color.WHITE);


    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Color wallColor = Color.decode(this.wallCellColor);
        Color gridLineColor = Color.decode(this.gridColor);

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                int rectX = x * AppConfig.CELL_SIZE;
                int rectY = y * AppConfig.CELL_SIZE;

                if (this.mazeLogic[y][x] == true) {
                    g.setColor(Color.WHITE);
                } else {
                    g.setColor(wallColor);
                }

                g.fillRect(rectX, rectY, AppConfig.CELL_SIZE, AppConfig.CELL_SIZE);

                if (this.drawGrid) {
                    g.setColor(gridLineColor);
                    g.drawRect(rectX, rectY, AppConfig.CELL_SIZE, AppConfig.CELL_SIZE);
                }
            }
        }
    }

    private void parseImageToLogic(BufferedImage img) {
        // חישוב גודל הבלוק בתמונה (למשל 480 לחלק ל-30 שווה 16 פיקסלים)
        int blockWidth = img.getWidth() / this.columns;
        int blockHeight = img.getHeight() / this.rows;

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {

                // קופצים לפי גודל הבלוק ולוקחים פיקסל בדיוק מהאמצע כדי להימנע מטעויות קצה
                int sampleX = (x * blockWidth) + (blockWidth / 2);
                int sampleY = (y * blockHeight) + (blockHeight / 2);

                int pixelColor = img.getRGB(sampleX, sampleY);
                Color c = new Color(pixelColor);

                // בדיקה בטוחה: האם הפיקסל לבן לחלוטין (RGB = 255,255,255)?
                if (c.getRed() == 255 && c.getGreen() == 255 && c.getBlue() == 255) {
                    this.mazeLogic[y][x] = true;
                } else {
                    this.mazeLogic[y][x] = false;
                }
            }
        }
        System.out.println("Maze parsing completed! Logic array is ready.");
    }

    public void solveMaze() {
        System.out.println("Starting BFS algorithm...");

        // בדיקת קצה
        if (!this.mazeLogic[0][0] || !this.mazeLogic[rows - 1][columns - 1]) {
            JOptionPane.showMessageDialog(this, "No solution found: Start or End is blocked!");
            return;
        }
        Queue<MazeNode> queue = new LinkedList<>();
        boolean[][] visited = new boolean[rows][columns];
        MazeNode startNode = new MazeNode(0, 0, null);
        queue.add(startNode);
        visited[0][0] = true;
        System.out.println("Setup complete. Ready to search!");

        // מערך העזר לכיוונים (למטה, למעלה, ימינה, שמאלה)
        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        MazeNode finalNode = null;

        //  לולאת ה-BFS
        while (!queue.isEmpty()) {
            MazeNode current = queue.poll(); // שולפים את המשבצת הבאה בתור

            if (current.x == columns - 1 && current.y == rows - 1) {
                finalNode = current;
                break;
            }

            for (int[] dir : directions) {
                int nextX = current.x + dir[0]; // חישוב ה-X של השכן
                int nextY = current.y + dir[1]; // חישוב ה-Y של השכן

                // בדיקת גבולות (כדי לא לקבל ArrayIndexOutOfBoundsException)
                if (nextX >= 0 && nextX < columns && nextY >= 0 && nextY < rows) {
                    if (this.mazeLogic[nextY][nextX] && !visited[nextY][nextX]) {
                        visited[nextY][nextX] = true;
                        MazeNode nextNode = new MazeNode(nextX, nextY, current);
                        queue.add(nextNode);
                    }
                }
            }
        }
        if (finalNode == null) {
            JOptionPane.showMessageDialog(this, "No solution found: Path is completely blocked.");
        } else {
            System.out.println("Solution found! Ready to draw.");
            List<MazeNode> path = new ArrayList<>();
            MazeNode temp = finalNode;

            while (temp != null) {
                path.add(temp);
                temp = temp.parent;
            }
            Collections.reverse(path);
            animateSolution(path);
        }
    }

    private void animateSolution(List<MazeNode> path) {
        System.out.println("Starting animation...");
        Color pathColorObj = Color.decode(this.pathColor);

        Timer timer = new Timer(this.animationDelayMs, null);
        // משתנה עזר שיגיד לנו באיזו משבצת אנחנו נמצאים עכשיו ברשימה
        // (הוא מערך באורך 1 כדי שנוכל לשנות אותו מתוך המאזין של הטיימר)
        final int[] currentIndex = {0};
        timer.addActionListener(e -> {
            if (currentIndex[0] < path.size()) {
                MazeNode nodeToDraw = path.get(currentIndex[0]);
                Graphics g = getGraphics();
                if (g != null) {
                    g.setColor(pathColorObj);
                    g.fillRect(nodeToDraw.x * AppConfig.CELL_SIZE, nodeToDraw.y * AppConfig.CELL_SIZE, AppConfig.CELL_SIZE, AppConfig.CELL_SIZE);
                    if (drawGrid) {
                        g.setColor(Color.decode(this.gridColor));
                        g.drawRect(nodeToDraw.x * AppConfig.CELL_SIZE, nodeToDraw.y * AppConfig.CELL_SIZE, AppConfig.CELL_SIZE, AppConfig.CELL_SIZE);
                    }
                }
                currentIndex[0]++;
            } else {
                timer.stop();
                System.out.println("Animation finished!");
            }
        });
        timer.start();
    }


    private class MazeNode {
        int x;
        int y;
        MazeNode parent;

        public MazeNode(int x, int y, MazeNode parent) {
            this.x = x;
            this.y = y;
            this.parent = parent;
        }
    }


}