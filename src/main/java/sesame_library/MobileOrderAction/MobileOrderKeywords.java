package sesame_library.MobileOrderAction;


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

    /**
     * Test Case: BBI-T9055 - UX POS - Validate "Submit Order" button
     * - **[BBI-T9055](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9055)**
     * This test case validates the "Submit Order" button functionality for mobile orders.
     * It ensures that:
     * 1. "Submit Order" button is visible and enabled after order confirmation
     * 2. Order can be submitted successfully by clicking the button
     * 3. Order details are validated after submission
     * 4. Appropriate confirmation message is displayed
     */
    public void submitMobileOrderAndValidate() {
        LoggerHelper.info("Starting test case: BBI-T9055 - UX POS - Validate 'Submit Order' button");
        mobileOrderActionBase.submitMobileOrderAndValidate();
        LoggerHelper.pass("Test case BBI-T9055 - UX POS - Validate 'Submit Order' button passed successfully");
    }

    /**
     * Test Case: BBI-T9420 - UX POS - Validate "Finalize Order" button
     * - **[BBI-T9420](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9420)**
     * This test case validates the "Finalize Order" button functionality for mobile orders in Drive Thru.
     * It ensures that:
     * 1. "Finalize Order" button is visible and enabled on the payment screen
     * 2. Order can be finalized successfully by clicking the button
     * 3. Payment processing is completed without errors
     * 4. Order is successfully tendered and completed
     */
    public void finalizeMobileOrderPaymentDT() {
        LoggerHelper.info("Starting test case: BBI-T9420 - UX POS - Validate 'Finalize Order' button");
        mobileOrderActionBase.finalizeMobileOrderPaymentDT();
        LoggerHelper.pass("Test case BBI-T9420 - UX POS - Validate 'Finalize Order' button passed successfully");
    }

    /**
     * Test Case: BBI-T9387 - UX POS - Validate "Confirm Order" button after code scan
     * - **[BBI-T9387](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9387)**
     * This test case validates the "Confirm Order" button functionality after scanning a mobile order code.
     * It ensures that:
     * 1. Mobile code can be entered successfully
     * 2. Order details are retrieved and displayed correctly
     * 3. "Confirm Order" button is enabled and clickable after code scan
     * 4. Order is submitted successfully
     */
    public void enterMobileCodeAndSubmitOrder() {
        LoggerHelper.info("Starting test case: BBI-T9387 - UX POS - Validate 'Confirm Order' button after code scan");
        mobileOrderActionBase.enterMobileCodeAndSubmitOrder(prop.getProperty("data.qtrCheese"), false);
        LoggerHelper.pass("Test case BBI-T9387 - UX POS - Validate 'Confirm Order' button after code scan passed successfully");
    }

    /**
     * Injects a predefined mobile order into the POS system for testing purposes.
     * This method simulates a mobile order that has been placed through the McDonald's mobile app
     * and is ready to be processed at the store.
     */
    public void injectMobileOrder(){
        LoggerHelper.info("Starting : Inject Mobile Order");
        mobileOrderActionBase.injectMobileOrder("storeOrder","ProdInfo.xml");
        LoggerHelper.pass("Completed : Mobile order injection completed successfully");
    }

    /**
     * Test Case: BBI-T9412 - UX - POS - Badge "Offer" icon
     * - **[BBI-T9412](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9412)**
     * This test case validates the "Offer" badge icon functionality on mobile order recall.
     * It ensures that:
     * The "Offer" badge icon is displayed when a mobile order with offers is recalled
     */
    public void ValidateRewardBadgeOfferIconOnMobileOrderRecall(){
        LoggerHelper.info("Starting test case: BBI-T9412 - UX - POS - Badge 'Offer' icon - Validate Reward Badge Offer Icon On Mobile Order Recall");
        mobileOrderActionBase.ValidateRewardBadgeOfferIconOnMobileOrderRecall();
        LoggerHelper.pass("Test case BBI-T9412 - UX - POS - Badge 'Offer' icon - Validate Reward Badge Offer Icon On Mobile Order Recall passed successfully");
    }

    /**
     * Injects a predefined mobile order into the POS system for testing purposes.
     * This method simulates a mobile order that has been placed through the McDonald's mobile app
     * and is ready to be processed at the store.
     */
    public void injectMobileOrderForOffers(){
        LoggerHelper.info("Starting : Inject Mobile Order");
        mobileOrderActionBase.injectMobileOrder("storeOrder","CTR_T107787_ProdInfo.xml");
        mobileOrderActionBase.enterMobileCodeAndSubmitOrder(prop.getProperty("data.vanillaCone"), false);
        LoggerHelper.pass("Completed : Mobile order injection completed successfully");
    }
}


