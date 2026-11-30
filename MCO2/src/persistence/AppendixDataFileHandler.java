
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
 * @version 3.0
 */
public class AppendixDataFileHandler {

    // ==========================================
    // VALIDATION CONSTANTS
    // ==========================================

    /** Minimum supported player rank. */
    private static final int MIN_RANK = 0;

    /** Maximum supported player rank. */
    private static final int MAX_RANK = 4;

    /** Expected number of factory definitions in Appendix C. */
    private static final int EXPECTED_FACTORY_COUNT = 10;

    /** Expected number of house definitions in Appendix D. */
    private static final int EXPECTED_HOUSE_COUNT = 16;


    // ==========================================
    // VALID CANDY DATA
    // ==========================================

    /** Candy types accepted for regular candies. */
    private static final String[] REGULAR_CANDY_TYPES = {
        "Gummy", "Marshmallow", "Lollipop",
        "Pastillas", "Yema", "Polvoron"
    };

    /** Flavors accepted for regular candies. */
    private static final String[] REGULAR_FLAVORS = {
        "Ube", "Mango", "Macapuno", "Pandan",
        "Tablea", "Jackfruit", "Durian"
    };


    // ==========================================
    // ERROR INFORMATION
    // ==========================================

    /** Stores the result of the most recent Appendix C/D loading attempt. */
    private String lastErrorMessage = "";


    // ==========================================
    // LOAD APPENDIX DATA
    // ==========================================

    /**
     * Loads factory and house definitions from their text files.
     *
     * @return the loaded definitions, or null if a file is missing or invalid
     */
    public AppendixGameData loadAppendixData() {
        try {
            // Locate the text files containing factory and house definitions.
            File factoryFile = locateFile("appendix_c_factories.txt");
            File houseFile = locateFile("appendix_d_orders.txt");

            // Use the built-in game data if either required file is missing.
            if (factoryFile == null || houseFile == null) {
                lastErrorMessage =
                    "Appendix C or D text file was not found. "
                    + "The built-in base game data will be used.";
                return null;
            }

            // Parse the factory and house definitions from their respective files.
            ArrayList<AppendixGameData.FactoryDefinition> factories =
                loadFactories(factoryFile);
            ArrayList<AppendixGameData.HouseDefinition> houses =
                loadHouses(houseFile);

            // Ensure that the files contain the expected number of records.
            if (factories.size() != EXPECTED_FACTORY_COUNT
                    || houses.size() != EXPECTED_HOUSE_COUNT) {
                lastErrorMessage =
                    "The appendix data files must contain "
                    + EXPECTED_FACTORY_COUNT + " factories and "
                    + EXPECTED_HOUSE_COUNT + " houses. "
                    + "The built-in base game data will be used.";
                return null;
            }

            // Indicate successful loading and return the combined game data.
            lastErrorMessage = "Appendix C and D data loaded successfully.";
            return new AppendixGameData(factories, houses);

        } catch (IOException | IllegalArgumentException exception) {
            // Store the error and allow the game to use its built-in base data.
            lastErrorMessage = "Appendix data could not be loaded: "
                + exception.getMessage()
                + ". The built-in base game data will be used.";
            return null;
        }
    }


    // ==========================================
    // LOAD APPENDIX E VISUAL NOTES
    // ==========================================

    /**
     * Reads Appendix E's visual notes as text for the optional reference screen.
     *
     * @return the visual notes, or an explanatory message if unavailable
     */
    public String loadVisualNotes() {
        // Locate the optional visual-notes file.
        File file = locateFile("appendix_e_visual_notes.txt");

        // Return an explanatory message if the file does not exist.
        if (file == null) {
            return "Appendix E visual-notes file was not found.";
        }

        try {
            StringBuilder content = new StringBuilder();

            // Read the file using UTF-8 encoding and automatically close the reader.
            try (BufferedReader reader = Files.newBufferedReader(
                    file.toPath(), StandardCharsets.UTF_8)) {
                String line;

                // Append each line while preserving its line separation.
                while ((line = reader.readLine()) != null) {
                    content.append(line).append(System.lineSeparator());
                }
            }

            return content.toString();

        } catch (IOException exception) {
            // Return an explanatory message if the file cannot be read.
            return "Appendix E could not be read: " + exception.getMessage();
        }
    }


