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

    public boolean isAppendixFileIOEnabled() {
        return appendixFileIOEnabled;
    }

    public void setAppendixFileIOEnabled(boolean enabled) {
        appendixFileIOEnabled = enabled;
    }

    public boolean isSaveContinueEnabled() {
        return saveContinueEnabled;
    }

    public void setSaveContinueEnabled(boolean enabled) {
        saveContinueEnabled = enabled;
    }
}
