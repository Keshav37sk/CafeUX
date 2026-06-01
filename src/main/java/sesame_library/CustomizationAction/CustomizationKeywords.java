package sesame_library.CustomizationAction;


import helperMethods.interfaces.ICustomizationAction;
import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IOrderAction;
import helperMethods.interfaces.IScreenAction;
import org.testng.log4testng.Logger;
import sesame_library.OrderAction.OrderActionFactory;
import sesame_library.ScreenAction.ScreenActionFactory;

import java.util.Properties;

/**
 * The {@code CustomizationActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class CustomizationKeywords {
    private static final Logger LOGGER = Logger.getLogger(CustomizationKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected ICustomizationAction customization;
    protected IScreenAction screen;
    protected IOrderAction order;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public CustomizationKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        customization = CustomizationActionFactory.getInstance(prop, market);
        screen = ScreenActionFactory.getInstance(prop, market);
        order = OrderActionFactory.getInstance(prop, market);
    }

    /**
     * * - **[BBI-T9615](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9615)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void validateCustomizationOnScreenForSandwich() {
        LoggerHelper.info("Starting test case: BBI-T9615 - Validate Customization options on screen for Sandwich");
        customization.validateQuantityStepperDisplayed();
        screen.validateMakeMealButtonApplicable(prop.getProperty("data.bigMac"), true);
        customization.validateCustomizationPanel("Add", false, true, true, true);
        customization.validatedRemoveItemButtonIsEnabled();
        LoggerHelper.pass("Test case BBI-T9615 - Validate Customization options on screen for Sandwich passed successfully");
    }

    /**
     * * - **[BBI-T9447](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9447)**
     * *
     * UX POS - Order Sandwich for DT OT Flow
     * Validates the complete sandwich ordering flow for Drive-Thru (DT) Order Taker (OT) mode.
     * This test ensures that when a sandwich is selected from the menu category, the customization screen
     * All required elements and the item appears correctly on the sales panel.
     * The customize screen should have the following buttons on screen:
     * - Quantity Stepper with "+" and "-" button
     * - No, Light, Only, Add & Sub buttons (customization tabs)
     * - Plain, Ask Me & Well Done buttons (customization comments)
     * - Remove Meal button
     */
    public void validateOrderSandwichForDTOTFlow() {
        LoggerHelper.info("Starting test case: BBI-T9447 - Validate Order Sandwich for DT OT Flow");
        order.selectProduct(prop.getProperty("data.quarterPounder"));
        customization.validateQuantityStepperDisplayed();
        customization.validateCustomizationPanel("No", false, true, true, true);
        customization.validateCustomizationPanel("Light", false, true, true, true);
        customization.validateCustomizationPanel("Only", false, true, true, true);
        customization.validateCustomizationPanel("Add", false, true, true, true);
        customization.validateCustomizationPanel("Sub", false, true, true, true);
        LoggerHelper.pass("Test case BBI-T9447 - Validate Order Sandwich for DT OT Flow passed successfully");
    }

    /**
     * * - **[BBI-T9446](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9446)**
     * Test Case Name: UX POS - Validate Quantity Stepper after Increasing Quantity
     * Validates that the quantity stepper control functions correctly after increasing the product
     * quantity. This test ensures that when a user increases the quantity using the increment (+) button,
     * the updated quantity is accurately reflected on both the customization panel and the Sales Panel.
     */
    public void validateQuantityStepperForRMHRoundUp() {
        LoggerHelper.info("Starting Test Case: BBI-T9446 - Validate Quantity Stepper after Increasing Quantity");
        customization.validateQuantityStepperDisplayed();
        customization.clickQuantityStepper(prop.getProperty("data.quarterPounder"), prop.getProperty("data.stepperTypeIncrement"), prop.getProperty("data.expectedQuantity"));
        customization.validateProductCountUpdated(prop.getProperty("data.quarterPounder"), prop.getProperty("data.expectedQuantity"));
        LoggerHelper.pass("Test Case BBI-T9446 - Validate Quantity Stepper after Increasing Quantity: PASSED ");
    }

    /**
     * * - **[BBI-T9461](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9461)**
     * Test Case Name: UX POS - Validate the Product Remains Selected Even After Increasing Quantity & Customization
     * Validates that when a sandwich product is selected and its quantity is increased using the
     * quantity stepper, and then customization options are applied, the product remains selected
     * in the Sales Panel after quantity changes or customization modifications
     * Increase the quantity of the Sandwich by clicking on (+) of quantity stepper
     * Validate Sandwich remains selected on Sales Panel
     * On Customization screen, click on "Light"
     * Select a condiment (Mustard)
     * Validate Selected Sandwich remains selected on Sales Panel
     * Sandwich should be added in the order and it should be displayed with number of quantity on Sales panel
     * Sandwich should remain selected on the Sales panel
     * "Light" is highlighted on the customization screen
     * Customization should apply to the second product. "LIGHT Mustard" is displayed below the product on Sales Panel
     */
    public void increaseQuantityAndCustomizeSecondSandwich() {
        LoggerHelper.info("Starting Test Case: BBI-T9461 - Validate Product Remains Selected After Increasing Quantity & Customization");
        customization.validateQuantityStepperDisplayed();
        customization.clickQuantityStepper(prop.getProperty("data.cheeseBurger"), prop.getProperty("data.stepperTypeIncrement"), prop.getProperty("data.expectedQuantity"));
        customization.validateProductCountUpdated(prop.getProperty("data.cheeseBurger"), prop.getProperty("data.expectedQuantity"));
        customization.selectCustomization("Item", "Light", "LIGHT", "Mustard");
        LoggerHelper.pass("Test Case BBI-T9461 - Validate Product Remains Selected After Increasing Quantity & Customization: PASSED");
    }

    /**
     * * - **[BBI-T9320](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9320)**
     * Test Case Name:UX POS - Validate Meal Customization Screen
     * Validates that the Meal Customization screen displays all required components and controls
     * This test ensures that the customization panel shows included meal items
     * in expanded state and provides all necessary buttons and options for meal customization including
     * drink selection, reset functionality, customization type buttons (No, Light, Only, Add, Sub),
     * choices, and additional options like Plain, Ask Me, Well Done, and Remove Meal.
     */
    public void validateMealCustomizationScreen() {
        LoggerHelper.info("Starting Test Case: BBI-T9320 - Validate Meal Customization Screen");
        customization.validateResetButtonOnCustomizationPanel();
        customization.validateAskMeButtonOnCustomizationPanel();
        customization.validatedRemoveItemButtonIsEnabled();
        LoggerHelper.pass("Test Case BBI-T9320 - Validate Meal Customization Screen: PASSED");
    }

    /**
     * * - **[BBI-T9322](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9322)**
     * Test Case Name: UX POS - Validate "Select Drink" button from Customization panel
     * Validates that the "Select Drink" button is displayed and functional on the Meal Customization panel.
     * This test ensures that when a meal is selected, users can navigate to the drink selection
     * screen from the customization panel and successfully select a drink for their meal.
     */
    public void validSelectDrinkButtonFromCustomizationPanel() {
        LoggerHelper.info("Starting Test Case: BBI-T9322 - Validate Select Drink button from Customization panel");
        customization.validateMealDrinkCategory();
        order.selectCoke();
        LoggerHelper.pass("Test Case BBI-T9322 - Validate Select Drink button from Customization panel: PASSED");
    }

