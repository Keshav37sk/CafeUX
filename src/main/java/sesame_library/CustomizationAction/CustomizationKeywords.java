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
        screen. validateMakeMealButtonApplicable(prop.getProperty("data.bigMac"), true);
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
    *  The customize screen should have the following buttons on screen:
    *    - Quantity Stepper with "+" and "-" button
    *    - No, Light, Only, Add & Sub buttons (customization tabs)
    *    - Plain, Ask Me & Well Done buttons (customization comments)
    *    - Remove Meal button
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

}