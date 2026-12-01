
package view;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Handles the loading and extraction of the courier's animation sprites.
 * Loads the player sprite sheet and retrieves individual animation frames
 * based on the courier's movement direction and current animation frame.
 * @author Katelyn and Shaira
 * @version 3.0 
*/
public class PlayerSprite {

    /** The loaded sprite sheet containing all player animation frames. */
    private static BufferedImage spriteSheet;

    /** The number of columns in the sprite sheet. */
    private static final int COLUMNS = 6;

    /** The number of rows in the sprite sheet. */
    private static final int ROWS = 4;

    /** The number of walking animation frames available per direction. */
    private static final int FRAMES_PER_DIRECTION = 3;

    /**
     * Loads the player sprite sheet when the class is initialized.
     * Checks whether the image file exists, attempts to decode it,
     * and displays diagnostic information about the loading process.
     * Prints an error message and stack trace if loading fails.
     */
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
     * Returns the appropriate animation frame based on the player's
     * movement direction and requested animation frame.
     * Extracts the selected image from the loaded sprite sheet.
     * If the sprite sheet is unavailable, returns null.
     *
     * @param direction the player's movement direction
     *                  ("up", "down", "left", or "right")
     * @param frame the requested animation frame index
     * @return the extracted animation frame, or null if the sprite sheet
     *         has not been loaded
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

        // Calculate exact frame boundaries to avoid including
        // pixels from neighboring animation rows or columns.
        int x1 = column * spriteSheet.getWidth() / COLUMNS;
        int x2 = (column + 1) * spriteSheet.getWidth() / COLUMNS;

        int y1 = row * spriteSheet.getHeight() / ROWS;
        int y2 = (row == 2)
            ? 760
            : (row + 1) * spriteSheet.getHeight() / ROWS;

        // Extract only the selected animation frame.
        return spriteSheet.getSubimage(
            x1,
            y1,
            x2 - x1,
            y2 - y1
        );
    }

}