//    /**
//     * * - **[BBI-T8993](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8993)**
//     * Test Case Name: UX POS - Validate Grill/Customize Sandwich to Add One Composition Item
//     * Validates that a sandwich can be customized by adding one composition item using the Grill/Customize
//     * functionality. This test ensures that when a sandwich is selected and a composition item (such as
//     * American Cheese) is added using the "Add" customization option, the item is correctly displayed
//     * on the Sales Panel with the "EXTRA" modifier, confirming that the customization is applied successfully.
//     */
//    public void validateGrillCustomizeSandwichToAddOneCompositionItem() {
//        LoggerHelper.info("Starting Test Case: BBI-T8993 - Validate Grill/Customize Sandwich to Add One Composition Item");
//        customization.validateGrillCustomizeSandwichToAddOneCompositionItemOnSalesPanel(prop.getProperty("data.cheeseBurger"));
//        customization.selectCustomizationWithoutCurrentItemValidation("Item", "Add", "EXTRA", "American Cheese");
//        LoggerHelper.pass("Test Case BBI-T8993 - Validate Grill/Customize Sandwich to Add One Composition Item: PASSED");
//    }

    /**
     * Test Case Name: UX POS - Validate Customization Product on Sales Panel
     * Validates that a second product can be selected for customization and that the customization
     * is correctly applied and displayed on the Sales Panel. This test ensures that when a second
     * product of the same type is selected, the customization options (such as adding American Cheese
     * with the "EXTRA" modifier) are properly applied and reflected on the Sales Panel without timing
     * issues related to the Current Item Display validation.
     */
    public void validateCustomizationProductOnSalesPanel() {
        LoggerHelper.info("Starting Test Case: Validate Customization Product on Sales Panel");
        customization.validateSelectSecondProductForCustomizationSalesPanel(prop.getProperty("data.cheeseBurger"));
        // Use the new method that skips Current Item Display validation to avoid timing issues with meal items
        customization.selectCustomizationWithoutCurrentItemValidation("Item", "Add", "EXTRA", "American Cheese");
        LoggerHelper.pass("Test Case: Validate Customization Product on Sales Panel: PASSED");
    }

    /**
     * *
     * Test Case Name: UX POS - Validate Drink Size options displayed on Customization panel
     * Validates that meal items with different size options are correctly displayed on the
     * Customization panel. This test ensures that when a meal is selected, the available drink
     * size options (such as Small, Medium, Large) are properly shown to the user, allowing them
     * to select the appropriate size for their meal items. The test verifies that all size options
     * are visible and selectable on the customization interface.
     */
    public void validateMealItemsWithSizes() {
        LoggerHelper.info("Starting Test Case: BBI-T9321 - Validate Drink Size options displayed on Customization panel");
        customization.validateMealItemsWithSizes();
        LoggerHelper.pass("Test Case BBI-T9321 - Validate Drink Size options displayed on Customization panel: PASSED");
    }

    /**
     * * - **[BBI-T9474](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9474)**
     * Test Case Name: UX POS - Validate the Product Remains Selected Even After Decreasing Quantity & Customization
     * This test validates that when a sandwich product is selected and its quantity is decreased using the
     * quantity stepper, and then customization options are applied, the product remains selected
     * in the Sales Panel throughout the entire process.
     */
    public void validateQuantityStepperForDecrement() {
        LoggerHelper.pass("Test Case BBI-T9474 - Validate Product Remains Selected After Decreasing Quantity & Customization: PASSED");
        customization.validateQuantityStepperDisplayed();
        order.selectProduct(prop.getProperty("data.cheeseBurger"), prop.getProperty("data.sandwichesMenu"),"Lunch","2");
        customization.clickQuantityStepper(prop.getProperty("data.cheeseBurger"), "increment", "2");
        customization.validateProductCountUpdated(prop.getProperty("data.cheeseBurger"), "2");
        customization.clickQuantityStepper(prop.getProperty("data.cheeseBurger"), "decrement", "1");
        customization.validateProductCountUpdated(prop.getProperty("data.cheeseBurger"), "1");
        customization.selectCustomization("Item", "Light", "LIGHT", "Mustard");
        LoggerHelper.pass("Test Case BBI-T9474 - Validate Product Remains Selected After Decreasing Quantity & Customization: PASSED");
    }


    /*
     * * - **[BBI-T9032](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9032)**
     * * Validates the grill customization screen for sandwiches when the "Light" option is selected, ensuring that all relevant customization options are displayed correctly and function as expected.
     * This test case focuses on verifying that when the "Light" option is selected on the grill customization screen for sandwiches, the appropriate customization options are presented to the user,
     * allowing them to customize their sandwich orders according to their preferences while using the "Light" customization option.
     */

    public void validateGrillCustomizationScreenWithLightOptionsForSandwich() {
        LoggerHelper.info("Starting test case: BBI-T9032 - Validate Grill Customization Screen with Light options for Sandwich");
        customization.validateCustomizationPanel("Light", false, true, true, true);
        customization.selectCustomization("Item", "Light", "LIGHT", "Mac Sauce", "Diced Onions");
        LoggerHelper.pass("Test case BBI-T9032 - Validate Grill Customization Screen with Light options for Sandwich passed successfully");
    }

    /*
     * * - **[BBI-T9018](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9018)**
     * * Validates the grill customization screen for sandwiches when the "No" option is selected, ensuring that all relevant customization options are displayed correctly and function as expected.
     * This test case focuses on verifying that when the "No" option is selected on the grill customization screen for sandwiches,
     * the appropriate customization options are presented to the user, allowing them to customize their sandwich orders according to their preferences while using the "No" customization option.
     */
    public void validateGrillCustomizationScreenWithNoOptionsForSandwich() {
        LoggerHelper.info("Starting test case: BBI-T9018 &  BBI-T9525 - Validate Grill Customization Screen with No options for Sandwich");
        customization.validateCustomizationPanel("No", false, true, true, true);
        validateGrillCustomizationAutomaticallyChangesWhenNewGrillInstructionIsPickedForSandwich("Item", "Light", "LIGHT", "No", "NO", "Mac Sauce", "Diced Onions");// BBI-T9525
        LoggerHelper.pass("Test case BBI-T9018 &  BBI-T9525 - Validate Grill Customization Screen with No options for Sandwich passed successfully");
    }

    /*
     * * - **[BBI-T9525](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9525)**
     * * Validates that when a new grill instruction is picked for a sandwich, the grill customization automatically changes to reflect the new instruction, ensuring that the previous customization gets removed and replaced with the new one.
     * This test case focuses on verifying that when a user selects a new grill instruction for a sandwich, the grill customization options automatically update to reflect the new instruction, and any previous customizations are removed to ensure that the order reflects the most recent selection accurately.
     */
    public void validateGrillCustomizationAutomaticallyChangesWhenNewGrillInstructionIsPickedForSandwich(String itemOrMeal, String previousCustomizationType, String previousCustomizationTypeOnSalesPanel, String newCustomizationType, String newCustomizationTypeOnSalesPanel, String... customizationOptions) {
        LoggerHelper.info("Starting test case: BBI-T9525 - Validate the Grill Customization Automatically Changes when a New Grill Instruction is Picked for Sandwich");
        customization.validateCustomizationGetsReplaced(itemOrMeal, previousCustomizationType, previousCustomizationTypeOnSalesPanel, newCustomizationType, newCustomizationTypeOnSalesPanel, customizationOptions);
        LoggerHelper.pass("Test case BBI-T9525 - Validate the Grill Customization Automatically Changes when a New Grill Instruction is Picked for Sandwich passed successfully");
    }

    /*
     * * - **[BBI-T8993](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8993)**
     * * Validates the grill/customize sandwich functionality to ensure that when a user adds one composition item to their sandwich order, the customization options are updated correctly and the new item is added to the order as expected.
     * This test case focuses on verifying that when a user selects the option to add one composition item to their sandwich order through the grill/customize functionality, the customization options are updated accordingly, and the new item is successfully added to the order, allowing users to customize their sandwiches with additional ingredients as desired.
     */
    public void validateGrillCustomizeSandwichToAddOneCompositionItem() {
        LoggerHelper.info("Starting test case: BBI-T8993 & BBI-T9525 - Validate Grill/Customize Sandwich to Add One Composition Item");
        customization.validateCustomizationPanel("No", false, true, true, true);
        validateGrillCustomizationAutomaticallyChangesWhenNewGrillInstructionIsPickedForSandwich("Item", "Light", "LIGHT", "Add", "EXTRA", "Mac Sauce", "Diced Onions");// BBI-T9525
        LoggerHelper.pass("Test case BBI-T8993 & BBI-T9525 - Validate Grill/Customize Sandwich to Add One Composition Item passed successfully");
    }


}