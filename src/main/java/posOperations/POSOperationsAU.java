package posOperations;

import java.util.Properties;

import org.testng.log4testng.Logger;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;

/**
 * Unified class to control both Front Counter and Drive Thru operations.
 */
public class POSOperationsAU extends POSOperationsBase {
    private static final Logger LOGGER = Logger.getLogger(POSOperationsBase.class);
    McdPage page;
    Properties prop;
    private final CommonUtils commonUtils;

    /**
     * Constructor that initializes the property file
     * @param prop Property object
     */
    public POSOperationsAU(Properties prop) {
        super(prop);
        LOGGER.info("Initializing POSOperations");
        this.page = PlaywrightManager.getInstance().getPage();
        this.prop = prop;
        this.commonUtils = new CommonUtils(prop);
    }

    /**
     * login method for different cashier types.
     * @param loginTypeProperty Property key for the login type (optional, can be "" (Empty String) for Front Counter)
     * @param isFrontCounter    true if Front Counter, false if Drive Thru
     */
    @Override
    public void loginCashier(String loginTypeProperty, boolean isFrontCounter) {
        String nodeType = "";
        nodeType = (isFrontCounter) ? "pos.cashierBtn" : "pos.cashierBtnDT";
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty(nodeType))), "Cashier Login Button", 5000);
        LOGGER.info("Clicked on 'Log In Cashier' button");
        if (!isFrontCounter && loginTypeProperty.length() > 0) {
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("sesameUX.registerPopUpMsg"))), "Register type selection popup not visible");
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(loginTypeProperty))), "Register Type Selection");
        } else {
            LOGGER.info("Enter Employee Time card Number");
            ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText("Please enter Employee Timecard Number.")), "Cashier Login Prompt Not Visible");
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(returnID(prop.getProperty("sesameUX.cashierUser")))), "Cashier User ID Input");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(returnID("enter"))), "Cashier User ID Enter Button");
        LOGGER.info("Clicked on 'Enter' button");
        if (isFrontCounter || ("cs.loginType".equalsIgnoreCase(loginTypeProperty) && loginTypeProperty.length() > 0)) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMenuNumpadEnter"))), "Numpad Enter Button");
            LOGGER.info("Clicked on 'Numpad Enter' button");
        }
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("fc.cashierConfirmYes"))), "Cashier Confirm Yes Button", 5000);
        LOGGER.info("Clicked on 'Yes' button");
        if (!isFrontCounter) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("fc.backButton"))), "Back Button");
            LOGGER.info("Clicked on 'Back' button");
        }
    }

    /**
     * Initializes the refund process.
     * Navigates to special functions, selects refund, authenticates manager access,
     * and validates the Smart Reminder message.
     */
    @Override
    public void initializeRefund() {
        gotoManagerMenu();
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.refund"))), "Refund Button");
        managerAuthentication("sesameUX.managerIDMsg", "sesameUX.managerPwdMsg");
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByText(prop.getProperty("pos.refundMsg"))), "Refund Smart Reminder message not displayed correctly.");
    }

    /**
     * Tenders the refund using the specified refund type.
     * Validates the presence of the refund tender popup before proceeding.
     *
     * @param refundType The type of refund tender (e.g., "cash", "cancel")
     */
    @Override
    public void tenderRefund(String refundType) {
        if (refundType.equalsIgnoreCase("cash")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.tenderRefund"))), refundType+ " Button");
        } else {
            // TODO: Implement refund handling for non-cash (cashless) transactions
        }
    }


}
