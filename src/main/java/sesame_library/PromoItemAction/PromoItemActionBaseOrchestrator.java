package sesame_library.PromoItemAction;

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
 * The {@code PromoItemActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class PromoItemActionBaseOrchestrator {
    private static final Logger LOGGER = Logger.getLogger(PromoItemActionBaseOrchestrator.class);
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
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public PromoItemActionBaseOrchestrator(Properties prop, String market) {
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

}