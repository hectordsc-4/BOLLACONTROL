package Model;

public class PhysicsEngine {

    public double calculateNewPosition(double currentPos, double velocity, double acceleration, double dt) {
        return currentPos + velocity * dt + 0.5 * acceleration * dt * dt;
    }

    public double calculateNewVelocity(double currentVel, double acceleration, double dt) {
        return currentVel + acceleration * dt;
    }

    public boolean willBallsCollide(double x1, double y1, double r1, double x2, double y2, double r2) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        double distanceSquared = dx * dx + dy * dy;
        double minDistance = r1 + r2;
        return distanceSquared < minDistance * minDistance;
    }

    public void resolveBallCollision(Model.Ball ball1, Model.Ball ball2) {
        double dx = ball2.x - ball1.x;
        double dy = ball2.y - ball1.y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance == 0) return;

        double nx = dx / distance;
        double ny = dy / distance;

        double overlap = (ball1.r + ball2.r) - distance;
        if (overlap > 0) {
            double totalMass = 2.0;
            ball1.x -= nx * (overlap * (1.0 / totalMass));
            ball1.y -= ny * (overlap * (1.0 / totalMass));
            ball2.x += nx * (overlap * (1.0 / totalMass));
            ball2.y += ny * (overlap * (1.0 / totalMass));
        }

        double dvx = ball2.vx - ball1.vx;
        double dvy = ball2.vy - ball1.vy;
        double dotProduct = dvx * nx + dvy * ny;

        if (dotProduct > 0) return;

        double impulse = 2.0 * dotProduct / 2.0;

        ball1.vx += impulse * nx;
        ball1.vy += impulse * ny;
        ball2.vx -= impulse * nx;
        ball2.vy -= impulse * ny;

        ball1.vx *= 0.98;
        ball1.vy *= 0.98;
        ball2.vx *= 0.98;
        ball2.vy *= 0.98;
    }
}
