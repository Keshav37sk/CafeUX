package helperMethods;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import helperMethods.LoggerHelper;

/**
 * Factory class for loading properties files with a locale-specific override mechanism.
 * Look up the key in the locale-specific properties file (e.g. {@code us.properties})
 * If not found there, fall back to {@code global.properties}
 */
public class PropertiesFactory {

    private static final String CONFIG_BASE_PATH = "src/main/resources/configProperties/";

    /**
     * Determines the correct global properties file based on the market.
     * <ul>
     *   <li>{@code US_Legacy} → {@code global_legacy.properties}</li>
     *   <li>{@code US} → {@code global.properties}</li>
     * </ul>
     */
    private static String getGlobalFile(String market) {
        if (market != null && market.toLowerCase().contains("legacy")) {
            return CONFIG_BASE_PATH + "global_legacy.properties";
        }
        if (market != null && market.toLowerCase().contains("kiosk")) {
            return CONFIG_BASE_PATH + "global_kiosk.properties";
        }
        return CONFIG_BASE_PATH + "global.properties";
    }

    /**
     * Loads a merged {@link Properties} object for the given market.
     * <ul>
     *   <li>{@code US} → locale: {@code us.properties}, fallback: {@code global.properties}</li>
     *   <li>{@code US_Legacy} → locale: {@code us_legacy.properties}, fallback: {@code global_legacy.properties}</li>
     * </ul>
     *
     * @param market the market/locale code (e.g. {@code "US"}, {@code "US_Legacy"}).
     * @return a {@link Properties} instance with locale-aware fallback behaviour
     * @throws RuntimeException if either properties file cannot be read
     */
    public static Properties loadProperties(String market) {
        String localeFile = CONFIG_BASE_PATH + market.toLowerCase() + ".properties";
        String globalFile = getGlobalFile(market);
        return loadPropertiesFromFile(localeFile, globalFile);
    }

    /**
     * Loads a merged {@link Properties} object for the given override file.
     * The returned object first checks the provided file for a key; if absent,
     * it falls back to the specified global file.
     *
     * @param propertiesFilePath the explicit override properties file path
     * @param globalFilePath     the global properties file to fall back to
     * @return a {@link Properties} instance with override-aware fallback behaviour
     */
    public static Properties loadPropertiesFromFile(String propertiesFilePath, String globalFilePath) {
        Properties globalProps = loadFile(globalFilePath);
        Properties localeProps = tryLoadFile(propertiesFilePath);
        String overrideFileName = new File(propertiesFilePath).getName();
        String globalFileName = new File(globalFilePath).getName();

        // Log duplicates within each file
        logDuplicatesInProperties(globalProps, globalFileName);
        logDuplicatesInProperties(localeProps, overrideFileName);

        // Log duplicates between locale and global (case-insensitive)
        logDuplicatesBetweenProperties(localeProps, overrideFileName, globalProps, globalFileName);

        // Build a merged view: locale values shadow global values.
        return new MergedProperties(localeProps, globalProps);
    }

    /**
     * Logs duplicate values (i.e., values that appear for multiple keys) within a single Properties object.
     * For each duplicate value, reports all keys and the value.
     */
    private static void logDuplicatesInProperties(Properties props, String fileName) {
        if (props == null || props.isEmpty()) return;
        Map<String, Set<String>> valueToKeys = new HashMap<>();
        for (Object k : props.keySet()) {
            String key = k.toString();
            String value = props.getProperty(key);
            if (value == null) continue;
            valueToKeys.computeIfAbsent(value, v -> new HashSet<>()).add(key);
        }
        for (Map.Entry<String, Set<String>> entry : valueToKeys.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (String key : entry.getValue()) {
                    LoggerHelper.infoForPropertyDuplicates(
                        "[PropertiesFactory] Duplicate value in " + fileName + ": key='" + key + "', value='" + entry.getKey() + "' (shared by keys: " + entry.getValue() + ")"
                    );
                }
            }
        }
    }

    /**
     * Logs duplicate values (i.e., values that appear in both Properties objects) and their associated keys.
     * For each duplicate value, reports all keys from both files that share the value.
     */
    private static void logDuplicatesBetweenProperties(Properties propsA, String nameA, Properties propsB, String nameB) {
        if (propsA == null || propsB == null || propsA.isEmpty() || propsB.isEmpty()) return;
        Map<String, Set<String>> valueToKeysA = new HashMap<>();
        for (Object k : propsA.keySet()) {
            String key = k.toString();
            String value = propsA.getProperty(key);
            if (value == null) continue;
            valueToKeysA.computeIfAbsent(value, v -> new HashSet<>()).add(key);
        }
        Map<String, Set<String>> valueToKeysB = new HashMap<>();
        for (Object k : propsB.keySet()) {
            String key = k.toString();
            String value = propsB.getProperty(key);
            if (value == null) continue;
            valueToKeysB.computeIfAbsent(value, v -> new HashSet<>()).add(key);
        }
        for (String value : valueToKeysA.keySet()) {
            if (valueToKeysB.containsKey(value)) {
                Set<String> keysA = valueToKeysA.get(value);
                Set<String> keysB = valueToKeysB.get(value);
                for (String keyA : keysA) {
                    LoggerHelper.infoForPropertyDuplicates(
                        "[PropertiesFactory] Duplicate value between " + nameA + " and " + nameB + ": key='" + keyA + "' (" + nameA + "), value='" + value + "' (also in keys: " + keysB + " of " + nameB + ")"
                    );
                }
                for (String keyB : keysB) {
                    LoggerHelper.infoForPropertyDuplicates(
                        "[PropertiesFactory] Duplicate value between " + nameA + " and " + nameB + ": key='" + keyB + "' (" + nameB + "), value='" + value + "' (also in keys: " + keysA + " of " + nameA + ")"
                    );
                }
            }
        }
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
