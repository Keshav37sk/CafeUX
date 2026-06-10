package SesameCTR;

import helperMethods.ComponentRouter;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import helperMethods.TestSessionData;
import helperMethods.interfaces.INavigationAction;
import org.testng.annotations.*;
import org.testng.SkipException;
import sesame_legacy_library.CustomizationAction.CustomizationKeywordsLegacy;
import sesame_legacy_library.KVSAction.KVSKeywordsLegacy;
import sesame_legacy_library.NavigationAction.NavigationKeywordsLegacy;
import sesame_legacy_library.OrderAction.OrderKeywordsLegacy;
import sesame_legacy_library.PaymentAction.PaymentKeywordsLegacy;
import sesame_legacy_library.ScreenAction.ScreenKeywordsLegacy;
import sesame_library.CustomizationAction.CustomizationKeywords;
import sesame_library.KVSAction.KVSKeywords;
import sesame_library.NavigationAction.NavigationActionFactory;
import sesame_library.MobileOrderAction.MobileOrderKeywords;
import sesame_library.NavigationAction.NavigationKeywords;
import sesame_library.OrderAction.OrderKeywords;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;
import sesame_library.PaymentAction.PaymentKeywords;
import sesame_library.PromotionAction.PromotionKeywords;
import sesame_library.ScreenAction.ScreenKeywords;

import java.util.Properties;


/**
 * BaseTestController serves as the foundational class for all test controllers in the Sesame test suite.
 * It provides common setup and teardown functionality, initializes BBI controllers, and manages test session data.
 * Test classes can extend this base class to inherit these functionalities and focus on test-specific logic.
 */
public abstract class BaseTestController {
    protected Properties prop = new Properties();
    protected String market;

    /**
     * Get market for this test controller. Override in subclasses.
     */
    protected abstract String getMarket();

    // XML parameter marker used to decide whether to fall back to getMarket().
    private static final String DEFAULT_MARKET_PLACEHOLDER = "__DEFAULT_MARKET__";

    // BBI Controllers
    protected NavigationKeywords NAVIGATE;
    protected OrderKeywords ORDER;
    protected CustomizationKeywords CUSTOMIZATION;
    protected KVSKeywords KVS;
    protected PaymentKeywords PAYMENT;
    protected PromotionKeywords PROMOTION;
    protected ScreenKeywords SCREEN;
    protected MobileOrderKeywords MOBILEORDER;
    // Extract commonly used properties for test methods
    protected String nodeOT ;
    protected String nodeCS;
    protected String nodeFC ;
    protected String nodeMFY1 ;
    protected String nodeMFY2 ;
    protected String nodeFCX;
    protected String nodeORB;
    protected String nodeDLV;
    //Legacy components
    protected NavigationKeywordsLegacy launch;
    protected OrderKeywordsLegacy order;
    protected ScreenKeywordsLegacy screen;
    protected PaymentKeywordsLegacy payment;
    protected KVSKeywordsLegacy kvs;
    protected CustomizationKeywordsLegacy customization;
    /**
     * Setup environment before test suite execution
     * - Loads properties
     * - Initializes Playwright
     * - Initializes page launcher and order action components
     * - Creates extent report
     */
    @BeforeSuite(alwaysRun = true)
    @Parameters({"market"})
    public void setupEnv(@Optional(DEFAULT_MARKET_PLACEHOLDER) String marketParam) {
        try {
            // Priority: XML parameter -> subclass market -> US
            if (marketParam != null && !DEFAULT_MARKET_PLACEHOLDER.equals(marketParam) && !marketParam.trim().isEmpty()) {
                market = marketParam;
            } else {
                market = getMarket();
            }
            if (market == null || market.trim().isEmpty()) {
                market = "US";
            }
             prop = PropertiesFactory.loadProperties(market);
            LoggerHelper.info("Loaded properties for market: " + market + " with fallback to global.properties");

            // Initialize Playwright with market parameter to determine Legacy vs SesameUX mode
            PlaywrightManager.getInstance().startPlaywrightSession(market);
            PlaywrightManager.getInstance().setActivePosNode(getCleanupMode());

            // Create report early so extent is available even if later steps fail
            LoggerHelper.createReport(getReportName(), getReportFileName());

            // Initialize legacy launcher first (lightweight, unlikely to fail)
            launch = new NavigationKeywordsLegacy(prop, market);
            order = new OrderKeywordsLegacy(prop, market);
            screen = new ScreenKeywordsLegacy(prop, market);
            payment = new PaymentKeywordsLegacy(prop, market);
            kvs = new KVSKeywordsLegacy(prop, market);
            customization = new CustomizationKeywordsLegacy(prop, market);

            // Initialize BBI Controllers
            NAVIGATE = new NavigationKeywords(prop, market);
            ORDER = new OrderKeywords(prop, market);
            CUSTOMIZATION = new CustomizationKeywords(prop, market);
            KVS = new KVSKeywords(prop, market);
            PAYMENT = new PaymentKeywords(prop, market);
            PROMOTION = new PromotionKeywords(prop, market);
            SCREEN = new ScreenKeywords(prop, market);
            MOBILEORDER = new MobileOrderKeywords(prop, market);
            // Close cash drawers via NavigationActionBase
            NAVIGATE.closeCashDrawer("fc");
            NAVIGATE.closeCashDrawer("cs");
            NAVIGATE.closeCashDrawer("ot");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("setupEnv failed: " + e.getMessage(), e);
        }
    }

