package wayStation;

import java.util.Properties;
import java.util.logging.Level;

import actions.McdLocator;
import actions.McdPage;
import com.microsoft.playwright.options.LoadState;
import helperMethods.ActionHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

/**
 * Base class for Waystation automation flows.
 * Handles page initialization, navigation, and common actions such as login, day open, and day close.
 */
public class WaystationBase {
    private static final Logger LOGGER = Logger.getLogger(WaystationBase.class);
    String baseURL;
    McdPage page;
    Properties prop;

    /**
     * Constructs a new WaystationBase instance.
     * Initializes the Playwright page and sets the base URL from properties.
     * @param prop Properties containing configuration and locator values.
     */
    public WaystationBase(Properties prop) {
        LOGGER.info("Opening page: ");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.baseURL = prop.getProperty("pos.wayIP");
    }

    /**
     * Logs in as a manager on the Waystation page.
     * Navigates to the base URL, fills in credentials, and verifies successful login.
     */
    public void managerLogin() {
        LOGGER.info("Opening Manager page: " + baseURL);
        page.navigate(baseURL);
        LOGGER.info("Waiting for Manager Options button to be visible");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("waystation.managerOptions"))), "'Manager Options' button_text");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("waystation.loginMsg"))), "Login prompt");
        ActionHelper.waitAndFill(new McdLocator(page.getByLocator(prop.getProperty("waystation.UserID"))),
                prop.getProperty("waystation.User"), "User ID Input");
        ActionHelper.waitAndFill(new McdLocator(page.getByLocator(prop.getProperty("waystation.PwID"))),
                prop.getProperty("waystation.Pw"), "Password Input");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("waystation.loginOk"))), "Login OK Button");
        ActionHelper.waitAndAssertEquals(new McdLocator(page.getByLocator("id=btn_update")),
                prop.getProperty("waystation.updateMsg"), "Login Successful");
    }

    /**
     * Performs a forced day open operation.
     * Clicks the day open button, confirms the date prompt, and verifies the store is open.
     */
    public void dayOpenForced() {
        LOGGER.info("Day Open Forced");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("waystation.dayOpenForced"))), "Day Open all POS Forced button_text");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText("BusinessDate")), "Select date prompt not visible");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("waystation.inputDateOK"))), "Input Date OK Button");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("waystation.storeOpenMsg"))), "Store is still closed after Day Open Forced");
    }

    /**
     * Performs a forced day close operation.
     * Clicks the day close button, confirms the date prompt, and verifies the store is closed.
     */
    public void dayCloseForced() {
        LOGGER.info("Day Close Forced");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("waystation.dayCloseForced"))), "Day Close all POS Forced button_text");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText("BusinessDate")), "Select date prompt not visible");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("waystation.inputDateOK"))), "Input Date OK Button");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText("STORE CLOSED")), "Store is still closed after Day Close Forced");
    }
}