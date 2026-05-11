package sesame_library.CustomizationAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.LoggerHelper;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;
import sesame_library.ScreenAction.ScreenActionBase;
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
    protected CustomizationActionBase customization;
    protected ScreenActionBase screen;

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

}