package helperMethods;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Factory class for loading properties files with a locale-specific override mechanism.
 * Look up the key in the locale-specific properties file (e.g. {@code us.properties})
 * If not found there, fall back to {@code global.properties}
 */
public class PropertiesFactory {

    private static final String CONFIG_BASE_PATH = "src/main/resources/configProperties/";
    private static final String GLOBAL_FILE = CONFIG_BASE_PATH + "global.properties";

    /**
     * Loads a merged {@link Properties} object for the given market.
     * The returned object first checks the locale file (e.g.
     * {@code us.properties}) for a key; if absent, it checks
     * {@code global.properties}.
     *
     * @param market the market/locale code (e.g. {@code "US"}, {@code "CA"}, {@code "AU"}).
     * @return a {@link Properties} instance with locale-aware fallback behaviour
     * @throws RuntimeException if either properties file cannot be read
     */
    public static Properties loadProperties(String market) {
        Properties globalProps = loadFile(GLOBAL_FILE);
        Properties localeProps = tryLoadFile(CONFIG_BASE_PATH + market.toLowerCase() + ".properties");

        // Build a merged view: locale values shadow global values.
        return new MergedProperties(localeProps, globalProps);
    }

    private static Properties loadFile(String path) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(path)) {
            props.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load required properties file: " + path, e);
        }
        return props;
    }

    /**
     * Loads a properties file silently – returns an empty {@link Properties}
     * if the file does not exist or cannot be read.
     */
    private static Properties tryLoadFile(String path) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(path)) {
            props.load(fis);
        } catch (IOException e) {
            // Locale-specific file is optional; swallow the error.
        }
        return props;
    }


    /**
     * A {@link Properties} subclass that transparently falls back to a
     * {@code globalProps} delegate when a key is not found in the primary
     * (locale-specific) properties.
     */
    private static class MergedProperties extends Properties {

        private final Properties globalProps;

        MergedProperties(Properties localeProps, Properties globalProps) {
            // Put all global properties first so locale values will override.
            super.putAll(globalProps);
            // Then put locale-specific values on top (they win).
            super.putAll(localeProps);
            this.globalProps = globalProps;
        }

        /**
         * Returns the value for {@code key}.
         * 1. Checks the locale-specific entries loaded into {@code this}.
         * 2. Falls back to {@code globalProps} if not found.
         */
        @Override
        public String getProperty(String key) {
            String value = super.getProperty(key);
            if (value == null) {
                value = globalProps.getProperty(key);
            }
            return value;
        }

        @Override
        public String getProperty(String key, String defaultValue) {
            String value = getProperty(key);
            return (value != null) ? value : defaultValue;
        }
    }
}

