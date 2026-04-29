package SesameUXCTR;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import helperMethods.TestSessionData;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import sesame_library.CustomizationAction.CustomizationBBIController;
import sesame_library.KVSAction.KVSBBIController;
import sesame_library.NavigationAction.NavigationBBIController;
import sesame_library.OrderAction.OrderBBIController;
import sesame_library.POSActionsBase;
import sesame_library.POSActionsFactory;
import sesame_library.PaymentAction.PaymentBBIController;
import sesame_library.PromotionAction.PromotionBBIController;
import sesame_library.ScreenAction.ScreenBBIController;

import java.util.Properties;


/**
 * BaseTestController serves as the foundational class for all test controllers in the Sesame test suite.
 * It provides common setup and teardown functionality, initializes BBI controllers, and manages test session data.
 * Test classes can extend this base class to inherit these functionalities and focus on test-specific logic.
 */
public abstract class BaseTestController {
    protected Properties prop = new Properties();
    protected String market = "US";

    // BBI Controllers
    protected NavigationBBIController NAVIGATE;
    protected OrderBBIController ORDER;
    protected CustomizationBBIController CUSTOMIZATION;
    protected KVSBBIController KVS;
    protected PaymentBBIController PAYMENT;
    protected PromotionBBIController PROMOTION;
    protected ScreenBBIController SCREEN;
    // Extract commonly used properties for test methods
    String nodeOT ;
    String nodeCS;
    String nodeFC ;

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

            // Initialize BBI Controllers
            NAVIGATE = new NavigationBBIController(prop, market);
            ORDER = new OrderBBIController(prop, market);
            CUSTOMIZATION = new CustomizationBBIController(prop, market);
            KVS = new KVSBBIController(prop, market);
            PAYMENT = new PaymentBBIController(prop, market);
            PROMOTION = new PromotionBBIController(prop, market);
            SCREEN = new ScreenBBIController(prop, market);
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
     * Loads test data for the test class. Override this in each test class to load specific test data.
     */
    protected void loadTestData() {
        nodeOT = prop.getProperty("data.nodeOT");
        nodeCS = prop.getProperty("data.nodeCS");
        nodeFC = prop.getProperty("data.nodeFC");
        // lane1 assignment removed from base; should be set in test class if needed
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
