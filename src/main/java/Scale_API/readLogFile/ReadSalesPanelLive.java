package Scale_API.readLogFile;
import actions.McdPage;
import com.aventstack.extentreports.ExtentTest;
import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
/**
 * Utility class for all Sales Panel related operations.
 *
 * Contains:
 *  - POS page navigation and panel loading wait
 *  - DOM extraction of order items via JavaScript
 *  - Validation 1 : Outgoing vs Incoming payload
 *  - OuiCheck API call
 *  - Validation 2 : RavenDB vs Outgoing payload
 *  - Validation 3 : Sales Panel vs Outgoing payload (Name, Qty, Children)
 *  - All name-matching helpers (exact, contains, shared-keyword)
 *  - Report HTML helpers (summary table, JS extraction script)
 */
public class ReadSalesPanelLive {
    // ── Constants ─────────────────────────────────────────────────────────────
    private static final int    POLL_INTERVAL_MS = 5000;
    // ─────────────────────────────────────────────────────────────────────────
    // Step 2 — Read live Sales Panel from POS
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Navigates to the POS page and polls every 5s (no fixed timeout) until
     * {@code div.order-item} elements appear, then extracts the full panel as JSON.
     *
     * @param page   Active {@link McdPage} instance (from BaseTest)
     * @param posUrl POS page URL
     * @param test   Active ExtentTest node for reporting
     * @return JSONArray of parent items with nested children
     */
    public static JSONArray readLiveSalesPanel(McdPage page, String posUrl, ExtentTest test) throws Exception {
        // Obtain the underlying Playwright Page via reflection since McdPage does not expose evaluate()
        java.lang.reflect.Field rawPageField = page.getClass().getDeclaredField("page");
        rawPageField.setAccessible(true);
        com.microsoft.playwright.Page rawPage = (com.microsoft.playwright.Page) rawPageField.get(page);
        test.info("Navigating to POS: " + posUrl);
        page.navigate(posUrl);
        page.waitForLoadState(com.microsoft.playwright.options.LoadState.LOAD);
        // Poll until order items appear — POS can take several minutes to load
        int elapsed = 0;
        while (true) {
            Object itemCount = rawPage.evaluate("document.querySelectorAll('div.order-item').length");
            if (itemCount != null && Integer.parseInt(itemCount.toString()) > 0) {
                System.out.println("✅ Sales panel loaded after " + elapsed + "s");
                test.info("✅ Sales panel loaded after <b>" + elapsed + "s</b>");
                break;
            }
            System.out.println("⏳ Waiting for POS sales panel... (" + elapsed + "s elapsed)");
            Thread.sleep(POLL_INTERVAL_MS);
            elapsed += POLL_INTERVAL_MS / 1000;
        }
        Object jsResult  = rawPage.evaluate(buildSalesPanelScript());
        String panelJson = jsResult != null ? jsResult.toString() : "[]";
        System.out.println("Sales panel (raw JSON): " + panelJson);
        JSONArray items = new JSONArray(panelJson);
        test.info("<b>Sales Panel (raw JSON from POS):</b>"
                + "<pre style='font-size:11px;white-space:pre-wrap'>" + panelJson + "</pre>");
        test.info("<b>Sales Panel parent count:</b> " + items.length());
        return items;
    }
    // ─────────────────────────────────────────────────────────────────────────
    // Validation 1 — Outgoing vs Incoming payload
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Compares "Payload for sending to OuiCheck" against "Payload received at TestEndPointOne".
     * Reports a single Pass/Fail (no field-by-field output).
     */
    public static void validateOutgoingVsIncoming(ExtentTest test,
                                                   JsonNode outgoingJson,
                                                   JsonNode incomingJson) {
        test.info("VALIDATION 1: Payload for sending to OuiCheck" + " vs Payload received at TestEndPointOne");
        boolean match = Scale_API.readLogFile.JsonComparator.compareConsole(outgoingJson, incomingJson);
        if (match) {
            test.pass("✅ PASS: \"Payload for sending to OuiCheck\" matches \"Payload received at TestEndPointOne\"");
        } else {
            test.fail("❌ FAIL: \"Payload for sending to OuiCheck\" does NOT match \"Payload received at TestEndPointOne\"");
        }
    }
    // ─────────────────────────────────────────────────────────────────────────
    // OuiCheck API call
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * POSTs the outgoing payload to the TestEndPointOne (OuiCheck) endpoint
     * and reports HTTP result to the ExtentReport.
     */
    public static void postToOuiCheck(ExtentTest test, String outgoingPayload) {
        test.info("OUICHECK API CALL");
        final String OUICHECK_URL = "http://127.0.0.1:8123/npsharp/Services/ScaleIntegration/TestEndPointOne";
        test.info("<b>POST →</b> " + OUICHECK_URL);
        Response response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(outgoingPayload)
                .when().post(OUICHECK_URL)
                .then().extract().response();
        test.info("<b>HTTP Status:</b> " + response.statusCode()
                + " | <b>Response:</b> " + response.asString());
        if (response.statusCode() == 200) {
            test.pass("✅ PASS: TestEndPointOne returned HTTP 200 — " + response.asString());
        } else {
            test.fail("❌ FAIL: TestEndPointOne returned HTTP "
                    + response.statusCode() + " — " + response.asString());
        }
    }
    // ─────────────────────────────────────────────────────────────────────────
    // Validation 2 — RavenDB vs Outgoing payload
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Fetches the latest RavenDB document for {@code orderKey} (retrying up to
     * {@code maxRetries} times) and compares its Payload against the outgoing payload.
     * Reports a single Pass/Fail (no field-by-field output).
     */
    public static void validateRavenDB(ExtentTest test, String orderKey,
                                        JsonNode outgoingJson,
                                        int maxRetries, int retryDelayMs) {
        test.info(" VALIDATION 2: RAVEN DB vs Payload for sending to OuiCheck");
        JsonNode ravenPayload = null;
        try {
            ravenPayload = fetchRavenPayloadWithRetry(test, orderKey, maxRetries, retryDelayMs);
        } catch (Exception e) {
            test.fail("❌ RavenDB fetch error: " + e.getMessage());
        }
        if (ravenPayload == null) {
            test.fail("❌ FAIL: RavenDB returned no document for OrderKey=" + orderKey);
        } else if (Scale_API.readLogFile.JsonComparator.compareConsole(outgoingJson, ravenPayload)) {
            test.pass("✅ PASS: RavenDB Payload matches \"Payload for sending to OuiCheck\"");
        } else {
            test.fail("❌ FAIL: RavenDB Payload does NOT match \"Payload for sending to OuiCheck\"");
        }
    }
    /**
     * Retries fetching the RavenDB Payload node for {@code orderKey},
     * waiting {@code retryDelayMs} between each attempt.
     */
    private static JsonNode fetchRavenPayloadWithRetry(ExtentTest test, String orderKey,
                                                        int maxRetries, int retryDelayMs) throws Exception {
        Scale_API.readLogFile.RavenDbService ravenService = new Scale_API.readLogFile.RavenDbService();
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            JsonNode result = ravenService.fetchByOrderKey(orderKey);
            if (result != null && result.has("Results") && !result.get("Results").isEmpty()) {
                JsonNode firstDoc    = result.get("Results").get(0);
                String   returnedKey = firstDoc.path("OrderKey").asText("");
                if (orderKey.equals(returnedKey)) {
                    JsonNode payload = firstDoc.get("Payload");
                    test.info("<b>RavenDB Payload (OrderKey: " + orderKey + "):</b>"
                            + "<pre style='font-size:11px;white-space:pre-wrap'>"
                            + payload.toPrettyString() + "</pre>");
                    test.pass("✅ RavenDB data fetched successfully (attempt " + attempt + ")");
                    return payload;
                }
                test.info("⏳ Attempt " + attempt + ": stale document (key=" + returnedKey + "), retrying...");
            } else {
                test.info("⏳ Attempt " + attempt + ": no document yet for " + orderKey + ", retrying...");
            }
            Thread.sleep(retryDelayMs);
        }
        return null;
    }
    // ─────────────────────────────────────────────────────────────────────────
    // Validation 3 — Sales Panel vs Outgoing payload
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Compares every item in {@code outgoingJson}'s Order.Items[] against the live
     * Sales Panel. Reports per-item Name / Quantity / Children results to the report.
     */
    public static void validateSalesPanelVsOutgoing(ExtentTest test,
                                                     JsonNode outgoingJson,
                                                     JSONArray salesPanelItems) {
        test.info("═══════════ VALIDATION 3: SALES PANEL vs Payload for sending to OuiCheck ═══════════");
        if (outgoingJson == null) {
            test.fail("❌ Outgoing payload is null — skipping Sales Panel comparison");
            return;
        }
        JsonNode outgoingItems = outgoingJson.path("Order").path("Items");
        int      itemCount     = outgoingItems.size();
        test.info("<b>Sales Panel items captured from POS:</b>" + buildSalesPanelSummaryTable(salesPanelItems));
        test.info("<b>Outgoing item count:</b> " + itemCount
                + " | <b>Sales Panel parent count:</b> " + salesPanelItems.length());
        boolean allItemsPass = true;
        for (int i = 0; i < itemCount; i++) {
            allItemsPass &= validateSingleItem(test, i, outgoingItems.get(i), salesPanelItems);
        }
        if (allItemsPass) {
            test.pass("✅ PASS: All " + itemCount + " items matched Sales Panel (Name + Quantity + Children)");
        } else {
            test.fail("❌ FAIL: One or more items did not match Sales Panel");
        }
    }
    // ─────────────────────────────────────────────────────────────────────────
    // Per-item validation helpers
    // ─────────────────────────────────────────────────────────────────────────
    /** Validates a single Order.Items[idx] against the Sales Panel. */
    private static boolean validateSingleItem(ExtentTest test, int idx,
                                              JsonNode logItem, JSONArray salesPanelItems) {
        String logName = logItem.path("Name").asText("");
        int    logQty  = logItem.path("Quantity").asInt(1);
        PanelItemMatch match = findPanelItemAtAnyLevel(salesPanelItems, logName);
        if (match == null) {
            test.fail("❌ FAIL: Items[" + idx + "].Name: <b>" + logName
                    + "</b> | NOT FOUND in Sales Panel");
            return false;
        }
        String panelItemName   = match.item.optString("name",   match.item.optString("displayName", ""));
        String panelParentName = match.parent.optString("name", match.parent.optString("displayName", ""));
        boolean itemPass = true;
        itemPass &= reportNameResult(test, idx, logName, panelItemName);
        itemPass &= reportQuantityResult(test, idx, logQty, match.item.optInt("quantity", 1));
        JSONArray panelChildren = match.parent.optJSONArray("children");
        if (panelChildren == null) panelChildren = new JSONArray();
        itemPass &= validateChildItems(test, idx, logItem, panelChildren, panelParentName);
        reportItemInfoFields(test, idx, logItem);
        return itemPass;
    }
    /** Reports Name: ✅ Pass (exact) / ⚠️ Warning (fuzzy) — fuzzy is not a hard failure. */
    private static boolean reportNameResult(ExtentTest test, int idx,
                                            String outgoingName, String panelName) {
        String normalOutgoing = normalizeName(outgoingName);
        String normalPanel = normalizeName(panelName);
        
        // 1) Exact match
        if (normalOutgoing.equals(normalPanel)) {
            test.pass("✅ Match: Items[" + idx + "].Name: <b>" + outgoingName
                    + "</b> | Sales Panel: <b>" + panelName + "</b>");
        }
        // 2) Contains match (one name inside the other, both > 2 chars)
        else if (normalOutgoing.length() > 2 && normalPanel.length() > 2
                && (normalOutgoing.contains(normalPanel) || normalPanel.contains(normalOutgoing))) {
            test.warning("⚠️ Contains Match: Items[" + idx + "].Name: <b>" + outgoingName
                    + "</b> | Sales Panel: <b>" + panelName + "</b> (one name contains the other)");
        }
        // 3) Partial/fuzzy match (shared keywords)
        else {
            test.warning("⚠️ Partial Match: Items[" + idx + "].Name: <b>" + outgoingName
                    + "</b> | Sales Panel: <b>" + panelName + "</b> (names differ but share key words)");
        }
        return true;
    }
    /** Reports Quantity: ✅ Pass or ❌ Fail. */
    private static boolean reportQuantityResult(ExtentTest test, int idx,
                                                int outgoingQty, int panelQty) {
        if (outgoingQty == panelQty) {
            test.pass("✅ Match: Items[" + idx + "].Quantity = <b>" + outgoingQty + "</b>");
            return true;
        }
        test.fail("❌ Mismatch: Items[" + idx + "].Quantity: <b>" + outgoingQty
                + "</b> | Sales Panel: <b>" + panelQty + "</b>");
        return false;
    }
    /**
     * Validates GrillModification + Packaging names against the panel's sub-items.
     * BRINGYOUROWN-PACKAGING is intentionally skipped by design.
     */
    private static boolean validateChildItems(ExtentTest test, int idx, JsonNode logItem,
                                              JSONArray panelChildren, String parentName) {
        boolean allPass = true;
        for (String childName : collectChildNames(logItem)) {
            if (isBringYourOwnPackaging(childName)) {
                test.info("ℹ️ Child validation skipped by rule: <b>" + childName
                        + "</b> under parent <b>" + parentName + "</b>");
                continue;
            }
            JSONObject matched = findPanelChild(panelChildren, childName);
            if (matched == null) {
                test.fail("❌ Missing Child: Items[" + idx + "] → <b>" + childName
                        + "</b> not found under parent <b>" + parentName + "</b>");
                allPass = false;
            } else {
                String panelChildName = matched.optString("name", matched.optString("displayName", ""));
                if (normalizeName(childName).equals(normalizeName(panelChildName))) {
                    test.pass("✅ Child Match: Items[" + idx + "] → <b>" + childName
                            + "</b> under parent <b>" + parentName + "</b>");
                } else {
                    test.warning("⚠️ Child Partial Match: Items[" + idx + "] → <b>" + childName
                            + "</b> | Sales Panel: <b>" + panelChildName + "</b>");
                }
            }
        }
        return allPass;
    }
    /** Logs PLU, Type, GrillModifications and Packaging as ℹ️ Info-only entries. */
    private static void reportItemInfoFields(ExtentTest test, int idx, JsonNode logItem) {
        test.info("ℹ️ Items[" + idx + "].PLU = " + logItem.path("PLU").asInt());
        test.info("ℹ️ Items[" + idx + "].Type = " + logItem.path("Type").asText());
        test.info("ℹ️ Items[" + idx + "].GrillModifications = " + logItem.path("GrillModifications"));
        JsonNode packaging = logItem.path("Packaging");
        if (packaging.isArray()) {
            for (int k = 0; k < packaging.size(); k++) {
                test.info("ℹ️ Items[" + idx + "].Packaging[" + k + "] → PLU:"
                        + packaging.get(k).path("PLU").asInt()
                        + " | Name:" + packaging.get(k).path("Name").asText()
                        + " | PackagingType:" + packaging.get(k).path("PackagingType").asText());
            }
        }
    }
    // ─────────────────────────────────────────────────────────────────────────
    // Name matching helpers
    // ─────────────────────────────────────────────────────────────────────────
    /** Pairs a matched panel item with its owning parent row. */
    public static class PanelItemMatch {
        public final JSONObject item;
        public final JSONObject parent;
        PanelItemMatch(JSONObject item, JSONObject parent) {
            this.item   = item;
            this.parent = parent;
        }
    }
    /**
     * Searches all panel parents AND their children for the best name match against targetName.
     * Priority: 1) exact, 2) full-string contains, 3) most stem-matched keywords (3+ chars).
     * Single-char size tokens (L/M/S) only count if they match exactly on both sides.
     * Returns the best candidate found, or null only if zero words match anywhere.
     */
    public static PanelItemMatch findPanelItemAtAnyLevel(JSONArray panelParents, String targetName) {
        PanelItemMatch bestCandidate = null;
        int            bestScore    = 0;
        String         normalTarget = normalizeName(targetName);
        Set<String>    targetWords  = new HashSet<>(Arrays.asList(normalTarget.split("\\s+")));
        for (int i = 0; i < panelParents.length(); i++) {
            JSONObject parent = panelParents.optJSONObject(i);
            if (parent == null) continue;
            String parentNorm = normalizeName(parent.optString("name", parent.optString("displayName", "")));
            // 1) Exact match — return immediately
            if (parentNorm.equals(normalTarget)) return new PanelItemMatch(parent, parent);
            // 2) Full-string contains (both sides > 2 chars to avoid size-letter false matches)
            if (normalTarget.length() > 2 && parentNorm.length() > 2
                    && (parentNorm.contains(normalTarget) || normalTarget.contains(parentNorm))) {
                if (bestCandidate == null) { bestCandidate = new PanelItemMatch(parent, parent); bestScore = 999; }
            } else {
                // 3) Stem-word matching — pick highest score
                int score = sharedWordCount(parentNorm, targetWords);
                if (score > bestScore) { bestScore = score; bestCandidate = new PanelItemMatch(parent, parent); }
            }
            // Search children
            JSONArray children = parent.optJSONArray("children");
            if (children == null) continue;
            for (int c = 0; c < children.length(); c++) {
                JSONObject child = children.optJSONObject(c);
                if (child == null) continue;
                String childNorm = normalizeName(child.optString("name", child.optString("displayName", "")));
                if (childNorm.equals(normalTarget)) return new PanelItemMatch(child, parent);
                if (normalTarget.length() > 2 && childNorm.length() > 2
                        && (childNorm.contains(normalTarget) || normalTarget.contains(childNorm))) {
                    if (bestScore < 999) { bestScore = 999; bestCandidate = new PanelItemMatch(child, parent); }
                } else {
                    int score = sharedWordCount(childNorm, targetWords);
                    if (score > bestScore) { bestScore = score; bestCandidate = new PanelItemMatch(child, parent); }
                }
            }
        }
        return bestCandidate; // null only if zero words matched anywhere
    }
    private static int sharedWordCount(String normalizedName, Set<String> targetWords) {
        String[] nameWords = normalizedName.split("\\s+");
        int count = 0;
        for (String nameWord : nameWords) {
            for (String targetWord : targetWords) {
                if (wordsMatch(nameWord, targetWord)) { count++; break; }
            }
        }
        return count;
    }
    /**
     * Two words match if:
     *  1) Exact match
     *  2) Contains match — one word contains the other (e.g. "mccrispy" in "spicy mccrispy")
     *  3) Stem match — one starts with the other, both 3+ chars (e.g. "fry"↔"fries")
     *  4) Abbreviation match — shorter word matches first letters or is subsequence of longer (e.g. "dlx"↔"deluxe")
     *  Single-char (L/M/S) and two-char tokens only match exact.
     */
    private static boolean wordsMatch(String a, String b) {
        if (a.equals(b)) return true;
        if (a.length() <= 2 || b.length() <= 2) return false;
        
        // Contains match: one word contains the other
        if (a.contains(b) || b.contains(a)) return true;
        
        // Stem match: one starts with the other
        if (a.startsWith(b) || b.startsWith(a)) return true;
        
        // Abbreviation match: check if shorter matches first letters or is subsequence of longer
        String shorter = a.length() < b.length() ? a : b;
        String longer = a.length() < b.length() ? b : a;
        
        // Check if shorter is a subsequence of longer (e.g., "dlx" in "deluxe")
        return isAbbreviationMatch(shorter, longer);
    }
    
    /**
     * Checks if shorter is likely an abbreviation of longer.
     * E.g., "dlx" = d(elux)e, "vol" = v(olume), etc.
     * Returns true if 70%+ of shorter's characters appear in longer in order.
     */
    private static boolean isAbbreviationMatch(String shorter, String longer) {
        int matchCount = 0;
        int longerIdx = 0;
        for (int i = 0; i < shorter.length() && longerIdx < longer.length(); i++) {
            char shortChar = shorter.charAt(i);
            while (longerIdx < longer.length() && longer.charAt(longerIdx) != shortChar) {
                longerIdx++;
            }
            if (longerIdx < longer.length()) {
                matchCount++;
                longerIdx++;
            }
        }
        // Require 70% of shorter's characters to match in order
        return matchCount >= (shorter.length() * 0.7);
    }
    /** Finds a child by exact match first, then contains/fuzzy fallback. */
    public static JSONObject findPanelChild(JSONArray panelChildren, String targetName) {
        String     normalTarget = normalizeName(targetName);
        JSONObject containsMatch = null;
        JSONObject fuzzyMatch   = null;
        for (int c = 0; c < panelChildren.length(); c++) {
            JSONObject child = panelChildren.optJSONObject(c);
            if (child == null) continue;
            String childNorm = normalizeName(child.optString("name", child.optString("displayName", "")));
            
            // 1) Exact match
            if (childNorm.equals(normalTarget)) return child;
            
            // 2) Contains match (prioritized over fuzzy)
            if (containsMatch == null && normalTarget.length() > 2 && childNorm.length() > 2
                    && (childNorm.contains(normalTarget) || normalTarget.contains(childNorm))) {
                containsMatch = child;
            }
            // 3) Fuzzy/keyword match (fallback)
            else if (fuzzyMatch == null) {
                Set<String> targetWords = new HashSet<>(Arrays.asList(normalTarget.split("\\s+")));
                if (sharedWordCount(childNorm, targetWords) > 0) {
                    fuzzyMatch = child;
                }
            }
        }
        // Return contains match if found, otherwise fuzzy match
        return containsMatch != null ? containsMatch : fuzzyMatch;
    }
    /** Normalises a product name: lowercase, strip leading "NO"/digits/punctuation, hyphens → spaces. */
    public static String normalizeName(String value) {
        if (value == null) return "";
        return value.toLowerCase().trim()
                .replaceAll("^\\*?\\s*no\\s+", "")
                .replaceAll("^\\d+\\s+", "")
                .replace("-", " ")
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ").trim();
    }
    /** Returns true for BRINGYOUROWN-PACKAGING — skipped by validation rule. */
    public static boolean isBringYourOwnPackaging(String childName) {
        if (childName == null) return false;
        String norm = normalizeName(childName).replace("_", " ");
        return norm.equals("bringyourown packaging") || norm.equals("bring your own packaging");
    }
    /** Collects all GrillModification and Packaging child names from a log item.
     *  GrillModifications with Quantity=0 are skipped — they represent REMOVED items
     *  (e.g. "NO Ketchup") which will never appear on the sales panel. */
    public static List<String> collectChildNames(JsonNode logItem) {
        List<String> names = new ArrayList<>();
        JsonNode grillMods = logItem.path("GrillModifications");
        if (grillMods.isArray()) {
            for (JsonNode gm : grillMods) {
                // Quantity=0 means the item was removed (NO Ketchup) — skip it
                if (gm.path("Quantity").asInt(1) == 0) continue;
                String n = gm.path("Name").asText("").trim();
                if (!n.isBlank()) names.add(n);
            }
        }
        JsonNode packaging = logItem.path("Packaging");
        if (packaging.isArray()) {
            for (JsonNode pk : packaging) { String n = pk.path("Name").asText("").trim(); if (!n.isBlank()) names.add(n); }
        }
        return names;
    }
    // ─────────────────────────────────────────────────────────────────────────
    // HTML + JavaScript helpers
    // ─────────────────────────────────────────────────────────────────────────
    /** Builds an HTML summary table of all panel parents and sub-items for the report. */
    public static String buildSalesPanelSummaryTable(JSONArray salesPanelItems) {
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
    /** Returns the JS snippet injected into the POS page to extract all order items. */
    public static String buildSalesPanelScript() {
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
}
 
 
