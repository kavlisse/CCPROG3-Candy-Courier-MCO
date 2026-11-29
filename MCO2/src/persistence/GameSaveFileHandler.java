package persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import model.Game;

/**
 * Reads and writes the player's saved Candy Courier game.
 *
 * The complete Game model is stored so the player, inventory, world,
 * factory contents, house delivery states, and day number are preserved.
 *
 * @author Katelyn and Shaira
 * @version 1.0
 */
public class GameSaveFileHandler {

    /** The location of the saved game file. */
    private final String filePath;

    /**
     * Constructs a handler for the specified save file.
     *
     * @param filePath the path of the save file
     */
    public GameSaveFileHandler(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Save file path cannot be empty.");
        }
        this.filePath = filePath;
    }

    /**
     * Saves the current game to disk. A temporary file is written first
     * so an interrupted write does not immediately replace a working save.
     *
     * @param game the game to save
     * @return true if the game was saved successfully
     */
    public boolean saveGame(Game game) {
        if (game == null || game.getPlayer() == null || !game.isRunning()) {
            return false;
        }

        File saveFile = new File(filePath);
        File temporaryFile = new File(filePath + ".tmp");

        try (ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream(temporaryFile))) {
            output.writeObject(game);
        }
        catch (IOException e) {
            temporaryFile.delete();
            return false;
        }

        try {
            Files.move(temporaryFile.toPath(), saveFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException e) {
            try {
                Files.move(temporaryFile.toPath(), saveFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException moveException) {
                temporaryFile.delete();
                return false;
            }
        }
        catch (IOException e) {
            temporaryFile.delete();
            return false;
        }

        return true;
    }

    /**
     * Loads the previously saved game.
     *
     * @return the saved game, or null if no valid save can be loaded
     */
    public Game loadGame() {
        File saveFile = new File(filePath);

        if (!saveFile.isFile() || saveFile.length() == 0) {
            return null;
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new FileInputStream(saveFile))) {
            Object savedObject = input.readObject();

            if (savedObject instanceof Game) {
                return (Game) savedObject;
            }
        }
        catch (IOException | ClassNotFoundException e) {
            return null;
        }

        return null;
    }

    /**
     * Checks whether a non-empty save file exists.
     *
     * @return true if a save file exists
     */
    public boolean hasSavedGame() {
        File saveFile = new File(filePath);
        return saveFile.isFile() && saveFile.length() > 0;
    }

    /**
     * Deletes the saved game, for example when a new adventure is started
     * or the current adventure is completed.
     *
     * @return true if the save file was deleted or did not exist
     */
    public boolean deleteSavedGame() {
        try {
            Files.deleteIfExists(new File(filePath).toPath());
            Files.deleteIfExists(new File(filePath + ".tmp").toPath());
            return true;
        }
        catch (IOException e) {
            return false;
        }
    }
}
