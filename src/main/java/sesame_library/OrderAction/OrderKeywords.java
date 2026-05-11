package sesame_library.OrderAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.CustomizationAction.CustomizationKeywords;
import sesame_library.ScreenAction.ScreenKeywords;

import java.util.Currency;
import java.util.Properties;

/**
 * The {@code PaymentActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class OrderKeywords {
    private static final Logger LOGGER = Logger.getLogger(OrderKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected OrderActionBase order;
    protected CustomizationActionBase customization;
    protected ScreenKeywords screenOrchestrator;
    protected CustomizationKeywords customizationOrchestrator;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public OrderKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);

        // Direct instantiation instead of factories
        order = new OrderActionBase(prop, market);
        screenOrchestrator = new ScreenKeywords(prop, market);
        customization = new CustomizationActionBase(prop, market);
        customizationOrchestrator = new CustomizationKeywords(prop, market);

    }

    /**
     * * - **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988)**
     * Validates the selection of a product from the menu and the corresponding options available for customization.
     * This test case ensures that when a product is selected, the appropriate options for customization are displayed, including the availability of the "Make Meal" button and the functionality of the customization panel for different customization types (No, Light, Only, Add, Sub).
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct options are displayed for the selected product and that the "Select Channel" button is displayed on the screen.
     */
    // Order any Single Sandwich
    public void orderAnySingleSandwich() {
        LoggerHelper.info("Starting test case: BBI-T8988 - Order any Single Sandwich");
        screenOrchestrator.validateMenuCategories();//BBI-T9319
        selectSandwichFromMenuCategories();//BBI-T9613
        selectSandwichBigMac();//BBI-T9614
        customizationOrchestrator.validateCustomizationOnScreenForSandwich();//BBI-T9615
        LoggerHelper.pass("Test case BBI-T8988 - Order any Single Sandwich passed successfully");
    }

    /**
     * *
     * * - **[BBI-T9613](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9613)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void selectSandwichFromMenuCategories() {
        LoggerHelper.info("Starting test case: BBI-T9613 - Select Sandwich from Menu Categories");
        order.selectCategory(prop.getProperty("data.sandwichesMenu"));
        LoggerHelper.pass("Test case BBI-T9613 - Select Sandwich from Menu Categories passed successfully");
    }

    /**
     * * - **[BBI-T9614](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9614)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void selectSandwichBigMac() {
        LoggerHelper.info("Starting test case: BBI-T9614 - Select Sandwich Big Mac");
        order.selectProduct(prop.getProperty("data.bigMac"));
        LoggerHelper.pass("Test case BBI-T9614 - Select Sandwich Big Mac passed successfully");
    }

    /**
     * * - **[BBI-T9323](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-TXXXX)**
     * UX POS - Validate Happy Meal Order
     * Validates the complete Happy Meal ordering process including product selection, missing choice validations,
     * toy selection, and drink selection. This test ensures that Happy Meal ordering flow works correctly with
     */
    public void validateHappyMealOrder() {
        order.selectHappyMeal();
        order.selectHamburgerHappyMeal();
        order.missingItemAlertForHappyMeal();
        order.selectToyButton();
        customization.validateCustomizationScreenForHappyMealToy();
        customization.validateCustomizationScreenForHappyMealDrink();
        order.selectHappyMealDrinks(prop.getProperty("data.coke"), prop.getProperty("data.fountain"));
    }

    }