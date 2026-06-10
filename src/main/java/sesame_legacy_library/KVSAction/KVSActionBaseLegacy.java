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
        if ("FCX1".equals(normalizedMonitor) || "FCX2".equals(normalizedMonitor) || "MFY1".equals(normalizedMonitor) || "MFY2".equals(normalizedMonitor) || "DTR".equals(normalizedMonitor) || "DTP".equals(normalizedMonitor) || "DLV".equals(normalizedMonitor)) {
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
        if ("DLV".equals(normalizedMonitor)) {
            return "DLV";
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

        String expectedStatusLocator = ("DTR".equalsIgnoreCase(monitorName) || "DTP".equalsIgnoreCase(monitorName) || "DLV".equalsIgnoreCase(monitorName)) ? prop.getProperty("kvs.orderCompleteStatus") : commonUtils.replaceParamValues("kvs.orderStatus", status);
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
            McdPage posPage = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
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

            // Extract order number before parenthesis if present (e.g., "01(55)" -> "01")
            String trimmed = rawText.trim();
            String orderNum;
            if (trimmed.contains("(")) {
                orderNum = trimmed.substring(0, trimmed.indexOf('(')).trim();
                LoggerHelper.info("Extracted Order Number (before '('): " + orderNum + " from raw text: " + rawText);
            } else {
                orderNum = trimmed;
                LoggerHelper.info("Extracted Order Number (no parenthesis): " + orderNum);
            }

            if (!orderNum.isEmpty()) {
                LoggerHelper.info("Current Order Number from POS: " + orderNum);
                return orderNum;
            }

            LoggerHelper.info("Could not extract order number from POS text: " + rawText);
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
        } else if ("DLV".equalsIgnoreCase(nodeName)) {
            return ("DLV".equalsIgnoreCase(monitorName) || "DLVR".equalsIgnoreCase(monitorName)) ? "R1020" : "";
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
            McdPage posPage = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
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
     * Validates MFY monitor order with load balancing support.
     * Checks if load balancing is enabled and validates across multiple MFY monitors.
     * If order is not found on first monitor, tries subsequent monitors based on configuration.
     *
     * @param expectedProducts  Comma-separated list of expected product names
     * @param expectedPackaging Expected packaging type: "BYO", "REUSABLE", or "SINGLE_USE"
     * @param monitorName       Base monitor name (e.g., "MFY", "MFY1")
     */
    public void validateMFYOrderWithLoadBalancing(String expectedProducts, String expectedPackaging, String monitorName, String sourceNodeName) {
        LoggerHelper.info("========== KVS Next Order Validation with Load Balancing ==========");

        // Check if load balancing is enabled
        String loadBalancingEnabled = prop.getProperty("kvs.loadbalancing.enabled");
        boolean isLoadBalancingEnabled = "true".equalsIgnoreCase(loadBalancingEnabled);

        if (!isLoadBalancingEnabled) {
            LoggerHelper.info("Load balancing is disabled. Using standard validation.");
            validateKVSNext(expectedProducts, expectedPackaging, monitorName, null);
            return;
        }

        // Get monitor count from properties (default to 1 if not configured or invalid)
        String monitorsCountStr = prop.getProperty("kvs.loadbalancing.monitorsCount");
        int monitorsCount;
        if (monitorsCountStr != null && !monitorsCountStr.trim().isEmpty()) {
            try {
                monitorsCount = Integer.parseInt(monitorsCountStr.trim());
                LoggerHelper.info("Monitor count from properties: " + monitorsCount);
            } catch (NumberFormatException e) {
                LoggerHelper.info("Invalid monitorsCount value: " + monitorsCountStr + ". Using default: 1 (single monitor)");
                monitorsCount = 1;
            }
        } else {
            LoggerHelper.info("No monitorsCount configured. Using default: 1 (single monitor)");
            monitorsCount = 1;
        }

        // Get monitor names from properties
        String monitorsProperty = prop.getProperty("kvs.loadbalancing.monitors");
        String[] monitors = null;
        if (monitorsProperty != null && !monitorsProperty.trim().isEmpty()) {
            monitors = monitorsProperty.split(",");
        } else {
            // Default monitors based on count
            monitors = new String[monitorsCount];
            for (int i = 0; i < monitorsCount; i++) {
                monitors[i] = "MFY" + (i + 1);
            }
        }

        LoggerHelper.info("Load balancing enabled with " + monitorsCount + " monitors: " + String.join(", ", monitors));

        // Get order number from POS sales panel
        String orderNumber = resolveCurrentOrderIdFromPos();
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            LoggerHelper.error("Cannot proceed with load balancing validation - order number not found");
            return;
        }

        LoggerHelper.info("Order Number from POS: " + orderNumber);

        // Determine first product (scoped) to improve KVSNext content detection
        String firstProduct = (expectedProducts != null && !expectedProducts.trim().isEmpty())
                ? expectedProducts.split(",")[0].trim() : null;

        // Loop through monitors to find the order
        for (int i = 0; i < monitors.length; i++) {
            String currentMonitor = monitors[i].trim();
            LoggerHelper.info("Checking monitor " + (i + 1) + "/" + monitors.length + ": " + currentMonitor);

            try {
                // Launch the monitor
                NavigationActionBaseLegacy navAction = new NavigationActionBaseLegacy(prop, "");
                navAction.launchURL(currentMonitor);

                // Switch to the correct page
                String normalizedMonitor = normalizeKvsMonitorName(currentMonitor);
                switchToMonitorPage(normalizedMonitor);
                // Pass the first product so waitForKvsNextContent can use a scoped locator (more reliable)
                waitForKvsNextContent(normalizedMonitor, firstProduct);
                commonUtils.waitForMilliseconds(2000);

                // Check if order is present on this monitor
                boolean orderPresent = isOrderPresentOnMonitor(orderNumber, normalizedMonitor, sourceNodeName);

                if (orderPresent) {
                    LoggerHelper.info("✓ Order found on monitor: " + currentMonitor);

                    // Validate the order
                    validateKVSNextForSourceNode(expectedProducts, expectedPackaging, currentMonitor, sourceNodeName, null);
                    LoggerHelper.info("Order validated successfully on " + currentMonitor);
                    return; // Exit after successful validation

                } else {
                    LoggerHelper.info("Order not found on monitor: " + currentMonitor + ". Checking next monitor...");
                }

            } catch (Exception e) {
                LoggerHelper.error("Error while checking monitor " + currentMonitor + ": " + e.getMessage());
                if (i == monitors.length - 1) {
                    throw new RuntimeException("Order not found on any configured monitor", e);
                }
            }
        }

        LoggerHelper.error("✗ Order not found on any of the configured monitors: " + String.join(", ", monitors));
        throw new RuntimeException("Order " + orderNumber + " not found on any monitor");
    }

    /**
     * Checks if the order is present on the current monitor.
     *
     * @param orderNumber The order number to search for
     * @param monitorName The normalized monitor name
     * @return true if order is present, false otherwise
     */
    private boolean isOrderPresentOnMonitor(String orderNumber, String monitorName, String sourceNodeName) {
        try {
            LoggerHelper.info("Searching for order " + orderNumber + " on monitor " + monitorName);

            // Prefix must come from source node (FC/OT/CS), not MFY monitor.
            String registerPrefix = getRegisterPrefixFromSourceNode(sourceNodeName);
            if (registerPrefix == null) {
                LoggerHelper.error("Source node is required for MFY order validation. Received: " + sourceNodeName);
                return false;
            }

            // Build expected order ID with register prefix
            String expectedOrderId = registerPrefix.isEmpty() ? orderNumber : registerPrefix + orderNumber;
            LoggerHelper.info("Looking for order ID: " + expectedOrderId + " on monitor: " + monitorName);

            // Check for order ID on KVS screen
            String[] orderIdLocators = new String[]{prop.getProperty("KVSNext.orderId"), prop.getProperty("KVSNext.fcxOrderId")};

            for (String locator : orderIdLocators) {
                if (locator == null || locator.trim().isEmpty()) {
                    continue;
                }

                McdLocator orderIdElement = new McdLocator(page.getByLocator(locator).first());
                if (!ActionHelper.checkForElementVisibility(orderIdElement, 5000)) {
                    continue;
                }

                String actualOrderIdText = ActionHelper.getText(orderIdElement, "KVS Order Number");
                String actualOrderId = extractFirstNumber(actualOrderIdText);

                LoggerHelper.info("Found order ID on monitor: " + actualOrderId);

                if (actualOrderId != null && actualOrderId.trim().equals(expectedOrderId)) {

                    LoggerHelper.info("Order match found! Expected: " + expectedOrderId + ", Actual: " + actualOrderId);
                    return true;
                }
            }

            LoggerHelper.info("Order not found on monitor " + monitorName);
            return false;

        } catch (Exception e) {
            LoggerHelper.info("Exception while checking for order on monitor " + monitorName + ": " + e.getMessage());
            return false;
        }
    }

    private String getRegisterPrefixFromSourceNode(String sourceNodeName) {
        if (sourceNodeName == null || sourceNodeName.trim().isEmpty()) {
            return null;
        }

        String nodeUpper = sourceNodeName.trim().toUpperCase();
        if (nodeUpper.contains("OT")) {
            String registerPrefix = prop.getProperty("pos.DTRegister");
            LoggerHelper.info("Using explicit source node '" + sourceNodeName + "' -> DTRegister prefix: " + registerPrefix);
            return registerPrefix;
        }
        if (nodeUpper.contains("CS")) {
            String registerPrefix = prop.getProperty("pos.CSRegister");
            LoggerHelper.info("Using explicit source node '" + sourceNodeName + "' -> CSRegister prefix: " + registerPrefix);
            return registerPrefix;
        }
        if (nodeUpper.contains("FC")) {
            String registerPrefix = prop.getProperty("pos.FCXRegister");
            LoggerHelper.info("Using explicit source node '" + sourceNodeName + "' -> FCXRegister prefix: " + registerPrefix);
            return registerPrefix;
        }
        if (nodeUpper.contains("DLV")) {
            String registerPrefix = prop.getProperty("pos.DLVRegister");
            LoggerHelper.info("Using explicit source node '" + sourceNodeName + "' -> DLVRegister prefix: " + registerPrefix);
            return registerPrefix;
        }

        LoggerHelper.info("Unknown explicit source node: " + sourceNodeName);
        return null;
    }

    /**
     * Validates the KVS Next order screen for products, packaging type, and order number.
     * Adds monitor-specific checks for FCX (Bag/Collect header and Paid status).
     *
     * @param expectedProducts  Comma-separated list of expected product names (e.g., "Big Mac,Fries")
     * @param expectedPackaging Expected packaging type: "BYO" (Bring Your Own), "REUSABLE", or "SINGLE_USE"
     * @param monitorName       KVS monitor name (e.g., "MFY", "MFY1", "FCX", "FCX1")
     * @param status            Expected order status (e.g., "Paid") - applicable for FCX, DTR, DTP, DLV monitors only. Pass null or empty string for MFY monitors.
     */
    public void validateKVSNext(String expectedProducts, String expectedPackaging, String monitorName, String status) {
        LoggerHelper.info("========== KVS Next Order Validation ==========");

        String normalizedMonitor = normalizeKvsMonitorName(monitorName == null ? "MFY1" : monitorName);
        switchToMonitorPage(normalizedMonitor);
        // Pass the first product name so waitForKvsNextContent uses a scoped locator
        String firstProduct = (expectedProducts != null && !expectedProducts.trim().isEmpty())
                ? expectedProducts.split(",")[0].trim() : null;
        waitForKvsNextContent(normalizedMonitor, firstProduct);

        // Wait for KVS order cell to be visible
        commonUtils.waitForMilliseconds(2000);
        // Validate Order ID
        validateKVSOrderId(normalizedMonitor);

        // Validate Products
        validateKVSProducts(expectedProducts, normalizedMonitor);

        // Validate Packaging Type
        validateKVSPackaging(expectedPackaging);

        // Apply monitor-specific checks only where behavior differs.
        validateKVSNextMonitorSpecifics(normalizedMonitor, status);

        LoggerHelper.info("========== KVS Next Order Validation Complete ==========");
    }

    private void validateKVSNextForSourceNode(String expectedProducts, String expectedPackaging, String monitorName, String sourceNodeName, String status) {
        LoggerHelper.info("========== KVS Next Order Validation ==========");

        String normalizedMonitor = normalizeKvsMonitorName(monitorName == null ? "MFY1" : monitorName);
        switchToMonitorPage(normalizedMonitor);
        String firstProduct = (expectedProducts != null && !expectedProducts.trim().isEmpty())
                ? expectedProducts.split(",")[0].trim() : null;
        waitForKvsNextContent(normalizedMonitor, firstProduct);

        commonUtils.waitForMilliseconds(2000);
        validateKVSOrderId(normalizedMonitor, sourceNodeName);
        validateKVSProducts(expectedProducts, normalizedMonitor);
        validateKVSPackaging(expectedPackaging);
        validateKVSNextMonitorSpecifics(normalizedMonitor, status);

        LoggerHelper.info("========== KVS Next Order Validation Complete ==========");
    }

    private void switchToMonitorPage(String normalizedMonitor) {
        McdPage resolvedPage = null;
        if (normalizedMonitor.startsWith("FCX")) {
            resolvedPage = PlaywrightManager.getInstance().getPageForNode("FCX");
        } else if ("MFY2".equals(normalizedMonitor)) {
            resolvedPage = PlaywrightManager.getInstance().getPageForNode("MFY2");
        } else if ("DLV".equals(normalizedMonitor)) {
            resolvedPage = PlaywrightManager.getInstance().getPageForNode("DLV");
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
        waitForKvsNextContent(normalizedMonitor, null);
    }

    private void waitForKvsNextContent(String normalizedMonitor, String productNameonKVSNext) {
        int maxWaitMs = normalizedMonitor.startsWith("FCX") ? 45000 : 20000;
        // DLV monitors may need extended wait time similar to FCX
        if ("DLV".equals(normalizedMonitor)) {
            maxWaitMs = 30000;
        }
        long start = System.currentTimeMillis();

        // Build product name locator — only use parametrized (scoped) locator when a product name is provided.
        // Calling replaceParamValues with null causes NPE, so guard it explicitly.
        String productNameLocator;
        if (productNameonKVSNext != null && !productNameonKVSNext.trim().isEmpty()) {
            String byTextTemplate = prop.getProperty("KVSNext.productNameByText");
            productNameLocator = (byTextTemplate != null && !byTextTemplate.trim().isEmpty())
                    ? commonUtils.replaceParamValues("KVSNext.productNameByText", productNameonKVSNext.trim())
                    : prop.getProperty("KVSNext.productName");
            LoggerHelper.info("waitForKvsNextContent: scoped locator for product '" + productNameonKVSNext + "'");
        } else {
            productNameLocator = prop.getProperty("KVSNext.productName");
            LoggerHelper.info("waitForKvsNextContent: using generic product name locator");
        }

        String[] readyLocators = new String[]{
                prop.getProperty("KVSNext.orderId"),
                productNameLocator,
                prop.getProperty("KVSNext.fcxHeaderBag"),
                prop.getProperty("KVSNext.fcxFooterStatusPaid")
        };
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

    private void validateKVSNextMonitorSpecifics(String monitorName, String status) {
        String normalizedMonitor = monitorName == null ? "" : normalizeKvsMonitorName(monitorName);

        // For FCX monitors - validate specific headers
        if (normalizedMonitor.startsWith("FCX")) {
            LoggerHelper.info("---------- Validating FCX-Specific KVS Next Fields ----------");
            assertKvsNextElementVisible("KVSNext.fcxHeaderBag", "FCX header should show 'Bag'");
            assertKvsNextElementVisible("KVSNext.fcxHeaderCollect", "FCX header should show 'Collect'");
        }

        // For all non-MFY monitors (FCX, DTR, DTP, DLV) - validate status if applicable
        if (normalizedMonitor.startsWith("FCX") || normalizedMonitor.startsWith("DT") || normalizedMonitor.startsWith("DLV")) {
            String statusToValidate = (status != null && !status.trim().isEmpty()) ? status : "Paid";
            String statusLocator = prop.getProperty("KVSNext.footerStatus");

            if (statusLocator != null && !statusLocator.trim().isEmpty()) {
                String actualLocator = commonUtils.replaceParamValues("KVSNext.footerStatus", statusToValidate);
                ActionHelper.waitForSpecifiedVisibility(
                    new McdLocator(page.getByLocator(actualLocator)),
                    normalizedMonitor + " footer should show status '" + statusToValidate + "'",
                    true,
                    0
                );
                LoggerHelper.info("✓ Status Validation: PASSED - Status '" + statusToValidate + "' is displayed");
            } else {
                LoggerHelper.info("⚠ Property 'KVSNext.footerStatus' not configured. Skipping status validation.");
            }

            LoggerHelper.info("✓ " + normalizedMonitor + "-specific KVS Next validation: PASSED");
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


    public void validateKVSOrderId(String monitorName) {
        validateKVSOrderId(monitorName, null);
    }

    public void validateKVSOrderId(String monitorName, String sourceNodeName) {
        LoggerHelper.info("---------- Validating KVS Order ID ----------");

        // Get raw order number from POS (without register prefix)
        String rawOrderNumber = resolveCurrentOrderIdFromPos();
        if (rawOrderNumber == null || rawOrderNumber.trim().isEmpty()) {
            LoggerHelper.info("⚠ Could not resolve order number from POS. Skipping order ID validation.");
            return;
        }
        LoggerHelper.info("Raw Order Number (from POS): " + rawOrderNumber);

        String registerPrefix = getRegisterPrefixFromSourceNode(sourceNodeName);
        if (registerPrefix != null && !registerPrefix.trim().isEmpty()) {
            LoggerHelper.info("Register Prefix (from source node " + sourceNodeName + "): " + registerPrefix);
        } else {
            // Fallback for non-MFY/source-node unaware paths
            String normalizedMonitor = normalizeKvsMonitorName(monitorName == null ? "MFY1" : monitorName);
            String registerPropertyKey;
            if (normalizedMonitor.startsWith("MFY")) {
                registerPropertyKey = "pos.MFYRegister";
            } else if (normalizedMonitor.startsWith("FCX")) {
                registerPropertyKey = "pos.FCXRegister";
            } else if (normalizedMonitor.startsWith("DT")) {
                registerPropertyKey = "pos.DTRegister";
            } else if (normalizedMonitor.startsWith("DLV")) {
                registerPropertyKey = "pos.DLVRegister";
            } else {
                registerPropertyKey = "pos.MFYRegister";
            }

            registerPrefix = prop.getProperty(registerPropertyKey);
            if (registerPrefix == null || registerPrefix.trim().isEmpty()) {
                LoggerHelper.info("⚠ Register property '" + registerPropertyKey + "' not configured. Using order number without prefix.");
                registerPrefix = "";
            } else {
                LoggerHelper.info("Register Prefix (from " + registerPropertyKey + "): " + registerPrefix);
            }
        }

        // Build expected order ID with register prefix
        String expectedOrderId = registerPrefix.isEmpty() ? rawOrderNumber : registerPrefix + rawOrderNumber;
        LoggerHelper.info("Expected Order ID (with register prefix): " + expectedOrderId);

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

        // Compare order IDs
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

            // Check if this is a grill customization (starts with Only, Plus, No, etc.)
            boolean isGrillItem = isGrillCustomization(productName);

            if (isGrillItem) {
                // For grill items, check in grill/sub-item text locators
                LoggerHelper.info("Detected grill customization: " + productName);
                validateGrillItem(productName);
            } else {
                // For regular products, check in product name locators
                validateRegularProduct(productName);
            }
        }
    }

    /**
     * Validates a regular product (non-grill item) on KVS.
     * Strategy:
     *  1. Try the scoped parametrized locator (KVSNext.productNameByText) — finds the specific
     *     product by text across ALL elements, not just the first one.
     *  2. Fall back to iterating all elements from KVSNext.productName / KVSNext.fcxProductName
     *     and checking if any contains the expected text.
     */
    private void validateRegularProduct(String productName) {
        // --- Strategy 1: scoped locator (exact product text match) ---
        String byTextTemplate = prop.getProperty("KVSNext.productNameByText");
        if (byTextTemplate != null && !byTextTemplate.trim().isEmpty()) {
            String scopedLocator = commonUtils.replaceParamValues("KVSNext.productNameByText", productName.trim());
            McdLocator scopedElement = new McdLocator(page.getByLocator(scopedLocator));
            if (ActionHelper.checkForElementVisibility(scopedElement, 3000)) {
                LoggerHelper.info("✓ Product Validation: PASSED - '" + productName + "' found on KVS (scoped locator)");
                return;
            }
            LoggerHelper.info("Scoped locator did not find '" + productName + "' — falling back to full list scan");
        }

        // --- Strategy 2: scan ALL product elements for any that contain the expected name ---
        String[] productLocators = new String[]{
                prop.getProperty("KVSNext.productName"),
                prop.getProperty("KVSNext.fcxProductName")
        };

        for (String locator : productLocators) {
            if (locator == null || locator.trim().isEmpty()) {
                continue;
            }
            try {
                int count = page.getByLocator(locator).count();
                LoggerHelper.info("Scanning " + count + " product element(s) using locator: " + locator);
                for (int i = 0; i < count; i++) {
                    String text = page.getByLocator(locator).nth(i).textContent();
                    if (text != null && text.trim().toLowerCase().contains(productName.toLowerCase())) {
                        LoggerHelper.info("✓ Product Validation: PASSED - '" + productName + "' found at index " + i + " (text: '" + text.trim() + "')");
                        return;
                    }
                }
            } catch (Exception ex) {
                LoggerHelper.info("Error scanning locator '" + locator + "': " + ex.getMessage());
            }
        }

        LoggerHelper.error("✗ Product Validation: FAILED - Expected '" + productName + "' not found in any product element on KVS");
    }

    /**
     * Validates a grill customization item on KVS.
     * Validates BOTH the grill modifier (ONLY, PLUS, NO, etc.) AND the ingredient name.
     * The KVS displays these as separate elements that need to be matched together.
     */
    private void validateGrillItem(String grillItemName) {
        String grillTextLocator = prop.getProperty("KVSNext.grillItemText");
        String grillModifierLocator = prop.getProperty("KVSNext.grillItemModifier");

        if (grillTextLocator == null || grillTextLocator.trim().isEmpty()) {
            LoggerHelper.info("⚠ Property 'KVSNext.grillItemText' not configured. Skipping grill item validation.");
            return;
        }

        if (grillModifierLocator == null || grillModifierLocator.trim().isEmpty()) {
            LoggerHelper.info("⚠ Property 'KVSNext.grillItemModifier' not configured. Skipping grill modifier validation.");
            return;
        }

        // Extract expected modifier and ingredient from the full name
        String expectedModifier = extractGrillModifier(grillItemName);
        String expectedIngredient = grillItemName.trim().replaceFirst("(?i)^(only|plus|no|extra|light|add|remove|sub|without)\\s+", "");

        LoggerHelper.info("Validating grill item: '" + grillItemName + "' (modifier: '" + expectedModifier + "', ingredient: '" + expectedIngredient + "')");

        try {
            // Get all grill modifiers and ingredient texts
            McdLocator modifierElements = new McdLocator(page.getByLocator(grillModifierLocator));
            McdLocator ingredientElements = new McdLocator(page.getByLocator(grillTextLocator));

            int modifierCount = modifierElements.getLocator().count();
            int ingredientCount = ingredientElements.getLocator().count();

            LoggerHelper.info("Found " + modifierCount + " grill modifier(s) and " + ingredientCount + " ingredient(s) on KVS");

            if (modifierCount == 0 || ingredientCount == 0) {
                LoggerHelper.error("✗ Grill Item Validation: FAILED - No grill items found on KVS");
                return;
            }

            // Try to find a matching modifier-ingredient pair
            boolean found = false;

            for (int i = 0; i < ingredientCount; i++) {
                String actualIngredient = ingredientElements.getLocator().nth(i).textContent().trim();

                // Check if this ingredient matches
                if (actualIngredient.equalsIgnoreCase(expectedIngredient)) {
                    LoggerHelper.info("Found matching ingredient at index " + i + ": '" + actualIngredient + "'");

                    // Now check if there's a corresponding modifier
                    // The modifier should be at the same index or nearby
                    if (i < modifierCount) {
                        String actualModifier = modifierElements.getLocator().nth(i).textContent().trim();
                        LoggerHelper.info("Checking modifier at index " + i + ": '" + actualModifier + "'");

                        if (actualModifier.equalsIgnoreCase(expectedModifier)) {
                            LoggerHelper.info("✓ Grill Item Validation: PASSED - Found '" + actualModifier + " " + actualIngredient + "' (expected: " + grillItemName + ")");
                            found = true;
                            break;
                        } else {
                            LoggerHelper.info("Modifier mismatch: expected '" + expectedModifier + "', found '" + actualModifier + "'");
                        }
                    }
                }
            }

            if (!found) {
                // Fallback: log all found items for debugging
                LoggerHelper.info("Grill items found on KVS:");
                for (int i = 0; i < Math.min(modifierCount, ingredientCount); i++) {
                    String mod = i < modifierCount ? modifierElements.getLocator().nth(i).textContent().trim() : "N/A";
                    String ing = i < ingredientCount ? ingredientElements.getLocator().nth(i).textContent().trim() : "N/A";
                    LoggerHelper.info("  [" + i + "] " + mod + " " + ing);
                }
                LoggerHelper.error("✗ Grill Item Validation: FAILED - Expected '" + expectedModifier + " " + expectedIngredient + "' not found");
            }

        } catch (Exception ex) {
            LoggerHelper.error("Error validating grill item: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    /**
     * Extracts the grill modifier from the full grill item name.
     * E.g., "Only Big Mac Sauce" -> "ONLY", "Plus Onion" -> "PLUS"
     */
    private String extractGrillModifier(String grillItemName) {
        if (grillItemName == null || grillItemName.trim().isEmpty()) {
            return "";
        }
        String normalized = grillItemName.trim().toLowerCase();

        if (normalized.startsWith("only ")) return "ONLY";
        if (normalized.startsWith("plus ")) return "PLUS";
        if (normalized.startsWith("no ")) return "NO";
        if (normalized.startsWith("extra ")) return "EXTRA";
        if (normalized.startsWith("light ")) return "LIGHT";
        if (normalized.startsWith("add ")) return "ADD";
        if (normalized.startsWith("remove ")) return "REMOVE";
        if (normalized.startsWith("sub ")) return "SUB";
        if (normalized.startsWith("without ")) return "WITHOUT";

        return "";
    }
    
    /**
     * Determines if a product name is a grill customization instruction.
     * Grill customizations typically start with: Only, Plus, No, Extra, Light, Add, Remove, etc.
     *
     * @param productName the product name to check
     * @return true if it's a grill customization, false otherwise
     */
    private boolean isGrillCustomization(String productName) {
        if (productName == null || productName.isEmpty()) {
            return false;
        }
        
        String normalized = productName.trim().toLowerCase();
        
        // Check for common grill customization prefixes
        return normalized.startsWith("only ") ||
               normalized.startsWith("plus ") ||
               normalized.startsWith("no ") ||
               normalized.startsWith("extra ") ||
               normalized.startsWith("light ") ||
               normalized.startsWith("add ") ||
               normalized.startsWith("remove ") ||
               normalized.startsWith("sub ") ||
               normalized.startsWith("without ");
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
            switch (packagingType.toUpperCase()) {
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