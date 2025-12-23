import javax.swing.*;
import java.awt.*;

public class CircleFromSquare extends JPanel {

    // Radius of the circle (distance from the center to the edge)
    private int radius = 50;

    // Current position of the circle's center
    private double centerX = 200;
    private double centerY = 200;

    // Velocities along X and Y axes
    private double velX = 3;
    private double velY = 5;

    // Gravity acceleration applied each frame when not grounded
    private double gravity = 0.5;

    // Loss factor for bounces (reduces velocity after collision)
    private double bounceLoss = 0.8;

    // Friction applied to horizontal velocity when the ball is on the floor
    private double friction = 0.99;

    // Threshold for stopping vertical bouncing
    private double STOP_THRESHOLD = 1.0;

    // Tracks whether the ball is touching the floor
    private boolean grounded = false;

    public CircleFromSquare() {
        // Set the panel background to black
        setBackground(Color.BLACK);
        // Ensure the panel paints the background
        setOpaque(true);

        // Create a Swing timer to update movement ~60 FPS
        Timer timer = new Timer(16, e -> move());
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Clears the panel with the background color

        g.setColor(Color.WHITE); // Set the drawing color for the circle

        /*
         * Drawing the circle pixel by pixel:
         * We loop through a square area that bounds the circle.
         * The square's dimensions are from (centerX-radius, centerY-radius)
         * to (centerX+radius, centerY+radius). This reduces unnecessary calculations
         * outside the circle.
         */
        for (int y = (int)(centerY - radius); y <= (int)(centerY + radius); y++) {
            for (int x = (int)(centerX - radius); x <= (int)(centerX + radius); x++) {

                // dx and dy are the distances of the current pixel from the circle's center
                int dx = x - (int)centerX;
                int dy = y - (int)centerY;

                /*
                 * Circle equation:
                 * Any point (x, y) is inside the circle if:
                 *      dx^2 + dy^2 <= radius^2
                 * If true, we color that pixel white.
                 */
                if (dx * dx + dy * dy <= radius * radius) {
                    // Draw a 1x1 rectangle at this pixel to represent the circle
                    g.fillRect(x, y, 1, 1);
                }
            }
        }
    }

    public void move() {
        // Apply gravity only if the ball is not on the floor
        if (!grounded) {
            velY += gravity;
        }

        // Update position using the current velocities
        centerX += velX;
        centerY += velY;

        // Vertical collision with floor
        if (centerY + radius >= getHeight()) {
            centerY = getHeight() - radius; // Snap to floor

            // Stop bouncing if velocity is very small
            if (Math.abs(velY) < STOP_THRESHOLD) {
                velY = 0;
                grounded = true; // The ball is now resting on the floor
            } else {
                // Invert vertical velocity and reduce by bounceLoss
                velY = -velY * bounceLoss;
                grounded = false;
            }
        } else {
            grounded = false; // Ball is in the air
        }

        // Apply horizontal friction when the ball is grounded
        if (grounded) {
            velX *= friction;
            if (Math.abs(velX) < 0.01) velX = 0; // Stop completely if very slow
        }

        // Horizontal collision with left wall
        if (centerX - radius <= 0) {
            centerX = radius; // Snap to wall
            if (Math.abs(velX) > 0.01) velX = -velX * bounceLoss; // Invert and reduce velocity
            else velX = 0;
        }
        // Horizontal collision with right wall
        else if (centerX + radius >= getWidth()) {
            centerX = getWidth() - radius; // Snap to wall
            if (Math.abs(velX) > 0.01) velX = -velX * bounceLoss; // Invert and reduce velocity
            else velX = 0;
        }

        // Debug output to track velocities
        System.out.printf("velX: %.3f | velY: %.3f%n", velX, velY);

        // Repaint panel to show updated position
        repaint();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Bouncing Circle");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        CircleFromSquare panel = new CircleFromSquare();
        frame.add(panel);
        frame.setVisible(true);
    }
}
/*
Plain English:

“Look at a square of pixels around the circle’s center.
For each pixel, check if it’s close enough to the center to be inside the circle.
If it is, color it white; if not, leave it black.
Then move the circle according to gravity and bouncing, and redraw it every frame.”
 */