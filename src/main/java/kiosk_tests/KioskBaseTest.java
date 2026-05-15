package kiosk_tests;

import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.PropertiesFactory;
import kiosk_library.KioskActionsBase;
import kiosk_library.KioskActionsFactory;
import kiosk_library.NavigationAction.KioskNavigationBase;
import kiosk_library.NavigationAction.KioskNavigationFactory;
import kiosk_library.OrderAction.KioskOrderBase;
import kiosk_library.OrderAction.KioskOrderFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.util.Properties;

/**
 * Base test class for all Kiosk test classes.
 * Provides common setup, teardown, and shared component access.
 * Reuses CafeUX reporting (LoggerHelper/ExtentReports) infrastructure.
 */
public abstract class KioskBaseTest {
    protected Properties prop = new Properties();
    protected KioskActionsBase kiosk;
    protected KioskNavigationBase kioskNavigation;
    protected KioskOrderBase kioskOrder;

    @BeforeSuite(alwaysRun = true)
    @Parameters({ "market" })
    public void setupEnv(@Optional("US") String market) {
        try {
            LoggerHelper.info("Setting up Kiosk test environment");
            prop = PropertiesFactory.loadProperties(market);

            PlaywrightManager.getInstance().startPlaywrightSession(market);

            kiosk = KioskActionsFactory.getInstance(prop);
            kioskNavigation = KioskNavigationFactory.getInstance(prop);
            kioskOrder = KioskOrderFactory.getInstance(prop);

            LoggerHelper.createReport(getReportName(), getReportFileName());
            LoggerHelper.info("Kiosk test environment setup complete");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeTest() {
        LoggerHelper.info("Preparing for next Kiosk test");
    }

    @AfterMethod(alwaysRun = true)
    public void afterTest() {
        LoggerHelper.info("Kiosk test cleanup complete");
    }

    @AfterSuite(alwaysRun = true)
    public void tearDown() {
        LoggerHelper.generateReport();
        PlaywrightManager.getInstance().closePlaywrightSession();
    }

    protected abstract String getReportName();

    protected abstract String getReportFileName();
}
