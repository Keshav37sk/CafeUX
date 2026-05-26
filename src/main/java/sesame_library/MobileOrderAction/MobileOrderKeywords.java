package sesame_library.MobileOrderAction;


import actions.McdLocator;
import helperMethods.ActionHelper;
import helperMethods.interfaces.IMobileOrderAction;
import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.NavigationAction.NavigationKeywords;

import java.util.Properties;

/**
 * The {@code MobileOrderKeywords} class provides keyword-level actions for McDonald's
 * mobile order and loyalty validation flows.
 * It initializes the required page and action helpers, then exposes reusable methods
 * that execute specific UX POS test scenarios such as opening loyalty entry, validating
 * loyalty code behavior, and interacting with the MyM button.
 * Each method maps to a test case and performs the validations needed to confirm the
 * expected mobile-order or loyalty behavior.
 */
public class MobileOrderKeywords {
    private static final Logger LOGGER = Logger.getLogger(MobileOrderKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IMobileOrderAction mobileOrderActionBase;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public MobileOrderKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        mobileOrderActionBase = MobileOrderActionFactory.getInstance(prop, market);
    }

    /**
     * * - **[BBI-T9391](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9391)**
     * *
     * UX POS - Validate Enter button is disabled on entering less than 4 digits of Loyalty code.
     * This test case ensures that when less than 4 digits are entered in the Loyalty code field, the Enter button remains disabled and the user cannot proceed.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying the button state for different input lengths.
     */
    public void validateEnterButtonDisabledForShortLoyaltyCode() {
        LoggerHelper.info("Starting : BBI-T9391 - UX POS - Validate Enter button is disabled on entering less than 4 digits of Loyalty code");
        mobileOrderActionBase.clickEnterMobileLoyaltyCodeButton();
        mobileOrderActionBase.enterNumberOnNumPad(prop.getProperty("data.invalidCode"));
        mobileOrderActionBase.validateLoyaltyMobileOrderModel(true, false);
        LoggerHelper.pass("Completed : BBI-T9391 - UX POS - Validate Enter button is disabled on entering less than 4 digits of Loyalty code passed successfully");
    }

    /**
     * - **[BBI-T9385](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9385)**
     * *
     * Validates the "MyM" button on the UX POS interface. This test case ensures that the "MyM" button is displayed and functions as expected according to the requirements.
     */
    public void validateMyMButtonAndClick() {
        LoggerHelper.info("Starting : BBI-T9385 - UX POS - Validate MyM button");
        mobileOrderActionBase.clickMyMMenuButton();
        mobileOrderActionBase.validateLoyaltyMobileOrderModel(false, false);
        LoggerHelper.pass("Completed : BBI-T9385 - UX POS - Validate MyM button");
    }

    /**
     * Finalize mobile order payment for Drive Thru.
     */
    public void finalizeMobileOrderPaymentDT() {
        LoggerHelper.info("Starting : Finalize Mobile Order Payment DT");
        mobileOrderActionBase.finalizeMobileOrderPaymentDT();
        LoggerHelper.pass("Completed : Finalize Mobile Order Payment DT");
    }

    /**
     * Validates the error message displayed when an invalid loyalty code is entered.
     * This method verifies that:
     * - An error message appears when an invalid loyalty code is submitted
     * - The error message is continuously visible for the expected duration
     * - The loyalty code window can be closed after the error is displayed
     * The validation uses a continuous presence check to handle any timing issues
     * with the error message popup appearance.
     */
    public void validateInvalidLoyaltyCodeErrorMessage() {
        LoggerHelper.info("Starting : Validate Invalid Loyalty Code Error Message");
        mobileOrderActionBase.validateInvalidLoyaltyCodeErrorMessage();
        LoggerHelper.pass("Completed : Validate Invalid Loyalty Code Error Message - Error message displayed and dismissed successfully");
    }
}

