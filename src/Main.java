import Controller.Controller;
import Model.Model;
import View.View;
import Model.PhysicsEngine;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PhysicsEngine physics = new PhysicsEngine();
            Model model = new Model(physics, 800, 600);
            View view = new View(model);
            Controller controller = new Controller(model, view);
            view.setVisible(true);
            controller.start();
        });
    }
}