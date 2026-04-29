package sesame_library.OrderAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import posOperations.SalesPanelInfo;
import sesame_library.AuthenticationAction.AuthenticationActionBase;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.CustomizationAction.CustomizationActionBaseOrchestrator;
import sesame_library.LaunchPageAction.PageLauncherBase;
import sesame_library.MobileOrderAction.MobileOrderActionBase;
import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.POSActionsBase;
import sesame_library.PaymentAction.PaymentActionBase;
import sesame_library.PromotionAction.PromotionActionBase;
import sesame_library.ScreenAction.ScreenActionBase;
import sesame_library.ScreenAction.ScreenActionBaseOrchestrator;

import java.util.Properties;

/**
 * The {@code PaymentActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class OrderActionBaseOrchestrator {
    private static final Logger LOGGER = Logger.getLogger(OrderActionBaseOrchestrator.class);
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
    protected ScreenActionBaseOrchestrator screenOrchestrator;
    protected CustomizationActionBaseOrchestrator customizationOrchestrator;
    SalesPanelInfo panelInfo;
    // Components - initialized once in setupEnv
    POSActionsBase posActions;
    ;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public OrderActionBaseOrchestrator(Properties prop, String market) {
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
        screenOrchestrator = new ScreenActionBaseOrchestrator(prop, market);
        customizationOrchestrator = new CustomizationActionBaseOrchestrator(prop, market);
    }

    /**
     * * - **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988)**
     * Validates the selection of a product from the menu and the corresponding options available for customization.
     * This test case ensures that when a product is selected, the appropriate options for customization are displayed, including the availability of the "Make Meal" button and the functionality of the customization panel for different customization types (No, Light, Only, Add, Sub).
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct options are displayed for the selected product and that the "Select Channel" button is displayed on the screen.
     */
    // Order any Single Sandwich
    public void orderAnySingleSandwich() {
        screenOrchestrator.validateMenuCategories();//BBI-9319
        selectSandwichFromMenuCategories();//BBI-T9613
        selectSandwichBigMac();//BBI-T9614
        customizationOrchestrator.validateCustomizationOnScreenForSandwich();//BBI-T9615
    }

    /**
     * *
     * * - **[BBI-T9613](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9613)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void selectSandwichFromMenuCategories() {
        order.selectCategory(prop.getProperty("data.sandwichesMenu"));
    }

    /**
     * * - **[BBI-T8988](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T8988/)**
     * * - **[BBI-T9614](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9614)**
     * *
     * Validates the selection of a sandwich from the menu categories and ensures that the appropriate options for customization are displayed for the selected sandwich. This test case focuses on verifying that when a sandwich is selected from the menu categories, the correct options for customization are presented to the user, allowing them to customize their order according to their preferences.
     */
    public void selectSandwichBigMac() {
        order.selectProduct("Big Mac");
    }

}