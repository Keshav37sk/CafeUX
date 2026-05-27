package sesame_library.PaymentAction;


import helperMethods.interfaces.IPaymentAction;
import actions.McdLocator;
import actions.McdPage;
import helperMethods.interfaces.IScreenAction;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import sesame_library.ScreenAction.ScreenActionBase;
import sesame_library.ScreenAction.ScreenActionFactory;

import java.util.Properties;

/**
 * The {@code PaymentActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class PaymentKeywords {
    private static final Logger LOGGER = Logger.getLogger(PaymentKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IPaymentAction payment;
    protected IScreenAction screen;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public PaymentKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        payment = PaymentActionFactory.getInstance(prop, market);
        screen = ScreenActionFactory.getInstance(prop, market);
    }

    /**
     * * - **[BBI-T9033](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9033)**
      Validates the selection of the "Confirm Order" button on the payment screen and ensures that the order details are correctly reflected on the sales panel.
    **/
     public void validateConfirmOrder() {
         LoggerHelper.info("Starting test case: BBI-T9033 - Validate Confirm Order");
         payment.clickOnConfirmOrder();
         LoggerHelper.pass("Test case BBI-T9033 - Validate Confirm Order passed successfully");

    }

     /**[BBI-T9055](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9055)**
         Validates the selection of the "Submit Order" button on the payment screen and ensures that the order is successfully submitted with or without the "RMH Round Up" option.
      * */
     public void validateSubmitOrder(boolean enableRMHC) {
         LoggerHelper.info("Starting test case: BBI-T9055 - Validate Submit Order");
         payment.clickOnRMHCRoundUp(enableRMHC);
         payment.clickAndValidateSubmitOrder();
         LoggerHelper.pass("Test case BBI-T9055 - Validate Submit Order passed successfully");

     }


     /**
     * - **[BBI-T9000](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9000)**
     * Validates the selection of the "Take Out" button on the order screen.
     * This test case ensures that when the "Take Out" button is selected, the appropriate fulfillment channel is chosen
     * and that the order is correctly configured for take-out service.
     * The validation confirms that the take-out option is properly displayed and selectable, and that the system
     * correctly processes the take-out fulfillment channel selection.
     */
    public void validateTakeOutButton() {
        LoggerHelper.info("Starting test case: BBI-T9000 - Validate Take Out button");
        payment.selectTakeout();
        payment.validateTakeOutFulfillmentChannelSelection();
        LoggerHelper.pass("Test case BBI-T9000 -  Validate Take Out button passed successfully");
    }

    /**
     * *
     * * - **[BBI-T9001](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9001)**
     * * Validates the process of selecting the "Continue to Payment" option on the front counter home screen.
     * This test case ensures that when the "Continue to Payment" option is selected, the user is directed to the payment screen and that the appropriate options for payment are displayed.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct payment options (e.g., Card, Cash) and order actions are displayed on the payment screen.
     */
    public void validateAndSelectContinueToPayment(boolean enableRMHC) {
        LoggerHelper.info("Starting test case: BBI-T9001 - Validate and Select Continue to Payment");
        String nodeName = ActionHelper.getText(new McdLocator(page.getByLocator(prop.getProperty("sesameUX.nodeName"))), "Node name locator");
        nodeName = nodeName.toLowerCase();
        LoggerHelper.info("Node Name ----" + nodeName);
        if (nodeName.contains("fc")) {
            payment.selectContinueToPaymentFC(enableRMHC);
        } else if (nodeName.contains("ot") || nodeName.contains("cs") || nodeName.contains("dt")) {
            payment.selectContinueToPaymentDT();
        }
        payment.validateSectionsWithButtonsUsingText();
        LoggerHelper.pass("Test case BBI-T9001 - Validate and Select Continue to Payment passed successfully");
    }

    /**
     * *
     * * - **[BBI-T9015](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9015)**
     * * Validates the selection of the "Exact Cash" payment option on the payment screen.
     * This test case ensures that when the "Exact Cash" option is selected, the appropriate process for handling cash payments is initiated and that the user can successfully complete the payment using cash.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct prompts and options are displayed for cash payments and that the payment is processed correctly.
     */
    public void validateAndTenderWithExactCash() {
        LoggerHelper.info("Starting test case: BBI-T9015 - Validate and Tender with Exact Cash");
        payment.payWithExactCash();
        LoggerHelper.pass("Test case BBI-T9015 - Validate and Tender with Exact Cash passed successfully");
    }

    /**
     *      **[BBI-T9401](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9401)**
     *      * Validates the loading message displayed during the payment process when a payment is in progress.
     *      * This test case ensures that when a payment is being processed, an appropriate loading message is displayed to the user, indicating that the payment is in progress and that they should wait
     */
    public void validatesLoadingMessagesForPaymentInProgressAfterClickingOnExactCash(){
        LoggerHelper.info("Starting test case: BBI-T9401 -  Validates loading message for Payment in progress");
        payment.clickOnExactCashButton();
        payment.validateAlertsAfterExactCash();
        LoggerHelper.pass("Test case BBI-T9401 -  Validates loading message for Payment in progress passed successfully");
    }

    /**
     * *
     * * - **[BBI-T9421](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9421)**
     * UX POS - Validate RMH Round Up When Editing an Order
     * Validates that the RMH (Ronald McDonald House) Round Up donation value on sales panel
     */
    public void validateRMHCDonationOnSalesPanel(){
        LoggerHelper.info("Starting test case: BBI-T9421 - Validate RMHC Donation on Sales Panel");
        payment.validateRMHCDonationOnSalesPanel();
        LoggerHelper.pass("Test case BBI-T9421 - Validate RMHC Donation on Sales Panel passed successfully");
    }

    /**
     * Validates the "Continue to Payment" functionality on the Curbside (CS) order screen.
     * This method ensures that when the "Continue to Payment" option is selected on a curbside order,
     * the user is properly directed to the payment screen with the appropriate payment options displayed.
     */
    public void continueToPaymentOnCS(){
        LoggerHelper.info("Starting Continue to Payment on Curbside (CS)");
        payment.continueToPaymentCS();
        LoggerHelper.pass("Continue to Payment on Curbside (CS) completed successfully");
    }

    /**
     * **[BBI-T9042](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9042)
     * UX POS - Validate Modify/Edit Button
     * the order modification options through the vertical 3-dots menu and successfully navigate to edit mode.
     */
    public void validateClickOnEditOrderOnTenderMenuScreen(){
        LoggerHelper.info("Starting test case: BBI-T9042 - Validate Click on Edit Order on Tender Menu Screen");
        screen.clickOrderHeaderMenuButton();
        screen.clickEditOrderButton();
        LoggerHelper.pass("Test case BBI-T9042 - Validate Click on Edit Order on Tender Menu Screen passed successfully");
    }

    /**
     * * - **[BBI-T8995](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8995)**
     * UX POS - Add RMH Round Up
     * Validates the complete flow of adding RMH Round Up donation:
     * Clicks on "RMH Round Up" button
     * Validates "Ronald McDonald House Donation" item is added to sales panel
     */
    public void addRMHRoundUpAndValidate(boolean enableRMHC) {
        LoggerHelper.info("Starting test case: BBI-T8995 - Add RMH Round Up");
        payment.clickOnRMHCRoundUp(enableRMHC);
        payment.validateRMHCDonationOnSalesPanel();
        LoggerHelper.pass("Test case BBI-T8995 - Add RMH Round Up passed successfully");
    }

    /**
     * * - **[BBI-T9422](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9422)**
     * UX POS - Select "RMH Round Up" on the Sales panel (Quantity Stepper not Visible)
     * Validates that the Quantity Stepper is not visible for RMH Round Up donation item on sales panel
     * The test performs the following validations:
     * Selects the RMH donation item on the sales panel
     * Validates that the Quantity Stepper is NOT visible
     * Submit the order to complete the flow (BBI-T9055)
     */
    public void validateRMHQuantityStepperNotVisible(){
        LoggerHelper.info("Starting test case: BBI-T9422 - Validate RMH Quantity Stepper Not Visible");
        payment.validateRMHCQuantityStepperNotVisible();
        payment.clickAndValidateSubmitOrder(); // BBI-T9055
        LoggerHelper.pass("Test case BBI-T9422 - Validate RMH Quantity Stepper Not Visible passed successfully");
    }

    /**
     * * - **[BBI-T9005](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9005)**
     * UX POS - Validate Manager Meal
     * Validates the complete flow of applying Manager Meal discount:
     * 1. Clicks on "Manager Meal" button
     * 2. Manager authorization window should pop-up
     * 3. Enter Manager credential with password
     * 4. Validates Manager 50% Discount with Tax on total is applied
     * 5. Validates the Manager Meal discount is displayed on Sales Panel
     */
    public void validateManagerMeal() {
        LoggerHelper.info("Starting test case: BBI-T9005 - Validate Manager Meal");
        payment.clickOnManagerMeal();
        LoggerHelper.pass("Test case BBI-T9005 - Validate Manager Meal passed successfully");
    }
}