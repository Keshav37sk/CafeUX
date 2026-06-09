package sesame_legacy_library.KVSAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IKVSAction;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * Legacy KVSKeywords — orchestrates KVS validation and serve operations
 * using the legacy library implementation.
 */
public class KVSKeywordsLegacy {
    private static final Logger LOGGER = Logger.getLogger(KVSKeywordsLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IKVSAction kvsAction;

    public KVSKeywordsLegacy(Properties prop, String market) {
        LOGGER.info("Initializing KVSKeywordsLegacy");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode("KVS");
        this.commonUtils = new CommonUtils(prop);
        this.kvsAction = KVSActionFactoryLegacy.getInstance(prop, market);
    }

    /**
     * Validates general KVS information for the given node, monitor, and expected status.
     * @param nodeName    The POS node name (e.g. "FC", "OT").
     * @param monitorName The KVS monitor name (e.g. "MFY1", "FCX1").
     * @param status      The expected order status (e.g. "Paid").
     */
    public void validateKVSGeneralInformation(String nodeName, String monitorName, String status) {
        LoggerHelper.info("KVS Validate General Information - Node: " + nodeName + ", Monitor: " + monitorName + ", Status: " + status);
        kvsAction.kvsValidateGeneralInformation(nodeName, monitorName, status);
        LoggerHelper.pass("KVS validation passed for node: " + nodeName + ", monitor: " + monitorName);
    }

    /**
     * Serves an order on the specified KVS monitor.
     * @param monitor The monitor identifier (e.g. "kvs", "fcx").
     */
    public void serveOrder(String monitor) {
        LoggerHelper.info("Serving order on monitor: " + monitor);
        kvsAction.serveOrder(monitor);
        LoggerHelper.pass("Order served successfully on monitor: " + monitor);
    }

    /**
     * Validates the mini ORB display.
     * @param monitorName The ORB monitor name (e.g. "MiniOrb").
     */
    public void orbMiniValidation(String monitorName) {
        LoggerHelper.info("Validating Mini ORB on monitor: " + monitorName);
        kvsAction.miniOrbValidation(monitorName, "InProgress");
        LoggerHelper.pass("Mini ORB validation passed for monitor: " + monitorName);
    }

    /**
     * Validates KVS screen is displayed.
     */
    public void validateKVSScreenDisplayed() {
        LoggerHelper.info("Validating KVS screen is displayed");
        kvsAction.validateKVSScreenDisplayed();
        LoggerHelper.pass("KVS screen is displayed");
    }

    /**
     * Validates order status on KVS.
     * @param orderNumber The order number to validate.
     * @param status      The expected status.
     */
    public void validateOrderStatus(String orderNumber, String status) {
        LoggerHelper.info("Validating order status - Order: " + orderNumber + ", Status: " + status);
        kvsAction.validateOrderStatus(orderNumber, status);
        LoggerHelper.pass("Order status validation passed");
    }

    /**
     * Validates border color of KVS cell.
     */
    public void validateBorderColorOfCell() {
        LoggerHelper.info("Validating border color of KVS cell");
        kvsAction.validateBorderColorOfCell();
        LoggerHelper.pass("Border color validation passed");
    }

    /**
     * Checks pending order status on KVS.
     */
    public void checkPendingOrderStatus() {
        LoggerHelper.info("Checking pending order status");
        kvsAction.checkPendingOrderStatus();
        LoggerHelper.pass("Pending order status check passed");
    }

    /**
     * Validates swap text for multiple recalls.
     * @param nodeName       The node name.
     * @param monitorName    The monitor name.
     * @param headerLeftText The expected header left text.
     */
    public void validateSwapTextForMultipleRecalls(String nodeName, String monitorName, String headerLeftText) {
        LoggerHelper.info("Validating swap text for multiple recalls - Node: " + nodeName + ", Monitor: " + monitorName);
        kvsAction.validateSwapTextForMultipleRecalls(nodeName, monitorName, headerLeftText);
        LoggerHelper.pass("Swap text validation passed");
    }

    /**
     * Validates an element is visible on KVS.
     * @param locatorNameInProp The property key for the locator.
     * @param description       Description of the element.
     */
    public void validateElementVisible(String locatorNameInProp, String description) {
        LoggerHelper.info("Validating element visible: " + description);
        kvsAction.validateElementVisible(locatorNameInProp, description);
        LoggerHelper.pass("Element visible validation passed: " + description);
    }
    public void ORBValidation(String monitorName, String expectedStatus) {
        LoggerHelper.info("Validating ORB on monitor: " + monitorName + " with expected status: " + expectedStatus);
        kvsAction.validateORB(monitorName, expectedStatus);
        LoggerHelper.pass("ORB validation passed for monitor: " + monitorName);
    }

    /**
     * Reads route info from the POS sales panel and launches the correct KVS node (MFY1 or MFY2).
     * Call this instead of launch.launchPos("MFY1") when routing is dynamic.
     * @return The resolved KVS node name ("MFY1" or "MFY2").
     */
    public void launchKvsFromSalesPanel() {
        LoggerHelper.info("Determining KVS node from sales panel route info...");
        String kvsNode = ((KVSActionBaseLegacy) kvsAction).launchKvsBasedOnSalesPanel();
        LoggerHelper.pass("Launched KVS node based on sales panel: " + kvsNode);
    }

    public void serveKVSNextOrder(){
        LoggerHelper.info("Serving KVS mfy Order is served");
        kvsAction.serveKVSNext();
        LoggerHelper.pass("KVS mfy Order is served");
    }

    /**
     * Validates the KVS Next order screen for products, packaging type, and monitor-specific fields.
     * @param expectedProducts Comma-separated list of expected product names (e.g., "Big Mac,Fries")
     * @param expectedPackaging Expected packaging type: "BYO" (Bring Your Own), "REUSABLE", or "SINGLE_USE"
     * @param monitorName KVS monitor name (e.g., "MFY", "MFY1", "FCX", "FCX1")
     * @param status Expected order status (e.g., "Paid") - applicable for FCX, DTR, DTP, DLV monitors only. Pass null or empty string for MFY monitors.
     */
    public void validateKVSNextOrder(String expectedProducts, String expectedPackaging, String monitorName, String status){
        LoggerHelper.info("Validating KVS Next Order - Products: " + expectedProducts + ", Packaging: " + expectedPackaging + ", Monitor: " + monitorName + ", Status: " + status);
        kvsAction.validateKVSNext(expectedProducts, expectedPackaging, monitorName, status);
        LoggerHelper.pass("Validated KVS Next order successfully");
    }

    /**
     * Validates MFY monitor order with load balancing support.
     * Checks multiple MFY monitors based on properties configuration to find and validate the order.
     * If load balancing is enabled, it will:
     * 1. Read the order number from POS sales panel
     * 2. Check each MFY monitor (MFY1, MFY2, etc.) based on configuration
     * 3. Validate the order on the monitor where it's found
     * 4. Then you can serve the order
     *
     * @param expectedProducts Comma-separated list of expected product names (e.g., "Big Mac,Fries")
     * @param expectedPackaging Expected packaging type: "BYO" (Bring Your Own), "REUSABLE", or "SINGLE_USE"
     * @param baseMonitorName Base monitor name (e.g., "MFY1") - used as starting point or if load balancing is disabled
     */
    public void validateMFYOrder(String expectedProducts, String expectedPackaging, String baseMonitorName, String sourceNodeName){
        LoggerHelper.info("Validating MFY Order with Load Balancing - Products: " + expectedProducts + ", Packaging: " + expectedPackaging + ", Base Monitor: " + baseMonitorName + ", Source Node: " + sourceNodeName);
        kvsAction.validateMFYOrderWithLoadBalancing(expectedProducts, expectedPackaging, baseMonitorName, sourceNodeName);
        LoggerHelper.pass("Validated MFY order successfully with load balancing");
    }

}

