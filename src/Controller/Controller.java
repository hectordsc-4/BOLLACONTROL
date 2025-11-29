package Controller;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import Model.Model;
import View.View;
import Model.BallEventType;
import Model.MovementIntent;
public class Controller implements Runnable {

    private final Model model;
    private final View view;
    private Thread thread;

    private long lastStatsTime = System.currentTimeMillis();
    private int framesThisSecond = 0;
    private long renderTimeAccumNanos = 0;

    public Controller(Model model, View view) {
        this.model = model;
        this.view = view;
        setupViewListeners();
    }

    private void setupViewListeners() {
        // El Controller configura los listeners en el View
        view.setPauseListener(() -> model.isAlive = false);
        view.setResumeListener(() -> model.isAlive = true);
        view.setRestartListener(this::restart);
        view.setAddBallListener(() -> {
            synchronized (model) { model.addRandomBall(); }
        });
        view.setPlayerBallListener(() -> {
            synchronized (model) { model.generatePlayerBall(); }
        });
    }

    public void start() {
        if (thread != null && thread.isAlive()) return;
        thread = new Thread(this, "GameLoop");
        thread.setDaemon(true);
        thread.start();
    }

    private void restart() {
        synchronized (model) { model.initRandomBalls(); }
        lastStatsTime = System.currentTimeMillis();
        framesThisSecond = 0;
        renderTimeAccumNanos = 0;
    }

    private void manageEvent(BallEventType event, MovementIntent intent) {
        switch (event) {
            case WALL_COLLISION ->
                    model.handleWallCollision(intent.ball, intent.newX, intent.newY);

            case BALL_COLLISION -> {
                Model.Ball other = model.findCollidingBall(intent.ball, intent.newX, intent.newY);
                if (other != null) {
                    model.resolveBallCollision(intent.ball, other);
                } else {
                    intent.ball.x = intent.newX;
                    intent.ball.y = intent.newY;
                }
            }

            case NONE -> {
                intent.ball.x = intent.newX;
                intent.ball.y = intent.newY;
            }
        }
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        while (true) {
            long now = System.nanoTime();
            double dt = (now - lastTime) / 1e9;
            lastTime = now;

            if (model.isAlive) {
                long t0 = System.nanoTime();
                stepPhysics(dt);
                renderTimeAccumNanos += System.nanoTime() - t0;
                SwingUtilities.invokeLater(view::repaintDrawPanel);
                framesThisSecond++;
            }

            if (System.currentTimeMillis() - lastStatsTime >= 1000) {
                int fps = framesThisSecond;
                double avgRenderMs = renderTimeAccumNanos / Math.max(1.0, framesThisSecond) / 1_000_000.0;
                SwingUtilities.invokeLater(() -> {
                    view.updateDataPanel(fps, avgRenderMs, model.balls.size());
                });
                framesThisSecond = 0;
                renderTimeAccumNanos = 0;
                lastStatsTime = System.currentTimeMillis();
            }

            try { Thread.sleep(10); } catch (Exception ignored) {}
        }
    }

    private void stepPhysics(double dt) {
        dt = Math.min(dt, 0.033);
        synchronized (model) {
            List<Model.Ball> nonPlayerBalls = new ArrayList<>();
            Model.Ball playerBall = null;

            for (Model.Ball ball : model.balls) {
                if (ball.isPlayer) {
                    playerBall = ball;
                } else {
                    nonPlayerBalls.add(ball);
                }
            }

            for (Model.Ball ball : nonPlayerBalls) {
                processBallMovement(ball, dt);
            }

            if (playerBall != null) {
                processBallMovement(playerBall, dt);
            }

            resolveRemainingCollisions();
        }
    }

    private void processBallMovement(Model.Ball ball, double dt) {
        MovementIntent intent = ball.calculateMovementIntent(dt);
        BallEventType event = model.detectEvent(ball, intent.newX, intent.newY);
        manageEvent(event, intent);
    }

    private void resolveRemainingCollisions() {
        List<Model.Ball> balls = model.balls;
        int maxIterations = 2;

        for (int iter = 0; iter < maxIterations; iter++) {
            boolean foundCollision = false;

            for (int i = 0; i < balls.size(); i++) {
                for (int j = i + 1; j < balls.size(); j++) {
                    Model.Ball a = balls.get(i);
                    Model.Ball b = balls.get(j);

                    if (model.physics.willBallsCollide(a.x, a.y, a.r, b.x, b.y, b.r)) {
                        model.resolveBallCollision(a, b);
                        foundCollision = true;
                    }
                }
            }

            if (!foundCollision) break;
        }
    }
}