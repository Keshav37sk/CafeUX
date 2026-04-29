package sesame_library.NavigationAction;

import actions.McdLocator;
import actions.McdPage;
import helperMethods.ActionHelper;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import posOperations.SalesPanelInfo;
import sesame_library.AuthenticationAction.AuthenticationActionBase;
import sesame_library.CustomizationAction.CustomizationActionBase;
import sesame_library.LaunchPageAction.PageLauncherBase;
import sesame_library.MobileOrderAction.MobileOrderActionBase;
import sesame_library.OrderAction.OrderActionBase;
import sesame_library.POSActionsBase;
import sesame_library.PaymentAction.PaymentActionBase;
import sesame_library.PromotionAction.PromotionActionBase;
import sesame_library.ScreenAction.ScreenActionBase;

import java.util.Properties;

/**
 * The {@code NavigationActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class NavigationActionBaseOrchestrator {
    private static final Logger LOGGER = Logger.getLogger(NavigationActionBaseOrchestrator.class);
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
    public NavigationActionBaseOrchestrator(Properties prop, String market) {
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
         * * - **[BBI-T9039](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9039)**
         * *
         * Validates the order recall functionality on the drive-thru or curbside interface.
         * This test case ensures that when the order recall button is accessed, the user can view the list of previously placed orders and select an order to have its details reflected on the sales panel.
         * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct order details are displayed on the sales panel after an order is recalled and that the user can successfully navigate through the order recall process without any issues.
         */

        public void recallOrder(String node) {
            launch.launchURL(node);
            navigate.navigateToOrderRecall();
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
        public void validateAndLaneSelection(String laneInfo, String node) {
            navigate.launchURL(node);
            navigate.selectLane(laneInfo);
            navigate.validateSelectLaneStatusIsVisible(laneInfo);
        }

}