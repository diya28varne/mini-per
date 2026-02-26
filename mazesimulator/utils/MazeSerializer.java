package mazesimulator.utils;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * Serialization utilities for saving/loading mazes and exporting PNG images.
 * <p>
 * Uses a simple JSON structure without third-party dependencies.
 */
public final class MazeSerializer {

    private MazeSerializer() {
    }

    public static void saveToJson(Maze maze, File file) throws IOException {
        try (Writer writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(serializeMaze(maze));
        }
    }

    public static String serializeMaze(Maze maze) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"rows\":").append(maze.getRows())
                .append(",\"cols\":").append(maze.getCols())
                .append(",\"cells\":[");

        for (int r = 0; r < maze.getRows(); r++) {
            if (r > 0) sb.append(",");
            sb.append("[");
            for (int c = 0; c < maze.getCols(); c++) {
                if (c > 0) sb.append(",");
                Cell cell = maze.getCell(r, c);
                sb.append("{\"type\":\"").append(cell.getType().name())
                        .append("\",\"terrain\":\"").append(cell.getTerrain().name())
                        .append("\"}");
            }
            sb.append("]");
        }
        sb.append("]}");
        return sb.toString();
    }

    /**
     * Very small JSON parser tailored to the format we write above.
     * It is not a general-purpose parser.
     */
    public static void loadFromJson(Maze maze, File file) throws IOException {
        String content;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            content = sb.toString();
        }

        // Expecting flat structure, we just search for cell objects in order.
        int index = content.indexOf("\"cells\"");
        if (index < 0) {
            throw new IOException("Invalid maze JSON: cells array missing");
        }

        int pos = content.indexOf('[', index);
        int row = 0;
        int col = 0;
        while (pos != -1 && row < maze.getRows()) {
            int cellObjStart = content.indexOf('{', pos);
            if (cellObjStart == -1) break;
            int cellObjEnd = content.indexOf('}', cellObjStart);
            if (cellObjEnd == -1) break;
            String cellJson = content.substring(cellObjStart, cellObjEnd + 1);

            Cell.CellType type = parseEnum(cellJson, "type", Cell.CellType.class);
            Cell.TerrainType terrain = parseEnum(cellJson, "terrain", Cell.TerrainType.class);

            maze.setTerrain(row, col, terrain);
            maze.setCellType(row, col, type);

            col++;
            if (col >= maze.getCols()) {
                col = 0;
                row++;
            }

            pos = cellObjEnd + 1;
        }
    }

    private static <E extends Enum<E>> E parseEnum(String json, String key, Class<E> enumType) throws IOException {
        String pattern = "\"" + key + "\":\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) {
            throw new IOException("Missing key " + key + " in JSON fragment: " + json);
        }
        int start = idx + pattern.length();
        int end = json.indexOf('"', start);
        if (end == -1) {
            throw new IOException("Unterminated string value for key " + key);
        }
        String value = json.substring(start, end);
        return Enum.valueOf(enumType, value);
    }

    public static void saveAsPng(Maze maze, File file, int cellSize) throws IOException {
        int width = maze.getCols() * cellSize;
        int height = maze.getRows() * cellSize;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintMaze(maze, g2, cellSize);
        } finally {
            g2.dispose();
        }
        ImageIO.write(image, "png", file);
    }

    private static void paintMaze(Maze maze, Graphics2D g2, int cellSize) {
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                Cell cell = maze.getCell(r, c);
                Color color;
                switch (cell.getType()) {
                    case WALL:
                        color = new Color(20, 20, 20);
                        break;
                    case START:
                        color = new Color(60, 180, 75);
                        break;
                    case END:
                        color = new Color(220, 50, 47);
                        break;
                    case PATH:
                        color = new Color(38, 139, 210);
                        break;
                    case VISITED:
                        color = new Color(88, 110, 117);
                        break;
                    case EMPTY:
                    default:
                        color = cell.getTerrain().getBaseColor();
                        break;
                }
                g2.setColor(color);
                g2.fillRect(c * cellSize, r * cellSize, cellSize, cellSize);
            }
        }
    }
}

