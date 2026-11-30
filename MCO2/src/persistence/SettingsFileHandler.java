
package persistence;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import model.AppSettings;

/**
 * Reads and writes the player's optional application settings.
 */
public class SettingsFileHandler {

    private final String filePath;

    /**
     * Constructs the settings file handler.
     *
     * @param filePath the location of the settings file
     */
    public SettingsFileHandler(String filePath) {
        this.filePath = filePath;
    }

    // ==========================================
    // LOAD SETTINGS
    // ==========================================

    /**
     * Loads saved settings. Default settings are used if no file exists.
     *
     * @return the application settings
     */
    public AppSettings loadSettings() {
        AppSettings settings = new AppSettings();
        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream(filePath)) {
            properties.load(input);
            settings.setAppendixFileIOEnabled(Boolean.parseBoolean(
                properties.getProperty("appendixFileIOEnabled", "true")));
            settings.setSaveContinueEnabled(Boolean.parseBoolean(
                properties.getProperty("saveContinueEnabled", "true")));
        } catch (IOException exception) {
            // Missing settings file means the default settings are used.
        }

        return settings;
    }

    // ==========================================
    // SAVE SETTINGS
    // ==========================================

    /**
     * Saves the current settings.
     *
     * @param settings the settings to save
     * @return true if the settings were saved successfully
     */
    public boolean saveSettings(AppSettings settings) {
        if (settings == null) {
            return false;
        }

        Properties properties = new Properties();
        properties.setProperty("appendixFileIOEnabled",
            Boolean.toString(settings.isAppendixFileIOEnabled()));
        properties.setProperty("saveContinueEnabled",
            Boolean.toString(settings.isSaveContinueEnabled()));

        try (FileOutputStream output = new FileOutputStream(filePath)) {
            properties.store(output, "Candy Courier application settings");
            return true;
        } catch (IOException exception) {
            return false;
        }
    }
}
