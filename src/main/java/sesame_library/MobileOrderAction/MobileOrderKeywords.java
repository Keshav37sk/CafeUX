package sesame_library.MobileOrderAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.NavigationAction.NavigationKeywords;

import java.util.Properties;

/**
 * The {@code NavigationActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class MobileOrderKeywords {
    private static final Logger LOGGER = Logger.getLogger(NavigationKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected MobileOrderActionBase mobileOrderActionBase;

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
        mobileOrderActionBase = new MobileOrderActionBase(prop, market);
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
        mobileOrderActionBase.enterNumberOnNumPad("123");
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
}