    /**
     * Loads test data for the test class. Override this in each test class to load specific test data.
     */
    protected void loadTestData() {
        nodeOT = prop.getProperty("data.nodeOT");
        nodeCS = prop.getProperty("data.nodeCS");
        nodeFC = prop.getProperty("data.nodeFC");
        nodeMFY1 = prop.getProperty("data.nodeMFY1");
        nodeMFY2 = prop.getProperty("data.nodeMFY2");
        nodeFCX = prop.getProperty("data.nodeFCX");
        nodeORB = prop.getProperty("data.nodeORB");
        nodeDLV = prop.getProperty("data.nodeDLV");
        LoggerHelper.info("BaseTestController initialized for market: " + market);
        // nodeFCX assignment removed from base; should be set in test class if needed
        // Add more common test data here if needed
    }

    @BeforeTest(alwaysRun = true)
    public void setupTestData() {
        loadTestData();
    }


    /**
     * Cleanup after each test method
     * - Logs cleanup action
     * - Cleans up order taking state
     * - Clears TestSessionData for next test
     */
    @AfterMethod(alwaysRun = true)
    public void cleanTest() {
        try {
            LoggerHelper.info("Cleaning up tests");
            if (ComponentRouter.isLegacy(market)) {
                sesame_legacy_library.POSActionBaseLegacy legacyPage = new sesame_legacy_library.POSActionBaseLegacy(prop, market, getCleanupMode());
                legacyPage.cleanUp(getCleanupMode());
            } else {
                 INavigationAction navigate;
                navigate = NavigationActionFactory.getInstance(prop, market);
                navigate.cleanUp(getCleanupMode());
            }
            // Clear TestSessionData after test completes
            TestSessionData.getInstance().clear();
            LoggerHelper.info("TestSessionData cleared for next test");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Finish test suite execution
     * - Generates extent report
     */
    @AfterSuite(alwaysRun = true)
    public void finishSuite() {
        LoggerHelper.generateReport();
    }

    /**
     * Switches the active POS node and reinitializes all legacy keyword objects
     * so they pick up the new node's page context automatically.
     * Use this instead of launch.launchPos(node) whenever you need to switch
     * between POS nodes within a single test (e.g. OT → CS for recall flow).
     * @param node The POS node to switch to (e.g. "OT", "CS", "FC")
     */
    protected void switchToNode(String node) {
        launch.launchPos(node);
        // Reinitialize all action objects so this.page points to the new active node
        order = new OrderKeywordsLegacy(prop, market);
        payment = new PaymentKeywordsLegacy(prop, market);
        screen = new ScreenKeywordsLegacy(prop, market);
        customization = new CustomizationKeywordsLegacy(prop, market);
        LoggerHelper.info("Switched to node: " + node + " — all action objects refreshed");
    }

    /**
     * Get the report name for the test suite
     * Override in subclasses to provide custom report names
     *
     * @return Report name
     */
    protected abstract String getReportName();

    /**
     * Get the report file name for the test suite
     * Override in subclasses to provide custom report file names
     *
     * @return Report file name
     */
    protected abstract String getReportFileName();

    /**
     * Get the cleanup mode for the test suite
     * Default is "OT" (Order Taking)
     * Override in subclasses if different cleanup mode is needed
     *
     * @return Cleanup mode
     */
    protected String getCleanupMode() {
        return "OT";
    }

    /**
     * Skip current test when active market is not PostMVP.
     * Can be used by any subclass test that is valid only in PostMVP.
     *
     * @param testName test identifier shown in skip message
     */
    protected void runOnlyForPostMvp(String testName) {
        String activeMarket = market == null ? "" : market;
        if (!activeMarket.toLowerCase().contains("postmvp")) {
            throw new SkipException("Skipping " + testName
                    + " because active market is not PostMVP. Active market: " + activeMarket);
        }
    }
}
