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
public class POSOperationsCA extends POSOperationsBase {
    private static final Logger LOGGER = Logger.getLogger(POSOperationsBase.class);
    private final Properties prop;
    private final CommonUtils commonUtils;
    McdPage page;

    /**
     * Constructor that initializes the property file
     *
     * @param prop Property object
     */
    public POSOperationsCA(Properties prop) {
        super(prop);
        LOGGER.info("Initializing POSOperations");
        this.prop = prop;
        this.commonUtils = new CommonUtils(prop);
        this.page = PlaywrightManager.getInstance().getPage();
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
            ActionHelper.waitAndClick(new McdLocator(page.getByLocator(prop.getProperty("pos.tenderRefund"))), refundType + " Button");
        } else {
            // TODO: Implement refund handling for non-cash (cashless) transactions
        }
    }
}