    // ==========================================
    // ERROR MESSAGE ACCESSOR
    // ==========================================

    /**
     * Returns the result of the most recent Appendix C/D load attempt.
     *
     * @return a status message
     */
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }


    // ==========================================
    // LOAD FACTORY DEFINITIONS
    // ==========================================

    /**
     * Reads factory definitions. Each non-comment line uses:
     * name|rank|row|column|type:flavor;type:flavor
     *
     * @param file the factory data file
     * @return the parsed factory definitions
     * @throws IOException if an error occurs while reading the file
     */
    private ArrayList<AppendixGameData.FactoryDefinition> loadFactories(
            File file) throws IOException {

        ArrayList<AppendixGameData.FactoryDefinition> factories =
            new ArrayList<>();

        // Track factory names to prevent duplicate definitions.
        Set<String> names = new HashSet<>();

        // Read the factory file using UTF-8 encoding.
        try (BufferedReader reader = Files.newBufferedReader(
                file.toPath(), StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            // Process each line in the factory data file.
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Ignore blank lines and lines beginning with a comment marker.
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // Split the record into its five expected fields.
                String[] parts = line.split("\\|", -1);

                // Reject records that do not contain exactly five fields.
                if (parts.length != 5) {
                    throw invalidRecord("factory", lineNumber);
                }

                // Extract and parse the factory information.
                String name = parts[0].trim();
                int rank = parseInteger(parts[1], "factory rank", lineNumber);
                int row = parseInteger(parts[2], "factory row", lineNumber);
                int column = parseInteger(
                    parts[3], "factory column", lineNumber);
                Candy[] candies = parseFactoryCandies(parts[4], lineNumber);

                // Validate the factory name, rank, coordinates, candy list,
                // and uniqueness of its name.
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

                // Create and store the validated factory definition.
                factories.add(new AppendixGameData.FactoryDefinition(
                    name, rank, row, column, candies));
            }
        }

        return factories;
    }


    // ==========================================
    // LOAD HOUSE DEFINITIONS
    // ==========================================

    /**
     * Reads house definitions. Each non-comment line uses:
     * name|introducedRank|accomplishableRank|row|column|xp|
     * type:flavor:quantity;type:flavor:quantity
     *
     * @param file the house data file
     * @return the parsed house definitions
     * @throws IOException if an error occurs while reading the file
     */
    private ArrayList<AppendixGameData.HouseDefinition> loadHouses(
            File file) throws IOException {

        ArrayList<AppendixGameData.HouseDefinition> houses =
            new ArrayList<>();

        // Track house names to prevent duplicate definitions.
        Set<String> names = new HashSet<>();

        // Read the house file using UTF-8 encoding.
        try (BufferedReader reader = Files.newBufferedReader(
                file.toPath(), StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            // Process each line in the house data file.
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Ignore blank lines and comment lines.
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // Split the record into its seven expected fields.
                String[] parts = line.split("\\|", -1);

                // Reject records with an incorrect number of fields.
                if (parts.length != 7) {
                    throw invalidRecord("house", lineNumber);
                }

                // Extract and parse the house information.
                String name = parts[0].trim();
                int introducedRank = parseInteger(
                    parts[1], "house introduction rank", lineNumber);
                int accomplishableRank = parseInteger(
                    parts[2], "house accomplishable rank", lineNumber);
                int row = parseInteger(parts[3], "house row", lineNumber);
                int column = parseInteger(
                    parts[4], "house column", lineNumber);
                int xp = parseInteger(parts[5], "house XP", lineNumber);

                // Parse the candy requirements and their quantities.
                ParsedRequirements requirements =
                    parseHouseRequirements(parts[6], lineNumber);

                // Validate the house information and prevent duplicate names.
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

                // Create and store the validated house definition.
                houses.add(new AppendixGameData.HouseDefinition(
                    name, introducedRank, accomplishableRank, row, column, xp,
                    requirements.candies, requirements.quantities));
            }
        }

        return houses;
    }


    // ==========================================
    // PARSE FACTORY CANDIES
    // ==========================================

    /**
     * Parses the candy list for a factory.
     *
     * @param value the candy data from the factory record
     * @param lineNumber the source line number
     * @return an array of parsed candies
     */
    private Candy[] parseFactoryCandies(String value, int lineNumber) {

        // Reject factory records without any candy definitions.
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Factory candy list is empty on line " + lineNumber);
        }

        // Separate individual candies using semicolons.
        String[] entries = value.split(";", -1);
        Candy[] candies = new Candy[entries.length];

        // Parse each candy's type and flavor.
        for (int i = 0; i < entries.length; i++) {
            String[] candyParts = entries[i].trim().split(":", -1);

            // Each factory candy must contain exactly two fields.
            if (candyParts.length != 2) {
                throw new IllegalArgumentException(
                    "Invalid factory candy on line " + lineNumber);
            }

            String type = candyParts[0].trim();
            String flavor = candyParts[1].trim();

            // Validate the candy before creating its object.
            validateCandy(type, flavor, false, lineNumber);
            candies[i] = new Candy(type, flavor);
        }

        return candies;
    }


    // ==========================================
    // PARSE HOUSE CANDY REQUIREMENTS
    // ==========================================

    /**
     * Parses the candy requirements for a house.
     *
     * @param value the candy requirement data from the house record
     * @param lineNumber the source line number
     * @return the parsed candies and their required quantities
     */
    private ParsedRequirements parseHouseRequirements(
            String value, int lineNumber) {

        // Reject house records without any candy requirements.
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "House candy requirements are empty on line " + lineNumber);
        }

        // Separate each candy requirement using semicolons.
        String[] entries = value.split(";", -1);
        Candy[] candies = new Candy[entries.length];
        int[] quantities = new int[entries.length];

        // Process each candy requirement.
        for (int i = 0; i < entries.length; i++) {
            String[] candyParts = entries[i].trim().split(":", -1);

            // Each requirement must contain type, flavor, and quantity.
            if (candyParts.length != 3) {
                throw new IllegalArgumentException(
                    "Invalid house candy requirement on line " + lineNumber);
            }

            String type = candyParts[0].trim();
            String flavor = candyParts[1].trim();

            // Parse the required candy quantity.
            int quantity = parseInteger(
                candyParts[2], "candy quantity", lineNumber);

            // Candy quantities must always be positive.
            if (quantity <= 0) {
                throw new IllegalArgumentException(
                    "Candy quantities must be positive on line " + lineNumber);
            }

            // Validate the candy, allowing wildcard flavors for house orders.
            validateCandy(type, flavor, true, lineNumber);

            // Store the candy and its corresponding required quantity.
            candies[i] = new Candy(type, flavor);
            quantities[i] = quantity;
        }

        return new ParsedRequirements(candies, quantities);
    }


    // ==========================================
    // CANDY VALIDATION
    // ==========================================

    /**
     * Validates candy names against the candy types and flavors used by the game.
     * "Any" is accepted only for house requirements because it is a wildcard.
     *
     * @param type the candy type
     * @param flavor the candy flavor
     * @param allowAny whether the wildcard flavor is permitted
     * @param lineNumber the source line number
     */
    private void validateCandy(String type, String flavor,
                               boolean allowAny, int lineNumber) {

        // Reject candy entries with missing type or flavor.
        if (type.isEmpty() || flavor.isEmpty()) {
            throw new IllegalArgumentException(
                "Candy type or flavor is empty on line " + lineNumber);
        }

        // Special candies do not have regular flavors and must use N/A.
        if (equalsIgnoreCase(type, "Candy Corn")
                || equalsIgnoreCase(type, "Candy Cane")) {

            if (!equalsIgnoreCase(flavor, "N/A")) {
                throw new IllegalArgumentException(
                    "Candy Corn and Candy Cane must use flavor N/A on line "
                    + lineNumber);
            }
            return;
        }

        // Ensure the candy type belongs to the accepted regular candy types.
        if (!isOneOf(type, REGULAR_CANDY_TYPES)) {
            throw new IllegalArgumentException(
                "Unknown candy type '" + type + "' on line " + lineNumber);
        }

        // Allow "Any" as a wildcard flavor only for house requirements.
        if (allowAny && equalsIgnoreCase(flavor, "Any")) {
            return;
        }

        // Ensure the flavor belongs to the accepted regular flavors.
        if (!isOneOf(flavor, REGULAR_FLAVORS)) {
            throw new IllegalArgumentException(
                "Unknown candy flavor '" + flavor + "' on line "
                + lineNumber);
        }
    }


    // ==========================================
    // VALIDATION AND STRING UTILITIES
    // ==========================================

    /**
     * Checks that a coordinate is inside the world size at the introduction rank.
     * The world starts at 7 x 7 and grows by two cells per rank.
     *
     * @param coordinate the row or column coordinate
     * @param rank the rank at which the location is introduced
     * @return true if the coordinate is within the valid grid boundaries
     */
    private boolean isCoordinateValid(int coordinate, int rank) {
        int introductionGridSize = 7 + (rank * 2);
        return coordinate >= 0 && coordinate < introductionGridSize;
    }

    /**
     * Checks whether a value matches any entry in an array,
     * ignoring differences in letter case.
     *
     * @param value the value to check
     * @param validValues the accepted values
     * @return true if a matching value is found
     */
    private boolean isOneOf(String value, String[] validValues) {
        for (String validValue : validValues) {
            if (equalsIgnoreCase(value, validValue)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Compares two strings without considering letter case.
     *
     * @param first the first string
     * @param second the second string
     * @return true if both strings are equal regardless of case
     */
    private boolean equalsIgnoreCase(String first, String second) {
        return first.equalsIgnoreCase(second);
    }

    /**
     * Converts a name to lowercase for consistent duplicate checking.
     *
     * @param name the name to normalize
     * @return the lowercase version of the name
     */
    private String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    /**
     * Creates an exception describing an invalid data record.
     *
     * @param recordType the type of record containing the error
     * @param lineNumber the line where the invalid record was found
     * @return an exception describing the invalid record
     */
    private IllegalArgumentException invalidRecord(
            String recordType, int lineNumber) {
        return new IllegalArgumentException(
            "Invalid " + recordType + " record on line " + lineNumber);
    }


    // ==========================================
    // INTEGER PARSING
    // ==========================================

    /**
     * Parses an integer and includes the source line in any error message.
     *
     * @param value the text to convert into an integer
     * @param field the name of the field being parsed
     * @param lineNumber the source line number
     * @return the parsed integer
     * @throws IllegalArgumentException if the value is not a valid integer
     */
    private int parseInteger(String value, String field, int lineNumber) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            // Provide a descriptive error identifying the invalid field.
            throw new IllegalArgumentException(
                "Invalid " + field + " on line " + lineNumber);
        }
    }


    // ==========================================
    // DATA FILE LOCATION
    // ==========================================

    /**
     * Finds a data file whether the application is launched from the MCO2
     * project folder, the repository root, or the src folder.
     *
     * @param fileName the name of the file to locate
     * @return the located file, or null if none of the paths exist
     */
    private File locateFile(String fileName) {

        // Check the possible locations of the data directory.
        String[] paths = {
            "src/data/" + fileName,
            "data/" + fileName,
            "MCO2/src/data/" + fileName
        };

        // Return the first matching file that exists.
        for (String path : paths) {
            File file = new File(path);

            if (file.isFile()) {
                return file;
            }
        }

        return null;
    }


    // ==========================================
    // PARSED HOUSE REQUIREMENTS
    // ==========================================

    /**
     * Stores the parsed candy objects and their corresponding quantities
     * for a house requirement.
     */
    private static class ParsedRequirements {

        /** Candy objects required by the house. */
        private final Candy[] candies;

        /** Required quantity corresponding to each candy. */
        private final int[] quantities;

        /**
         * Constructs a parsed requirements object.
         *
         * @param candies the required candies
         * @param quantities the corresponding required quantities
         */
        private ParsedRequirements(Candy[] candies, int[] quantities) {
            this.candies = candies;
            this.quantities = quantities;
        }
    }
}
