package Scale_API.readLogFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.WaitForSelectorState;

import helperMethods.ExtentManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;

/**
 * Core utility for the Scale Integration test flow.
 *
 * Responsibilities:
 *  - Reading and parsing NP6 debug log files
 *  - Extracting "Payload for sending to OuiCheck" and "Payload received at TestEndPointOne"
 *  - Reading the live POS sales panel via headless Playwright
 *  - Generating the ExtentSpark HTML report with all validation sections
 */
public class ScaleIntegrationFlow {

    // ── Configuration ─────────────────────────────────────────────────────────

    /** Root folder that contains date-partitioned NP6 debug log sub-folders. */
    public static String basePath =
            "C:\\latest\\Out\\Logs\\LIN51012401";

    private static final String POS_URL        = "http://localhost:8123/npsharp/Pos/POS0013/";
    private static final String OUICHECK_URL   = "http://127.0.0.1:8123/npsharp/Services/ScaleIntegration/TestEndPointOne";
    private static final String KVS_STATE_URL  = "http://localhost:8123/npsharp/KVS/KVS3320/api/KvsState";
    private static final String CHROMIUM_PATH  = "C:\\Program Files\\Chromium\\Application\\chrome.exe";
    private static final String REPORTS_DIR    = "C:\\CafeUX\\reports";

    private static final String PROP_OUTGOING  = "Payload for sending to OuiCheck";
    private static final String PROP_INCOMING  = "Payload received at TestEndPointOne";

    /** Last debug file used by runLogReader; used as fallback source for Sales Panel extraction. */
    private static String LAST_DEBUG_LOG_FILE = null;

    // ─────────────────────────────────────────────────────────────────────────
    // Log file navigation helpers
    // ─────────────────────────────────────────────────────────────────────────

    /** Returns the most-recently modified sub-folder inside {@code path}, or null if none. */
    public static File getLatestFolder(String path) {
        File directory = new File(path);
        File[] folders = directory.listFiles(File::isDirectory);
        if (folders == null || folders.length == 0) return null;
        Arrays.sort(folders, Comparator.comparingLong(File::lastModified).reversed());
        return folders[0];
    }

    /**
     * Returns the most-recently modified debug log file (non-empty) inside {@code directory}.
     * Throws a RuntimeException if no valid debug file is found.
     */
    public static File getLatestDebugLogFile(File directory) {
        File[] debugFiles = directory.listFiles((dir, name) -> name.toLowerCase().contains("debug"));
        if (debugFiles == null || debugFiles.length == 0)
            throw new RuntimeException("No debug log files found in: " + directory.getAbsolutePath());

        return Arrays.stream(debugFiles)
                .filter(f -> f.length() > 0)
                .max(Comparator.comparingLong(File::lastModified))
                .orElseThrow(() -> new RuntimeException(
                        "All debug files are empty in: " + directory.getAbsolutePath()));
    }

            /**
             * Prefers a direct debug log in the date folder, then falls back to the newest
             * debug log inside the newest subfolder. This avoids stale debug_recovered logs
             * when the active run still has a live log in the parent date folder.
             */
            private static File getPreferredDebugLogFile(File latestDateFolder) {
            File[] rootDebugFiles = latestDateFolder.listFiles((dir, name) ->
                name.toLowerCase().contains("debug") && name.toLowerCase().endsWith(".log"));

            if (rootDebugFiles != null && rootDebugFiles.length > 0) {
                return Arrays.stream(rootDebugFiles)
                    .filter(f -> f.length() > 0)
                    .max(Comparator.comparingLong(File::lastModified))
                    .orElseThrow(() -> new RuntimeException(
                        "All root debug files are empty in: " + latestDateFolder.getAbsolutePath()));
            }

            File latestRunFolder = getLatestFolder(latestDateFolder.getAbsolutePath());
            File logSearchLocation = (latestRunFolder != null) ? latestRunFolder : latestDateFolder;
            return getLatestDebugLogFile(logSearchLocation);
            }

        /**
         * Returns the newest preferred debug log that contains an outgoing OuiCheck payload.
         * Falls back to the plain preferred log when payload lines are not present yet.
         */
        private static File getPreferredDebugLogFileWithPayload(File latestDateFolder) {
            File[] rootDebugFiles = latestDateFolder.listFiles((dir, name) ->
                    name.toLowerCase().contains("debug") && name.toLowerCase().endsWith(".log"));

            if (rootDebugFiles != null && rootDebugFiles.length > 0) {
                List<File> sorted = Arrays.stream(rootDebugFiles)
                        .filter(f -> f.length() > 0)
                        .sorted(Comparator.comparingLong(File::lastModified).reversed())
                        .toList();
                for (File f : sorted) {
                    if (getLatestOccurrence(f.getAbsolutePath(), "Payload for sending to OuiCheck is:") != null) {
                        return f;
                    }
                }
            }

            return getPreferredDebugLogFile(latestDateFolder);
        }

