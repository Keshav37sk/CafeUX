package sesame_library.CustomizationAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific customization action implementation.
 */
public class CustomizationActionUS extends CustomizationActionBase {
    private static final Logger LOGGER = Logger.getLogger(CustomizationActionUS.class);

    /**
     * Constructs US customization actions.
     *
     * @param prop   properties containing locators and environment configuration
     * @param market
     */
    public CustomizationActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing US Customization Actions");
    }
}

