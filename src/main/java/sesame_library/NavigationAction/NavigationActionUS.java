package sesame_library.NavigationAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link NavigationActionBase}.
 * Extends the base functionality and can override methods for US market-specific navigation behavior.
 */
public class NavigationActionUS extends NavigationActionBase {
    private static final Logger LOGGER = Logger.getLogger(NavigationActionUS.class);

    /**
     * Constructs a new {@code NavigationActionUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public NavigationActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing US Navigation Actions");
    }
}

