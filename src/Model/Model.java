package Model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Model {
    public final PhysicsEngine physics;

    public volatile boolean isAlive = true;
    public int roomWidth, roomHeight;
    public final List<Ball> balls = new ArrayList<>();
    public final Random rand = new Random();

    public int minRadius = 6, maxRadius = 36;
    public double minSpeed = 50, maxSpeed = 300;
    public Ball controlledBall = null;

    public Model(PhysicsEngine physics, int roomWidth, int roomHeight) {
        this.physics = physics;
        this.roomWidth = roomWidth;
        this.roomHeight = roomHeight;
        initRandomBalls();
    }

    public synchronized void initRandomBalls() {
        balls.clear();
        controlledBall = null;
        int n = 5 + rand.nextInt(4);
        for (int i = 0; i < n; i++) addRandomBall();
    }

    public synchronized void addRandomBall() {
        int r = rand.nextInt(maxRadius - minRadius + 1) + minRadius;
        double speed = minSpeed + rand.nextDouble() * (maxSpeed - minSpeed);
        double angle = rand.nextDouble() * Math.PI * 2;
        double vx = Math.cos(angle) * speed;
        double vy = Math.sin(angle) * speed;
        int x = r + rand.nextInt(Math.max(1, roomWidth - 2 * r));
        int y = r + rand.nextInt(Math.max(1, roomHeight - 2 * r));
        Color c = new Color(rand.nextInt(200) + 30, rand.nextInt(200) + 30, rand.nextInt(200) + 30);

        balls.add(new Ball(physics, x, y, vx, vy, r, c));
    }

    public synchronized void generatePlayerBall() {
        Ball b = new Ball(physics, roomWidth / 2.0, roomHeight / 2.0, 0, 0, 22, Color.RED);
        b.isPlayer = true;
        b.accel = 400;
        this.controlledBall = b;
        balls.add(b);
    }

    public BallEventType detectEvent(Ball ball, double newX, double newY) {
        if (newX - ball.r <= 0 || newX + ball.r >= roomWidth ||
                newY - ball.r <= 0 || newY + ball.r >= roomHeight) {
            return BallEventType.WALL_COLLISION;
        }

        for (Ball other : balls) {
            if (other != ball && !other.isPlayer) {
                if (physics.willBallsCollide(newX, newY, ball.r, other.x, other.y, other.r)) {
                    return BallEventType.BALL_COLLISION;
                }
            }
        }

        return BallEventType.NONE;
    }

    public synchronized void handleWallCollision(Ball ball, double newX, double newY) {
        if (newX - ball.r <= 0) {
            ball.x = ball.r;
            ball.vx = Math.abs(ball.vx);
        } else if (newX + ball.r >= roomWidth) {
            ball.x = roomWidth - ball.r;
            ball.vx = -Math.abs(ball.vx);
        }

        if (newY - ball.r <= 0) {
            ball.y = ball.r;
            ball.vy = Math.abs(ball.vy);
        } else if (newY + ball.r >= roomHeight) {
            ball.y = roomHeight - ball.r;
            ball.vy = -Math.abs(ball.vy);
        }
    }

    public synchronized Ball findCollidingBall(Ball ball, double newX, double newY) {
        for (Ball other : balls) {
            if (other != ball && !other.isPlayer) {
                if (physics.willBallsCollide(newX, newY, ball.r, other.x, other.y, other.r)) {
                    return other;
                }
            }
        }
        return null;
    }

    public synchronized void resolveBallCollision(Ball ball1, Ball ball2) {
        physics.resolveBallCollision(ball1, ball2);
    }

    public static class Ball {
        private final PhysicsEngine physics;

        public double x, y, vx, vy;
        public int r;
        public Color color;

        public double ax = 0, ay = 0;
        public double accel = 400;
        public boolean isPlayer = false;

        public Ball(PhysicsEngine physics, double x, double y, double vx, double vy, int r, Color color) {
            this.physics = physics;
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.r = r;
            this.color = color;
        }

        public MovementIntent calculateMovementIntent(double dt) {
            if (isPlayer) {
                vx = physics.calculateNewVelocity(vx, ax, dt);
                vy = physics.calculateNewVelocity(vy, ay, dt);
            }

            double newX = physics.calculateNewPosition(x, vx, ax, dt);
            double newY = physics.calculateNewPosition(y, vy, ay, dt);

            return new MovementIntent(this, newX, newY);
        }
    }
}
