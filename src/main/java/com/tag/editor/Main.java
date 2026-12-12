package com.tag.editor;

import game.config.GameConfig;
import game.map.LevelManager;
import game.map.TileDefinitionLoader;
import game.map.TileRegistry;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        TileRegistry.initialize(TileDefinitionLoader.loadDefinitions());
        List<LevelManager.Level> levels = new LevelManager(GameConfig.path("levels", "/data/map/levels.json")).getLevels();

        SwingUtilities.invokeLater(() -> {
            MapView view = new MapView();
            Palette palette = new Palette(view);
            JComboBox<String> picker = new JComboBox<>();
            for (LevelManager.Level level : levels) picker.addItem(level.name);
            picker.addActionListener(e -> {
                view.load(levels.get(picker.getSelectedIndex()));
                palette.rebuild();
            });
            JFrame frame = new JFrame("Demon Lord Editor");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(picker, BorderLayout.NORTH);
            frame.add(new JScrollPane(palette), BorderLayout.WEST);
            frame.add(new JScrollPane(view), BorderLayout.CENTER);
            frame.setSize(900, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            view.load(levels.get(0));
            palette.rebuild();
        });
    }
}
