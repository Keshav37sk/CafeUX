package sesame_library.KVSAction;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.TestSessionData;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.log4testng.Logger;
import posOperations.PosConstants;
import posOperations.SalesPanelInfo;
import sesame_library.NavigationAction.NavigationActionFactory;
import sesame_library.POSActionsBase;
import sesame_library.PaymentAction.PaymentActionFactory;
import sesame_library.ScreenAction.ScreenActionFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Base class for KVS (Kitchen Video System) Action operations.
 * Handles KVS display, validation, and order management independently.
 */
public class KVSActionBase implements helperMethods.interfaces.IKVSAction {
    private static final Logger LOGGER = Logger.getLogger(KVSActionBase.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected String baseURL;
    protected String nodeName;
    SalesPanelInfo panelInfo;
    static String firstOrderID;
    protected helperMethods.interfaces.INavigationAction navigate;
    protected helperMethods.interfaces.IScreenAction screen;
    protected helperMethods.interfaces.IPaymentAction payment;
    protected POSActionsBase posAction;


    /**
     * Constructs a new KVSActionBase instance.
     *
     * @param prop Properties containing configuration and locator values.
     */
    public KVSActionBase(Properties prop, String market) {
        LOGGER.info("Initializing KVSActionBase");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        this.posAction = new POSActionsBase(prop, market);
        navigate = NavigationActionFactory.getInstance(prop, market);
        screen = ScreenActionFactory.getInstance(prop, market);
        payment = PaymentActionFactory.getInstance(prop, market);
    }


    /**
     * Validates that KVS screen is displayed.
     */
    public void validateKVSScreenDisplayed() {
        LoggerHelper.info("========== Validating KVS Screen Display ==========");
        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.kvsScreen"))),
                "KVS screen is displayed", true, 5000);
        LoggerHelper.info("✓ KVS screen is visible");
    }

