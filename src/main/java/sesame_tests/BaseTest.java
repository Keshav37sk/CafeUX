package sesame_tests;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import sesame_library.AuthenticationAction.AuthenticationActionBase;
import sesame_library.AuthenticationAction.AuthenticationActionFactory;
import sesame_library.LaunchPageAction.PageLauncherBase;
import sesame_library.LaunchPageAction.PageLauncherFactory;
import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.NavigationAction.NavigationActionFactory;
import sesame_library.OrderAction.OrderActionBase;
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
 *
 * Supports multiple property file strategies:
 * - Default: uses PropertiesFactory for market-aware property loading
 * - Custom: override getPropertiesFilePath() to use a custom property file
 *   that overrides global.properties
 */
public abstract class BaseTest {
    protected String FILE_PATH = "src/main/resources/configProperties/us.properties";
    protected Properties prop = new Properties();
    protected String market = "US";

    // Components - initialized once in setupEnv
    protected PageLauncherBase launch;
    protected OrderActionBase order;
    protected NavigationActionBase navigate;
    protected PaymentActionBase payment;
    protected AuthenticationActionBase authentication;
    protected CustomizationActionBase customization;
    protected PromotionActionBase promotion;
    protected MobileOrderActionBase mobileOrder;
    protected ScreenActionBase screen;

    /**
     * Get the properties file path for this test.
     * Override this method to use a custom properties file path.
     * Default implementation returns FILE_PATH.
     *
     * @return The path to the properties file to load
     */
    protected String getPropertiesFilePath() {
        return FILE_PATH;
    }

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
            String propertiesFilePath = getPropertiesFilePath();
            prop = PropertiesFactory.loadPropertiesFromFile(propertiesFilePath);
            LoggerHelper.info("Loaded properties from: " + propertiesFilePath + " with fallback to global.properties");

            // Initialize Playwright
            PlaywrightManager.getInstance().startPlaywrightSession();

            // Initialize components
            launch= PageLauncherFactory.getInstance(prop, market);
            order = OrderActionFactory.getInstance(prop, market);
            navigate = NavigationActionFactory.getInstance(prop, market);
            payment = PaymentActionFactory.getInstance(prop, market);
            authentication = AuthenticationActionFactory.getInstance(prop, market);
            customization = CustomizationActionFactory.getInstance(prop, market);

            promotion = PromotionActionFactory.getInstance(prop, market);
            mobileOrder = MobileOrderActionFactory.getInstance(prop, market);
            screen = ScreenActionFactory.getInstance(prop, market);
            // Create report with test-specific name
            LoggerHelper.createReport(getReportName(), getReportFileName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Cleanup after each test method
     * - Logs cleanup action
     * - Cleans up order taking state
     */
    @AfterMethod(alwaysRun = true)
    public void cleanTest() {
        try {
            LoggerHelper.info("Cleaning up tests");
            POSActionsBase page = POSActionsFactory.getInstance(prop, market);
            page.cleanUp(getCleanupMode());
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
     * @return Report name
     */
    protected abstract String getReportName();

    /**
     * Get the report file name for the test suite
     * Override in subclasses to provide custom report file names
     * @return Report file name
     */
    protected abstract String getReportFileName();

    /**
     * Get the cleanup mode for the test suite
     * Default is "OT" (Order Taking)
     * Override in subclasses if different cleanup mode is needed
     * @return Cleanup mode
     */
    protected String getCleanupMode() {
            return "OT";
    }
}
