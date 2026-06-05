package sesame_library.ScreenAction;

import helperMethods.interfaces.IScreenAction;
import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * The {@code ScreenActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class ScreenKeywords {
    private static final Logger LOGGER = Logger.getLogger(ScreenKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IScreenAction screen;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public ScreenKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        screen = ScreenActionFactory.getInstance(prop, market);
    }

    /**
     * * Test Case: BBI-T9319 - Validate Menu Categories and Sub-Categories Display
     * * - **[BBI-T9319](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9319/)**
     * Validates that clicking on each menu category displays the corresponding sub-categories and products, ensuring that users can navigate through the menu and see the correct items under each category on the POS interface. This method iterates through a predefined list of categories, selects each one, and checks for the visibility of the associated sub-category sections and product buttons to confirm that the menu structure is functioning as expected.
     */
    public void validateMenuCategories() {
        LoggerHelper.info("Starting test case: BBI-T9319 - Validate Menu Categories and Sub-Categories Display");
        screen.validateMenuCategoriesAndSubCategories();
        LoggerHelper.pass("Test case BBI-T9319 - Validate Menu Categories and Sub-Categories Display passed successfully");
    }

    /**
     * * - **[BBI-T9381](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9381/testScript)**
     * *
     * Validates pop up when "Insert Order" button on the UX POS interface clicked.
     * This test case ensures that the "Insert Order" button is displayed and functional.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying the button's visibility, clickability, and the expected behavior after clicking the button.
     */
    public void validateModelAfterInsertOrderButtonClicked() {
        LoggerHelper.info("Starting : BBI-T9381 - UX POS - Validate Insert Order button");
        screen.clickOnInsertOrderAndValidateModel();
        LoggerHelper.pass("Completed : BBI-T9381 - UX POS - Validate Insert Order button passed successfully");
    }

    /**
     * * - **[BBI-T9097](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9097)**
     * *
     * Validates the Recall screen on the UX POS interface.
     * This test case ensures that the Recall screen is displayed correctly and all expected elements and functionalities are present.
     */
    public void validateRecallScreen(String expectedProductName) {
        LoggerHelper.info("Starting test case: BBI-T9097 - Validate Recall screen");
        screen.validateRecallOrderScreen(expectedProductName);
        LoggerHelper.pass("Test case BBI-T9097 - Validate Recall screen passed successfully");
    }

    /**
     * * - **[BBI-T9382](https://mcd-tools.atlassian.net/jira/software/projects/CTR/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/CTR-T107688/testScript)**
     * *
     * Validates the "Multi-Order" button via the "Insert Order" pop-up on the UX POS interface.
     * This test case ensures that the "Multi-Order" button is displayed and functional when accessed through the "Insert Order" pop-up.
     * Additional validations can be added as needed, such as verifying button visibility, clickability, and expected behavior after interaction.
     */
    public void validateMultiOrderButtonViaInsertOrderPopup() {
        LoggerHelper.info("Starting test case: BBI-T9382 - Validate Multi-Order button via Insert Order pop-up");
        screen.selectOrderTypeFromInsertOrderModel("Multi Order");
        screen.validateSalesAndCustomizationPanelForMultiOrder();
        LoggerHelper.pass("Test case BBI-T9382 - Validate Multi-Order button via Insert Order pop-up passed successfully");
    }

    /**
     * * - **[BBI-T9364](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9364/testScript)**
     * *
     * Validates the welcome text message displayed on the default main order taking screen.
     * This test case ensures that when the user accesses the default main order taking screen, the correct welcome message is displayed, which should read: "Welcome to McDonald's. Will you be using your app today?".
     */
    public void validateWelcomeTextMessageOnOrderTakingScreen() {
        LoggerHelper.info("Starting test case: BBI-T9364 - Validate welcome text message on order taking screen");
        screen.validateWelcomeTextMessage();
        LoggerHelper.pass("Test case BBI-T9364 - Validate welcome text message on order taking screen passed successfully");
    }

    /**
     * - **[BBI-T9749](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9749/testScript)**
     * <p>
     * Validates that RMH (Ronald McDonald House) donation options are displayed instead of RMHC Round Up buttons and pop-up.
     * This test case ensures that the appropriate RMH donation buttons (such as "RMH Round Up", "RMH $1 Donate", "RMH $2 Donate", etc.)
     * are properly displayed in the order action section, and that the RMH donation pop-up is shown when expected.
     * The validation confirms that the system correctly presents RMH donation options to users during the order process,
     * allowing them to support Ronald McDonald House Charities with their purchase.
     */
    public void ValidateRMHDisplayInsteadOfRMHCRoundUpButtonsAndPopUp(){
        LoggerHelper.info("Starting test case: BBI-T9749 -  Validate RMH Display instead of RMHC Round Up");
        screen.validateRMHPopUp();
        screen.validateRMHButtonsInOrderAction();
        LoggerHelper.pass("Test case BBI-T9749 -  Validate RMH Display instead of RMHC Round Up passed successfully");
    }
    /**
     *   * - **[BBI-T9403](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9403/testScript)**
     * * Validates the functionality of the RMH Round Up button on the payment screen.
     * This test case ensures that when the RMH Round Up button is selected, the appropriate RMH donation options are displayed, and that the system correctly processes the RMH Round Up selection during the payment process.
     */
    public void validateRMHCRoundUpButtonIsVisible(){
        LoggerHelper.info("Starting test case: BBI-T9403 -  Validate RMH Display instead of RMHC Round Up");
        screen.validateRMHRoundUp();
        LoggerHelper.pass("Test case BBI-T9403 -  Validate RMH Display instead of RMHC Round Up passed successfully");
    }


    /**
     * - **[BBI-T8982](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T8982/testScript)**
     * *
     *  Validate Customer Receipt Information on the UX POS interface.
     * This test case ensures that the customer receipt information is displayed correctly on the UX POS interface, including details such as order summary, itemized list of products, prices, taxes, and total amount.
     * The validation confirms that the receipt information is accurate and presented in a clear and organized manner for customers to review after completing their order.
     */
    public void validateCustomerReceipt() {
        LoggerHelper.info("Starting test case: BBI-T8982 - Validate Customer Receipt Information");
        screen.printerPopup("No");
        screen.validatePreviousOrderInfo();
        LoggerHelper.pass("Test case BBI-T8982 - Validate Customer Receipt Information passed successfully");
    }

    /**
     * * - **[BBI-T9346] and [BBI-T9345](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9346/testScript)**
     * Test Case Name: UX POS - Validate Burger are grouped when no customization is added to the "2 Burger Meal"
     * Validates that burgers are grouped on the sales panel when no customization is added to the "2 Burger Meal".
     * This test case ensures that when multiple items of the same product (e.g., Hamburger or Cheeseburger) are added
     * without customization, they are displayed as a grouped entry with quantity (e.g., "2 Cheeseburger") instead of two
     * separate entries. This validation confirms that the POS system correctly handles product grouping to improve order
     * clarity and reduce sales panel clutter, ensuring a cleaner and more organized display for the cashier.
     */
    public void validateProductGroupedOnSalesPanel() {
        LoggerHelper.info("Starting test case: BBI-T9346 - Validate products are grouped when no customization is added");
        screen.validateProductGroupedOnSalesPanel(prop.getProperty("data.cheeseBurger"), prop.getProperty("data.quantity"));
        LoggerHelper.pass("Test case BBI-T9346 - Validate products grouped on sales panel passed successfully");
    }

    /**
     * BBI-T9383: Validates Multi-Order button deselection on customization screen via Insert Order flow.
     * This test case ensures that when the Multi-Order button at the bottom of the customization screen is clicked:
     * 1. The Multi-Order button is deselected
     * 2. Multi-Order badge is no longer displayed on sales panel
     * 3. Insert Order badge remains displayed on sales panel
     * 4. Total, Subtotal, and Tax sections are hidden
     * 5. Lane selection options (Lane 1 and Lane 2) are hidden
     */
    public void validateMultiOrderDeselectionFromCustomizationPanel() {
        LoggerHelper.info("Starting test case: BBI-T9383 - Validate Multi-Order button deselection from customization panel");
        screen.validateMultiOrderDeselectionFromCustomizationPanel();
        LoggerHelper.pass("Test case BBI-T9383 - Validate Multi-Order button deselection from customization panel passed successfully");
    }


    /**
     * * - **[BBI-T9381](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9381/testScript)**
     * Test Case Name: UX POS - Validate "Insert Order" button
     *
     * Validates the "Insert Order" functionality on the Recall screen.
     * This test case ensures that when the "Insert Order" button displayed on the right top corner
     * is clicked, the Insert Order popup is displayed with the following elements:
     *
     * Expected Popup Content:
     * - Text: "Insert a new order by selecting an order type below."
     * - Two option buttons:
     *   1. Standard Order
     *   2. Multi-Order
     */
    public void validateInsertOrderScreenOnRecallScreen(){
        LoggerHelper.info("Starting test case: BBI-T9381 - Validate Insert Order button on Recall screen");
        screen.validateInsertOrderScreenOnRecallScreen();
        LoggerHelper.pass("Test case BBI-T9381 - Validate Insert Order button on Recall screen passed successfully");
    }

    /**
     * * - **[BBI-T9451](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9451/testScript)**
     * Test Case Name: UX POS - Validate Previous Orders functionality
     *
     * Validates the Previous Orders functionality on the UX POS interface.
     * This test case ensures that the system correctly displays and manages previous order information,
     * allowing users to view historical order details including products ordered, quantities, prices,
     * and other relevant transaction information. The validation confirms that previous orders are
     * accurately retrieved and presented for review or reference purposes.
     */
    public void validatePreviousOrders(){
        LoggerHelper.info("Starting test case: BBI-T9451 - Validate Previous Orders functionality");
        screen.validatePreviousOrderInfo();
        LoggerHelper.pass("Test case BBI-T9451 - Validate Previous Orders functionality passed successfully");
    }

    /**
     * Test Case: BBI-T9416 - UX POS - Validate expanding Order details by clicking on Expand icon
     * - **[BBI-T9416](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9416/testScript)**
     * Validates the expand bag functionality on the Order Recall screen.
     * This test case ensures that when the expand icon is clicked on an order in the Recall screen:
     * This functionality allows users to view detailed order information including all items,
     */
    public void expandBagOnOrderRecall(){
        LoggerHelper.info("Starting test case: BBI-T9416 - UX POS - Validate expanding Order details by clicking on Expand icon");
        screen.expandBagOnOrderRecall();
        LoggerHelper.pass("Test case BBI-T9416 - UX POS - Validate expanding Order details by clicking on Expand icon passed successfully");
    }

    /**
     * Test Case: BBI-T9417 - UX POS - Validate Order information
     * - **[BBI-T9417](https://mcd-tools.atlassian.net/jira/software/projects/BBI/apps/3feb7ced-1450-4676-aded-099c99bf534b/2baaeb69-15ac-4955-8eb6-e346aa1567aa#/v2/testCase/BBI-T9417/testScript)**
     * This test case ensures that when an order is expanded on the Recall screen, all order details are correctly displayed:
     * This validation is critical for ensuring that staff can accurately review recalled order
     */
    public void validateItemsOnBagOnOrderRecall(){
        LoggerHelper.info("Starting test case: BBI-T9417 - UX POS - Validate Order information");
        screen.validateItemsOnBagOnOrderRecall(prop.getProperty("data.qtrPounderCheese"));
        LoggerHelper.pass("Test case BBI-T9417 - UX POS - Validate Order information passed successfully");
    }
}