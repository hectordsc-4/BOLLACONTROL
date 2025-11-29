package Model;

public class MovementIntent {
    public final double newX, newY;
    public final Model.Ball ball;

    public MovementIntent(Model.Ball ball, double newX, double newY) {
        this.ball = ball;
        this.newX = newX;
        this.newY = newY;
    }
}