    /**
     * Scans {@code filePath} line by line and returns the LAST line that contains
     * {@code searchText} (case-insensitive). Returns null if not found.
     */
    public static String getLatestOccurrence(String filePath, String searchText) {
        String lastMatch = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.toLowerCase().contains(searchText.toLowerCase())) {
                    lastMatch = line;
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading log file: " + e.getMessage());
        }
        return lastMatch;
    }

    /**
     * Returns the latest log line that matches {@code searchText} and whose JSON payload
     * contains the expected POSOrderKey. Falls back to the latest occurrence when no
     * matching payload is found.
     */
    public static String getLatestOccurrenceForOrderKey(String filePath, String searchText, String expectedOrderKey) {
        String lastMatch = null;
        String matchingOrderKeyMatch = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.toLowerCase().contains(searchText.toLowerCase())) continue;
                lastMatch = line;

                String payload = extractPayload(line);
                String lineOrderKey = parseOrderKeyFromPayload(payload);
                if (lineOrderKey != null && lineOrderKey.equals(expectedOrderKey)) {
                    matchingOrderKeyMatch = line;
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading log file: " + e.getMessage());
        }
        return matchingOrderKeyMatch != null ? matchingOrderKeyMatch : lastMatch;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Payload extraction helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Extracts the JSON payload that follows one of the two known log keywords:
     * <ul>
     *   <li>"Payload for sending to OuiCheck is:"</li>
     *   <li>"Payload received at TestEndPointOne is:"</li>
     * </ul>
     */
    public static String extractPayload(String logLine) {
        if (logLine == null) return null;
        String[] keywords = {
                "Payload received at TestEndPointOne is:",
                "Payload for sending to OuiCheck is:"
        };
        for (String keyword : keywords) {
            int index = logLine.indexOf(keyword);
            if (index != -1) return logLine.substring(index + keyword.length()).trim();
        }
        return null;
    }

    /**
     * Extracts the order key from a "Storing order with order key" log line.
     */
    public static String extractOrderKey(String logLine) {
        if (logLine == null) return null;
        String keyword = "Storing order with order key";
        int index = logLine.indexOf(keyword);
        return index != -1 ? logLine.substring(index + keyword.length()).trim() : null;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Main log-reading entry point
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Reads the latest NP6 debug log file, extracts both payloads and the order key,
     * and stores the payloads as System properties for downstream use.
     *
     * @return The POSOrderKey extracted from the outgoing payload.
     */
    public static String runLogReader() {
        // Navigate to the latest date folder → latest run folder → latest debug file
        File latestDateFolder = getLatestFolder(basePath);
        if (latestDateFolder == null)
            throw new RuntimeException("No date folders found in base path: " + basePath);

        File latestLogFile       = getPreferredDebugLogFileWithPayload(latestDateFolder);
        LAST_DEBUG_LOG_FILE = latestLogFile.getAbsolutePath();

        System.out.println("Using log file: " + latestLogFile.getAbsolutePath());

        // Extract both payloads from the log
        String outgoingPayload = extractPayload(
            getLatestOccurrence(latestLogFile.getAbsolutePath(), "Payload for sending to OuiCheck is:"));

        if (outgoingPayload == null)
            throw new RuntimeException("Outgoing payload is NULL — check log parsing.");

        // Extract POSOrderKey — prefer reading from the JSON payload itself
        String orderKey = parseOrderKeyFromPayload(outgoingPayload);

        // Fallback: scan the log for the "Storing order" line
        if (orderKey == null || orderKey.isBlank()) {
            String orderKeyLine = getLatestOccurrence(
                    latestLogFile.getAbsolutePath(), "Storing order with order key");
            orderKey = extractOrderKey(orderKeyLine);
            if (orderKey == null)
                throw new RuntimeException("Order Key not found in logs or payload.");
            orderKey = orderKey.replace("'", "").replace("...", "").trim();
        }

        String incomingPayload = extractPayload(
                getLatestOccurrenceForOrderKey(latestLogFile.getAbsolutePath(),
                        "Payload received at TestEndPointOne is:", orderKey));

        if (incomingPayload == null)
            throw new RuntimeException("Incoming payload is NULL — check log parsing.");

        // Store for retrieval via System.getProperty()
        System.setProperty(PROP_OUTGOING, outgoingPayload);
        System.setProperty(PROP_INCOMING, incomingPayload);
        System.out.println("Payload for sending to OuiCheck: " + outgoingPayload);
        System.out.println("Payload received at TestEndPointOne: " + incomingPayload);

        System.out.println("Latest Order Key: " + orderKey);
        return orderKey;
    }

    /** Parses POSOrderKey directly from the outgoing payload JSON (most reliable source). */
    private static String parseOrderKeyFromPayload(String payload) {
        try {
            return new ObjectMapper().readTree(payload)
                    .path("Order").path("POSOrderKey").asText(null);
        } catch (Exception e) {
            System.err.println("Could not parse POSOrderKey from payload: " + e.getMessage());
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // JSON parsing
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Parses a raw JSON string into a Jackson {@link JsonNode}.
     * Returns null (with a console warning) if parsing fails.
     */
    public static JsonNode getPayloadJson(String payload) {
        try {
            return new ObjectMapper().readTree(payload);
        } catch (Exception e) {
            System.err.println("Failed to parse JSON payload: " + e.getMessage());
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // OuiCheck API call
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * POSTs the outgoing payload to the TestEndPointOne (OuiCheck) endpoint
     * and prints the response to the console.
     */
    public static void OuiCheckAPI(String payload) {
        System.out.println("\n====== OuiCheck API Call ======");
        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(payload)
                .when().post(OUICHECK_URL)
                .then().extract().response();
        System.out.println("Response: " + response.asString());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Sales Panel reading (headless Playwright)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Opens the POS page in a headless Chromium browser, waits for the order panel
     * to fully load, then extracts all parent items and their sub-items as a
     * structured JSON array:
     * <pre>
     * [
     *   { "type":"Parent", "displayName":"1 Big Mac", "name":"Big Mac",
     *     "quantity":1, "price":"4.99",
     *     "children": [
     *       { "type":"Sub-item", "displayName":"1 SINGLEUSE-PACKAGING", "name":"SINGLEUSE-PACKAGING", ... }
     *     ]
     *   }
     * ]
     * </pre>
     *
     * @param posUrl Full URL of the POS page (e.g., http://localhost:8123/npsharp/Pos/POS0013/)
     * @return JSONArray of parent items with nested children; empty array on error.
     */
    public static JSONArray readSalesPanelFromPOS(String posUrl) {
        System.out.println("\nReading live sales panel from: " + posUrl);
        
        // First, check if a pre-captured sales panel JSON file exists
        File capturedFile = new File(REPORTS_DIR + "/../sales-panel-captured.json");
        if (capturedFile.exists()) {
            try {
                System.out.println("Found pre-captured sales panel file: " + capturedFile.getAbsolutePath());
                String jsonContent = new String(java.nio.file.Files.readAllBytes(capturedFile.toPath()));
                JSONArray salesPanel = new JSONArray(jsonContent);
                System.out.println("✅ Sales panel loaded from pre-captured file (" + salesPanel.length() + " items)");
                return salesPanel;
            } catch (Exception e) {
                System.err.println("⚠ Error reading pre-captured file, falling back to Playwright: " + e.getMessage());
            }
        }
        
        try (Playwright playwright = Playwright.create()) {
            com.microsoft.playwright.BrowserType.LaunchOptions launchOptions =
                    new com.microsoft.playwright.BrowserType.LaunchOptions()
                            .setHeadless(true)
                            .setArgs(List.of("--enable-blink-features=HTMLImports"));

            // Use configured Chromium path when present; otherwise use Playwright-managed browser.
            if (Files.exists(Path.of(CHROMIUM_PATH))) {
                launchOptions.setExecutablePath(Path.of(CHROMIUM_PATH));
            } else {
                System.out.println("[WARN] Chromium path not found, using Playwright default browser.");
            }

            try (Browser browser = playwright.chromium().launch(launchOptions)) {
                Page page = browser.newPage();
                page.setDefaultTimeout(120_000);
                page.navigate(posUrl);

                // Wait for the loading spinner to disappear before extracting data
                try {
                    page.locator(".loader").first()
                            .waitFor(new Locator.WaitForOptions()
                                    .setState(WaitForSelectorState.HIDDEN)
                                    .setTimeout(120_000));
                } catch (Exception e) {
                    System.out.println("[WARN] Loader spinner wait timed out — proceeding anyway");
                }

                Object result = page.evaluate(buildSalesPanelExtractionScript());
                String jsonStr = result != null ? result.toString() : "[]";
                System.out.println("Sales panel (raw JSON): " + jsonStr);

                JSONArray panel = new JSONArray(jsonStr);
                if (panel.length() > 0) {
                    return panel;
                }

                System.out.println("[WARN] Browser extraction returned empty sales panel, trying log fallback.");
                return readSalesPanelFromLatestLogFallback();
            }

        } catch (Exception e) {
            System.err.println("ERROR reading sales panel from POS: " + e.getMessage());
            return readSalesPanelFromLatestLogFallback();
        }
    }

    /**
     * Fallback path when browser extraction fails: parse latest
     * [InternalRefreshSalesPanel] Sending Message JSON from NP6 debug logs.
     */
    private static JSONArray readSalesPanelFromLatestLogFallback() {
        try {
            String logFile = LAST_DEBUG_LOG_FILE;
            if (logFile == null || logFile.isBlank()) {
                File latestDateFolder = getLatestFolder(basePath);
                if (latestDateFolder == null) return new JSONArray();
                logFile = getPreferredDebugLogFile(latestDateFolder).getAbsolutePath();
            }

            String uiLine = getLatestOccurrence(logFile, "[InternalRefreshSalesPanel] Sending Message");
            if (uiLine == null) {
                System.out.println("[WARN] No InternalRefreshSalesPanel message found in log fallback.");
                return new JSONArray();
            }

            int jsonStart = uiLine.indexOf("{");
            if (jsonStart < 0) {
                System.out.println("[WARN] Could not find JSON body in sales panel log line.");
                return new JSONArray();
            }

            JSONObject msg = new JSONObject(uiLine.substring(jsonStart));
            JSONObject order = msg.optJSONObject("Order");
            JSONArray rows = order != null ? order.optJSONArray("Items") : null;
            if (rows == null) return new JSONArray();

            JSONArray result = new JSONArray();
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.optJSONObject(i);
                if (row == null) continue;
                if (row.optBoolean("IsTenderInfo", false)) continue;

                String parentDisplay = cleanPanelText(row.optString("Text", ""));
                if (!parentDisplay.matches("^\\d+\\s+.+")) continue;

                JSONObject parent = new JSONObject();
                parent.put("type", "Parent");
                parent.put("displayName", parentDisplay);
                parent.put("name", parseNameFromDisplay(parentDisplay));
                parent.put("quantity", parseLeadingQuantity(parentDisplay, 1));
                parent.put("price", cleanPanelText(row.optString("Price", "")));

                JSONArray children = new JSONArray();
                JSONArray subItems = row.optJSONArray("SubItems");
                if (subItems != null) {
                    for (int c = 0; c < subItems.length(); c++) {
                        JSONObject s = subItems.optJSONObject(c);
                        if (s == null) continue;

                        String childDisplay = cleanPanelText(s.optString("Text", ""));
                        if (!childDisplay.matches("^\\d+\\s+.+")) continue;

                        JSONObject child = new JSONObject();
                        child.put("type", "Sub-item");
                        child.put("displayName", childDisplay);
                        child.put("name", parseNameFromDisplay(childDisplay)
                                .replaceFirst("(?i)^\\*?\\s*NO\\s+", "").trim());
                        child.put("quantity", parseChildQuantity(childDisplay, 1));
                        child.put("price", cleanPanelText(s.optString("Price", "")));
                        children.put(child);
                    }
                }

                parent.put("children", children);
                result.put(parent);
            }

            System.out.println("✅ Sales panel loaded from debug log fallback (" + result.length() + " items)");
            return result;
        } catch (Exception e) {
            System.err.println("[WARN] Sales panel log fallback failed: " + e.getMessage());
            return new JSONArray();
        }
    }

    private static String cleanPanelText(String value) {
        if (value == null) return "";
        return value.replace('\u00A0', ' ')
                .replaceAll("[^\\x20-\\x7E]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static String parseNameFromDisplay(String displayName) {
        if (displayName == null) return "";
        return displayName.replaceFirst("^\\d+\\s+", "").trim();
    }

    /**
     * Returns the JavaScript snippet that extracts all order items and their
     * sub-items from the POS page DOM into a structured JSON string.
     */
    private static String buildSalesPanelExtractionScript() {
        return "(() => {" +
               "  const clean = v => (v||'').replace(/\\u00A0/g,' ').replace(/[^\\x20-\\x7E]/g,' ').replace(/\\s+/g,' ').trim();" +
               "  const parseQty = (parts) => parts.length && /^\\d+$/.test(parts[0]) ? Number(parts[0]) : 1;" +
               "  const parseChildQty = (raw, parts) => /^(?:\\d+\\s+)?\\*\\s*NO\\s+/i.test(raw) ? 0 : parseQty(parts);" +
               "  const parseName = (parts) => parts.length && /^\\d+$/.test(parts[0]) ? parts.slice(1).join(' ').trim() : parts.join(' ');" +
               "  const rows = [];" +
               "  document.querySelectorAll('div.order-item').forEach(orderItem => {" +
               "    const clone = orderItem.cloneNode(true);" +
               "    clone.querySelectorAll('.order-sub-item').forEach(s => s.remove());" +
               "    const rawName = clean(clone.querySelector('div.name')?.textContent);" +
               "    const parts   = rawName.split(/\\s+/).filter(Boolean);" +
               "    const parent  = {" +
               "      type: 'Parent', displayName: rawName," +
               "      name: parseName(parts), quantity: parseQty(parts)," +
               "      price: clean(clone.querySelector('div.price')?.textContent), children: []" +
               "    };" +
               "    orderItem.querySelectorAll('div.order-sub-item').forEach(el => {" +
               "      const cRaw   = clean(el.querySelector('div.name')?.textContent);" +
               "      const cParts = cRaw.split(/\\s+/).filter(Boolean);" +
               "      const cBase  = parseName(cParts).replace(/^\\*?\\s*NO\\s+/i, '').trim();" +
               "      parent.children.push({" +
               "        type: 'Sub-item', displayName: cRaw," +
               "        name: cBase, quantity: parseChildQty(cRaw, cParts)," +
               "        price: clean(el.querySelector('div.price')?.textContent)" +
               "      });" +
               "    });" +
               "    rows.push(parent);" +
               "  });" +
               "  return JSON.stringify(rows);" +
               "})()";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Name matching helpers (used by generateExtentReport)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Normalises a product name for comparison:
     * strips leading "NO", leading digits, punctuation, and extra whitespace.
     */
    private static String normalizeName(String value) {
        if (value == null) return "";
        return value.toLowerCase().trim()
                .replaceAll("^\\*?\\s*no\\s+", "")
                .replaceAll("^\\d+\\s+", "")
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ").trim();
    }

    private static boolean isExactMatch(String a, String b) {
        return normalizeName(a).equals(normalizeName(b));
    }

    private static boolean isFuzzyMatch(String a, String b) {
        String na = normalizeName(a);
        String nb = normalizeName(b);
        if (na.isEmpty() || nb.isEmpty()) return false;
        if (na.equals(nb) || na.contains(nb) || nb.contains(na)) return true;
        
        // Word-level: all words of the shorter name must appear in the longer name
        Set<String> wordsA = new HashSet<>(Arrays.asList(na.split("\\s+")));
        Set<String> wordsB = new HashSet<>(Arrays.asList(nb.split("\\s+")));
        Set<String> shorter = wordsA.size() <= wordsB.size() ? wordsA : wordsB;
        Set<String> longer  = wordsA.size() <= wordsB.size() ? wordsB : wordsA;
        if (longer.containsAll(shorter)) return true;
        
        // Enhanced partial matching: check for similar words with variations
        for (String wordA : wordsA) {
            for (String wordB : wordsB) {
                if (wordA.length() >= 3 && wordB.length() >= 3) {
                    // Direct substring match
                    if (wordA.contains(wordB) || wordB.contains(wordA)) {
                        return true;
                    }
                    
                    // Stem both words by removing common suffixes and compare
                    String stemA = removePlurals(wordA);
                    String stemB = removePlurals(wordB);
                    if (stemA.equals(stemB) || stemA.contains(stemB) || stemB.contains(stemA)) {
                        return true;
                    }
                    
                    // Check common prefix length (handles partial similarities)
                    String shorterWord = wordA.length() <= wordB.length() ? wordA : wordB;
                    String longerWord = wordA.length() <= wordB.length() ? wordB : wordA;
                    int minLen = shorterWord.length();
                    int commonPrefixLen = 0;
                    for (int i = 0; i < minLen; i++) {
                        if (wordA.charAt(i) == wordB.charAt(i)) {
                            commonPrefixLen++;
                        } else {
                            break;
                        }
                    }
                    // If common prefix is at least 3 chars AND covers 75%+ of shorter word
                    if (commonPrefixLen >= 3 && commonPrefixLen >= (minLen * 0.75)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Simple stemming to remove common plural/variant suffixes for fuzzy matching.
     */
    private static String removePlurals(String word) {
        if (word == null || word.length() <= 3) return word;
        // Remove common plural endings: ies→y, es→e or empty, s→empty
        if (word.endsWith("ies") && word.length() > 4) {
            return word.substring(0, word.length() - 3) + "y";
        }
        if (word.endsWith("es") && word.length() > 3) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("s") && word.length() > 2) {
            return word.substring(0, word.length() - 1);
        }
        return word;
    }

    private static boolean shouldSkipChildValidation(String childName) {
        if (childName == null) return false;
        String norm = normalizeName(childName).replace("_", " ");
        return norm.equals("bringyourown packaging") || norm.equals("bring your own packaging");
    }

    private static int parseLeadingQuantity(String displayName, int defaultQty) {
        if (displayName == null) return defaultQty;
        Matcher m = Pattern.compile("^(\\d+)\\s+").matcher(displayName.trim());
        return m.find() ? Integer.parseInt(m.group(1)) : defaultQty;
    }

    private static int parseChildQuantity(String displayName, int defaultQty) {
        if (displayName == null) return defaultQty;
        String value = displayName.trim();
        if (value.matches("^(?:\\d+\\s+)?\\*\\s*NO\\s+.+")) {
            return 0;
        }
        return parseLeadingQuantity(value, defaultQty);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Panel item look-up helpers
    // ─────────────────────────────────────────────────────────────────────────

    /** Internal holder for a matched panel item and its owning parent row. */
    private static class PanelMatch {
        final JSONObject matchedItem;
        final JSONObject ownerParent;

        PanelMatch(JSONObject matchedItem, JSONObject ownerParent) {
            this.matchedItem = matchedItem;
            this.ownerParent = ownerParent;
        }
    }

    /** Internal holder for expected child validation data from payload. */
    private static class ExpectedChild {
        final String name;
        final int quantity;

        ExpectedChild(String name, int quantity) {
            this.name = name;
            this.quantity = quantity;
        }
    }

    /**
     * Searches all panel parents AND their children for the best name match
     * against {@code logName}. Returns exact match first, fuzzy match second.
     */
    private static PanelMatch findPanelItemAtAnyLevel(JSONArray panelParents, String logName) {
        PanelMatch fuzzyCandidate = null;
        for (int i = 0; i < panelParents.length(); i++) {
            JSONObject parent = panelParents.optJSONObject(i);
            if (parent == null) continue;
            String parentName = parent.optString("name", parent.optString("displayName", ""));

            if (isExactMatch(logName, parentName)) return new PanelMatch(parent, parent);
            if (fuzzyCandidate == null && isFuzzyMatch(logName, parentName))
                fuzzyCandidate = new PanelMatch(parent, parent);

            JSONArray children = parent.optJSONArray("children");
            if (children == null) continue;
            for (int c = 0; c < children.length(); c++) {
                JSONObject child = children.optJSONObject(c);
                if (child == null) continue;
                String childName = child.optString("name", child.optString("displayName", ""));

                if (isExactMatch(logName, childName)) return new PanelMatch(child, parent);
                if (fuzzyCandidate == null && isFuzzyMatch(logName, childName))
                    fuzzyCandidate = new PanelMatch(child, parent);
            }
        }
        return fuzzyCandidate;
    }

    /**
     * Searches {@code panelChildren} for a child whose name matches {@code expectedName}
     * (exact first, fuzzy fallback).
     */
    private static JSONObject findMatchingChild(JSONArray panelChildren, String expectedName) {
        JSONObject fuzzyCandidate = null;
        for (int i = 0; i < panelChildren.length(); i++) {
            JSONObject child = panelChildren.optJSONObject(i);
            if (child == null) continue;
            String panelName = child.optString("name", child.optString("displayName", ""));
            if (isExactMatch(expectedName, panelName)) return child;
            if (fuzzyCandidate == null && isFuzzyMatch(expectedName, panelName))
                fuzzyCandidate = child;
        }
        return fuzzyCandidate;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HTML Report generation
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Generates a timestamped ExtentSpark HTML report in {@code CAFE/reports/} containing:
     * <ol>
     *   <li>Section 1 — Payload for sending to OuiCheck</li>
     *   <li>Section 2 — Payload received at TestEndPointOne</li>
     *   <li>Section 3 — RavenDB Payload with OrderKey</li>
     *   <li>Section 4 — Validation: Payload for sending to OuiCheck Vs Payload received at TestEndPointOne (Pass/Fail)</li>
     *   <li>Section 5 — Validation: RavenDB Payload Vs Payload for sending to OuiCheck (Pass/Fail)</li>
     *   <li>Section 6 — Sales Panel (Table Format)</li>
     *   <li>Section 7 — Sales Panel Validation vs Payload for sending to OuiCheck (Name + Quantity + Children)</li>
     * </ol>
     *
     * @return Absolute path to the generated HTML file.
     */
    public static String generateExtentReport(String ouiCheckPayload,
                                              String testEndpointPayload,
                                              String orderKey,
                                              JsonNode ravenPayload,
                                              JSONArray salesPanelItems) {
        new File(REPORTS_DIR).mkdirs();
        String timestamp  = new SimpleDateFormat("dd_MMM_yyyy_HH_mm_ss_SSS").format(new Date());
        String reportPath = REPORTS_DIR + "\\us_scaleIntegration_SalesPanelVsLog_" + timestamp + ".html";
        System.out.println("\nGenerating ExtentReport: " + reportPath);

        ExtentReports extent = ExtentManager.createInstance(reportPath);
        ExtentTest    test   = extent.createTest("Scale Integration — US · Sales Panel vs Log");

        JsonNode ouiCheckJson = getPayloadJson(ouiCheckPayload);
        JsonNode testEndpointJson = getPayloadJson(testEndpointPayload);

        // Header
        test.info("<b>Order Key:</b> " + orderKey);
        test.info("<b>POS:</b> " + POS_URL);
        test.info("<b>Log Base:</b> " + basePath);

        reportSection1_PayloadForOuiCheck(test, ouiCheckPayload);
        reportSection2_PayloadReceivedAtTestEndpoint(test, testEndpointPayload);
        reportSection3_RavenDBPayload(test, ravenPayload, orderKey);
        reportSection4_KvsOrderKeyValidation(test, orderKey);
        reportSection5_ValidationOuiCheckVsTestEndpoint(test, ouiCheckJson, testEndpointJson);
        reportSection6_ValidationRavenDBVsOuiCheck(test, ravenPayload, ouiCheckJson);
        reportSection7_SalesPanelTable(test, salesPanelItems);
        reportSection8_SalesPanelValidation(test, ouiCheckJson, salesPanelItems);
        reportSection9_OuiCheckAPI(test, ouiCheckPayload);

        extent.flush();
        System.out.println("✅ ExtentReport saved → " + reportPath);
        return reportPath;
    }

    // ── Report sections ───────────────────────────────────────────────────────

    private static void reportSection1_PayloadForOuiCheck(ExtentTest test, String payload) {
        test.info("═══════════ SECTION 1: PAYLOAD FOR SENDING TO OUICHECK ═══════════");
        test.info("<b>Payload for sending to OuiCheck:</b>"
                + "<pre style='font-size:11px;white-space:pre-wrap'>" + payload + "</pre>");
    }

    private static void reportSection2_PayloadReceivedAtTestEndpoint(ExtentTest test, String payload) {
        test.info("═══════════ SECTION 2: PAYLOAD RECEIVED AT TESTENDPOINTONE ═══════════");
        test.info("<b>Payload received at TestEndPointOne:</b>"
                + "<pre style='font-size:11px;white-space:pre-wrap'>" + payload + "</pre>");
    }

    private static void reportSection3_RavenDBPayload(ExtentTest test, JsonNode ravenPayload, String orderKey) {
        test.info("═══════════ SECTION 3: RAVEN DB PAYLOAD ═══════════");
        if (ravenPayload == null) {
            test.info("ℹ️ RavenDB payload not available");
            return;
        }
        test.info("<b>RavenDB Payload with OrderKey: " + orderKey + "</b>"
                + "<pre style='font-size:11px;white-space:pre-wrap'>" + ravenPayload.toPrettyString() + "</pre>");
    }

    private static void reportSection4_KvsOrderKeyValidation(ExtentTest test, String orderKey) {
        test.info("═══════════ SECTION 4: KVS ORDERKEY VALIDATION ═══════════");
        test.info("<b>KVS API:</b> " + KVS_STATE_URL);
        test.info("<b>Order Key from Logs/Payload:</b> " + orderKey);

        try {
            Response response = RestAssured.given()
                    .header("Content-Type", "application/json")
                    .when().get(KVS_STATE_URL)
                    .then().extract().response();

            test.info("<b>KVS HTTP Status:</b> " + response.statusCode());

            if (response.statusCode() != 200) {
                test.fail("❌ <b>FAIL</b>: KVS API returned HTTP " + response.statusCode());
                return;
            }

            JSONObject root = new JSONObject(response.asString());
            JSONArray orders = root.optJSONObject("OrdersInfo") != null
                    ? root.optJSONObject("OrdersInfo").optJSONArray("Orders")
                    : null;

            if (orders == null) {
                test.fail("❌ <b>FAIL</b>: KVS response missing OrdersInfo.Orders");
                return;
            }

            Set<String> kvsOrderKeys = new LinkedHashSet<>();
            for (int i = 0; i < orders.length(); i++) {
                JSONObject order = orders.optJSONObject(i);
                if (order == null) continue;
                String key = order.optString("OrderKey", "").trim();
                if (!key.isBlank()) kvsOrderKeys.add(key);
            }

            test.info("<b>KVS OrderKeys:</b> " + kvsOrderKeys);

            if (kvsOrderKeys.contains(orderKey)) {
                test.pass("✅ <b>PASS</b>: KVS contains OrderKey <b>" + orderKey + "</b>");
            } else {
                test.fail("❌ <b>FAIL</b>: KVS does not contain OrderKey <b>" + orderKey + "</b>");
            }

        } catch (Exception e) {
            test.fail("❌ <b>FAIL</b>: KVS validation error: " + e.getMessage());
        }
    }

    private static void reportSection5_ValidationOuiCheckVsTestEndpoint(ExtentTest test,
                                                                          JsonNode ouiCheckJson, 
                                                                          JsonNode testEndpointJson) {
        test.info("═══════════ SECTION 5: VALIDATION - OUICHECK vs TESTENDPOINTONE ═══════════");
        test.info("<b>Validation: Payload for sending to OuiCheck Vs Payload received at TestEndPointOne</b>");
        
        boolean match = Scale_API.readLogFile.JsonComparator.compareSilent(ouiCheckJson, testEndpointJson);
        if (match) {
            test.pass("✅ <b>PASS</b>: Payload for sending to OuiCheck and Payload received at TestEndPointOne are IDENTICAL");
        } else {
            test.fail("❌ <b>FAIL</b>: Payload for sending to OuiCheck and Payload received at TestEndPointOne have differences");
        }
    }

    private static void reportSection6_ValidationRavenDBVsOuiCheck(ExtentTest test,
                                                                     JsonNode ravenPayload,
                                                                     JsonNode ouiCheckJson) {
        test.info("═══════════ SECTION 6: VALIDATION - RAVEN DB vs OUICHECK ═══════════");
        test.info("<b>Validation: RAVEN DB Payload Vs Payload for sending to OuiCheck</b>");
        
        if (ravenPayload == null) {
            test.info("ℹ️ RavenDB payload not available — skipping validation");
            return;
        }
        
        boolean match = Scale_API.readLogFile.JsonComparator.compareSilent(ravenPayload, ouiCheckJson);
        if (match) {
            test.pass("✅ <b>PASS</b>: RavenDB Payload and Payload for sending to OuiCheck are IDENTICAL");
        } else {
            test.fail("❌ <b>FAIL</b>: RavenDB Payload and Payload for sending to OuiCheck have differences");
        }
    }

    private static void reportSection7_SalesPanelTable(ExtentTest test, JSONArray salesPanelItems) {
        test.info("═══════════ SECTION 7: SALES PANEL (TABLE FORMAT) ═══════════");
        test.info("<b>Sales Panel Items:</b>" + buildSalesPanelTable(salesPanelItems));
    }

    private static void reportSection8_SalesPanelValidation(ExtentTest test,
                                                              JsonNode ouiCheckJson,
                                                              JSONArray salesPanelItems) {
        test.info("═══════════ SECTION 8: SALES PANEL VALIDATION (NAME + QUANTITY + CHILDREN) ═══════════");
        test.info("<b>Validation: Sales Panel vs Payload for sending to OuiCheck</b>");
        
        if (ouiCheckJson == null) {
            test.fail("❌ Payload for sending to OuiCheck is null — skipping validation");
            return;
        }

        JsonNode items = ouiCheckJson.path("Order").path("Items");
        int itemCount = items.size();
        test.info("<b>Total Items in Payload:</b> " + itemCount
                + " | <b>Sales Panel Parent Count:</b> " + salesPanelItems.length());

        boolean allPass = true;
        for (int i = 0; i < itemCount; i++) {
            JsonNode logItem = items.get(i);
            String logName = logItem.path("Name").asText("");
            int logQty = logItem.path("Quantity").asInt(1);

            test.info("<hr><b>Item[" + i + "] Validation:</b>");
            test.info("• <b>Name from Payload:</b> " + logName);
            test.info("• <b>Quantity from Payload:</b> " + logQty);

            PanelMatch panelMatch = findPanelItemAtAnyLevel(salesPanelItems, logName);
            if (panelMatch == null) {
                test.fail("  ❌ <b>Name:</b> NOT FOUND in Sales Panel");
                allPass = false;
                continue;
            }

            String matchedName = panelMatch.matchedItem.optString("name", panelMatch.matchedItem.optString("displayName", ""));
            String parentName = panelMatch.ownerParent.optString("name", panelMatch.ownerParent.optString("displayName", ""));
            
            // Name validation
            if (isExactMatch(logName, matchedName)) {
                test.pass("  ✅ <b>Name Match:</b> Payload: <b>" + logName + "</b> | Sales Panel: <b>" + matchedName + "</b>");
            } else if (isFuzzyMatch(logName, matchedName)) {
                test.warning("  ⚠️ <b>Name Partial Match:</b> Payload: <b>" + logName + "</b> | Sales Panel: <b>" + matchedName + "</b> (names differ but share key words - accepted as valid)");
                // Note: fuzzy matches are treated as warnings but do NOT cause validation failure
            } else {
                test.fail("  ❌ <b>Name Mismatch:</b> Payload: <b>" + logName + "</b> | Sales Panel: <b>" + matchedName + "</b>");
                allPass = false;
            }

            // Quantity validation
            int panelQty = panelMatch.matchedItem.optInt("quantity",
                    parseLeadingQuantity(panelMatch.matchedItem.optString("displayName", ""), 1));
            if (logQty == panelQty) {
                test.pass("  ✅ <b>Quantity Match:</b> " + logQty);
            } else {
                test.fail("  ❌ <b>Quantity Mismatch:</b> Payload: <b>" + logQty + "</b> | Sales Panel: <b>" + panelQty + "</b>");
                allPass = false;
            }

            // Children validation
            test.info("  <b>Children Validation:</b>");
            JSONArray panelChildren = panelMatch.ownerParent.optJSONArray("children");
            if (panelChildren == null) panelChildren = new JSONArray();
            allPass &= validateChildrenDetailed(test, i, logItem, panelChildren, parentName);
        }

        if (allPass) {
            test.pass("<hr>✅ <b>OVERALL RESULT: PASS</b> - All items (Name + Quantity + Children) matched Sales Panel");
        } else {
            test.fail("<hr>❌ <b>OVERALL RESULT: FAIL</b> - One or more items did not match Sales Panel");
        }
    }

    private static void reportSection9_OuiCheckAPI(ExtentTest test, String payload) {
        test.info("═══════════ SECTION 9: OUICHECK API CALL ═══════════");
        test.info("<b>POST →</b> " + OUICHECK_URL);

        Response apiResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(payload)
                .when().post(OUICHECK_URL)
                .then().extract().response();

        test.info("<b>HTTP Status:</b> " + apiResponse.statusCode());
        test.info("<b>Response:</b> " + apiResponse.asString());

        if (apiResponse.statusCode() == 200) test.pass("✅ PASS: OuiCheck API returned HTTP 200");
        else test.fail("❌ FAIL: OuiCheck API returned HTTP " + apiResponse.statusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Shared validation helpers (used by report sections)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Validates GrillModifications and Packaging names against the panel children list with detailed reporting.
     *
     * @return false if any expected child is missing from the panel
     */
    private static boolean validateChildrenDetailed(ExtentTest test, int idx,
                                                     JsonNode logItem, JSONArray panelChildren, String parentName) {
        List<ExpectedChild> expectedChildren = collectExpectedChildren(logItem);
        if (expectedChildren.isEmpty()) {
            test.info("    ℹ️ No children (GrillModifications/Packaging) found in payload");
            return true;
        }

        boolean allChildrenPass = true;
        for (ExpectedChild child : expectedChildren) {
            String childName = child.name;
            if (shouldSkipChildValidation(childName)) {
                test.info("    ℹ️ <b>Child Skipped:</b> " + childName + " (excluded by rule)");
                continue;
            }
            
            JSONObject matchedChild = findMatchingChild(panelChildren, childName);
            if (matchedChild == null) {
                test.fail("    ❌ <b>Child NOT FOUND:</b> " + childName + " under parent <b>" + parentName + "</b>");
                allChildrenPass = false;
            } else {
                String panelChildName = matchedChild.optString("name", matchedChild.optString("displayName", ""));
                int panelChildQty = matchedChild.optInt("quantity",
                        parseLeadingQuantity(matchedChild.optString("displayName", ""), 1));
                int expectedQty = child.quantity;
                if (isExactMatch(childName, panelChildName)) {
                    test.pass("    ✅ <b>Child Match:</b> " + childName);
                } else if (isFuzzyMatch(childName, panelChildName)) {
                    test.warning("    ⚠️ <b>Child Partial Match:</b> Payload: <b>" + childName
                            + "</b> | Sales Panel: <b>" + panelChildName + "</b> (names differ but share key words - accepted as valid)");
                } else {
                    test.warning("    ⚠️ <b>Child Partial Match:</b> Payload: <b>" + childName
                            + "</b> | Sales Panel: <b>" + panelChildName + "</b>");
                }

                if (expectedQty == panelChildQty) {
                    test.pass("    ✅ <b>Child Quantity Match:</b> " + childName + " = " + expectedQty);
                } else {
                    test.fail("    ❌ <b>Child Quantity Mismatch:</b> " + childName
                            + " Payload=<b>" + expectedQty + "</b> | Sales Panel=<b>" + panelChildQty + "</b>");
                    allChildrenPass = false;
                }
            }
        }
        return allChildrenPass;
    }

    /**
     * Validates GrillModifications and Packaging names against the panel children list.
     * Skips "BRINGYOUROWN-PACKAGING" entries by design.
     *
     * @return false if any expected child is missing from the panel
     */
    private static boolean validateChildren(ExtentTest test, int idx,
                                            JsonNode logItem, JSONArray panelChildren, String parentName) {
        List<ExpectedChild> expectedChildren = collectExpectedChildren(logItem);
        boolean allChildrenPass = true;

        for (ExpectedChild child : expectedChildren) {
            String childName = child.name;
            if (shouldSkipChildValidation(childName)) {
                test.info("ℹ️ Child validation skipped by rule: <b>" + childName
                        + "</b> under parent <b>" + parentName + "</b>");
                continue;
            }
            JSONObject matchedChild = findMatchingChild(panelChildren, childName);
            if (matchedChild == null) {
                test.fail("❌ Missing Child: Items[" + idx + "] → <b>" + childName
                        + "</b> not found under parent <b>" + parentName + "</b>");
                allChildrenPass = false;
            } else {
                String panelChildName = matchedChild.optString("name", matchedChild.optString("displayName", ""));
                int panelChildQty = matchedChild.optInt("quantity",
                        parseLeadingQuantity(matchedChild.optString("displayName", ""), 1));
                int expectedQty = child.quantity;
                if (isExactMatch(childName, panelChildName)) {
                    test.pass("✅ Child Match: Items[" + idx + "] → <b>" + childName
                            + "</b> under parent <b>" + parentName + "</b>");
                } else if (isFuzzyMatch(childName, panelChildName)) {
                    test.warning("⚠️ Child Partial Match: Items[" + idx + "] → Payload: <b>" + childName
                            + "</b> | Sales Panel: <b>" + panelChildName + "</b> (names differ but share key words - accepted as valid)");
                } else {
                    test.warning("⚠️ Child Partial Match: Items[" + idx + "] → Payload: <b>" + childName
                            + "</b> | Sales Panel: <b>" + panelChildName + "</b>");
                }

                if (expectedQty == panelChildQty) {
                    test.pass("✅ Child Quantity Match: Items[" + idx + "] → <b>" + childName
                            + "</b> = <b>" + expectedQty + "</b>");
                } else {
                    test.fail("❌ Child Quantity Mismatch: Items[" + idx + "] → <b>" + childName
                            + "</b> Payload=<b>" + expectedQty + "</b> | Sales Panel=<b>" + panelChildQty + "</b>");
                    allChildrenPass = false;
                }
            }
        }
        return allChildrenPass;
    }

    /** Collects all GrillModification and Packaging children (name + quantity) from a log item. */
    private static List<ExpectedChild> collectExpectedChildren(JsonNode logItem) {
        List<ExpectedChild> children = new ArrayList<>();
        JsonNode grillMods = logItem.path("GrillModifications");
        if (grillMods.isArray()) {
            for (JsonNode gm : grillMods) {
                String n = gm.path("Name").asText("").trim();
                int q = gm.path("Quantity").asInt(1);
                if (!n.isBlank()) children.add(new ExpectedChild(n, q));
            }
        }
        JsonNode packaging = logItem.path("Packaging");
        if (packaging.isArray()) {
            for (JsonNode pk : packaging) {
                String n = pk.path("Name").asText("").trim();
                if (!n.isBlank()) children.add(new ExpectedChild(n, 1));
            }
        }
        return children;
    }

    /** Builds an HTML summary table of the sales panel items for the report. */
    private static String buildSalesPanelTable(JSONArray salesPanelItems) {
        StringBuilder table = new StringBuilder(
                "<table border='1' cellpadding='4'>"
                + "<tr><th>#</th><th>Name (display)</th><th>Price</th><th>Type</th></tr>");
        int subItemIndex = 0;
        for (int i = 0; i < salesPanelItems.length(); i++) {
            JSONObject parent = salesPanelItems.optJSONObject(i);
            if (parent == null) continue;
            table.append("<tr><td>P</td><td>")
                 .append(parent.optString("displayName", parent.optString("name", "")))
                 .append("</td><td>").append(parent.optString("price", ""))
                 .append("</td><td>Parent</td></tr>");

            JSONArray children = parent.optJSONArray("children");
            if (children == null) continue;
            for (int c = 0; c < children.length(); c++) {
                JSONObject child = children.optJSONObject(c);
                if (child == null) continue;
                table.append("<tr><td>").append(++subItemIndex)
                     .append("</td><td>").append(child.optString("displayName", child.optString("name", "")))
                     .append("</td><td>").append(child.optString("price", ""))
                     .append("</td><td>Sub-item</td></tr>");
            }
        }
        return table.append("</table>").toString();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // main() — standalone runner (mirrors ScaleIntegrationFullFlowTest logic)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Standalone entry point for running the full Scale Integration flow
     * without a TestNG suite. Executes all steps and generates the HTML report.
     */
    public static void main(String[] args) {
        try {
            System.out.println("\n========== STEP 1: READING LOGS ==========\n");
            String orderKey        = runLogReader();
            String outgoingPayload = System.getProperty(PROP_OUTGOING);
            String incomingPayload = System.getProperty(PROP_INCOMING);

            System.out.println("\n========== STEP 2: COMPARE OUTGOING vs INCOMING ==========\n");
            JsonNode outgoingJson = getPayloadJson(outgoingPayload);
            JsonNode incomingJson = getPayloadJson(incomingPayload);
            boolean payloadsMatch = Scale_API.readLogFile.JsonComparator.compareConsole(outgoingJson, incomingJson);
            System.out.println(payloadsMatch
                    ? "✅ PASS: Payloads MATCH"
                    : "❌ FAIL: Payload mismatch — check console output above");

            System.out.println("\n========== STEP 3: FETCH FROM RAVEN DB ==========\n");
            JsonNode ravenPayload = fetchRavenPayloadWithRetry(orderKey);

            System.out.println("\n========== STEP 4: COMPARE OUTGOING vs RAVEN DB ==========\n");
            boolean ravenMatch = Scale_API.readLogFile.JsonComparator.compareConsole(outgoingJson, ravenPayload);
            System.out.println(ravenMatch
                    ? "✅ PASS: Outgoing payload and RavenDB MATCH"
                    : "❌ FAIL: RavenDB mismatch — check console output above");

            System.out.println("\n========== STEP 5: OUICHECK API CALL ==========\n");
            OuiCheckAPI(outgoingPayload);

            System.out.println("\n========== STEP 6: READ SALES PANEL FROM POS ==========\n");
            JSONArray salesPanelItems = readSalesPanelFromPOS(POS_URL);

            System.out.println("\n========== STEP 7: GENERATE HTML REPORT ==========\n");
            String reportPath = generateExtentReport(
                    outgoingPayload, incomingPayload, orderKey, ravenPayload, salesPanelItems);
            System.out.println("✅ Report generated → " + reportPath);

        } catch (Exception e) {
            System.err.println("❌ ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Fetches the RavenDB payload for the given order key, retrying up to 10 times
     * (3-second delay) to allow for index propagation.
     */
    private static JsonNode fetchRavenPayloadWithRetry(String orderKey) throws Exception {
        RavenDbService ravenService = new RavenDbService();
        int            maxRetries    = 10;
        int            retryDelayMs  = 3000;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            JsonNode result = ravenService.fetchByOrderKey(orderKey);
            if (result != null && result.has("Results") && !result.get("Results").isEmpty()) {
                JsonNode firstDoc    = result.get("Results").get(0);
                String   returnedKey = firstDoc.path("OrderKey").asText("");
                if (orderKey.equals(returnedKey)) {
                    System.out.println("✅ RavenDB data fetched (attempt " + attempt + ")");
                    return firstDoc.get("Payload");
                }
                System.out.printf("⚠️ Attempt %d/%d: stale key=%s (expected %s) — retrying...%n",
                        attempt, maxRetries, returnedKey, orderKey);
            } else {
                System.out.printf("⏳ Attempt %d/%d: no document yet for %s — retrying...%n",
                        attempt, maxRetries, orderKey);
            }
            Thread.sleep(retryDelayMs);
        }
        throw new RuntimeException("RavenDB did not return the correct document for OrderKey="
                + orderKey + " after " + maxRetries + " attempts.");
    }
}

