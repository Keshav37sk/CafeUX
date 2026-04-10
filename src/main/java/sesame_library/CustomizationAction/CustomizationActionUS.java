package sesame_library.CustomizationAction;

import org.testng.log4testng.Logger;
import sesame_library.NavigationAction.NavigationActionUS;

import java.util.Properties;

/**
 * US-specific customization action implementation.
 */
public class CustomizationActionUS extends CustomizationActionBase {
    private static final Logger LOGGER = Logger.getLogger(CustomizationActionUS.class);

    /**
     * Constructs US customization actions.
     *
     * @param prop properties containing locators and environment configuration
     */
    public CustomizationActionUS(Properties prop) {
        super(prop);
        LOGGER.info("Initializing US Customization Actions");
    }
}

