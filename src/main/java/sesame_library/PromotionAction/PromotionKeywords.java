package sesame_library.PromotionAction;

import actions.McdPage;
import helperMethods.CommonUtils;
import helperMethods.PlaywrightManager;
import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * The {@code ScreenActionBaseOrchestrator} class serves as the central point for managing and executing various actions related to the McDonald's front counter application.
 * It initializes the necessary components and provides methods to validate different functionalities of the application, such as validating the home screen, ordering a value meal, selecting take-out options, and processing payments.
 * Each method corresponds to specific test cases and includes validations to ensure that the application behaves as expected under different scenarios.
 */
public class PromotionKeywords {
    private static final Logger LOGGER = Logger.getLogger(PromotionKeywords.class);
    protected McdPage page;
    protected Properties prop;
    protected CommonUtils commonUtils;
    protected PromotionActionBase promotion;

    /**
     * Constructor to initialize the orchestrator with necessary properties and market information.
     * It sets up the required components for executing various actions related to the McDonald's front counter application.
     *
     * @param prop   The properties object containing configuration settings for the application.
     * @param market The market identifier to customize actions based on regional requirements.
     */
    public PromotionKeywords(Properties prop, String market) {
        LOGGER.info("Initializing AuthenticationAction");
        this.prop = prop;
        this.page = PlaywrightManager.getInstance().getPage();
        this.commonUtils = new CommonUtils(prop);
        // Direct instantiation instead of factories
        promotion = new PromotionActionBase(prop, market);
    }

}