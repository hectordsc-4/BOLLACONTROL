package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import Model.Model;
public class View extends JFrame {

    final Model model;
    final DrawPanel drawPanel;
    final DataPanel dataPanel;
    final ControlPanel controlPanel;

    public View(Model model) {
        super("Simulador de Física de Bolas - Colisiones Naturales");
        this.model = model;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        dataPanel = new DataPanel();
        drawPanel = new DrawPanel(model, dataPanel);
        controlPanel = new ControlPanel();

        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.add(dataPanel, BorderLayout.NORTH);
        leftPanel.add(controlPanel, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(drawPanel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    // Métodos para que el Controller configure los listeners
    public void setPauseListener(Runnable listener) {
        controlPanel.pauseButton.addActionListener(e -> listener.run());
    }

    public void setResumeListener(Runnable listener) {
        controlPanel.resumeButton.addActionListener(e -> listener.run());
    }

    public void setRestartListener(Runnable listener) {
        controlPanel.restartButton.addActionListener(e -> listener.run());
    }

    public void setAddBallListener(Runnable listener) {
        controlPanel.addBallButton.addActionListener(e -> listener.run());
    }

    public void setPlayerBallListener(Runnable listener) {
        controlPanel.playerBallButton.addActionListener(e -> listener.run());
    }

    public void repaintDrawPanel() {
        drawPanel.repaint();
    }

    public void updateDataPanel(int fps, double renderTime, int ballCount) {
        dataPanel.setFps(fps);
        dataPanel.setRenderTime(renderTime);
        dataPanel.setBallCount(ballCount);
    }
}

class DrawPanel extends JPanel {

    final Model model;
    final DataPanel dataPanel;

    public DrawPanel(Model model, DataPanel dataPanel) {
        this.model = model;
        this.dataPanel = dataPanel;

        setPreferredSize(new Dimension(model.roomWidth, model.roomHeight));
        setBackground(Color.WHITE);
        setFocusable(true);
        requestFocusInWindow();
        setupKeyBindings();
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke("pressed UP"), "UP_P");
        im.put(KeyStroke.getKeyStroke("pressed DOWN"), "DOWN_P");
        im.put(KeyStroke.getKeyStroke("pressed LEFT"), "LEFT_P");
        im.put(KeyStroke.getKeyStroke("pressed RIGHT"), "RIGHT_P");

        im.put(KeyStroke.getKeyStroke("released UP"), "UP_R");
        im.put(KeyStroke.getKeyStroke("released DOWN"), "DOWN_R");
        im.put(KeyStroke.getKeyStroke("released LEFT"), "LEFT_R");
        im.put(KeyStroke.getKeyStroke("released RIGHT"), "RIGHT_R");

        am.put("UP_P", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ay = -model.controlledBall.accel;
            }
        });
        am.put("DOWN_P", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ay = model.controlledBall.accel;
            }
        });
        am.put("LEFT_P", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ax = -model.controlledBall.accel;
            }
        });
        am.put("RIGHT_P", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ax = model.controlledBall.accel;
            }
        });

        am.put("UP_R", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ay = 0;
            }
        });
        am.put("DOWN_R", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ay = 0;
            }
        });
        am.put("LEFT_R", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ax = 0;
            }
        });
        am.put("RIGHT_R", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (model.controlledBall != null) model.controlledBall.ax = 0;
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        synchronized (model) {
            for (Model.Ball b : model.balls) {
                g.setColor(b.color);
                g.fillOval((int) (b.x - b.r), (int) (b.y - b.r), b.r * 2, b.r * 2);

                g.setColor(Color.BLACK);
                g.drawOval((int) (b.x - b.r), (int) (b.y - b.r), b.r * 2, b.r * 2);

                if (b.isPlayer) {
                    g.setColor(Color.WHITE);
                    g.drawString("P", (int) b.x - 3, (int) b.y + 3);
                }
            }
        }
    }
}

class DataPanel extends JPanel {
    private final JLabel fpsLabel = new JLabel("FPS:0");
    private final JLabel renderLabel = new JLabel("Render µs:0");
    private final JLabel ballsLabel = new JLabel("Bolas:0");

    public DataPanel() {
        setBorder(BorderFactory.createTitledBorder("Datos"));
        setLayout(new GridLayout(3, 1));
        add(fpsLabel);
        add(renderLabel);
        add(ballsLabel);
    }

    public void setFps(int fps) { fpsLabel.setText("FPS:" + fps); }
    public void setRenderTime(double ms) { renderLabel.setText(String.format("Render µs: %.3f", ms * 1000)); }
    public void setBallCount(int count) { ballsLabel.setText("Bolas:" + count); }
}

class ControlPanel extends JPanel {
    final JButton pauseButton = new JButton("Pausar");
    final JButton resumeButton = new JButton("Reanudar");
    final JButton restartButton = new JButton("Reiniciar");
    final JButton addBallButton = new JButton("Añadir bola");
    final JButton playerBallButton = new JButton("Bola jugador");

    public ControlPanel() {
        setLayout(new GridLayout(5, 1, 5, 5));
        setBorder(BorderFactory.createTitledBorder("Controles"));

        add(pauseButton);
        add(resumeButton);
        add(restartButton);
        add(addBallButton);
        add(playerBallButton);

        // Los listeners se configurarán desde fuera
    }
}

