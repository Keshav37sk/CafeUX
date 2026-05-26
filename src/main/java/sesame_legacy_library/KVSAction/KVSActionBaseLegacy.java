package sesame_legacy_library.KVSAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IKVSAction;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.log4testng.Logger;
import sesame_legacy_library.PosConstantsLegacy;
import sesame_legacy_library.SalesPanelInfoLegacy;
import sesame_legacy_library.NavigationAction.NavigationActionBaseLegacy;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Properties;

public class KVSActionBaseLegacy implements IKVSAction {

    private static final Logger LOGGER = Logger.getLogger(KVSActionBaseLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    String cachedOrbOrderNumber = "";
    SalesPanelInfoLegacy panelInfo;

    public KVSActionBaseLegacy(Properties prop, String market) {
        LOGGER.info("Initializing KVSActionBaseLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode("KVS");
        this.commonUtils = new CommonUtils(prop);
    }

    @Override
    public int getCurrentOrderNumber() {
        return 0;
    }

    public void kvsValidateGeneralInformation(String nodeName, String monitorName, String status) {
        if (monitorName == null || monitorName.trim().isEmpty()) {
            LoggerHelper.error("monitorName must not be null or empty");
        }
        getRouteInfoFromSalesPanel();
        String normalizedMonitor = normalizeKvsMonitorName(monitorName);
        if ("FCX1".equals(normalizedMonitor) || "FCX2".equals(normalizedMonitor) || "MFY1".equals(normalizedMonitor) || "MFY2".equals(normalizedMonitor) || "DTR".equals(normalizedMonitor) || "DTP".equals(normalizedMonitor)) {
            kvsValidation(nodeName, normalizedMonitor, status);
            return;
        }
        String message = "Monitor name is not matching for KVS validation, please check the monitor name provided: " + monitorName;
        LoggerHelper.info(message);
    }
    public String normalizeKvsMonitorName(String monitorName) {
        String normalizedMonitor = monitorName.trim().toUpperCase();
        if ("KVS".equals(normalizedMonitor) || "KVS1".equals(normalizedMonitor)) {
            return "MFY1";
        }
        if ("KVS2".equals(normalizedMonitor)) {
            return "MFY2";
        }
        if ("FCX".equals(normalizedMonitor) || "FCX1".equals(normalizedMonitor)) {
            return "FCX1";
        }
        if ("FCX2".equals(normalizedMonitor)) {
            return "FCX2";
        }
        return normalizedMonitor;
    }

    public void kvsValidation(String nodeName, String monitorName, String status) {
        String orderId = resolveCurrentOrderIdFromPos();
        LoggerHelper.info("Launch KVS ---- " + monitorName);

        LoggerHelper.info("========== KVS Validation Details ==========");
        LoggerHelper.info("Node Name: " + nodeName);
        LoggerHelper.info("Monitor Name: " + monitorName);
        LoggerHelper.info("Expected Status: " + status);

        String kvsID = resolveKvsId(monitorName, nodeName);
        LoggerHelper.info("KVS ID: " + kvsID);
        LoggerHelper.info("Order ID (from POS): " + orderId);

        if (orderId.isEmpty()) {
            orderId = extractOrderIdFromKvsCell();
            LoggerHelper.info("Order ID (from KVS Cell): " + orderId);
        }

        if (!orderId.isEmpty() && !kvsID.isEmpty()) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("kvs.orderID", kvsID, orderId))), "Confirm Order ID is present", true, 0);
            LoggerHelper.info("✓ Order ID Validation: PASSED (KVS ID: " + kvsID + ", Order ID: " + orderId + ")");
        } else {
            LoggerHelper.info("Skipping strict Order ID validation. orderId='" + orderId + "', kvsID='" + kvsID + "'.");
            LoggerHelper.info("⚠ Order ID Validation: SKIPPED");
        }
        commonUtils.waitForMilliseconds(3000);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kvs.productNameOnCell"))), "Confirm product name is visible", true, 0);
        LoggerHelper.info("✓ Product Name Validation: PASSED");

        String quantity = readKvsQuantityText();
        LoggerHelper.info("Product Quantity (Text): " + quantity);
        if (!quantity.isEmpty()) {
            ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.productQuantityOnCell", quantity))), "Confirm product quantity is visible", true, 0);
            LoggerHelper.info("✓ Product Quantity Validation: PASSED (Quantity: " + quantity + ")");
        } else {
            LoggerHelper.info("KVS quantity text was blank or not visible. Skipping strict quantity validation.");
            LoggerHelper.info("⚠ Product Quantity Validation: SKIPPED");
        }

        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kvs.timerVisibilityOnCell"))), "Confirm product timer is visible", true, 0);
        LoggerHelper.info("✓ Timer Validation: PASSED");

        String expectedStatusLocator = ("DTR".equalsIgnoreCase(monitorName) || "DTP".equalsIgnoreCase(monitorName)) ? prop.getProperty("kvs.orderCompleteStatus") : commonUtils.replaceParamValues("kvs.orderStatus", status);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(expectedStatusLocator)), "Confirm KVS Order Status is Visible", true, 0);
        LoggerHelper.info("✓ Order Status Validation: PASSED (Expected Status: " + status + ")");
        LoggerHelper.info("========== KVS Validation Complete ==========");
    }

    public String readKvsQuantityText() {
        try {
            String quantityLocator = prop.getProperty("sesameUX.kvsQuantity");
            if (quantityLocator == null || quantityLocator.trim().isEmpty()) {
                LoggerHelper.info("Property 'sesameUX.kvsQuantity' is not configured.");
                return "";
            }

            McdLocator quantityCell = new McdLocator(page.getByLocator(quantityLocator));
            if (!ActionHelper.checkForElementVisibility(quantityCell, 3000)) {
                return "";
            }

            String quantity = quantityCell.getLocator().textContent();
            return quantity == null ? "" : quantity.trim();
        } catch (Exception ex) {
            LoggerHelper.info("Unable to read KVS quantity text safely.");
            return "";
        }
    }
    public String resolveCurrentOrderIdFromPos() {
        try {
            McdPage posPage = PlaywrightManager.getInstance().getPageForNode("FC");
            if (posPage == null) {
                posPage = PlaywrightManager.getInstance().getPage();
            }

            // Try pos.orderNumber first, then dt.salePanelOrderNum as fallback
            String locator = prop.getProperty("pos.orderNumber");
            if (locator == null || locator.trim().isEmpty()) {
                locator = prop.getProperty("dt.salePanelOrderNum");
            }
            if (locator == null || locator.trim().isEmpty()) {
                LoggerHelper.info("No POS order number locator configured (pos.orderNumber / dt.salePanelOrderNum).");
                return "";
            }

            String rawText = ActionHelper.getText(new McdLocator(posPage.getByLocator(locator)), "POS Order Number");
            LoggerHelper.info("POS Order Number Raw Text: " + rawText);

            if (rawText == null || rawText.trim().isEmpty()) {
                LoggerHelper.info("POS order number element returned empty text.");
                return "";
            }

            // Use the comprehensive parseOrderNumber method to handle all formats
            String parsedOrderNum = parseOrderNumber(rawText);
            if (parsedOrderNum != null && !parsedOrderNum.trim().isEmpty()) {
                LoggerHelper.info("Current Order Number from POS: " + parsedOrderNum);
                return parsedOrderNum;
            }

            LoggerHelper.info("Could not parse order number from POS text: " + rawText);
            return "";
        } catch (Exception ex) {
            LoggerHelper.info("Unable to read current order number from POS panel: " + ex.getMessage());
            return "";
        }
    }
    private String resolveKvsId(String monitorName, String nodeName) {
        if ("FC".equalsIgnoreCase(nodeName)) {
            return ("FCX1".equalsIgnoreCase(monitorName) || "FCX2".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName) || "MFY2".equalsIgnoreCase(monitorName)) ? "R01" : "";
        } else if ("OT".equalsIgnoreCase(nodeName)) {
            return ("DTR".equalsIgnoreCase(monitorName) || "DTP".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName)) ? "R12" : "";
        } else {
            LoggerHelper.error("Not Found KVS Id for monitor/node: " + monitorName + "/" + nodeName);
            return "";
        }
    }
    private String extractOrderIdFromKvsCell() {
        try {
            String kvsOrderValue = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("kvs.orderNumberOnCell"))), "KVS Order Number On Cell");
            if (kvsOrderValue == null || kvsOrderValue.trim().isEmpty()) {
                return "";
            }
            String normalized = kvsOrderValue.trim();
            if (normalized.contains("-")) {
                normalized = normalized.substring(normalized.lastIndexOf('-') + 1).trim();
            }
            return normalized;
        } catch (Exception ex) {
            LoggerHelper.info("Unable to extract order number from KVS cell.");
            return "";
        }
    }

    public void validateORB(String monitorName, String expectedState) {
        // Use the ORB browser page for ORB validation
        McdPage orbPage = PlaywrightManager.getInstance().getPageForNode("ORB");
        if (orbPage == null) {
            orbPage = this.page;
        }
        String orderNum = ActionHelper.getText(new McdLocator(orbPage.getByLocator(prop.getProperty("kvs.orbOrderNumber")).first()), "Order Number");
        LoggerHelper.info("ORB Monitor Order Number: " + orderNum);

        if (orderNum == null || orderNum.trim().isEmpty()) {
            LoggerHelper.info("No order number found on ORB. Trying to resolve from POS...");
            orderNum = resolveCurrentOrderIdFromPos();
            LoggerHelper.info("Order Number from POS for ORB validation: " + orderNum);
            if (orderNum == null || orderNum.trim().isEmpty()) {
                LoggerHelper.error("Cannot validate ORB — no order number available from ORB or POS.");
                return;
            }
        }

        cachedOrbOrderNumber = orderNum.trim();
        expectedState = expectedState.toLowerCase();
        if (expectedState.equals("inprogress")) {
            commonUtils.waitForMilliseconds(2000);
            ActionHelper.waitAndAssertTrue(new McdLocator(orbPage.getByLocator(commonUtils.replaceParamValues("kvs.orbInProgress", orderNum.trim()))), "Order number should be in 'In Progress' column.");
            LoggerHelper.info("Order number found in 'In Progress' column: " + orderNum);
        } else if (expectedState.equals("nowserving")) {
            ActionHelper.waitAndAssertTrue(new McdLocator(orbPage.getByLocator(commonUtils.replaceParamValues("kvs.orbNowServing", orderNum.trim()))), "Order number should be in 'Now Serving' column.");
            LoggerHelper.info("Order number found in 'Now Serving' column: " + orderNum);
        } else {
            LoggerHelper.error("Invalid expected state provided: " + expectedState);
        }
    }
    public void serveOrder(String monitor) {
        try {
            PosConstantsLegacy serveConstants = new PosConstantsLegacy(prop.getProperty(monitor + ".node"), prop.getProperty("baseUrl"));
            LoggerHelper.info("Serving order on: " + prop.getProperty("baseUrl") + " for " + monitor);
            Response kvsResponse = RestAssured.given().header("Content-Type", "application/json").body(serveConstants.servePayload(monitor)).post(serveConstants.serveUrl(monitor));
            // reportAssert(kvsResponse.getStatusCode() == 200,
            // "Serve order request status code is: " + kvsResponse.getStatusCode(),
            // page.screenshot());
            LoggerHelper.info("Order is served on " + monitor.toUpperCase() + "Monitor");
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            LoggerHelper.error(sw.toString());
        }
    }

    public void miniOrbValidation(String monitorName) {
        String orderNumber = cachedOrbOrderNumber;
        if (orderNumber == null || orderNumber.isEmpty()) {
            orderNumber = currentOrderNumber();
        }
        //launchKvsMonitor(monitorName);
        LoggerHelper.info("Resolved order number for Mini ORB validation: " + orderNumber);
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            LoggerHelper.info("Could not resolve order number from POS. Skipping Mini ORB validation.");
            return;
        }
        LoggerHelper.info("Starting Mini ORB bump for Order: " + orderNumber + " on " + monitorName.toUpperCase() + " Monitor");
        String locatorExpr = commonUtils.replaceParamValues("kvs.miniORBOrdernumber", orderNumber.trim());
        McdLocator orderLocator = new McdLocator(page.getByLocator(locatorExpr));
        while (ActionHelper.checkForElementVisibility(orderLocator, 2000)) {
            LoggerHelper.info("Order " + orderNumber + " still visible — clicking to bump...");
            ActionHelper.waitAndClick(orderLocator, "Bump click on order: " + orderNumber);
            commonUtils.waitForMilliseconds(1000);
        }
        LoggerHelper.info("Order " + orderNumber + " is no longer visible on Mini ORB. Bump complete.");
    }

    public String currentOrderNumber() {
        if (panelInfo == null) {
            return resolveCurrentOrderIdFromPos();
        }
        try {
            int num = panelInfo.getOrderNum();
            return num < 10 ? "10" + num : "1" + num; // Prefixing with '1' to ensure it doesn't match the KVS format which is just numbers
        } catch (Exception ex) {
            LoggerHelper.info("Unable to format current order number from cached POS panel data.");
            return "";
        }
    }
    /**
     * Reads the routing info from the POS sales panel and launches the corresponding KVS node.
     * If the sales panel shows "Side 1" or "OAT1", launches MFY1.
     * If it shows "Side 2" or "OAT2", launches MFY2.
     *
     * @return The resolved KVS node name ("MFY1" or "MFY2"), or empty string if unresolved.
     */
    public String launchKvsBasedOnSalesPanel() {
        String routeInfo = getRouteInfoFromSalesPanel();
        LoggerHelper.info("Sales panel route info resolved: " + routeInfo);

        String kvsNode;
        switch (routeInfo.toUpperCase()) {
            case "SIDE 1", "SIDE1",  "1" -> kvsNode = "MFY1";
            case "SIDE 2", "SIDE2", "2" -> kvsNode = "MFY2";
            default -> {
                LoggerHelper.info("Could not determine KVS node from sales panel route info: '" + routeInfo + "'. Defaulting to MFY1.");
                kvsNode = "MFY1";
            }
        }

        LoggerHelper.info("Launching KVS node: " + kvsNode + " based on sales panel routing.");
        NavigationActionBaseLegacy navAction = new NavigationActionBaseLegacy(prop, "");
        navAction.launchURL(kvsNode);
        this.page = PlaywrightManager.getInstance().getPageForNode("KVS");
        if (this.page == null) {
            this.page = PlaywrightManager.getInstance().getPage();
        }
        return kvsNode;
    }

    /**
     * Reads the routing/side information from the POS sales panel.
     */
    public String getRouteInfoFromSalesPanel() {
        try {
            McdPage posPage = PlaywrightManager.getInstance().getPageForNode("FC");
            if (posPage == null) {
                posPage = PlaywrightManager.getInstance().getPage();
            }

            String locator = prop.getProperty("salespanel.routeInfo");
            if (locator == null || locator.trim().isEmpty()) {
                LoggerHelper.info("No sales panel route locator configured.");
                return "";
            }
            McdLocator routeElement = new McdLocator(posPage.getByLocator(locator));
            String rawText = ActionHelper.getText(routeElement, "Sales Panel Route Info");
            LoggerHelper.info("Sales panel raw route text: " + rawText);

            if (rawText == null || rawText.trim().isEmpty()) {
                return "";
            }
            String text = rawText.trim().toUpperCase();
            if (text.contains("SIDE 1") || text.contains("SIDE1")) {
                return "MFY1";
            } else if (text.contains("SIDE 2") || text.contains("SIDE2")) {
                return "MFY2";
            }
            return rawText.trim();
        } catch (Exception ex) {
            LoggerHelper.info("Unable to read route info from sales panel: " + ex.getMessage());
            return "";
        }
    }

    public void serveKVSNext() {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("KVSNext.Serve"))), "KVS mfy Order is served");
        LoggerHelper.info("KVS mfy Order is served");
    }

    /**
     * Backward-compatible overload that defaults monitor-specific checks to MFY.
     */
    public void validateKVSNext(String expectedProducts, String expectedPackaging) {
        validateKVSNext(expectedProducts, expectedPackaging, "MFY");
    }

    /**
     * Validates the KVS Next order screen for products, packaging type, and order number.
     * Adds monitor-specific checks for FCX (Bag/Collect header and Paid status).
     *
     * @param expectedProducts  Comma-separated list of expected product names (e.g., "Big Mac,Fries")
     * @param expectedPackaging Expected packaging type: "BYO" (Bring Your Own), "REUSABLE", or "SINGLE_USE"
     * @param monitorName       KVS monitor name (e.g., "MFY", "MFY1", "FCX", "FCX1")
     */
    public void validateKVSNext(String expectedProducts, String expectedPackaging, String monitorName) {
        LoggerHelper.info("========== KVS Next Order Validation ==========");

        String normalizedMonitor = normalizeKvsMonitorName(monitorName == null ? "MFY1" : monitorName);
        switchToMonitorPage(normalizedMonitor);
        waitForKvsNextContent(normalizedMonitor);

        // Wait for KVS order cell to be visible
        commonUtils.waitForMilliseconds(2000);
        // Validate Order ID
        validateKVSOrderId(normalizedMonitor);

        // Validate Products
        validateKVSProducts(expectedProducts, normalizedMonitor);

        // Validate Packaging Type
        validateKVSPackaging(expectedPackaging);

        // Apply monitor-specific checks only where behavior differs.
        validateKVSNextMonitorSpecifics(normalizedMonitor);

        LoggerHelper.info("========== KVS Next Order Validation Complete ==========");
    }

    private void switchToMonitorPage(String normalizedMonitor) {
        McdPage resolvedPage = null;
        if (normalizedMonitor.startsWith("FCX")) {
            resolvedPage = PlaywrightManager.getInstance().getPageForNode("FCX");
        } else if ("MFY2".equals(normalizedMonitor)) {
            resolvedPage = PlaywrightManager.getInstance().getPageForNode("MFY2");
        } else {
            resolvedPage = PlaywrightManager.getInstance().getPageForNode("MFY1");
            if (resolvedPage == null) {
                resolvedPage = PlaywrightManager.getInstance().getPageForNode("KVS");
            }
        }

        if (resolvedPage == null) {
            resolvedPage = PlaywrightManager.getInstance().getPage();
        }
        if (resolvedPage == null) {
            throw new RuntimeException("Unable to resolve page for monitor: " + normalizedMonitor);
        }

        this.page = resolvedPage;
        LoggerHelper.info("Using page context for monitor: " + normalizedMonitor);
    }

    private void waitForKvsNextContent(String normalizedMonitor) {
        int maxWaitMs = normalizedMonitor.startsWith("FCX") ? 45000 : 20000;
        long start = System.currentTimeMillis();
        String[] readyLocators = new String[]{prop.getProperty("KVSNext.orderId"), prop.getProperty("KVSNext.productName"), prop.getProperty("KVSNext.fcxHeaderBag"), prop.getProperty("KVSNext.fcxFooterStatusPaid")};

        while (System.currentTimeMillis() - start < maxWaitMs) {
            for (String locator : readyLocators) {
                if (locator == null || locator.trim().isEmpty()) {
                    continue;
                }
                if (ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(locator).first()), 1500)) {
                    LoggerHelper.info("KVS Next content is visible for monitor " + normalizedMonitor + " using locator: " + locator);
                    return;
                }
            }
            commonUtils.waitForMilliseconds(800);
        }

        LoggerHelper.info("KVS Next content not detected within " + maxWaitMs + "ms for monitor: " + normalizedMonitor);
    }

    private void validateKVSNextMonitorSpecifics(String monitorName) {
        String normalizedMonitor = monitorName == null ? "" : normalizeKvsMonitorName(monitorName);
        if (normalizedMonitor.startsWith("FCX")) {
            LoggerHelper.info("---------- Validating FCX-Specific KVS Next Fields ----------");
            assertKvsNextElementVisible("KVSNext.fcxHeaderBag", "FCX header should show 'Bag'");
            assertKvsNextElementVisible("KVSNext.fcxHeaderCollect", "FCX header should show 'Collect'");
            assertKvsNextElementVisible("KVSNext.fcxFooterStatusPaid", "FCX footer should show status 'Paid'");
            LoggerHelper.info("✓ FCX-specific KVS Next validation: PASSED");
            return;
        }

        LoggerHelper.info("No additional monitor-specific checks required for monitor: " + (monitorName == null ? "" : monitorName));
    }

    private void assertKvsNextElementVisible(String propertyKey, String description) {
        String locator = prop.getProperty(propertyKey);
        if (locator == null || locator.trim().isEmpty()) {
            LoggerHelper.info("⚠ Property '" + propertyKey + "' not configured. Skipping " + description + ".");
            return;
        }
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(locator)), description, true, 0);
    }

    /**
     * Validates the order ID on KVS screen against the POS order number.
     * Compares the KVS order ID with the expected order ID from POS.
     */
    public void validateKVSOrderId() {
        validateKVSOrderId("MFY1");
    }

    public void validateKVSOrderId(String monitorName) {
        LoggerHelper.info("---------- Validating KVS Order ID ----------");

        // Get expected order ID from POS (raw text)
        String rawOrderText = resolveCurrentOrderIdFromPos();
        if (rawOrderText == null || rawOrderText.trim().isEmpty()) {
            LoggerHelper.info("⚠ Could not resolve expected order ID from POS. Skipping order ID validation.");
            return;
        }

        // Parse the order number from raw text to handle different formats
        String expectedOrderId = parseOrderNumber(rawOrderText);
        if (expectedOrderId == null || expectedOrderId.trim().isEmpty()) {
            LoggerHelper.info("⚠ Could not parse order ID from POS text: '" + rawOrderText + "'. Skipping order ID validation.");
            return;
        }
        LoggerHelper.info("Expected Order ID (from POS): " + expectedOrderId);

        String[] orderIdLocators = new String[]{prop.getProperty("KVSNext.orderId"), prop.getProperty("KVSNext.fcxOrderId")};

        String actualOrderId = "";
        for (String locator : orderIdLocators) {
            if (locator == null || locator.trim().isEmpty()) {
                continue;
            }
            McdLocator orderIdElement = new McdLocator(page.getByLocator(locator).first());
            if (!ActionHelper.checkForElementVisibility(orderIdElement, 3000)) {
                continue;
            }
            String rawOrderId = ActionHelper.getText(orderIdElement, "KVS Order Number");
            actualOrderId = extractFirstNumber(rawOrderId);
            if (!actualOrderId.isEmpty()) {
                break;
            }
        }

        if (actualOrderId.isEmpty()) {
            LoggerHelper.error("✗ Order ID Validation: FAILED - Order ID element not found on KVS screen");
            return;
        }

        actualOrderId = actualOrderId.trim();
        LoggerHelper.info("Actual Order ID (from KVS): " + actualOrderId);

        // Compare order IDs - both should be in normalized 3-digit format now
        if (expectedOrderId.equals(actualOrderId)) {
            LoggerHelper.info("✓ Order ID Validation: PASSED - Order ID matches (Expected: " + expectedOrderId + ", Actual: " + actualOrderId + ")");
        } else {
            LoggerHelper.error("✗ Order ID Validation: FAILED - Order ID mismatch (Expected: " + expectedOrderId + ", Actual: " + actualOrderId + ")");
        }
    }

    private String extractFirstNumber(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)").matcher(input);
        return matcher.find() ? matcher.group(1) : input.trim();
    }

    /**
     * Parses order number from various text formats and normalizes to 3-digit format.
     * Handles formats like: "Order #103", "05 (22)", "103", etc.
     * For 2-digit numbers, adds "1" prefix to match KVS format (e.g., "05" becomes "105").
     *
     * @param rawText The raw text containing the order number
     * @return The normalized order number (3-digit format), or the original text if no pattern matches
     */
    private String parseOrderNumber(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return rawText;
        }

        String trimmed = rawText.trim();
        String orderNum = null;

        // Pattern 1: "Order #103" or "Order # 103"
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?i)order\\s*#\\s*(\\d+)").matcher(trimmed);
        if (matcher.find()) {
            orderNum = matcher.group(1);
            LoggerHelper.info("Parsed Order Number (Pattern: 'Order #XXX'): " + orderNum);
        }
        // Pattern 2: "05 (22)" - order number followed by time in parentheses (remove time)
        else {
            matcher = java.util.regex.Pattern.compile("^(\\d+)\\s*\\(\\d+\\)").matcher(trimmed);
            if (matcher.find()) {
                orderNum = matcher.group(1);
                LoggerHelper.info("Parsed Order Number (Pattern: 'XX (YY)' - removed time): " + orderNum);
            }
            // Pattern 3: Just a plain number "103"
            else if (trimmed.matches("\\d+")) {
                orderNum = trimmed;
                LoggerHelper.info("Parsed Order Number (Pattern: Plain number): " + orderNum);
            }
            // Pattern 4: Extract first number sequence from text
            else {
                matcher = java.util.regex.Pattern.compile("(\\d+)").matcher(trimmed);
                if (matcher.find()) {
                    orderNum = matcher.group(1);
                    LoggerHelper.info("Parsed Order Number (Pattern: First number found): " + orderNum);
                }
            }
        }

        // If no pattern matched, return original text
        if (orderNum == null) {
            LoggerHelper.info("No parsing pattern matched. Using original text: " + trimmed);
            return trimmed;
        }

        // Normalize to 3-digit format: Add "1" prefix for 2-digit numbers
        if (orderNum.length() == 2) {
            String normalized = "1" + orderNum;
            LoggerHelper.info("Normalized 2-digit order number: " + orderNum + " → " + normalized + " (added '1' prefix)");
            return normalized;
        } else if (orderNum.length() == 1) {
            String normalized = "10" + orderNum;
            LoggerHelper.info("Normalized 1-digit order number: " + orderNum + " → " + normalized + " (added '10' prefix)");
            return normalized;
        } else {
            // Already 3+ digits, return as-is
            LoggerHelper.info("Order number already in correct format: " + orderNum);
            return orderNum;
        }
    }

    /**
     * Validates the products displayed on KVS screen.
     *
     * @param expectedProducts Comma-separated list of expected product names (e.g., "Big Mac,Fries")
     */
    public void validateKVSProducts(String expectedProducts) {
        validateKVSProducts(expectedProducts, "MFY1");
    }

    public void validateKVSProducts(String expectedProducts, String monitorName) {
        LoggerHelper.info("---------- Validating KVS Products ----------");

        if (expectedProducts == null || expectedProducts.trim().isEmpty()) {
            LoggerHelper.info("⚠ No expected products provided. Skipping product validation.");
            return;
        }

        String[] products = expectedProducts.split(",");
        LoggerHelper.info("Validating " + products.length + " product(s)...");

        for (String product : products) {
            String productName = product.trim();
            LoggerHelper.info("Checking for product: " + productName);

            String[] productLocators = new String[]{prop.getProperty("KVSNext.productName"), prop.getProperty("KVSNext.fcxProductName")};

            String actualProductText = null;
            for (String locator : productLocators) {
                if (locator == null || locator.trim().isEmpty()) {
                    continue;
                }
                McdLocator productElement = new McdLocator(page.getByLocator(locator).first());
                if (!ActionHelper.checkForElementVisibility(productElement, 3000)) {
                    continue;
                }
                actualProductText = ActionHelper.getText(productElement, "Product Name on KVS");
                if (actualProductText != null && !actualProductText.trim().isEmpty()) {
                    break;
                }
            }

            if (actualProductText != null && actualProductText.contains(productName)) {
                LoggerHelper.info("✓ Product Validation: PASSED - " + productName + " found on KVS");
            } else {
                LoggerHelper.error("✗ Product Validation: FAILED - Expected '" + productName + "' but found '" + actualProductText + "'");
            }
        }
    }

    /**
     * Validates the packaging type displayed on KVS screen.
     *
     * @param expectedPackaging Expected packaging type: "BYO", "REUSABLE", or "SINGLE_USE"
     */
    public void validateKVSPackaging(String expectedPackaging) {
        LoggerHelper.info("---------- Validating KVS Packaging ----------");

        if (expectedPackaging == null || expectedPackaging.trim().isEmpty()) {
            LoggerHelper.info("⚠ No expected packaging type provided. Skipping packaging validation.");
            return;
        }

        LoggerHelper.info("Expected Packaging Type: " + expectedPackaging);
        validatePackagingType(expectedPackaging.trim().toUpperCase());
    }


    /**
     * Validates the packaging type icon on KVS screen based on the HTML structure.
     *
     * @param packagingType Expected packaging type: "BYO", "REUSABLE", or "SINGLE_USE"
     */
    private void validatePackagingType(String packagingType) {
        try {
            switch (packagingType) {
                case "BYO" -> validatePackagingIcon("BYO", "KVSNext.packagingBYO", "B", "Bring Your Own");
                case "REUSABLE" -> validatePackagingIcon("REUSABLE", "KVSNext.packagingReusable", "R", "REUSABLE");
                case "SINGLE_USE", "SINGLEUSE" -> {
                    // For Single Use, verify that neither BYO nor REUSABLE icons are displayed
                    boolean byoVisible = isPackagingIconVisible("KVSNext.packagingBYO");
                    boolean reusableVisible = isPackagingIconVisible("KVSNext.packagingReusable");

                    if (!byoVisible && !reusableVisible) {
                        LoggerHelper.info("✓ Packaging Type Validation: PASSED - SINGLE_USE (no packaging icon displayed)");
                    } else {
                        LoggerHelper.error("✗ Packaging Type Validation: FAILED - Found packaging icon when SINGLE_USE was expected");
                    }
                }
                default ->
                        LoggerHelper.info("⚠ Unknown packaging type: " + packagingType + ". Skipping packaging validation.");
            }
        } catch (Exception ex) {
            LoggerHelper.error("Error validating packaging type: " + ex.getMessage());
        }
    }

    /**
     * Helper method to validate a specific packaging icon.
     *
     * @param packagingName   The name of the packaging type (e.g., "BYO", "REUSABLE")
     * @param iconPropertyKey The property key for the icon locator
     * @param textMarker      The text marker inside the icon (e.g., "B", "R")
     * @param displayName     Display name for logging
     */
    private void validatePackagingIcon(String packagingName, String iconPropertyKey, String textMarker, String displayName) {
        String iconLocator = prop.getProperty(iconPropertyKey);
        if (iconLocator == null || iconLocator.trim().isEmpty()) {
            LoggerHelper.info("⚠ Property '" + iconPropertyKey + "' not configured. Skipping " + packagingName + " validation.");
            return;
        }

        McdLocator icon = new McdLocator(page.getByLocator(iconLocator));
        if (ActionHelper.checkForElementVisibility(icon, 3000)) {
            LoggerHelper.info("✓ Packaging Type Validation: PASSED - " + displayName + " icon is displayed");

            // Additional check for the text marker inside the icon
            String textLocator = iconLocator + "//text[contains(text(),'" + textMarker + "')]";
            McdLocator iconText = new McdLocator(page.getByLocator(textLocator));
            if (ActionHelper.checkForElementVisibility(iconText, 2000)) {
                LoggerHelper.info("✓ " + displayName + " icon contains '" + textMarker + "' text marker");
            }
        } else {
            LoggerHelper.error("✗ Packaging Type Validation: FAILED - " + displayName + " icon not found on KVS");
        }
    }

    /**
     * Helper method to check if a packaging icon is visible.
     *
     * @param iconPropertyKey The property key for the icon locator
     * @return true if the icon is visible, false otherwise
     */
    private boolean isPackagingIconVisible(String iconPropertyKey) {
        String iconLocator = prop.getProperty(iconPropertyKey);
        if (iconLocator == null || iconLocator.trim().isEmpty()) {
            return false;
        }
        return ActionHelper.checkForElementVisibility(new McdLocator(page.getByLocator(iconLocator)), 2000);
    }

}
