package sesame_library.BBI;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import posOperations.SalesPanelInfo;
import sesame_library.AuthenticationAction.AuthenticationActionBase;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.LaunchPageAction.PageLauncherBase;
import sesame_library.MobileOrderAction.MobileOrderActionBase;
import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.OrderAction.OrderActionBase;
import sesame_library.POSActionsBase;
import sesame_library.PaymentAction.PaymentActionBase;
import sesame_library.PromotionAction.PromotionActionBase;
import sesame_library.ScreenAction.ScreenActionBase;

import java.util.Properties;

/**
 * The {@code BBITTestOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class BBITTestOrchestrator {
    private static final Logger LOGGER = Logger.getLogger(BBITTestOrchestrator.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected PageLauncherBase launch;
    protected OrderActionBase order;
    protected NavigationActionBase navigate;
    protected PaymentActionBase payment;
    protected AuthenticationActionBase authentication;
    protected CustomizationActionBase customization;
    protected PromotionActionBase promotion;
    protected MobileOrderActionBase mobileOrder;
    protected ScreenActionBase screen;
    SalesPanelInfo panelInfo;
    // Components - initialized once in setupEnv
    POSActionsBase posActions;
    ;

    /**
     * Constructs a new {@code BBITTestOrchestrator} instance.
     * Initializes the Playwright page, properties, and common utilities for use in controller actions.
     *
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public BBITTestOrchestrator(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        // Direct instantiation instead of factories
        this.posActions = new POSActionsBase(prop, market);
        launch = new PageLauncherBase(prop, market);
        order = new OrderActionBase(prop, market);
        navigate = new NavigationActionBase(prop, market);
        payment = new PaymentActionBase(prop, market);
        authentication = new AuthenticationActionBase(prop, market);
        customization = new CustomizationActionBase(prop, market);
        promotion = new PromotionActionBase(prop, market);
        mobileOrder = new MobileOrderActionBase(prop, market);
        screen = new ScreenActionBase(prop, market);
    }


    /**
     * * - **[BBI-T8982](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8982)**
     * *
     * Validates the previous order information on the front counter home screen.
     * This test case ensures that when the previous order information is accessed, the correct details are displayed, including item name with price, tax, total, and tender type (cash/card).
     * Additional validations can be added as needed based on specific test case requirements, such as verifying the presence of the customer receipt and ensuring that it is displayed correctly on the "Previous Order" screen.
     */
    public void BBI_T8982_validateCustomerReceipt() {
        screen.validatePreviousOrderInfo();
        //TODO: Add more validations as needed based on the test case requirements
        //Verify Customer receipt by clicking on Previous Order and validate the receipt details and
        // ensure it is displayed correctly on the "Previous Order" screen.
    }

    /**
     * * - **[BBI-T8983](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8983)**
     * *
     * Validates the process of ordering a value meal by selecting a meal category, choosing a size, selecting a product, and customizing the meal with valid drink options.
     * This test case ensures that the user can successfully navigate through the meal ordering process and that the appropriate options are available for selection.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying the presence of the remove meal delete button under the customization screen.
     */
    public void BBI_T8983_orderValueMeal() {
        screen.selectCategory("Meals");
        order.selectSize("Medium");
        order.selectProduct("Big Mac Meal");
        order.selectValidDrinkForMeal("Coke");
        order.selectDrinkCategory("Café");
        //TODO: Add more validations as needed based on the test case requirements
        // validation for Remove meal delete button should be present under customization screen.
    }

    /**
     * * - **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988)**
     * *
     * Validates the selection of a product from the menu and the corresponding options available for customization.
     * This test case ensures that when a product is selected, the appropriate options for customization are displayed, including the availability of the "Make Meal" button and the functionality of the customization panel for different customization types (No, Light, Only, Add, Sub).
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct options are displayed for the selected product and that the "Select Channel" button is displayed on the screen.
     */
    public void BBI_T8988_selectProduct() {
        order.selectProduct("Big Mac", "Sandwiches", "Lunch");
        //screen.validateMakeMealButtonApplicable("Big Mac", true);/
        // ToDO: Need to refactor code to validate Make meal button for the product which are eligible for meal and also validate that when we click on Make meal button the product is added as meal in the order.
        customization.validateCustomizationPanel("No", false, true, true, true);
        customization.validateCustomizationPanel("Light", true, true, true, true);
        customization.validateCustomizationPanel("Only", false, true, true, true);
        customization.validateCustomizationPanel("Add", true, true, true, true);
        customization.validateCustomizationPanel("Sub", false, true, true, true);
    }

    /**
     * * - **[BBI-T8993](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8993)**
     * *
     * Validates the process of customizing a product by adding an extra item (American Cheese) to the order.
     * This test case ensures that when the "Add" customization option is selected, the user can successfully add the specified item to the order and that the customization is applied correctly.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the added item is displayed correctly in the order summary and that the price is updated accordingly based on the customization applied.
     */
    public void BBI_T8993_validateAndSelectGrillOrCustomize() {
        customization.selectCustomization("Item", "Add", "EXTRA", "American Cheese");
    }

    /**
     * * - **[BBI-T8994](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8994)**
     * *
     * Validates the application of a promotion (McPick 2 for $5) to the order and ensures that the sales panel reflects the promotion correctly.
     * This test case ensures that when the specified promotion is applied, the sales panel displays the correct promotion details, including the promotion name, discounted price, and any applicable conditions or restrictions.
     */
    public void BBI_T8994_validateSalesPanelWhenPromotionApplied() {
        promotion.validateMcPickPromotionStructure("McPick 2 for $5");
    }

    /**
     * *
     * * - **[BBI-T9000](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9000)**
     * *
     * Validates the selection of the take-out button on the front counter home screen.
     * This test case ensures that when the take-out button is selected, the appropriate fulfillment channel is displayed and selected correctly.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct options are available for take-out orders.
     */
    public void BBI_T9000_selectTakeOutButton() {
        payment.selectTakeout();
        payment.validateTakeOutFulfillmentChannelSelection();
    }

    /**
     * *
     * * - **[BBI-T9001](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9001)**
     * * Validates the process of selecting the "Continue to Payment" option on the front counter home screen.
     * This test case ensures that when the "Continue to Payment" option is selected, the user is directed to the payment screen and that the appropriate options for payment are displayed.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct payment options (e.g., Card, Cash) and order actions are displayed on the payment screen.
     */
    public void BBI_T9001_selectContinueToPayment() {
        payment.selectContinueToPaymentDT();
        //TODO: Add more validations as needed based on the test case requirements
        // Need to add validation "Payment options (Card, Cash) and Order Actions should be displayed"
    }

    /**
     * * - **[BBI-T9002](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9002)**
     * *
     * Validates the extraction of sales panel data on the front counter home screen.
     * This test case ensures that the sales panel data can be successfully extracted and that the extracted data contains the expected information, such as item details, prices, and any applicable promotions or discounts.
     */
    public void BBI_T9002_validateSalesPanel() {
        panelInfo = posActions.extractSalesPanelData();
        //         Validations for sales panel data can be added here based on the expected structure and content of the sales panel.
        //        TODO: Add more validations as needed based on the test case requirements
        //        If no order was made: The sales panel should be empty with order and for FC it should Display:
        //        1. Add items 2 Eat In  3. Take Out
        //
        //        For DT it should Display:
        //        1. Select Lane: Lane 1 Button and Lane 2 Button
        //
        //        If the order is in progress: the quantity and product names should be shown. For FC:
        //        1.Item with Price 2. Sub total  3. Eat In & Take Out Button 4. Select Channel
        BBI_T8994_validateSalesPanelWhenPromotionApplied();
        BBI_T9053_validateSalesPanelWhenRMHRoundUpDonationApplied();
        //        TODO: Add more validations as needed based on the test case requirements
        //        BBI-T9006 - Sales Panel - When Promo item is ordered
        //        BBI-T9014 - Sales Panel - Order Number validation
    }

    /**
     * *
     * * - **[BBI-T9006](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9006)**
     */
    public void BBI_T9006_validateSalesPanelPromoItem() {
        //TODO: Add more validations as needed based on the test case requirements
    }

    /**
     * *
     * * - **[BBI-T9014](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9014)**
     */
    public void BBI_T9014_validateOrderNumber() {
        //TODO: Add more validations as needed based on the test case requirements
    }

    /**
     * *
     * * - **[BBI-T9015](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9015)**
     * * Validates the selection of the "Exact Cash" payment option on the payment screen.
     * This test case ensures that when the "Exact Cash" option is selected, the appropriate process for handling cash payments is initiated and that the user can successfully complete the payment using cash.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct prompts and options are displayed for cash payments and that the payment is processed correctly.
     */
    public void BBI_T9015_selectExactCash() {
        payment.payWithExactCash();
        //TODO: Add more validations as needed based on the test case requirements
        // No Change pop up should be displayed with text "No Change Due (...)"
        //"Payment loading. This may take a moment" message is displayed.
        //Alert with "Cash Drawer is open" is displayed
    }

    /**
     * * - **[BBI-T9023](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9023)**
     * *
     * Validates the selection of a drink product from the menu and the corresponding options available for customization.
     * This test case ensures that when a drink product is selected, the appropriate options for customization are displayed, including the default size selection and the availability of customization options such as quantity, drink details with image, size options (Small, Medium, Large, Child & Senior), reset button, customize options buttons (No, Light, Only, Add & Sub), ask me & well done button, and remove item option.
     */
    public void BBI_T9023_selectDrinkProduct() {
        order.selectProduct("Premium Roast Coffee", "Drinks", "lunch", "1", "Medium");
        customization.selectCustomizationWithQuantity("Light", "LIGHT", "1", "Ice");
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
    public void BBI_T9033_T9055_confirmAndSubmitOrder() {
        payment.confirmAndSubmitOrder(true);
        screen.validateSubmitOrderStatusOnPopup();
    }

    /**
     * * - **[BBI-T9039](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9039)**
     * *
     * Validates the order recall functionality on the drive-thru or curbside interface.
     * This test case ensures that when the order recall button is accessed, the user can view the list of previously placed orders and select an order to have its details reflected on the sales panel.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct order details are displayed on the sales panel after an order is recalled and that the user can successfully navigate through the order recall process without any issues.
     */

    public void BBI_T9039_recallOrder(String node) {
        launch.launchURL(node);
        //TODO: Add more validations as needed based on the test case requirements
        //on DT/CS Select Main Menu 3 small line present on the top left corner of the main screen
        // Expected: Order Recall button should be Displayed and on clicking the Order Recall button user should be able to see the list of orders placed and user should be able to select any order and that order details should get reflected on the sales panel.
    }

    /**
     * * - **[BBI-T9050](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9050)**
     * *
     * Validates the selection of a lane on the drive-thru or curbside interface and ensures that the selected lane is displayed correctly on the sales panel.
     * This test case ensures that when a lane is selected, the sales panel reflects the selected lane information accurately, including the lane number and any associated details related to the selected lane.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct lane options are available for selection and that the sales panel updates accordingly when a lane is selected.
     */
    public void BBI_T9050_validateAndSelectLane(String laneInfo, String node) {
        launch.launchURL(node);
        navigate.selectLane(laneInfo);
    }

    /**
     * * - **[BBI-T9053](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9318)**
     * *
     * Validates the application of the RMH Round-Up Donation on the sales panel.
     * This test case ensures that when the RMH Round-Up Donation is applied, the sales panel reflects the donation correctly, including the updated total amount and any applicable details related to the donation.
     */
    public void BBI_T9053_validateSalesPanelWhenRMHRoundUpDonationApplied() {
        payment.validateRMHCRoundUpDonationOnSalesPanel();
        //TODO: Add more validations as needed based on the test case requirements
        // If RMH donation isn't added in the order User isn't able to see the RMH Donation in the order on the Sales Panel
    }

    /**
     * * - **[BBI-T9081](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9081)**
     * *
     * Validates the presence of the grill or customization section on the sales panel for a selected item.
     *
     */
    public void BBI_T9081_validateGrillOrCustomizationOnSalesPanelForItem() {
        posActions.validateCustomizeSectionDisplayed();
        // validateCustomizationPanel(); use according to flow
    }

    /**
     * * - **[BBI-T9318](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9318)**
     * *
     * Validates the front counter home screen by checking the presence and functionality of key UI elements.
     * This includes validating the left side panel, menu categories and subcategories, sales panel, and the display of eat-in and take-out buttons.
     * Additional validations can be added as needed based on specific test case requirements.
     */
    public void BBI_T9318_validateFCHomeScreen(String node) {
        launch.launchURL(node);
        screen.validateLeftSidePanel();
        launch.launchURL(node);
        screen.validateMenuCategoriesAndSubCategories();
        screen.validateSalesPanelOnceFCLaunched();
        screen.validateEatInAndTakeOutButtonDisplayed();
    }

    /**
     * * - **[BBI-T9319](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9319)**
     * *
     * Validates the menu categories and subcategories on home screen.
     * Meals, Promotions, Sandwiches, Chickens, Happy Meals, Sides, Drinks, Mccafe, Sweets. Should get display as Menu Categories
     */
    public void BBI_T9319_validateMenuCategories() {
        screen.validateMenuCategoriesAndSubCategories();
    }

    /**
     * * - **[BBI-T9320](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9320)**
     * *
     * Validates the meal customization screen by checking the presence and functionality of key UI elements related to meal customization.
     * This includes validating that the included meal items appear as expanded on the customization panel, and that the appropriate buttons and options are displayed for customizing the meal, such as item name with select drink button, reset icon, customization options (No, Light, Only, Add & Sub), ingredients choice, show more buttons, plain/ask me/well done options, and the remove meal option.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the customization options function correctly and that the meal customization process is seamless for the user.
     */
    public void BBI_T9320_validateMealCustomizationScreen() {
        //TODO: Add more validations as needed based on the test case requirements
        //Validate Meal Customization screen
        // Expected:
        // On the customization Panel, the included meal items appear as expanded.
        //
        //The customize Meal customize should have the following buttons on screen
        //1. Item name with Select Drink button
        //2. Reset icon
        //3. No, Light, only, Add & Sub buttons
        //4. Ingredients choice
        //5. Show more buttons
        //6. Plain, Ask Me & well done &
        //Remove Meal
    }

    /**
     * * - **[BBI-T9321](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9321)**
     * *
     * Validates the presence and functionality of the French Fries option on the meal customization screen.
     * This test case ensures that when customizing a meal, the user can see the French Fries option, and that it is displayed correctly with the appropriate buttons and options for customization.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the French Fries option can be successfully added or removed from the meal, and that any associated customizations (such as size or seasoning options) function correctly within the meal customization process.
     */
    public void BBI_T9321_validateFrenchFriesOnCustomizationScreen() {
        //TODO: Add more validations as needed based on the test case requirements
    }

    /**
     * * - **[BBI-T9322](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9322)**
     * *
     * Validates the presence and functionality of the "Select Drink" button on the meal customization screen.
     * This test case ensures that when customizing a meal, the user can see the "Select Drink" button associated with the included drink item, and that it is displayed correctly with the appropriate options for selecting a drink.
     */
    public void BBI_T9322_validateSelectDrinkButtonOnCustomization() {
        //TODO: Add more validations as needed based on the test case requirements
        // refer validateDrinkSelectionPanelDisplayed(),completeMissingMealItems()
    }

    /**
     * * - **[BBI-T9323](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9323)**
     * *
     * Validates the process of ordering a Happy Meal by selecting the Happy Meal category, choosing a hamburger meal, and handling the toy selection with drink options.
     * This test case ensures that the user can successfully navigate through the Happy Meal ordering process and that the appropriate options for toy selection and drink choices are available and function correctly.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct toy options are displayed based on the selected drink and that the order summary reflects the chosen Happy Meal items accurately.
     */
    public void BBI_T9323_verifyHappyMealOrder() {
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.handleToyWithDrinkSelection();
        //TODO: Add more validations as needed based on the test case requirements
        // Expected: validations
    }

    /**
     * * - **[BBI-T9345](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9345)**
     * *
     * Validates the grouping of burger meals when no customization is added to the "2 burger Meal" order.
     * This test case ensures that when no customization is applied to the burgers in a "2 burger Meal" order, the system correctly groups the burgers together in the order summary and sales panel, reflecting that they are part of the same meal without any individual customizations.
     */
    public void BBI_T9345_validateGroupedWhenSameCustomizationIsAddedInSameProduct() {
        //TODO: Add more validations as needed based on the test case requirements
        // Validate Same Burger meals are grouped when no customization is added to the "2 burger Meal"
        //Expected :Burger should be grouped when no customization is added to the "2 burger Meal"
    }

    /**
     * * - **[BBI-T9346](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9346)**
     * *
     * Validates the grouping of burger meals when no customization is added to the "2 burger Meal" order.
     * This test case ensures that when no customization is applied to the burgers in a "2 burger Meal" order, the system correctly groups the burgers together in the order summary and sales panel, reflecting that they are part of the same meal without any individual customizations.
     */
    public void BBI_T9346_validateBurgerAreGroupedWithoutCustomization() {
        //TODO: Add more validations as needed based on the test case requirements
        // Validate Same Burger meals are grouped when no customization is added to the "2 burger Meal"
        //Expected :Burger should be grouped when no customization is added to the "2 burger Meal"
    }

    /**
     * * - **[BBI-T9357](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9357)**
     * *
     * Validates the process of changing the size of a drink and ensuring that the updated size is reflected correctly on the sales panel.
     * This test case ensures that when the size of a drink is changed, the sales panel updates to display the new size along with the corresponding price and any applicable details related to the drink order.
     */
    public void BBI_T9357_validateChangeSizeForDrink(String expectedDrinkWithSize) {
        posActions.selectDrinkSizeAndValidateOnSalesPanel("expectedDrinkWithSize", "expectedDrinkWithSize", "Premium Roast Coffee");
        order.validateDrinkSizeChanged(expectedDrinkWithSize);
        customization.selectCustomizationWithQuantity("Add", "ADD", "1", "Lemon");
    }

    /**
     * * - **[BBI-T9363](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9363)**
     * *
     * Validates the functionality of the "Remove Promotion" button when a promotion is applied to an order.
     * This test case ensures that when a promotion is applied to an order, the "Remove Promotion" button is displayed and functions correctly, allowing the user to remove the applied promotion from the order and ensuring that the order details and sales panel are updated accordingly to reflect the removal of the promotion.
     */
    public void BBI_T9363_validateRemovePromotionButton() {
        //TODO: Add more validations as needed based on the test case requirements
        //Validate "Remove Promotion" button when promotion is applied in Order
    }

    /**
     * * - **[BBI-T9364](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9364)**
     * *
     * Validates the welcome text message displayed on the default main order taking screen.
     * This test case ensures that when the user accesses the default main order taking screen, the correct welcome message is displayed, which should read: "Welcome to McDonald's. Will you be using your app today?".
     */
    public void BBI_T9364_validateWelcomeTextMessageOnOrderTakingScreen() {
        screen.validateWelcomeTextMessage();

    }

    /**
     * * - **[BBI-T9369](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9318)**
     * *
     * Validates the functionality of the "Remove Promotion" button on the cashier/tender screen when there is no promotion applied to the order.
     * This test case ensures that when there is no promotion applied to the order, the "Remove Promotion" button is either not displayed or, if it is displayed, that clicking on it does not perform any action and does not cause any errors or issues in the order processing flow, as there is no promotion to remove from the order. Additional validations can be added as needed based on specific test case requirements, such as verifying that the order details and sales panel remain unchanged when the "Remove Promotion
     * button is clicked without any promotion applied, and that the user receives appropriate feedback (if applicable) indicating that there is no promotion to remove.
     */
    public void BBI_T9369_validateAndClickRemovePromotionButton() {
        //TODO: Add more validations as needed based on the test case requirements
        //Validate Remove Promotion button on Cashier/ tender Screen & Click on Remove Promotion button POS should not perform any action because there is no promotion on the order
    }

    /**
     * * - **[BBI-T9380](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9318)**
     * *
     * Validates the functionality of the "Enter Mobile/Loyalty code" button on the front counter home screen when both invalid and valid loyalty codes are entered.
     * This test case ensures that when an invalid loyalty code is entered, the system responds appropriately, such as displaying an error message or preventing the user from proceeding with the order. Conversely, when a valid loyalty code is entered, the system should recognize the code and apply any associated benefits or discounts
     * to the order, and allow the user to proceed with the order as expected. Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct error messages are displayed for invalid codes and that valid codes are processed correctly with the appropriate benefits applied to the order.
     */
    public void BBI_T9380_validateEnterMobileAndLoyaltyCodeButtonWithInvalidValidLoyaltyCode() {
        //TODO: Add more validations as needed based on the test case requirements
        //Validate "Enter Mobile/Loyalty code" button with Invalid & Valid Loyalty code
    }

}
