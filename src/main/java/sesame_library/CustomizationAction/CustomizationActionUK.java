package sesame_library.CustomizationAction;

import java.util.Properties;
import org.testng.log4testng.Logger;

/**
 * UK-specific customization action implementation.
 */
public class CustomizationActionUK extends CustomizationActionBase {

    private static final Logger LOGGER = Logger.getLogger(CustomizationActionUK.class);
    /**
     * Constructs UK customization actions.
     *
     * @param prop   properties containing locators and environment configuration
     * @param market
     */
    public CustomizationActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing UK Customization Actions");
    }
}

