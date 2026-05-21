package sesame_library.NavigationAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import helperMethods.interfaces.INavigationAction;
import helperMethods.interfaces.IScreenAction;
import org.testng.log4testng.Logger;
import sesame_library.ScreenAction.ScreenActionFactory;

import java.util.Properties;

/**
 * The {@code NavigationActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class NavigationKeywords {
    private static final Logger LOGGER = Logger.getLogger(NavigationKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected INavigationAction navigate;
    protected IScreenAction screen;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public NavigationKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        navigate = NavigationActionFactory.getInstance(prop, market);
        screen = ScreenActionFactory.getInstance(prop, market);

    }

    /**
     * * - **[BBI-T9039](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9039)**
     * *
     * Validates the order recall functionality on the drive-thru or curbside interface.
     * This test case ensures that when the order recall button is accessed, the user can view the list of previously placed orders and select an order to have its details reflected on the sales panel.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct order details are displayed on the sales panel after an order is recalled and that the user can successfully navigate through the order recall process without any issues.
     */

    public void closeCashDrawer() {
        navigate.closeCashDrawer();
    }
    public void closeCashDrawer(String node) {
        LoggerHelper.info("Validating cash drawer close functionality");
        navigate.closeCashDrawer(node);
    }

    public void recallOrder(String node) {
        LoggerHelper.info("BBI-T9039: Validating order recall functionality");
        navigate.launchURL(node);
        navigate.navigateToOrderRecall();
        screen.orderRecallScreenUIValidation();
        LoggerHelper.pass("BBI-T9039: Order recall functionality validated successfully");
    }

    /**
     * * - **[BBI-T9050](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9050)**
     * *
     * Validates the selection of a lane on the drive-thru or curbside interface and ensures that the selected lane is displayed correctly on the sales panel.
     * This test case ensures that when a lane is selected, the sales panel reflects the selected lane information accurately, including the lane number and any associated details related to the selected lane.
     * Additional validations can be added as needed based on specific test case requirements, such as verifying that the correct lane options are available for selection and that the sales panel updates accordingly when a lane is selected.
     */
    public void validateAndLaneSelection(String node, String laneInfo) {
        LoggerHelper.info("BBI-T9050: Validating lane selection and display on sales panel");
        navigate.launchURL(node);
        navigate.selectLane(laneInfo);
        navigate.validateSelectLaneStatusIsVisible(laneInfo);
        LoggerHelper.pass("BBI-T9050: Lane selection and display on sales panel validated successfully");
    }

    /**
     * * - **[BBI-T9318](https://mcd-tools.atlassian.net/projects/BBI?selectedItem=com.atlassian.plugins.atlassian-connect-plugin:com.kanoah.test-manager__main-project-page#!/v2/testCase/BBI-T9318)**
     * *
     * Validates the front counter home screen by checking the presence and functionality of key UI elements.
     * This includes validating the left side panel, menu categories and subcategories, sales panel, and the display of eat-in and take-out buttons.
     * Additional validations can be added as needed based on specific test case requirements.
     */
    public void validateFCHomeScreen(String node) {
        LoggerHelper.info("BBI-T9318: Validating front counter home screen");
        navigate.launchURL(node);
        screen.validateLeftSidePanel();
        navigate.launchURL(node);
        screen.validateMenuCategoriesAndSubCategories();
        screen.validateSalesPanelOnceFCLaunched();
        screen.validateEatInAndTakeOutButtonDisplayed();
        LoggerHelper.pass("BBI-T9318: Front counter home screen validated successfully");
    }

}