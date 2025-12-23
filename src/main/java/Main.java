import javax.swing.*;
import java.awt.*;
import javax.swing.Timer;


public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Bouncing & Rolling Ball");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        CircleFromSquare panel = new CircleFromSquare();
        frame.add(panel);
        frame.setVisible(true);
    }
}
