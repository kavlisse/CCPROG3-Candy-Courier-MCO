package persistence;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import model.AppendixGameData;
import model.Candy;

/**
 * Reads the optional text versions of the static data in Appendices C, D, and E.
 * Appendix C and D records are used by the game; Appendix E is a visual reference.
 *
 * @author Katelyn and Shaira
 * @version 1.1
 */
public class AppendixDataFileHandler {

    private static final int MIN_RANK = 0;
    private static final int MAX_RANK = 4;
    private static final int EXPECTED_FACTORY_COUNT = 10;
    private static final int EXPECTED_HOUSE_COUNT = 16;

    private static final String[] REGULAR_CANDY_TYPES = {
        "Gummy", "Marshmallow", "Lollipop",
        "Pastillas", "Yema", "Polvoron"
    };

    private static final String[] REGULAR_FLAVORS = {
        "Ube", "Mango", "Macapuno", "Pandan",
        "Tablea", "Jackfruit", "Durian"
    };

    private String lastErrorMessage = "";

    /**
     * Loads factory and house definitions from their text files.
     *
     * @return the loaded definitions, or null if a file is missing or invalid
     */
    public AppendixGameData loadAppendixData() {
        try {
            File factoryFile = locateFile("appendix_c_factories.txt");
            File houseFile = locateFile("appendix_d_orders.txt");

            if (factoryFile == null || houseFile == null) {
                lastErrorMessage =
                    "Appendix C or D text file was not found. "
                    + "The built-in base game data will be used.";
                return null;
            }

            ArrayList<AppendixGameData.FactoryDefinition> factories =
                loadFactories(factoryFile);
            ArrayList<AppendixGameData.HouseDefinition> houses =
                loadHouses(houseFile);

            if (factories.size() != EXPECTED_FACTORY_COUNT
                    || houses.size() != EXPECTED_HOUSE_COUNT) {
                lastErrorMessage =
                    "The appendix data files must contain "
                    + EXPECTED_FACTORY_COUNT + " factories and "
                    + EXPECTED_HOUSE_COUNT + " houses. "
                    + "The built-in base game data will be used.";
                return null;
            }

            lastErrorMessage = "Appendix C and D data loaded successfully.";
            return new AppendixGameData(factories, houses);

        } catch (IOException | IllegalArgumentException exception) {
            lastErrorMessage = "Appendix data could not be loaded: "
                + exception.getMessage()
                + ". The built-in base game data will be used.";
            return null;
        }
    }

    /**
     * Reads Appendix E's visual notes as text for the optional reference screen.
     *
     * @return the visual notes, or an explanatory message if unavailable
     */
    public String loadVisualNotes() {
        File file = locateFile("appendix_e_visual_notes.txt");

        if (file == null) {
            return "Appendix E visual-notes file was not found.";
        }

        try {
            StringBuilder content = new StringBuilder();

            try (BufferedReader reader = Files.newBufferedReader(
                    file.toPath(), StandardCharsets.UTF_8)) {
                String line;

                while ((line = reader.readLine()) != null) {
                    content.append(line).append(System.lineSeparator());
                }
            }

            return content.toString();

        } catch (IOException exception) {
            return "Appendix E could not be read: " + exception.getMessage();
        }
    }

