
package view;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class PlayerSprite {

    private static BufferedImage spriteSheet;

    private static final int COLUMNS = 6;
    private static final int ROWS = 4;
    private static final int FRAMES_PER_DIRECTION = 3;

    static {
        try {
            File imageFile = new File("src/assets/blue_courier.png");

            System.out.println(
                "Looking for sprite at: " +
                imageFile.getAbsolutePath()
            );

            System.out.println(
                "File exists: " + imageFile.exists()
            );

            spriteSheet = ImageIO.read(imageFile);

            if (spriteSheet == null) {
                System.err.println(
                    "Could not decode blue_courier.png"
                );
            } else {
                System.out.println(
                    "Sprite loaded successfully: " +
                    spriteSheet.getWidth() + "x" +
                    spriteSheet.getHeight()
                );
            }

        } catch (Exception e) {
            System.err.println(
                "Error loading player sprite: " +
                e.getMessage()
            );
            e.printStackTrace();
        }
    }

    /**
     * Returns the appropriate animation frame
     * based on the player's movement direction.
     */
    public static BufferedImage getFrame(
        String direction,
        int frame
    ) {

        if (spriteSheet == null) {
            return null;
        }

        if (direction == null) {
            direction = "down";
        }

        int row;
        int column;

        // Keep animation within the three walking frames.
        frame = Math.floorMod(
            frame,
            FRAMES_PER_DIRECTION
        );

        switch (direction.toLowerCase()) {

            case "up":
                row = 0;
                column = 3 + frame;
                break;

            case "right":
                row = 2;
                column = frame;
                break;

            case "left":
                row = 2;
                column = 3 + frame;
                break;

            case "down":
            default:
                row = 0;
                column = frame;
                break;
        }

        // Calculate the individual frame dimensions.
        int frameWidth =
            spriteSheet.getWidth() / COLUMNS;

        int frameHeight =
            spriteSheet.getHeight() / ROWS;

        int x = column * frameWidth;
        int y = row * frameHeight;

        // Return the selected sprite.
        return spriteSheet.getSubimage(
            x,
            y,
            frameWidth,
            frameHeight
        );
    }

}
