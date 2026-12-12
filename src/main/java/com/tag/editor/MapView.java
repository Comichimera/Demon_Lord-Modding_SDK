package com.tag.editor;

import game.map.LevelManager;
import game.map.MapData;
import game.map.MapLoader;
import game.map.TileRegistry;
import game.util.GameFiles;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class MapView extends JPanel {
    private static final int TILE_SIZE = 32;
    private final Map<String, BufferedImage> textures = new HashMap<>();
    private char[][] grid;
    private int spawnX, spawnY;
    private float spawnYaw;
    private char brush = 'F';
    private boolean spawnTool;

    public MapView() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { useTool(e); }
            @Override public void mouseDragged(MouseEvent e) { useTool(e); }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void load(LevelManager.Level level) {
        MapData map = MapLoader.loadMap(level.mapPath);
        grid = new char[map.getHeight()][map.getWidth()];
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                grid[y][x] = map.getTile(y, x).getType();
            }
        }
        spawnX = map.getPlayerSpawnX();
        spawnY = map.getPlayerSpawnY();
        spawnYaw = map.getCameraYaw();
        setPreferredSize(new Dimension(map.getWidth() * TILE_SIZE, map.getHeight() * TILE_SIZE));
        revalidate();
        repaint();
    }

    public void setBrush(char tileId) {
        brush = tileId;
        spawnTool = false;
    }

    public void setSpawnTool() {
        spawnTool = true;
    }

    private void useTool(MouseEvent e) {
        if (grid == null) return;
        int x = e.getX() / TILE_SIZE;
        int y = e.getY() / TILE_SIZE;
        if (y < 0 || y >= grid.length || x < 0 || x >= grid[0].length) return;

        if (spawnTool) {
            spawnX = x;
            spawnY = y;
        } else {
            grid[y][x] = brush;
        }
        repaint();
    }

    public BufferedImage texture(String path) {
        return textures.computeIfAbsent(path, p-> {
            try (InputStream in = GameFiles.open(p)) {
                return in != null ? ImageIO.read(in) : null;
            } catch (IOException e) {
                return null;
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (grid == null) return;

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                int px = x * TILE_SIZE;
                int py = y * TILE_SIZE;
                BufferedImage img = texture(TileRegistry.get(grid[y][x]).getTexture());
                if (img != null) {
                    g.drawImage(img, px, py, TILE_SIZE, TILE_SIZE, null);
                } else {
                    g.setColor(Color.MAGENTA);
                    g.fillRect(px, py, TILE_SIZE, TILE_SIZE);
                }
                g.setColor(new Color(0, 0, 0, 60));
                g.drawRect(px, py, TILE_SIZE, TILE_SIZE);
            }
        }

        int cx = spawnX * TILE_SIZE + TILE_SIZE / 2;
        int cy = spawnY * TILE_SIZE + TILE_SIZE / 2;
        double yaw = Math.toRadians(spawnYaw);
        g.setColor(Color.CYAN);
        g.fillOval(cx - 8, cy - 8, 16, 16);
        g.drawLine(cx, cy, cx + (int) (Math.sin(yaw) * 16), cy - (int) (Math.cos(yaw) * 16));
    }
}