    /**
     * Returns the result of the most recent Appendix C/D load attempt.
     *
     * @return a status message
     */
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    /**
     * Reads factory definitions. Each non-comment line uses:
     * name|rank|row|column|type:flavor;type:flavor
     */
    private ArrayList<AppendixGameData.FactoryDefinition> loadFactories(
            File file) throws IOException {

        ArrayList<AppendixGameData.FactoryDefinition> factories =
            new ArrayList<>();
        Set<String> names = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(
                file.toPath(), StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length != 5) {
                    throw invalidRecord("factory", lineNumber);
                }

                String name = parts[0].trim();
                int rank = parseInteger(parts[1], "factory rank", lineNumber);
                int row = parseInteger(parts[2], "factory row", lineNumber);
                int column = parseInteger(
                    parts[3], "factory column", lineNumber);
                Candy[] candies = parseFactoryCandies(parts[4], lineNumber);

                if (name.isEmpty()
                        || rank < MIN_RANK || rank > MAX_RANK
                        || !isCoordinateValid(row, rank)
                        || !isCoordinateValid(column, rank)
                        || candies.length == 0
                        || !names.add(normalizeName(name))) {
                    throw new IllegalArgumentException(
                        "Invalid or duplicate factory definition on line "
                        + lineNumber);
                }

                factories.add(new AppendixGameData.FactoryDefinition(
                    name, rank, row, column, candies));
            }
        }

        return factories;
    }

    /**
     * Reads house definitions. Each non-comment line uses:
     * name|introducedRank|accomplishableRank|row|column|xp|
     * type:flavor:quantity;type:flavor:quantity
     */
    private ArrayList<AppendixGameData.HouseDefinition> loadHouses(
            File file) throws IOException {

        ArrayList<AppendixGameData.HouseDefinition> houses =
            new ArrayList<>();
        Set<String> names = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(
                file.toPath(), StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length != 7) {
                    throw invalidRecord("house", lineNumber);
                }

                String name = parts[0].trim();
                int introducedRank = parseInteger(
                    parts[1], "house introduction rank", lineNumber);
                int accomplishableRank = parseInteger(
                    parts[2], "house accomplishable rank", lineNumber);
                int row = parseInteger(parts[3], "house row", lineNumber);
                int column = parseInteger(
                    parts[4], "house column", lineNumber);
                int xp = parseInteger(parts[5], "house XP", lineNumber);

                ParsedRequirements requirements =
                    parseHouseRequirements(parts[6], lineNumber);

                if (name.isEmpty()
                        || introducedRank < MIN_RANK
                        || introducedRank > MAX_RANK
                        || accomplishableRank < introducedRank
                        || accomplishableRank > MAX_RANK
                        || !isCoordinateValid(row, introducedRank)
                        || !isCoordinateValid(column, introducedRank)
                        || xp <= 0
                        || requirements.candies.length == 0
                        || !names.add(normalizeName(name))) {
                    throw new IllegalArgumentException(
                        "Invalid or duplicate house definition on line "
                        + lineNumber);
                }

                houses.add(new AppendixGameData.HouseDefinition(
                    name, introducedRank, accomplishableRank, row, column, xp,
                    requirements.candies, requirements.quantities));
            }
        }

        return houses;
    }

    /**
     * Parses the candy list for a factory.
     */
    private Candy[] parseFactoryCandies(String value, int lineNumber) {
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Factory candy list is empty on line " + lineNumber);
        }

        String[] entries = value.split(";", -1);
        Candy[] candies = new Candy[entries.length];

        for (int i = 0; i < entries.length; i++) {
            String[] candyParts = entries[i].trim().split(":", -1);

            if (candyParts.length != 2) {
                throw new IllegalArgumentException(
                    "Invalid factory candy on line " + lineNumber);
            }

            String type = candyParts[0].trim();
            String flavor = candyParts[1].trim();

            validateCandy(type, flavor, false, lineNumber);
            candies[i] = new Candy(type, flavor);
        }

        return candies;
    }

    /**
     * Parses the candy requirements for a house.
     */
    private ParsedRequirements parseHouseRequirements(
            String value, int lineNumber) {

        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "House candy requirements are empty on line " + lineNumber);
        }

        String[] entries = value.split(";", -1);
        Candy[] candies = new Candy[entries.length];
        int[] quantities = new int[entries.length];

        for (int i = 0; i < entries.length; i++) {
            String[] candyParts = entries[i].trim().split(":", -1);

            if (candyParts.length != 3) {
                throw new IllegalArgumentException(
                    "Invalid house candy requirement on line " + lineNumber);
            }

            String type = candyParts[0].trim();
            String flavor = candyParts[1].trim();
            int quantity = parseInteger(
                candyParts[2], "candy quantity", lineNumber);

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                    "Candy quantities must be positive on line " + lineNumber);
            }

            validateCandy(type, flavor, true, lineNumber);

            candies[i] = new Candy(type, flavor);
            quantities[i] = quantity;
        }

        return new ParsedRequirements(candies, quantities);
    }

    /**
     * Validates candy names against the candy types and flavors used by the game.
     * "Any" is accepted only for house requirements because it is a wildcard.
     */
    private void validateCandy(String type, String flavor,
                               boolean allowAny, int lineNumber) {

        if (type.isEmpty() || flavor.isEmpty()) {
            throw new IllegalArgumentException(
                "Candy type or flavor is empty on line " + lineNumber);
        }

        if (equalsIgnoreCase(type, "Candy Corn")
                || equalsIgnoreCase(type, "Candy Cane")) {

            if (!equalsIgnoreCase(flavor, "N/A")) {
                throw new IllegalArgumentException(
                    "Candy Corn and Candy Cane must use flavor N/A on line "
                    + lineNumber);
            }
            return;
        }

        if (!isOneOf(type, REGULAR_CANDY_TYPES)) {
            throw new IllegalArgumentException(
                "Unknown candy type '" + type + "' on line " + lineNumber);
        }

        if (allowAny && equalsIgnoreCase(flavor, "Any")) {
            return;
        }

        if (!isOneOf(flavor, REGULAR_FLAVORS)) {
            throw new IllegalArgumentException(
                "Unknown candy flavor '" + flavor + "' on line "
                + lineNumber);
        }
    }

    /**
     * Checks that a coordinate is inside the world size at the introduction rank.
     * The world starts at 7 x 7 and grows by two cells per rank.
     */
    private boolean isCoordinateValid(int coordinate, int rank) {
        int introductionGridSize = 7 + (rank * 2);
        return coordinate >= 0 && coordinate < introductionGridSize;
    }

    private boolean isOneOf(String value, String[] validValues) {
        for (String validValue : validValues) {
            if (equalsIgnoreCase(value, validValue)) {
                return true;
            }
        }
        return false;
    }

    private boolean equalsIgnoreCase(String first, String second) {
        return first.equalsIgnoreCase(second);
    }

    private String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private IllegalArgumentException invalidRecord(
            String recordType, int lineNumber) {
        return new IllegalArgumentException(
            "Invalid " + recordType + " record on line " + lineNumber);
    }

    /**
     * Parses an integer and includes the source line in any error message.
     */
    private int parseInteger(String value, String field, int lineNumber) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                "Invalid " + field + " on line " + lineNumber);
        }
    }

    /**
     * Finds a data file whether the application is launched from the MCO2
     * project folder, the repository root, or the src folder.
     */
    private File locateFile(String fileName) {
        String[] paths = {
            "src/data/" + fileName,
            "data/" + fileName,
            "MCO2/src/data/" + fileName
        };

        for (String path : paths) {
            File file = new File(path);

            if (file.isFile()) {
                return file;
            }
        }

        return null;
    }

    /** Stores a parsed house's candy requirements. */
    private static class ParsedRequirements {
        private final Candy[] candies;
        private final int[] quantities;

        private ParsedRequirements(Candy[] candies, int[] quantities) {
            this.candies = candies;
            this.quantities = quantities;
        }
    }
}
