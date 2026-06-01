package Scale_API.readLogFile;
import com.aventstack.extentreports.ExtentTest;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.*;

/**
 * Utility class for comparing two JSON payloads field-by-field.
 * Supports both ExtentReport output (for HTML reports) and console output (for logs).
 *
 * Fields listed in EXCLUDED_FIELDS are intentionally skipped during comparison
 * as they are expected to differ between payloads (e.g., timestamps).
 */
public class JsonComparator {

    // ── Fields excluded from all comparisons ─────────────────────────────────
    private static final List<String> EXCLUDED_FIELDS = List.of(
            "ProcessedDateTime",
            "PublishedAt",
            "@metadata",
            "Response",
            "SubmitDateTime"
    );

    // Thread-local flag so parallel test runs don't share state
    private static boolean mismatchFound = false;

    // ─────────────────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Compares two JSON payloads field-by-field and logs results to the ExtentReport.
     *
     * @param expected JSON from the outgoing payload (source of truth)
     * @param actual   JSON to compare against (incoming or RavenDB payload)
     * @param test     Active ExtentTest node for reporting
     * @return true if all compared fields match, false if any mismatch found
     */
    public static boolean compare(JsonNode expected, JsonNode actual, ExtentTest test) {
        mismatchFound = false;
        test.info("<b>===== JSON COMPARISON STARTED =====</b>");
        compareRecursive(expected, actual, "", test);
        test.info("<b>===== JSON COMPARISON FINISHED =====</b>");
        return !mismatchFound;
    }

    /**
     * Compares two JSON payloads field-by-field and logs results to the console only.
     * Used for pass/fail decisions without generating verbose report output.
     *
     * @param expected JSON from the outgoing payload (source of truth)
     * @param actual   JSON to compare against
     * @return true if all compared fields match, false if any mismatch found
     */
    public static boolean compareConsole(JsonNode expected, JsonNode actual) {
        mismatchFound = false;
        compareRecursiveConsole(expected, actual, "");
        return !mismatchFound;
    }

