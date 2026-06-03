package sesame_legacy_library.OrderAction;


import helperMethods.interfaces.ICustomizationAction;
import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.IOrderAction;
import org.testng.log4testng.Logger;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.CustomizationAction.CustomizationKeywords;
import sesame_library.OrderAction.OrderActionFactory;
import sesame_library.ScreenAction.ScreenKeywords;

import java.util.Properties;

/**
 * The {@code PaymentActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class OrderKeywordsLegacy {
    private static final Logger LOGGER = Logger.getLogger(OrderKeywordsLegacy.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected IOrderAction order;
    protected CustomizationKeywords customizationOrchestrator;
    protected ScreenKeywords screenOrchestrator;
    protected ICustomizationAction customization;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public OrderKeywordsLegacy(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPageForNode(PlaywrightManager.getInstance().getActivePosNode());
        this.commonUtils = new CommonUtils(prop);

        // Route to correct action class via factory (handles legacy vs sesame automatically)
        order = OrderActionFactory.getInstance(prop, market);
        screenOrchestrator = new ScreenKeywords(prop, market);
        customizationOrchestrator = new CustomizationKeywords(prop, market);
        customization = new CustomizationActionBase(prop, market);
    }


    /**
     * * - **[BBI-T9614](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9614)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void selectMeal(String menu, String size, String product, String drink) {
        LoggerHelper.info("Starting Select Meal Big Mac Meal");
        order.mealSelection(menu, size, product,drink);
        LoggerHelper.pass("Selecting Meal");
    }

    public void clearChoice(String choice) {
        LoggerHelper.info("Selected on Clear Choice");
        order.clearChoiceSelected(choice);
        LoggerHelper.pass("Clear Choice for: " + choice);
    }
    public void selectDrink(String drink) {
        LoggerHelper.info("Selecting Drink: " + drink);
        order.drinkSelection(drink);
        LoggerHelper.pass("Drink selected: " + drink);
    }
    public void selectProduct(String menu, String quantity, String product, String choiceQty, String choice) {
        LoggerHelper.info("Selecting Product: " + product + " from menu: " + menu);
        order.productSelection(menu, quantity, product, choiceQty, choice);
        LoggerHelper.pass("Product selected: " + product);
    }

    public void selectSaladChoice(String choice){
        LoggerHelper.info("Selecting Salad Choice: " + choice);
        order.selectSaladChoice(choice);
        LoggerHelper.pass("Salad choice selected: " + choice);
    }
    public  void  selectCODButton(String codType){
        LoggerHelper.info("Selecting COD: " + codType);
        order.selectCOD(codType);
        LoggerHelper.pass("COD selected: " + codType);
    }

}