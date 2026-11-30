
package persistence;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.*;
import model.Game;

/**
 * Stores one active adventure per player in the saves directory.
 * The legacy savegame.dat file is imported the first time saves are listed.
 *
 * @author Katelyn and Shaira
 * @version 1.0
 */
public class GameSaveFileHandler {

    /** Directory where individual player save files are stored. */
    private final File saveDirectory;

    /** Original save file used by earlier versions of the game. */
    private final File legacyFile;

    /**
     * Constructs a GameSaveFileHandler using the specified save directory.
     *
     * @param directoryPath the path of the directory for saved games
     * @throws IllegalArgumentException if the directory path is null or empty
     */
    public GameSaveFileHandler(String directoryPath) {
        if (directoryPath == null || directoryPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Save directory cannot be empty.");
        }

        saveDirectory = new File(directoryPath);
        legacyFile = new File("savegame.dat");
    }

    /**
     * Saves the current active game for the player.
     * The game is first written to a temporary file before replacing
     * the existing save file.
     *
     * @param game the game instance to save
     * @return true if the game was saved successfully; false otherwise
     */
    public boolean saveGame(Game game) {
        if (game == null || game.getPlayer() == null || !game.isRunning()) return false;

        String name = game.getPlayer().getName();

        if (name == null || name.trim().isEmpty()) return false;

        if (!saveDirectory.exists() && !saveDirectory.mkdirs()) return false;

        File target = fileFor(name);
        File temp = new File(target.getPath() + ".tmp");

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp))) {
            out.writeObject(game);
        } catch (IOException ex) {
            temp.delete();
            return false;
        }

        try {
            try {
                Files.move(temp.toPath(), target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException ex) {
            temp.delete();
            return false;
        }
    }

    /**
     * Loads the saved game belonging to the specified player.
     *
     * @param playerName the name of the player whose game should be loaded
     * @return the loaded game, or null if no valid save exists
     */
    public Game loadGame(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) return null;

        importLegacySaveIfNeeded();

        return readGame(fileFor(playerName));
    }

    /**
     * Compatibility method: loads the most recently modified valid save.
     *
     * @return the most recently saved game, or null if no saves exist
     */
    public Game loadGame() {
        ArrayList<SaveSlotInfo> slots = getSavedGames();

        return slots.isEmpty() ? null : loadGame(slots.get(0).getPlayerName());
    }

    /**
     * Checks whether the specified player has a valid active saved game.
     *
     * @param playerName the name of the player to check
     * @return true if a valid active save exists; false otherwise
     */
    public boolean hasSavedGame(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) return false;

        importLegacySaveIfNeeded();

        Game game = readGame(fileFor(playerName));

        return game != null && game.getPlayer() != null && game.isRunning();
    }

    /**
     * Checks whether at least one valid saved game exists.
     *
     * @return true if at least one saved game is available
     */
    public boolean hasSavedGame() {
        return !getSavedGames().isEmpty();
    }

    /**
     * Deletes the saved game belonging to the specified player,
     * including any temporary file associated with it.
     *
     * @param playerName the name of the player whose save should be deleted
     * @return true if the deletion succeeds; false otherwise
     */
    public boolean deleteSavedGame(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) return false;

        File file = fileFor(playerName);

        try {
            Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(new File(file.getPath() + ".tmp").toPath());
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    /**
     * Compatibility method: deletes no player's save unless there is exactly one.
     *
     * @return true if there are no saves or the only save is deleted
     */
    public boolean deleteSavedGame() {
        ArrayList<SaveSlotInfo> slots = getSavedGames();

        if (slots.size() == 1) return deleteSavedGame(slots.get(0).getPlayerName());

        return slots.isEmpty();
    }

    /**
     * Retrieves information about all valid active saved games.
     * Results are sorted by the most recently modified save first.
     *
     * @return a list of saved game information
     */
    public ArrayList<SaveSlotInfo> getSavedGames() {
        importLegacySaveIfNeeded();

        ArrayList<SaveSlotInfo> result = new ArrayList<>();

        if (!saveDirectory.isDirectory()) return result;

        File[] files = saveDirectory.listFiles((dir, name) ->
            name.toLowerCase(Locale.ROOT).endsWith(".dat"));

        if (files == null) return result;

        for (File file : files) {
            Game game = readGame(file);

            if (game == null || game.getPlayer() == null || !game.isRunning()) continue;

            String playerName = game.getPlayer().getName();

            if (playerName == null || playerName.trim().isEmpty()) continue;

            result.add(new SaveSlotInfo(playerName, game.getDayNum(),
                game.getPlayer().getStarRank(), game.getPlayer().getTotalSteps(),
                file.lastModified()));
        }

        result.sort((a, b) -> Long.compare(b.getLastModified(), a.getLastModified()));
        return result;
    }

    /**
     * Imports the legacy savegame.dat file into the individual saves directory
     * if a valid legacy save exists and has not yet been migrated.
     */
    private void importLegacySaveIfNeeded() {
        if (!legacyFile.isFile() || legacyFile.length() == 0) return;

        Game legacy = readGame(legacyFile);
        if (legacy == null || legacy.getPlayer() == null || !legacy.isRunning()) return;

        String name = legacy.getPlayer().getName();

        if (name == null || name.trim().isEmpty()) return;

        if (!saveDirectory.exists() && !saveDirectory.mkdirs()) return;

        File destination = fileFor(name);

        try {
            if (!destination.exists()) {
                Files.copy(legacyFile.toPath(), destination.toPath());
            }

            File migrated = new File("savegame.dat.migrated");
            Files.move(legacyFile.toPath(), migrated.toPath(),
                StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // Keep the legacy file intact if migration cannot be completed.
        }
    }

    /**
     * Reads and deserializes a saved game from the specified file.
     *
     * @param file the save file to read
     * @return the deserialized game, or null if the file is invalid
     */
    private Game readGame(File file) {
        if (file == null || !file.isFile() || file.length() == 0) return null;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object object = in.readObject();

            return object instanceof Game ? (Game) object : null;
        } catch (IOException | ClassNotFoundException | RuntimeException ex) {
            return null;
        }
    }

    /**
     * Generates the file associated with a player's name.
     * The normalized player name is hashed to create a consistent filename.
     *
     * @param playerName the player's name
     * @return the corresponding save file
     */
    private File fileFor(String playerName) {
        String normalized = playerName.trim().toLowerCase(Locale.ROOT);

        return new File(saveDirectory, sha256(normalized) + ".dat");
    }

    /**
     * Generates a SHA-256 hash of the supplied value.
     * The hash is converted into a hexadecimal string for use as a filename.
     *
     * @param value the string to hash
     * @return the SHA-256 hash represented as hexadecimal characters
     * @throws IllegalStateException if the hashing algorithm is unavailable
     */
    private String sha256(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes("UTF-8"));

            StringBuilder hex = new StringBuilder();

            for (byte b : bytes) hex.append(String.format("%02x", b & 0xff));

            return hex.toString();
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException ex) {
            throw new IllegalStateException("Unable to create save filename.", ex);
        }
    }

    /**
     * Stores summary information about an individual player's saved game.
     */
    public static class SaveSlotInfo {

        /** Name of the player associated with the saved game. */
        private final String playerName;

        /** Current in-game day when the save was created. */
        private final int day;

        /** Player's current star rank. */
        private final int starRank;

        /** Total number of steps taken by the player. */
        private final int totalSteps;

        /** Last modification timestamp of the save file. */
        private final long lastModified;

        /**
         * Constructs a SaveSlotInfo containing the player's saved game details.
         *
         * @param playerName the player's name
         * @param day the current in-game day
         * @param starRank the player's star rank
         * @param totalSteps the player's total steps
         * @param lastModified the last modification timestamp
         */
        public SaveSlotInfo(String playerName, int day, int starRank,
                            int totalSteps, long lastModified) {
            this.playerName = playerName;
            this.day = day;
            this.starRank = starRank;
            this.totalSteps = totalSteps;
            this.lastModified = lastModified;
        }

        /**
         * Returns the player name associated with the save.
         *
         * @return the player's name
         */
        public String getPlayerName() { return playerName; }

        /**
         * Returns the current in-game day.
         *
         * @return the current day
         */
        public int getDay() { return day; }

        /**
         * Returns the player's star rank.
         *
         * @return the star rank
         */
        public int getStarRank() { return starRank; }

        /**
         * Returns the player's total number of steps.
         *
         * @return the total steps
         */
        public int getTotalSteps() { return totalSteps; }

        /**
         * Returns the last modification timestamp of the save file.
         *
         * @return the modification timestamp
         */
        public long getLastModified() { return lastModified; }

        /**
         * Formats the last modification timestamp into a readable date and time.
         *
         * @return the formatted save date and time
         */
        public String getLastSavedText() {
            return new SimpleDateFormat("MMM d, yyyy  h:mm a")
                .format(new Date(lastModified));
        }
    }
}
