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
 */
public class GameSaveFileHandler {
    private final File saveDirectory;
    private final File legacyFile;

    public GameSaveFileHandler(String directoryPath) {
        if (directoryPath == null || directoryPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Save directory cannot be empty.");
        }
        saveDirectory = new File(directoryPath);
        legacyFile = new File("savegame.dat");
    }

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

    public Game loadGame(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) return null;
        importLegacySaveIfNeeded();
        return readGame(fileFor(playerName));
    }

    /** Compatibility method: loads the most recently modified valid save. */
    public Game loadGame() {
        ArrayList<SaveSlotInfo> slots = getSavedGames();
        return slots.isEmpty() ? null : loadGame(slots.get(0).getPlayerName());
    }

    public boolean hasSavedGame(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) return false;
        importLegacySaveIfNeeded();
        Game game = readGame(fileFor(playerName));
        return game != null && game.getPlayer() != null && game.isRunning();
    }

    public boolean hasSavedGame() {
        return !getSavedGames().isEmpty();
    }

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

    /** Compatibility method: deletes no player's save unless there is exactly one. */
    public boolean deleteSavedGame() {
        ArrayList<SaveSlotInfo> slots = getSavedGames();
        if (slots.size() == 1) return deleteSavedGame(slots.get(0).getPlayerName());
        return slots.isEmpty();
    }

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

    private Game readGame(File file) {
        if (file == null || !file.isFile() || file.length() == 0) return null;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object object = in.readObject();
            return object instanceof Game ? (Game) object : null;
        } catch (IOException | ClassNotFoundException | RuntimeException ex) {
            return null;
        }
    }

    private File fileFor(String playerName) {
        String normalized = playerName.trim().toLowerCase(Locale.ROOT);
        return new File(saveDirectory, sha256(normalized) + ".dat");
    }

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

    public static class SaveSlotInfo {
        private final String playerName;
        private final int day;
        private final int starRank;
        private final int totalSteps;
        private final long lastModified;

        public SaveSlotInfo(String playerName, int day, int starRank,
                            int totalSteps, long lastModified) {
            this.playerName = playerName;
            this.day = day;
            this.starRank = starRank;
            this.totalSteps = totalSteps;
            this.lastModified = lastModified;
        }
        public String getPlayerName() { return playerName; }
        public int getDay() { return day; }
        public int getStarRank() { return starRank; }
        public int getTotalSteps() { return totalSteps; }
        public long getLastModified() { return lastModified; }
        public String getLastSavedText() {
            return new SimpleDateFormat("MMM d, yyyy  h:mm a")
                .format(new Date(lastModified));
        }
    }
}
