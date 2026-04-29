package sesame_tests;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import helperMethods.TestSessionData;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import sesame_library.AuthenticationAction.AuthenticationActionBase;
import sesame_library.AuthenticationAction.AuthenticationActionFactory;
import sesame_library.KVSAction.KVSActionBase;
import sesame_library.KVSAction.KVSActionFactory;
import sesame_library.LaunchPageAction.PageLauncherBase;
import sesame_library.LaunchPageAction.PageLauncherFactory;
import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.NavigationAction.NavigationActionBaseOrchestrator;
import sesame_library.NavigationAction.NavigationActionFactory;
import sesame_library.OrderAction.OrderActionBase;
import sesame_library.OrderAction.OrderActionBaseOrchestrator;
import sesame_library.OrderAction.OrderActionFactory;
import sesame_library.PaymentAction.PaymentActionBase;
import sesame_library.PaymentAction.PaymentActionFactory;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.CustomizationAction.CustomizationActionFactory;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;
import sesame_library.PromoItemAction.PromotionItemActionBase;
import sesame_library.PromoItemAction.PromotionItemActionFactory;
import sesame_library.PromotionAction.PromotionActionBase;
import sesame_library.PromotionAction.PromotionActionFactory;
import sesame_library.MobileOrderAction.MobileOrderActionBase;
import sesame_library.MobileOrderAction.MobileOrderActionFactory;
import sesame_library.ScreenAction.ScreenActionBase;
import sesame_library.ScreenAction.ScreenActionFactory;
import sesame_library.VoidItemAction.VoidItemActionBase;
import sesame_library.VoidItemAction.VoidItemActionFactory;

import java.util.Properties;


/**
 * BaseTest - Common setup and teardown for all test classes
 * Provides common properties, components, and lifecycle methods
 */
public abstract class BaseTest {
    protected Properties prop = new Properties();
    protected String market = "US";

    // Components - initialized once in setupEnv
//    protected PageLauncherBase launch;
//    protected OrderActionBase order;
//    protected NavigationActionBase navigate;
//    protected PaymentActionBase payment;
//    protected AuthenticationActionBase authentication;
//    protected CustomizationActionBase customization;
//    protected PromotionActionBase promotion;
//    protected MobileOrderActionBase mobileOrder;
//    protected ScreenActionBase screen;
//    protected VoidItemActionBase voidItem;
//    protected PromotionItemActionBase promoItem;
//    protected KVSActionBase kvs;
    protected NavigationActionBaseOrchestrator NAVIGATE;
    protected OrderActionBaseOrchestrator ORDER;


    /**
     * Setup environment before test suite execution
     * - Loads properties
     * - Initializes Playwright
     * - Initializes page launcher and order action components
     * - Creates extent report
     */
    @BeforeSuite(alwaysRun = true)
    public void setupEnv() {
        try {
            prop = PropertiesFactory.loadProperties(market);
            LoggerHelper.info("Loaded properties for market: " + market + " with fallback to global.properties");

            // Initialize Playwright
            PlaywrightManager.getInstance().startPlaywrightSession();

            // Initialize components
//            launch= PageLauncherFactory.getInstance(prop, market);
//            order = OrderActionFactory.getInstance(prop, market);
//            navigate = NavigationActionFactory.getInstance(prop, market);
//            payment = PaymentActionFactory.getInstance(prop, market);
//            authentication = AuthenticationActionFactory.getInstance(prop, market);
//            customization = CustomizationActionFactory.getInstance(prop, market);
//            promotion = PromotionActionFactory.getInstance(prop, market);
//            mobileOrder = MobileOrderActionFactory.getInstance(prop, market);
//            screen = ScreenActionFactory.getInstance(prop, market);
//            voidItem = VoidItemActionFactory.getInstance(prop, market);
//            promoItem = PromotionItemActionFactory.getInstance(prop, market);
//            kvs = KVSActionFactory.getInstance(prop, market);
            NAVIGATE = new NavigationActionBaseOrchestrator(prop, market);
            ORDER = new OrderActionBaseOrchestrator(prop, market);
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
     * Cleanup after each test method
     * - Logs cleanup action
     * - Cleans up order taking state
     * - Clears TestSessionData for next test
     */
    @AfterMethod(alwaysRun = true)
    public void cleanTest() {
        try {
            LoggerHelper.info("Cleaning up tests");
            POSActionsBase page = POSActionsFactory.getInstance(prop, market);
            page.cleanUp(getCleanupMode());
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
