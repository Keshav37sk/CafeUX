package sesame_library.NavigationAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link NavigationActionBase}.
 * Extends the base functionality and can override methods for UK market-specific navigation behavior.
 */
public class NavigationActionUK extends NavigationActionBase {
    private static final Logger LOGGER = Logger.getLogger(NavigationActionUK.class);

    /**
     * Constructs a new {@code NavigationActionUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public NavigationActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing UK Navigation Actions");
    }
}

