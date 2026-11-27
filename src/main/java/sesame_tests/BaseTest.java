package sesame_tests;


import helperMethods.*;
import helperMethods.interfaces.IKVSAction;
import helperMethods.interfaces.IMobileOrderAction;
import helperMethods.interfaces.IPromotionAction;
import helperMethods.interfaces.IPaymentAction;
import helperMethods.interfaces.ICustomizationAction;
import helperMethods.interfaces.IScreenAction;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import sesame_library.KVSAction.KVSActionBase;
import sesame_library.KVSAction.KVSActionFactory;
import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.KVSAction.KVSKeywords;
import helperMethods.interfaces.INavigationAction;
import helperMethods.interfaces.IOrderAction;
import sesame_library.NavigationAction.NavigationKeywords;
import sesame_library.NavigationAction.NavigationActionFactory;
import sesame_library.OrderAction.OrderActionBase;
import sesame_library.OrderAction.OrderKeywords;
import sesame_library.OrderAction.OrderActionFactory;
import sesame_library.PaymentAction.PaymentActionBase;
import sesame_library.PaymentAction.PaymentActionFactory;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.CustomizationAction.CustomizationActionFactory;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;
import sesame_library.PromotionAction.PromotionActionBase;
import sesame_library.PromotionAction.PromotionActionFactory;
import sesame_library.MobileOrderAction.MobileOrderActionBase;
import sesame_library.MobileOrderAction.MobileOrderActionFactory;
import sesame_library.ScreenAction.ScreenActionBase;
import sesame_library.ScreenAction.ScreenActionFactory;
import java.util.Properties;


/**
 * BaseTest - Common setup and teardown for all test classes
 * Provides common properties, components, and lifecycle methods
 */
public abstract class BaseTest {
    protected Properties prop = new Properties();
    protected String market;

    /**
     * Get market for this test controller. Override in subclasses.
     */
    protected abstract String getMarket();

    // XML parameter marker used to decide whether to fall back to getMarket().
    private static final String DEFAULT_MARKET_PLACEHOLDER = "__DEFAULT_MARKET__";

    // Components - initialized once in setupEnv
    protected IOrderAction order;
    protected INavigationAction navigate;
    protected IPaymentAction payment;
    protected ICustomizationAction customization;
    protected IPromotionAction promotion;
    protected IMobileOrderAction mobileOrder;
    protected IScreenAction screen;
    protected IKVSAction kvs;


    /**
     * Setup environment before test suite execution
     * - Loads properties
     * - Initializes Playwright
     * - Initializes page launcher and order action components
     * - Creates extent report
     */
    @BeforeSuite(alwaysRun = true)
    @Parameters({ "market" })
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

            LoggerHelper.info("Setting up environment for market"+market);
            this.market = market;
            prop = PropertiesFactory.loadProperties(market);
            LoggerHelper.info("Loaded properties for market: " + market + " with fallback to global.properties");

            // Initialize Playwright with market parameter to determine Legacy vs SesameUX mode
            PlaywrightManager.getInstance().startPlaywrightSession(market);

            // Initialize components
            order = OrderActionFactory.getInstance(prop, market);
            navigate = NavigationActionFactory.getInstance(prop, market);
            payment = PaymentActionFactory.getInstance(prop, market);
            customization = CustomizationActionFactory.getInstance(prop, market);
            promotion = PromotionActionFactory.getInstance(prop, market);
            mobileOrder = MobileOrderActionFactory.getInstance(prop, market);
            screen = ScreenActionFactory.getInstance(prop, market);
            kvs = KVSActionFactory.getInstance(prop, market);

            // Create report with test-specific name
            POSActionsBase page = POSActionsFactory.getInstance(prop, market);
            page.closeCashDrawer("fc");
            page.closeCashDrawer("cs");
            LoggerHelper.createReport(getReportName(), getReportFileName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Initialize per-test thread context before each method execution.
     */
    @BeforeMethod(alwaysRun = true)
    public void initTestSessionContext() {
        TestSessionData.getInstance().clear();
        LoggerHelper.info("TestSessionData context initialized for current test thread");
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
            if ("us-postmvp".equalsIgnoreCase(market)) {
                INavigationAction navigationActionBase = NavigationActionFactory.getInstance(prop, market);
                navigationActionBase.cleanUp(getCleanupMode());
            } else {
                POSActionsBase page = POSActionsFactory.getInstance(prop, market);
                page.cleanUp(getCleanupMode());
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
        TestSessionData.getInstance().clearAll();
        LoggerHelper.generateReport();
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
}




