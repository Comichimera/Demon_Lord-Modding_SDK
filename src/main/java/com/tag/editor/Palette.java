package com.tag.editor;

import game.map.TileDefinition;
import game.map.TileRegistry;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Palette extends JPanel {
    private final MapView view;

    public Palette(MapView view) {
        this.view = view;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void rebuild() {
        removeAll();
        ButtonGroup group = new ButtonGroup();

        List<TileDefinition> defs = new ArrayList<>(TileRegistry.all());
        defs.sort(Comparator.comparing(TileDefinition::getId));
        for (TileDefinition def : defs) {
            JToggleButton button = new JToggleButton(def.getName() + " (" + def.getId() + ")");
            BufferedImage img = view.texture(def.getTexture());
            if (img != null) button.setIcon(new ImageIcon(img.getScaledInstance(24, 24, Image.SCALE_FAST)));
            button.addActionListener(e -> view.setBrush(def.getId()));
            addTool(button, group);
        }
        JToggleButton spawn = new JToggleButton("Player Spawn");
        spawn.addActionListener(e -> view.setSpawnTool());
        addTool(spawn, group);
        AbstractButton first = group.getElements().nextElement();
        first.doClick();
        revalidate();
        repaint();
    }

    private void addTool(JToggleButton button, ButtonGroup group) {
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        add(button);
        group.add(button);
    }
}