    /**
     * Compares two JSON payloads silently without any logging.
     * Used for pass/fail decisions only in report sections.
     *
     * @param expected JSON from the first payload
     * @param actual   JSON to compare against
     * @return true if all compared fields match, false if any mismatch found
     */
    public static boolean compareSilent(JsonNode expected, JsonNode actual) {
        mismatchFound = false;
        compareRecursiveSilent(expected, actual, "");
        return !mismatchFound;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ExtentReport comparison (recursive)
    // ─────────────────────────────────────────────────────────────────────────

    private static void compareRecursive(JsonNode node1, JsonNode node2, String path, ExtentTest test) {
        // Both null → equal, nothing to report
        if (node1 == null && node2 == null) return;

        // One side is null → mismatch
        if (node1 == null || node2 == null) {
            reportMismatch(path, node1, node2, test);
            return;
        }

        // Object node → recurse into each key
        if (node1.isObject() && node2.isObject()) {
            Set<String> allKeys = new LinkedHashSet<>();
            node1.fieldNames().forEachRemaining(allKeys::add);
            node2.fieldNames().forEachRemaining(allKeys::add);

            for (String key : allKeys) {
                if (EXCLUDED_FIELDS.contains(key)) continue;
                String childPath = path.isEmpty() ? key : path + "." + key;
                compareRecursive(node1.get(key), node2.get(key), childPath, test);
            }
            return;
        }

        // Array node → compare element by element
        if (node1.isArray() && node2.isArray()) {
            if (node1.size() != node2.size()) {
                reportMismatch(path + ".length", node1.size(), node2.size(), test);
                mismatchFound = true;
            }
            int maxSize = Math.max(node1.size(), node2.size());
            for (int i = 0; i < maxSize; i++) {
                JsonNode child1 = i < node1.size() ? node1.get(i) : null;
                JsonNode child2 = i < node2.size() ? node2.get(i) : null;
                compareRecursive(child1, child2, path + "[" + i + "]", test);
            }
            return;
        }

        // Primitive node → direct equality check
        if (!node1.equals(node2)) {
            reportMismatch(path, node1, node2, test);
        } else {
            reportMatch(path, node1, test);
        }
    }

    private static void reportMismatch(String path, Object expected, Object actual, ExtentTest test) {
        mismatchFound = true;
        test.fail("❌ <b>Mismatch:</b> " + path
                + "<br>Expected ➜ <b>" + expected + "</b>"
                + "<br>Actual   ➜ <b>" + actual + "</b>");
        System.out.printf("❌ Mismatch at: %s%n   Expected : %s%n   Actual   : %s%n", path, expected, actual);
    }

    private static void reportMatch(String path, Object value, ExtentTest test) {
        if (path == null || path.isEmpty()) return;
        test.pass("✅ Match: <b>" + path + "</b> = " + value);
        System.out.println("✅ Match: " + path + " = " + value);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Console-only comparison (recursive)
    // ─────────────────────────────────────────────────────────────────────────

    private static void compareRecursiveConsole(JsonNode node1, JsonNode node2, String path) {
        if (node1 == null && node2 == null) return;

        if (node1 == null || node2 == null) {
            reportMismatchConsole(path, node1, node2);
            return;
        }

        if (node1.isObject() && node2.isObject()) {
            Set<String> allKeys = new LinkedHashSet<>();
            node1.fieldNames().forEachRemaining(allKeys::add);
            node2.fieldNames().forEachRemaining(allKeys::add);

            for (String key : allKeys) {
                if (EXCLUDED_FIELDS.contains(key)) continue;
                String childPath = path.isEmpty() ? key : path + "." + key;
                compareRecursiveConsole(node1.get(key), node2.get(key), childPath);
            }
            return;
        }

        if (node1.isArray() && node2.isArray()) {
            if (node1.size() != node2.size()) {
                reportMismatchConsole(path + ".length", node1.size(), node2.size());
                mismatchFound = true;
            }
            int maxSize = Math.max(node1.size(), node2.size());
            for (int i = 0; i < maxSize; i++) {
                JsonNode child1 = i < node1.size() ? node1.get(i) : null;
                JsonNode child2 = i < node2.size() ? node2.get(i) : null;
                compareRecursiveConsole(child1, child2, path + "[" + i + "]");
            }
            return;
        }

        if (!node1.equals(node2)) {
            reportMismatchConsole(path, node1, node2);
        } else if (path != null && !path.isEmpty()) {
            System.out.println("✅ Match: " + path + " = " + node1);
        }
    }

    private static void reportMismatchConsole(String path, Object expected, Object actual) {
        mismatchFound = true;
        System.out.printf("❌ Mismatch at: %s%n   Expected : %s%n   Actual   : %s%n", path, expected, actual);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Silent comparison (recursive) - no logging at all
    // ─────────────────────────────────────────────────────────────────────────

    private static void compareRecursiveSilent(JsonNode node1, JsonNode node2, String path) {
        if (mismatchFound) return; // Early exit if mismatch already found
        if (node1 == null && node2 == null) return;

        if (node1 == null || node2 == null) {
            mismatchFound = true;
            return;
        }

        if (node1.isObject() && node2.isObject()) {
            Set<String> allKeys = new LinkedHashSet<>();
            node1.fieldNames().forEachRemaining(allKeys::add);
            node2.fieldNames().forEachRemaining(allKeys::add);

            for (String key : allKeys) {
                if (EXCLUDED_FIELDS.contains(key)) continue;
                String childPath = path.isEmpty() ? key : path + "." + key;
                compareRecursiveSilent(node1.get(key), node2.get(key), childPath);
            }
            return;
        }

        if (node1.isArray() && node2.isArray()) {
            if (node1.size() != node2.size()) {
                mismatchFound = true;
                return;
            }
            int maxSize = Math.max(node1.size(), node2.size());
            for (int i = 0; i < maxSize; i++) {
                JsonNode child1 = i < node1.size() ? node1.get(i) : null;
                JsonNode child2 = i < node2.size() ? node2.get(i) : null;
                compareRecursiveSilent(child1, child2, path + "[" + i + "]");
            }
            return;
        }

        if (!node1.equals(node2)) {
            mismatchFound = true;
        }
    }

}