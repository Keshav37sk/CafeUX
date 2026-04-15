package sesame_library.LaunchPageAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link PageLauncherBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class PageLauncherUS extends PageLauncherBase {
    private static final Logger LOGGER = Logger.getLogger(PageLauncherUS.class);

    /**
     * Constructs a new {@code PageLauncherUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public PageLauncherUS(Properties prop, String market) {
        super(prop, market);
    }
}

