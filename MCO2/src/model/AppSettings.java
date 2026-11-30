
package model;

/**
 * Stores optional application features that can be enabled or disabled.
 */
public class AppSettings {

    /** Whether factory and order definitions are loaded from Appendix C and D text files. */
    private boolean appendixFileIOEnabled;

    /** Whether the optional Save and Continue feature is available. */
    private boolean saveContinueEnabled;

    /**
     * Creates settings with optional file loading and Save and Continue enabled.
     */
    public AppSettings() {
        appendixFileIOEnabled = true;
        saveContinueEnabled = true;
    }

    /**
     * Checks whether Appendix C and D file loading is enabled.
     *
     * @return true if appendix file loading is enabled; false otherwise
     */
    public boolean isAppendixFileIOEnabled() {
        return appendixFileIOEnabled;
    }

    /**
     * Enables or disables Appendix C and D file loading.
     *
     * @param enabled true to enable file loading; false to disable it
     */
    public void setAppendixFileIOEnabled(boolean enabled) {
        appendixFileIOEnabled = enabled;
    }

    /**
     * Checks whether the Save and Continue feature is enabled.
     *
     * @return true if Save and Continue is enabled; false otherwise
     */
    public boolean isSaveContinueEnabled() {
        return saveContinueEnabled;
    }

    /**
     * Enables or disables the Save and Continue feature.
     *
     * @param enabled true to enable Save and Continue; false to disable it
     */
    public void setSaveContinueEnabled(boolean enabled) {
        saveContinueEnabled = enabled;
    }
}
