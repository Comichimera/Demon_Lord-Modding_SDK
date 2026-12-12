package com.tag.editor;

import game.map.LevelManager;
import game.map.MapData;
import game.map.MapLoader;
import game.util.GameFiles;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class MapView extends JPanel {
    private static final int TILE_SIZE = 32;
    private final Map<String, BufferedImage> textures = new HashMap<>();
    private MapData map;

    public void load(LevelManager.Level level) {
        map = MapLoader.loadMap(level.mapPath);
        setPreferredSize(new Dimension(map.getWidth() * TILE_SIZE, map.getHeight() * TILE_SIZE));
        revalidate();
        repaint();
    }

    private BufferedImage texture(String path) {
        return textures.computeIfAbsent(path, p -> {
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
        if (map == null) return;

        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                int px = x * TILE_SIZE;
                int py = y * TILE_SIZE;
                BufferedImage img = texture(map.getTile(y, x).getDefinition().getTexture());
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

        int cx = map.getPlayerSpawnX() * TILE_SIZE + TILE_SIZE / 2;
        int cy = map.getPlayerSpawnY() * TILE_SIZE + TILE_SIZE / 2;
        double yaw = Math.toRadians(map.getCameraYaw());
        g.setColor(Color.CYAN);
        g.fillOval(cx - 8, cy - 8, 16, 16);
        g.drawLine(cx, cy, cx + (int) (Math.sin(yaw) * 16), cy - (int) (Math.cos(yaw) * 16));
    }
}
