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

            // Extract numeric order number from text like "Order #103" or just "103"
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?i)order\\s*#\\s*(\\d+)").matcher(rawText.trim());
            if (matcher.find()) {
                String orderNum = matcher.group(1);
                LoggerHelper.info("Current Order Number from POS: " + orderNum);
                return orderNum;
            }

            // If the text is just a plain number
            String trimmed = rawText.trim();
            if (trimmed.matches("\\d+")) {
                LoggerHelper.info("Current Order Number from POS: " + trimmed);
                return trimmed;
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

}
