package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.content.spell.pattern.DefaultSpellPatterns;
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
    private final List<SpellPreset> presets;
    private final JList<SpellElement> elements;
    private final JComboBox<SpellShape> shapes;
    private final JComboBox<SpellPattern> patterns;
    private final JComboBox<SpellBehavior> behaviors;
    private final JLabel behaviorDescription;
    private final JSpinner cooldown;
    private final JLabel constraintLabel;
    private final DrawingCanvas canvas;

    public SpellWorkshopPanel(GameCatalog catalog,List<SpellPreset> presets,Runnable back){
        this.presets=presets;
        setLayout(new BorderLayout(12,12));setBorder(new EmptyBorder(18,26,18,26));setBackground(Theme.BACKGROUND);
        JLabel title=new JLabel("Atelier de sorts");title.setFont(new Font("SansSerif",Font.BOLD,28));title.setForeground(Theme.TEXT);
        add(title,BorderLayout.NORTH);
        JPanel body=new JPanel(new GridLayout(1,2,14,0));body.setOpaque(false);
        JPanel form=new JPanel();form.setBackground(Theme.PANEL);form.setBorder(new EmptyBorder(14,16,14,16));
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        JTextField name=new JTextField("Mon sort");
        shapes=new JComboBox<>(catalog.shapes().toArray(SpellShape[]::new));
        patterns=new JComboBox<>(DefaultSpellPatterns.all().toArray(SpellPattern[]::new));
        behaviors=new JComboBox<>(SpellBehavior.values());
        SpellShape initialShape=(SpellShape)shapes.getSelectedItem();
        behaviors.setSelectedItem(SpellBehavior.defaultForShape(initialShape.id()));
        behaviorDescription=new JLabel(((SpellBehavior)behaviors.getSelectedItem()).description());
        behaviorDescription.setForeground(Theme.MUTED);
        behaviorDescription.setAlignmentX(Component.LEFT_ALIGNMENT);
        elements=new JList<>(catalog.elements().toArray(SpellElement[]::new));
        elements.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);elements.setVisibleRowCount(4);
        cooldown=new JSpinner(new SpinnerNumberModel(1.0,0.5,20.0,0.5));
        constraintLabel=new JLabel("Recharge minimale : —");constraintLabel.setForeground(Theme.ACCENT);
        canvas=new DrawingCanvas(this::refreshConstraint);
        JButton loadPattern=new JButton("Charger le tracé");
        loadPattern.addActionListener(event -> {
            SpellPattern pattern=(SpellPattern)patterns.getSelectedItem();
            if(pattern==null)return;
            catalog.shapes().stream().filter(shape->shape.id().equals(pattern.shapeId())).findFirst()
                    .ifPresent(shapes::setSelectedItem);
            canvas.setPoints(pattern.points());
            refreshConstraint();
        });
        JButton save=new JButton("Enregistrer le preset");
        save.addActionListener(event->savePreset(name));
        JButton clear=new JButton("Effacer le dessin");clear.addActionListener(event->canvas.clear());
        JButton backButton=new JButton("Retour au menu");backButton.addActionListener(event->back.run());
        elements.addListSelectionListener(event->{if(!event.getValueIsAdjusting())refreshConstraint();});
        shapes.addActionListener(event->refreshConstraint());
        behaviors.addActionListener(event->{
            SpellBehavior selected=(SpellBehavior)behaviors.getSelectedItem();
            if(selected!=null)behaviorDescription.setText(selected.description());
        });
        form.add(new JLabel("Nom du sort"));form.add(name);
        form.add(Box.createVerticalStrut(8));form.add(new JLabel("Forme"));form.add(shapes);
        form.add(Box.createVerticalStrut(8));form.add(new JLabel("Comportement du sort"));form.add(behaviors);
        form.add(behaviorDescription);
        form.add(Box.createVerticalStrut(8));form.add(new JLabel("Tracé de départ (modifiable)"));
        form.add(patterns);form.add(loadPattern);
        form.add(Box.createVerticalStrut(8));form.add(new JLabel("Éléments — combinaisons libres"));
        form.add(new JScrollPane(elements));form.add(Box.createVerticalStrut(8));
        form.add(new JLabel("Recharge choisie (secondes)"));form.add(cooldown);form.add(constraintLabel);
        form.add(Box.createVerticalStrut(8));form.add(save);form.add(clear);form.add(Box.createVerticalGlue());form.add(backButton);
        JScrollPane formScroll=new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(Theme.PANEL);
        body.add(formScroll);body.add(canvas);add(body,BorderLayout.CENTER);
        refreshConstraint();
    }

    private void refreshConstraint(){
        if(canvas==null||elements==null||shapes==null||cooldown==null)return;
        double minimum=SpellConstraints.minimumCooldown(((SpellShape)shapes.getSelectedItem()).id(),
                canvas.points(),Math.max(1,elements.getSelectedValuesList().size()));
        SpellShape selectedShape=(SpellShape)shapes.getSelectedItem();
        String size=SpellGeometry.sizeLabel(selectedShape.id(),canvas.points());
        constraintLabel.setText(String.format("Min %.1f s • %s",minimum,size));
        if(((Number)cooldown.getValue()).doubleValue()<minimum)cooldown.setValue(minimum);
    }

    private void savePreset(JTextField name){
        List<SpellElement> selected=elements.getSelectedValuesList();
        if(selected.isEmpty()){JOptionPane.showMessageDialog(this,"Choisis au moins un élément.");return;}
        if(canvas.points().size()<2){JOptionPane.showMessageDialog(this,"Dessine ton sort dans la zone de droite.");return;}
        SpellShape shape=(SpellShape)shapes.getSelectedItem();
        double minimum=SpellConstraints.minimumCooldown(shape.id(),canvas.points(),selected.size());
        double chosen=Math.max(((Number)cooldown.getValue()).doubleValue(),minimum);
        cooldown.setValue(chosen);
        presets.add(new SpellPreset(UUID.randomUUID().toString(),
                name.getText().isBlank()?"Sort sans nom":name.getText().trim(),shape.id(),
                selected.stream().map(SpellElement::id).toList(),canvas.points(),chosen,
                (SpellBehavior)behaviors.getSelectedItem()));
        JOptionPane.showMessageDialog(this,String.format("Preset enregistré. Recharge : %.1f s",chosen));
        canvas.clear();
    }

    private static final class DrawingCanvas extends JPanel{
        private final List<SpellPoint> points=new ArrayList<>();
        private final Runnable changed;
        private DrawingCanvas(Runnable changed){
            this.changed=changed;setBackground(new Color(10,14,23));
            setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.ACCENT,2),
                    "Dessine autour du repère central"));
            addMouseListener(new MouseAdapter(){@Override public void mousePressed(MouseEvent e){points.clear();addPoint(e);changed.run();repaint();}});
            addMouseMotionListener(new MouseAdapter(){@Override public void mouseDragged(MouseEvent e){addPoint(e);changed.run();repaint();}});
        }
        private void addPoint(MouseEvent e){
            if(getWidth()<=0||getHeight()<=0)return;
            points.add(new SpellPoint(Math.max(0,Math.min(1,e.getX()/(double)getWidth())),
                    Math.max(0,Math.min(1,e.getY()/(double)getHeight()))));
        }
        private List<SpellPoint> points(){return List.copyOf(points);}
        private void setPoints(List<SpellPoint> values){
            points.clear();points.addAll(values);changed.run();repaint();
        }
        private void clear(){points.clear();changed.run();repaint();}
        @Override protected void paintComponent(Graphics graphics){
            super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(255,255,255,65));g.drawLine(getWidth()/2,0,getWidth()/2,getHeight());
            g.drawLine(0,getHeight()/2,getWidth(),getHeight()/2);
            g.setColor(Theme.ACCENT);g.setStroke(new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=1;i<points.size();i++){SpellPoint a=points.get(i-1),b=points.get(i);
                g.drawLine((int)(a.x()*getWidth()),(int)(a.y()*getHeight()),
                        (int)(b.x()*getWidth()),(int)(b.y()*getHeight()));}
            g.dispose();
        }
    }
}
