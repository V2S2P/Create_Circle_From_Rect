import javax.swing.*;
import java.awt.*;

public class CircleFromSquare extends JPanel {

    // Radius of the circle (distance from the center to the edge)
    private int radius = 30;

    // Current position of the circle's center
    private double centerX = 50;
    private double centerY = 50;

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

    // Rotation speed
    private double rotationSpeed = 0.05;

    // Rotation angle of circle
    private double rotationAngle = 0;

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
        for (int y = (int) (centerY - radius); y <= (int) (centerY + radius); y++) {
            for (int x = (int) (centerX - radius); x <= (int) (centerX + radius); x++) {

                // dx and dy are the distances of the current pixel from the circle's center
                int dx = x - (int) centerX;
                int dy = y - (int) centerY;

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
        // Draw a small dot on the edge of the circle to show rotation
        /*
        In mathematics, the polar coordinate system specifies a given point in a plane by using a distance and an angle as its two coordinates.
        These are the point's distance from a reference point called the pole, and
        the point's direction from the pole relative to the direction of the polar axis, a ray drawn from the pole.
         */
        int dotX = (int) (centerX + Math.cos(rotationAngle) * radius); // Start at the center of the circle (angle = 0)
        int dotY = (int) (centerY + Math.sin(rotationAngle) * radius); // Same idea. Then move radius pixels in direction given by rotationAngle

        /*
        Why cosine for X?
        cos(angle) gives the horizontal portion of the direction
        multiplied by radius → distance from center

        Why sine for Y?
        sin(angle) gives the vertical portion
        Swing’s Y-axis points downward, so this naturally works
         */

        g.setColor(Color.RED);
        // Reason for dotX - 3 is because the fillOval starts from the top left, we want it centered on dotX,dotY. Half of 6 is 3 (we offset by 3 pixels).
        g.fillOval(dotX - 3, dotY - 3, 6, 6);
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

        /* Rotation based on horizontal movement
        if(grounded) {
            rotationAngle += velX / radius;
        }
         */
        /*
        velX / radius converts how far the ball moved into how much it must rotate so the bottom point doesn’t slip.
         */
        rotationAngle += velX / radius;
        System.out.println("rotationAngle: " + rotationAngle);

        // Repaint panel to show updated position
        repaint();
    }
}
/*
Plain English:

“Look at a square of pixels around the circle’s center.
For each pixel, check if it’s close enough to the center to be inside the circle.
If it is, color it white; if not, leave it black.
Then move the circle according to gravity and bouncing, and redraw it every frame.”


One-sentence summary (read this twice)

Polar coordinates let you describe “a point on the circle” using angle + distance,
 and you convert that into (x, y) so Swing can draw it.
 */