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
public class POSOperationsUK extends POSOperationsBase {
    private static final Logger LOGGER = Logger.getLogger(POSOperationsBase.class);
    McdPage page;
    private final Properties prop;
    private final CommonUtils commonUtils;

    /**
     * Constructor that initializes the property file
     * @param prop Property object
     */
    public POSOperationsUK(Properties prop) {
        super(prop);
        LOGGER.info("Initializing POSOperations");
        this.prop = prop;
        this.commonUtils = new CommonUtils(prop);
        this.page = PlaywrightManager.getInstance().getPage();
    }

    /**
     * login method for different cashier types.
     * @param loginTypeProperty Property key for the login type (optional, can be "" (Empty String) for Front Counter)
     * @param isFrontCounter    true if Front Counter, false if Drive Thru
     */
    @Override
    public void loginCashier(String loginTypeProperty, boolean isFrontCounter) {
        ActionHelper.waitAndClickOptionsTimeout(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierBtn"))), "Log In Cashier Button",2000);
        LOGGER.info("Clicked on 'Log In Cashier' button");
        if (!isFrontCounter && loginTypeProperty.length() > 0) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty(loginTypeProperty))), "Register Type Selection");
        } else {
            LOGGER.info("Cashier Login Prompt Not Visible");
        }
        LOGGER.info("Enter Employee Time card Number");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.numpad3"))), "Numpad 3");
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(returnID("enter"))), "Enter Button");
        LOGGER.info("Clicked on 'Enter' button");
        if (isFrontCounter || ("cs.loginType".equals(loginTypeProperty) && loginTypeProperty.length() > 0)) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.managerMenuNumpadEnter"))), "Numpad Enter");
            LOGGER.info("Clicked on 'Numpad Enter' button");
        }
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierConfirmYes"))), "Yes Button");
        LOGGER.info("Clicked on 'Yes' button");
        handleTSEErrorPopUp();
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
        ActionHelper.waitAndAssertTrue(new McdLocator(page.getByLocator(prop.getProperty("pos.refundSmartReminder"))), "Refund Smart Reminder message not displayed correctly.");
    }

    /**
     * Tenders the refund using the specified refund type.
     * Validates the presence of the refund tender popup before proceeding.
     * @param refundType The type of refund tender (e.g., "cash", "cancel")
     */
    @Override
    public void tenderRefund(String refundType) {
        ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.cashierConfirmYes"))), "Confirmation Yes Button");
        if (refundType.equalsIgnoreCase("cash")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.tenderRefund"))), refundType + " Button");
        } else if (refundType.equalsIgnoreCase("cancel")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.cancelRefundPopUpBtn"))), refundType + " Button");
        } else {
            // TODO: Implement refund handling for non-cash (cashless) transactions
        }
    }

    /**
     * Handle Fullreceipt popup - Overridden for UK Market.
     */
    @Override
    public void receiptPopUp(String receiptType) {
        ActionHelper.waitForSpecifiedVisibility(new McdLocator(page.getByText(prop.getProperty("pos.receiptPopUp"))), "Receipt Popup ", true, 0);
        if (receiptType.equalsIgnoreCase("Yes")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.buttonYes"))), "Full Receipt is Required");
        } else if (receiptType.equalsIgnoreCase("No")) {
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.buttonNo"))), "Full Receipt is Not Required");
        } else {
            LOGGER.info("Receipt PopUp is Not Visible");
        }
    }
}
