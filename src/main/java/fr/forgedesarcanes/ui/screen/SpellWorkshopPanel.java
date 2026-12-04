package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.spell.*;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class SpellWorkshopPanel extends JPanel {
    public SpellWorkshopPanel(GameCatalog catalog, List<SpellPreset> presets, Runnable back) {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 28, 20, 28));
        setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Atelier de sorts");
        title.setFont(new Font("SansSerif", Font.BOLD, 28)); title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 14, 0));
        content.setOpaque(false);
        JPanel controls = new JPanel();
        controls.setBackground(Theme.PANEL); controls.setBorder(new EmptyBorder(18,18,18,18));
        controls.setLayout(new BoxLayout(controls,BoxLayout.Y_AXIS));
        JTextField name = new JTextField("Mon sort");
        JComboBox<SpellShape> shapes = new JComboBox<>(catalog.shapes().toArray(SpellShape[]::new));
        JList<SpellElement> elements = new JList<>(catalog.elements().toArray(SpellElement[]::new));
        elements.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        elements.setVisibleRowCount(4);
        JLabel status = new JLabel("Trace une forme, puis choisis les éléments.");
        status.setForeground(Theme.ACCENT);
        JButton save = new JButton("Enregistrer le preset");
        save.addActionListener(event -> {
            List<SpellElement> selected=elements.getSelectedValuesList();
            if(selected.isEmpty()){status.setText("Choisis au moins un élément.");return;}
            if(canvas.points().size()<2){status.setText("Dessine un tracé d’au moins deux points.");return;}
            String spellName=name.getText().isBlank()?"Sort sans nom":name.getText().trim();
            presets.add(new SpellPreset(UUID.randomUUID().toString(),spellName,
                    ((SpellShape)shapes.getSelectedItem()).id(),
                    selected.stream().map(SpellElement::id).toList(),canvas.points()));
            status.setText("Preset enregistré pour cette session.");
            canvas.clear();
        });
        JButton clear = new JButton("Effacer le dessin");
        clear.addActionListener(event -> canvas.clear());
        JButton backButton = new JButton("Retour au menu");
        backButton.addActionListener(event -> back.run());
        controls.add(new JLabel("Nom du sort")); controls.add(name);
        controls.add(Box.createVerticalStrut(10)); controls.add(new JLabel("Type de zone")); controls.add(shapes);
        controls.add(Box.createVerticalStrut(10)); controls.add(new JLabel("Éléments — tu peux en combiner plusieurs"));
        controls.add(new JScrollPane(elements)); controls.add(Box.createVerticalStrut(10));
        controls.add(save); controls.add(clear); controls.add(status); controls.add(Box.createVerticalGlue()); controls.add(backButton);

        canvas = new DrawingCanvas();
        content.add(controls); content.add(canvas);
        add(content,BorderLayout.CENTER);
    }

    private final DrawingCanvas canvas;

    private static final class DrawingCanvas extends JPanel {
        private final List<SpellPoint> points=new ArrayList<>();
        private DrawingCanvas(){
            setBackground(new Color(10,14,23));setBorder(BorderFactory.createLineBorder(Theme.ACCENT,2));
            addMouseListener(new MouseAdapter(){@Override public void mousePressed(MouseEvent e){points.clear();addPoint(e);}});
            addMouseMotionListener(new MouseAdapter(){@Override public void mouseDragged(MouseEvent e){addPoint(e);repaint();}});
        }
        private void addPoint(MouseEvent e){
            if(getWidth()<=0||getHeight()<=0)return;
            points.add(new SpellPoint(Math.max(0,Math.min(1,e.getX()/(double)getWidth())),
                    Math.max(0,Math.min(1,e.getY()/(double)getHeight()))));
        }
        private List<SpellPoint> points(){return List.copyOf(points);}
        private void clear(){points.clear();repaint();}
        @Override protected void paintComponent(Graphics graphics){
            super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(255,255,255,50));g.drawLine(getWidth()/2,0,getWidth()/2,getHeight());
            g.drawLine(0,getHeight()/2,getWidth(),getHeight()/2);
            g.setColor(Theme.ACCENT);g.setStroke(new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=1;i<points.size();i++){
                SpellPoint a=points.get(i-1),b=points.get(i);
                g.drawLine((int)(a.x()*getWidth()),(int)(a.y()*getHeight()),
                        (int)(b.x()*getWidth()),(int)(b.y()*getHeight()));
            }
            g.dispose();
        }
    }
}
