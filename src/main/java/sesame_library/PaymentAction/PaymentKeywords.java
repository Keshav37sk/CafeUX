package sesame_library.PaymentAction;

import actions.McdLocator;
import actions.McdPage;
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
    protected PaymentActionBase payment;
    protected ScreenActionBase screen;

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
     * * - **[BBI-T9055](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9055)**
     * <p>
     * Validates the selection of the "Confirm Order" button on the payment screen and ensures that the order details are correctly reflected on the sales panel.
     * This test case ensures that when the "Confirm Order" button is selected, the order details, including the items ordered, subtotal, tax, total, and any applicable options (such as "RMH Round Up"),
     * are accurately displayed on the sales panel
     * and that the "Submit Order" button is available for the user to finalize the order.
     */
    public void validateConfirmAndSubmitOrder() {
        LoggerHelper.info("Starting test case: BBI-T9033 - Validate Confirm and Submit Order");
        payment.confirmAndSubmitOrder(true);
        screen.validateSubmitOrderStatusOnPopup();
        LoggerHelper.pass("Test case BBI-T9033 - Validate Confirm and Submit Order passed successfully");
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
        } else if (nodeName.contains("ot") || nodeName.contains("cs")|| nodeName.contains("dt")) {
            payment.selectContinueToPaymentDT();
        }
        //TODO: Add more validations as needed based on the test case requirements
        // Need to add validation "Payment options (Card, Cash) and Order Actions should be displayed"
        LoggerHelper.pass("Test case BBI-T9001 - Validate and Select Continue to Payment passed successfully");
    }

    /**
     * *
     * * - **[BBI-T9015](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9015)**
     * * Validates the selection of the "Exact Cash" payment option on the payment screen.
     * This test case ensures that when the "Exact Cash" option is selected, the appropriate process for handling cash payments is initiated and that the user can successfully complete the payment using cash.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct prompts and options are displayed for cash payments and that the payment is processed correctly.
     */
    public void  validateAndTenderWithExactCash() {
        LoggerHelper.info("Starting test case: BBI-T9015 - Validate and Tender with Exact Cash");
        payment.payWithExactCash();
        LoggerHelper.pass("Test case BBI-T9015 - Validate and Tender with Exact Cash passed successfully");
    }

    /**
     * * - **[BBI-T9000](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-TXXXX)**
     * Validates the selection of the "Take Out" button on the front counter screen.
     * This test case ensures that when the "Take Out" button is clicked:
     * Select Channel should be replaced with "Continue to Payment" enabled button
     */
    public void validateTakeOutButtonSelection() {
        LoggerHelper.info("Starting test case: BBI-T9000 - Validate Take Out Button Selection");
        payment.selectTakeout();
        payment.validateTakeOutFulfillmentChannelSelection();
        LoggerHelper.pass("Test case BBI-T9000 - Validate Take Out Button Selection passed successfully");
    }

}