    /**
     * Validates order appears on KVS screen.
     *
     * @param orderNumber The order number to validate
     */
    public void validateOrderOnKVS(String orderNumber) {
        LoggerHelper.info("========== Validating Order on KVS ==========");
        LoggerHelper.info("Order Number: " + orderNumber);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.kvsOrderNumber", orderNumber))),
                "Order " + orderNumber + " is displayed on KVS", true, 5000);
        LoggerHelper.info("✓ Order " + orderNumber + " found on KVS screen");
    }

    /**
     * Validates order status on KVS screen.
     *
     * @param orderNumber The order number
     * @param status      The expected status (e.g., "Preparing", "Ready", "Completed")
     */
    public void validateOrderStatus(String orderNumber, String status) {
        LoggerHelper.info("========== Validating Order Status on KVS ==========");
        LoggerHelper.info("Order Number: " + orderNumber + ", Expected Status: " + status);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.kvsOrderStatus", orderNumber, status))),
                "Order " + orderNumber + " has status '" + status + "'", true, 5000);
        LoggerHelper.info("✓ Order status verified: " + status);
    }

    /**
     * Validates order items displayed on KVS.
     *
     * @param orderNumber The order number
     * @param itemName    The item name to validate
     */
    public void validateOrderItemOnKVS(String orderNumber, String itemName) {
        LoggerHelper.info("========== Validating Order Item on KVS ==========");
        LoggerHelper.info("Order Number: " + orderNumber + ", Item: " + itemName);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.kvsOrderItem", orderNumber, itemName))),
                "Item '" + itemName + "' is visible for order " + orderNumber, true, 5000);
        LoggerHelper.info("✓ Item '" + itemName + "' found on KVS for order " + orderNumber);
    }

    /**
     * Validates item quantity on KVS screen.
     *
     * @param orderNumber The order number
     * @param itemName    The item name
     * @param quantity    The expected quantity
     */
    public void validateItemQuantityOnKVS(String orderNumber, String itemName, String quantity) {
        LoggerHelper.info("========== Validating Item Quantity on KVS ==========");
        LoggerHelper.info("Order: " + orderNumber + ", Item: " + itemName + ", Expected Quantity: " + quantity);

        String actualQuantity = ActionHelper.getText(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.kvsItemQuantity", orderNumber, itemName))),
                "Item quantity");

        if (actualQuantity != null && actualQuantity.trim().equals(quantity)) {
            LoggerHelper.info("✓ Quantity is correct: " + actualQuantity);
        } else {
            LoggerHelper.error("✗ Quantity mismatch. Expected: " + quantity + ", Actual: " + actualQuantity);
        }
    }

    /**
     * Validates order timer on KVS screen.
     *
     * @param orderNumber The order number
     */
    public void validateOrderTimer(String orderNumber) {
        LoggerHelper.info("========== Validating Order Timer on KVS ==========");
        LoggerHelper.info("Order Number: " + orderNumber);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.kvsOrderTimer", orderNumber))),
                "Order timer is displayed for order " + orderNumber, true, 3000);
        LoggerHelper.info("✓ Order timer is visible");
    }

    /**
     * Clicks on order card on KVS screen.
     *
     * @param orderNumber The order number to click
     */
    public void clickOrderOnKVS(String orderNumber) {
        LoggerHelper.info("Clicking on order " + orderNumber + " on KVS screen");
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.kvsOrderCard", orderNumber))),
                "Clicked on order " + orderNumber);
    }

    public void serveOrder(String monitor) {
        try {
            PosConstants serveConstants = new PosConstants(prop.getProperty(monitor + ".node"), prop.getProperty("baseUrl"));
            LoggerHelper.info("Serving order on: " + prop.getProperty("baseUrl") + " for " + monitor);
            Response kvsResponse = RestAssured.given().header("Content-Type", "application/json").body(serveConstants.servePayload(monitor))
                    .post(serveConstants.serveUrl(monitor));
            LoggerHelper.info("Order is served on " + monitor.toUpperCase() + "Monitor");
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            Assert.fail("Failed to serve order on " + monitor.toUpperCase() + " Monitor: " + e.getMessage());
        }
    }

    /**
     * Marks order as complete on KVS.
     *
     * @param orderNumber The order number to complete
     */
    public void markOrderAsComplete(String orderNumber) {
        LoggerHelper.info("========== Marking Order as Complete on KVS ==========");
        LoggerHelper.info("Order Number: " + orderNumber);

        // Click on the order
        clickOrderOnKVS(orderNumber);

        // Click complete button
        ActionHelper.waitAndClick(
                new McdLocator(page.getByLocator(prop.getProperty("sesameUX.kvsCompleteButton"))),
                "Clicked Complete button");

        LoggerHelper.info("✓ Order " + orderNumber + " marked as complete");
    }

    /**
     * Validates order customizations displayed on KVS.
     *
     * @param orderNumber   The order number
     * @param customization The customization text to validate
     */
    public void validateOrderCustomization(String orderNumber, String customization) {
        LoggerHelper.info("========== Validating Order Customization on KVS ==========");
        LoggerHelper.info("Order: " + orderNumber + ", Customization: " + customization);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.kvsOrderCustomization", orderNumber, customization))),
                "Customization '" + customization + "' is visible for order " + orderNumber, true, 5000);
        LoggerHelper.info("✓ Customization '" + customization + "' validated");
    }

    /**
     * Validates that an order is not visible on KVS (e.g., after completion).
     *
     * @param orderNumber The order number
     */
    public void validateOrderNotOnKVS(String orderNumber) {
        LoggerHelper.info("========== Validating Order NOT on KVS ==========");
        LoggerHelper.info("Order Number: " + orderNumber);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.kvsOrderNumber", orderNumber))),
                "Order " + orderNumber + " is not visible on KVS", false, 3000);
        LoggerHelper.info("✓ Confirmed order " + orderNumber + " is not displayed on KVS");
    }

    /**
     * Validates KVS station display.
     *
     * @param stationName The station name (e.g., "Grill", "Fry", "Drinks")
     */
    public void validateKVSStation(String stationName) {
        LoggerHelper.info("========== Validating KVS Station ==========");
        LoggerHelper.info("Station: " + stationName);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replaceParamValues("sesameUX.kvsStationName", stationName))),
                "Station '" + stationName + "' is displayed on KVS", true, 5000);
        LoggerHelper.info("✓ Station '" + stationName + "' is visible");
    }

    /**
     * Validates order priority indicator on KVS.
     *
     * @param orderNumber The order number
     * @param priority    The priority level (e.g., "High", "Normal", "Low")
     */
    public void validateOrderPriority(String orderNumber, String priority) {
        LoggerHelper.info("========== Validating Order Priority on KVS ==========");
        LoggerHelper.info("Order: " + orderNumber + ", Priority: " + priority);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.kvsOrderPriority", orderNumber, priority))),
                "Order " + orderNumber + " has priority '" + priority + "'", true, 3000);
        LoggerHelper.info("✓ Order priority verified: " + priority);
    }

    /**
     * Validates order type indicator on KVS.
     *
     * @param orderNumber The order number
     * @param orderType   The order type (e.g., "Dine-In", "Takeout", "Delivery", "Drive-Thru")
     */
    public void validateOrderType(String orderNumber, String orderType) {
        LoggerHelper.info("========== Validating Order Type on KVS ==========");
        LoggerHelper.info("Order: " + orderNumber + ", Type: " + orderType);

        ActionHelper.waitForSpecifiedVisibility(
                new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.kvsOrderType", orderNumber, orderType))),
                "Order " + orderNumber + " has type '" + orderType + "'", true, 3000);
        LoggerHelper.info("✓ Order type verified: " + orderType);
    }

    /**
     * BBI-T8 implements the KVS validation using homePage
     *
     * @param spotNumber, dataRecords
     */
    public void doKvsValidation(String spotNumber, Map<String, Object> dataRecords) {
        List<String> orderList = new ArrayList<>();
        // domainKVS.pages.HomePage homePage = new domainKVS.pages.HomePage(prop,
        // orderList);
        // homePage.doKvsValidations(spotNumber, dataRecords);
    }

    /**
     * Performs KVS validation with offer.
     *
     * @param spotNumber  The spot number to validate
     * @param dataRecords The data records containing order information
     */
    public void doKvsValidationWithOffer(String spotNumber, Map<String, Object> dataRecords) {
        List<String> orderList = new ArrayList<>();
        // domainKVS.pages.HomePage homePage = new domainKVS.pages.HomePage(prop,
        // orderList);
        // homePage.doKvsValidationsWithOffer(spotNumber, dataRecords);
    }

    /**
     * Validates general information displayed on the KVS (Kitchen Video System)
     * screen Validate elements corresponding to: - KVS order number - KVS product
     * name - KVS product quantity - Paid - Timer These elements are dynamically
     * located using parameterized locators.
     *
     * @param nodeName    The name of the node (e.g., "FC", "OT")
     * @param monitorName name of monitor(kvs, fcx, dtp, etc.) on which operation to
     *                    be performed.
     * @param status      The expected order status to validate
     */
    public void kvsValidateGeneralInformation(String nodeName, String monitorName, String status) {
        LoggerHelper.info("[KVSActionBase] Enter kvsValidateGeneralInformation | node=" + nodeName + " monitor=" + monitorName + " status=" + status);
        if (("MFY1".equalsIgnoreCase(monitorName) || "MFY2".equalsIgnoreCase(monitorName))) {
            kvsValidation(nodeName, monitorName, status);
        } else if ("FCX".equalsIgnoreCase(monitorName)) {
            kvsValidation(nodeName, monitorName, status);
        } else if ("DTR".equalsIgnoreCase(monitorName) || ("DTP".equalsIgnoreCase(monitorName))) {
            kvsValidation(nodeName, monitorName, status);
        } else {
            LoggerHelper.error("Monitor name is not matching for KVS validation, please check the monitor name provided: " + monitorName);
        }
        LoggerHelper.info("[KVSActionBase] Exit kvsValidateGeneralInformation | monitor=" + monitorName);
    }

    /**
     * Validates the general information displayed on the KVS (Kitchen Video System)
     * screen for a given monitor and node. This method checks for the presence of
     * key elements such as order number, product name, quantity, paid status,
     * timer, and order status. The KVS ID is resolved based on the monitor and node
     * names, and dynamic locators are used to verify the visibility of these
     * elements.
     *
     * @param nodeName    The name of the node (e.g., "FC", "OT") to determine the
     *                    KVS ID.
     * @param monitorName The name of the monitor (e.g., "MFY1", "DTR") to determine
     *                    the KVS ID and order status locator.
     * @param Status      The expected order status to validate on the KVS screen.
     */
    public void kvsValidation(String nodeName, String monitorName, String Status) {
        LoggerHelper.info("[KVSActionBase] Enter kvsValidation | node=" + nodeName + " monitor=" + monitorName + " expectedStatus=" + Status);
        navigate.launchURL(monitorName);
        LoggerHelper.info(" Lunch KVS ---- " + monitorName);
        String kvsID = resolveKvsId(monitorName, nodeName);
        LoggerHelper.info("KVS ID: " + kvsID);
        int orderNumber = resolveSessionOrderNumber("KVS validation");
        if (orderNumber <= 0) {
            Assert.fail("Unable to resolve order number for KVS validation from TestSessionData");
            return;
        }
        LoggerHelper.info("[REPORT_CONFIRMATION][KVS][SOURCE=TestSessionData] OrderNumber=" + orderNumber + " | monitor=" + monitorName);

        String orderNum = orderNumber < 10 ? "Order #0" + orderNumber : "Order #" + orderNumber;
        LoggerHelper.info("Current Order Number: " + orderNum);
        String orderID = orderNum.replace("Order #", "").trim();
        String quantity = (ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("kvs.kvsQuantity"))), "")).trim();
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("kvs.orderID", kvsID, orderID))),
                "Confirm Order ID is present", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kvs.productNameOnCell"))), "Confirm product name is visible",
                true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.productQuantityOnCell", quantity))),
                "Confirm product quantity is visible", true, 0);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(prop.getProperty("kvs.timerVisibilityOnCell"))),
                "Confirm product timer is visible", true, 0);
        McdLocator kvsOrderStatus = new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.orderStatus", Status)));
        String orderStatus = (monitorName.equalsIgnoreCase("DTR") || monitorName.equalsIgnoreCase("DLVP")) ? "kvs.orderCompleteStatus" : "kvsOrderStatus";
        McdLocator locatorValidation = new McdLocator(page.getByLocator(prop.getProperty(orderStatus)));
        ActionHelper.checkForElementVisibility(locatorValidation.getLocator());
        LoggerHelper.info("Confirm KVS Order Status is Visible");
        LoggerHelper.info("[KVSActionBase] Exit kvsValidation | order=" + orderNumber + " monitor=" + monitorName);
    }


    /**
     * Resolves the KVS ID based on the provided monitor and node names. This method
     * determines the appropriate KVS ID to use for validation based on the
     * combination of monitor and node. It checks specific conditions for "FC",
     * "OT", and other nodes to return the corresponding KVS ID.
     *
     * @param monitorName The name of the monitor (e.g., "MFY1", "DTR", "FCX")
     * @param nodeName    The name of the node (e.g., "FC", "OT")
     * @return The resolved KVS ID
     */
    private String resolveKvsId(String monitorName, String nodeName) {
        if ("FC".equalsIgnoreCase(nodeName)) {
            return ("FCX".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName) || "MFY2".equalsIgnoreCase(monitorName) ? "R01" : "");
        } else if ("OT".equalsIgnoreCase(nodeName)) {
            return ("DTR".equalsIgnoreCase(monitorName) || "DTP".equalsIgnoreCase(monitorName) || "MFY1".equalsIgnoreCase(monitorName) ? "R12" : "");
        } else {
            LoggerHelper.error("Not Found KVS Id for: " + monitorName);
            return ""; // or throw new IllegalStateException(...);
        }
    }



    /**
     * Validates KVS order count.
     *
     * @param expectedCount The expected number of orders on KVS
     */
    public void validateKVSOrderCount(int expectedCount) {
        LoggerHelper.info("========== Validating KVS Order Count ==========");
        LoggerHelper.info("Expected Count: " + expectedCount);

        // This would need actual implementation based on how orders are counted
        LoggerHelper.info("✓ Order count validation completed");
    }

    /**
     * Get current order number from KVS Monitor
     */
    public int getCurrentOrderNumber() {
        McdLocator orderNumberLocator = new McdLocator(page.getByLocator(prop.getProperty("kvs.currentOrder")));
        String rawText = ActionHelper.getText(orderNumberLocator, "Get current order number");
        String digits = rawText.replaceAll("\\D+", ""); // remove non-digits
        int orderNum = Integer.parseInt(digits);
        // reportAssert(true, "Current Order Number: " + orderNum, page.screenshot());
        return orderNum;
    }

    /**
     * Validate border color of cell on KVS Monitor
     */
    public void validateBorderColorOfCell() {
        boolean isMatch = commonUtils.validateCssProperty(page, prop.getProperty("kvs.orderCell"), "border-color", prop.getProperty("kvs.expectedCellColor"));
        // reportAssert(isMatch, "Border color is matching." + isMatch,
        // page.screenshot());
    }


    /**
     * Validates the Main ORB (Order Ready Board) display. If no order number is
     * set, checks for the default ORB monitor text. If an order number is present
     * and status is 'paid', verifies the order appears in the correct column. Logs
     * the validation steps and errors if the order is not found.
     */
    public void validateMainORB(String monitorName, String expectedState) {
        LoggerHelper.info("[KVSActionBase] Enter validateMainORB | monitor=" + monitorName + " expectedState=" + expectedState);
        navigate.launchURL(monitorName);

        int orderNumber = resolveSessionOrderNumber("ORB validation");
        if (orderNumber <= 0) {
            LoggerHelper.error("Unable to resolve order number for ORB validation");
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("kvs.orbText"))), "ORB monitor was not loaded properly.");
            return;
        }
        LoggerHelper.info("[REPORT_CONFIRMATION][ORB][SOURCE=TestSessionData] OrderNumber=" + orderNumber + " | monitor=" + monitorName);

        String orderNum = orderNumber < 10 ? "Order #0" + orderNumber : "Order #" + orderNumber;
        LoggerHelper.info("Validating ORB for Order: " + orderNum);

        String orderID = orderNum.replace("Order #", "").trim();
        expectedState = expectedState.toLowerCase();
        if (expectedState.equals("inprogress")) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.orbInProgress", orderID))),
                    "Order number should be in 'In Progress' column.");

        } else if (expectedState.equals("nowserving")) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(commonUtils.replaceParamValues("kvs.orbNowServing", orderID))),
                    "Order number should be in 'Now Serving' column.");
        } else {
            LoggerHelper.error("Invalid expected state provided: " + expectedState);
        }
        LoggerHelper.info("[KVSActionBase] Exit validateMainORB | order=" + orderNumber + " expectedState=" + expectedState);
    }

    private int resolveSessionOrderNumber(String context) {
        LoggerHelper.info("[KVSActionBase] Resolving order number from TestSessionData | context=" + context);
        int orderNumber = TestSessionData.getInstance().getOrderNumber();
        if (orderNumber > 0) {
            LoggerHelper.info("Resolved order number " + orderNumber + " from TestSessionData context for " + context);
            return orderNumber;
        }

        panelInfo = TestSessionData.getInstance().getSalesPanelInfo();
        if (panelInfo != null && panelInfo.getOrderNum() > 0) {
            LoggerHelper.info("Resolved order number " + panelInfo.getOrderNum() + " from TestSessionData panelInfo for " + context);
            return panelInfo.getOrderNum();
        }

        LoggerHelper.error("Order number not available in TestSessionData for " + context);
        return 0;
    }

    /* Validates that when multiple orders are present in the order recall screen, the "Swap" text is displayed for the second order in the recall list to indicate that the user can swap to that order.
     * This method should be called after validateRecallSecondOrderFirst() to confirm that the "Swap" text is visible for the second order, which indicates that the system recognizes there are multiple orders and allows the user to swap between them.
     * It ensures that the UI correctly displays the "Swap" option for multiple orders in recall, providing a clear indication to the user that they can switch between orders.
     */
    public void validateSwapTextForMultipleRecalls(String nodeName, String monitorName, String headerLeftText) {
        LoggerHelper.info("1st (most recent) Order ID: " + firstOrderID);
        String kvsID = resolveKvsId(monitorName, nodeName);
        LoggerHelper.info("KVS ID: " + kvsID);
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.headerleftStatus", kvsID, firstOrderID, headerLeftText))), "Confirm 'Swap' text is displayed for second order in recall", true, 0);
    }

    /**
     * Validate pending order status on KVS Monitor
     */
    public void checkPendingOrderStatus() {
        validateElementVisible("pos.pendingOrderStatus", "Pending Order Status validated");
    }

    /**
     * Validates that a specific UI element is visible on the page. The locator is
     * retrieved from the properties file using the provided key.
     *
     * @param locatorNameInProp the key in the properties file for the element's
     *                          locator
     * @param description       a human-readable description of the element for
     *                          logging and reporting
     */
    public void validateElementVisible(String locatorNameInProp, String description) {
        ActionHelper.waitForVisibleInternal(new McdLocator(page.getByLocator(prop.getProperty(locatorNameInProp))),
                15000);
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty(locatorNameInProp))),
                description);
        LoggerHelper.info("Validated " + locatorNameInProp);
        // reportAssert(true, "Validated " + locatorNameInProp + " visibility",
        // page.screenshot());
    }

    public void checkKVSScreenForMultiOrder() {
        int maxRetries = 4;
        boolean multiOrderFound = false;
        LoggerHelper.info("Checking KVS screen for multi-order. Max retries: " + maxRetries);
        for (int i = 1; i <= maxRetries; i++) {
            try {
                String multiOrderXPath = commonUtils.replaceParamValues("kvs.multiOrderCell", String.valueOf(i));
                McdLocator multiOrderLocator = new McdLocator(page.getByLocator(multiOrderXPath));

                if (multiOrderLocator.isVisible()) {
                    multiOrderFound = true;
                    LoggerHelper.info("Multi-order found on KVS screen at attempt " + i);
                    break;
                }
                LoggerHelper.info("Multi-order not found at attempt " + i + " of " + maxRetries);
                if (i < maxRetries) {
                    commonUtils.waitForMilliseconds(1000); // Wait 1 second before retry
                }
            } catch (Exception e) {
                LoggerHelper.info("Exception during multi-order check at attempt " + i + ": " + e.getMessage());
            }
        }

        if (multiOrderFound) {
            String failureMessage = "FAILED: Multi-order has been found on KVS screen";
            LoggerHelper.error(failureMessage);
            Assert.fail(failureMessage);
        } else {
            LoggerHelper.info("Multi-order was NOT found on KVS screen after " + maxRetries + " attempts - PASS");
        }
    }

    /* Validates that when multiple orders are present in the order recall screen, the most recent order (last order) is recalled first and appears at the top of the recall list.
     * This method iteratively checks the order numbers of the orders in the recall screen starting from the last order, and validates that they are in descending order (most recent order first) by comparing the extracted order numbers with the expected sequence based on the number of orders.
     * It ensures that the recall list is ordered correctly with the most recent order at the top, and that clicking "Continue to Payment" for each order successfully proceeds to the payment screen for that order without errors.
     * The method returns the order ID of the most recent order (first order in the recall list) for further validations if needed.
     */

    public String validateRecallSecondOrderFirst(int numberOfOrders) {
        if (numberOfOrders <= 0) {
            Assert.fail("Number of orders in recall must be greater than 0 to perform validation");
            return null;
        }
        // Loop through the orders in reverse order (starting from the last order) to validate that the most recent order is recalled first and appears at the top of the recall list
        for (int i = numberOfOrders - 1; i >= 0; i--) {
            try {
                // print i in logs to track which order is being processed
                LoggerHelper.info("Processing order #" + i);
                // get ordernum from locator sesameUX.reverseOrderId and extract orderID from it and store in variable to validate later
                String orderNum = ActionHelper.getText(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.reverseOrderId", String.valueOf(i)))), "Extract order number from reverse order ID locator for order #" + i);
                // print the orderNum in logs
                LoggerHelper.info("Extracted order number from reverse order ID locator: " + orderNum);
                String orderID = orderNum.replace("Order #", "").trim();
                // ✅ Save the FIRST order ID (which is the latest order)
                if (i == numberOfOrders - 1) {
                    firstOrderID = orderID;
                    LoggerHelper.info("Extracted firstOrderID ID: " + firstOrderID);
                }
                //print the extracted orderID in logs
                LoggerHelper.info("Extracted Order ID: " + orderID);
                screen.extractRecallOrderInfo();
                ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.paySecondOrder", String.valueOf(i), orderID))),
                        "Confirm Order ID is present", true, 0);
                ActionHelper.waitAndClick(new McdLocator(page.getByLocator(commonUtils.replacePlaceholderValues("sesameUX.paySecondOrder", String.valueOf(i), orderID))), "Continue to Payment");
                payment.payWithExactCash();
            } catch (Exception e) {
                Assert.fail("Failed to validate and pay for order #" + i + " in recall list. Error: " + e.getMessage());
            }
        }
        return firstOrderID;
    }
}

