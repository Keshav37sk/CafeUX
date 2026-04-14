package sesame_library.LaunchPageAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link PageLauncherBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class PageLauncherUK extends PageLauncherBase {
    private static final Logger LOGGER = Logger.getLogger(PageLauncherUK.class);

    /**
     * Constructs a new {@code PageLauncherUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public PageLauncherUK(Properties prop, String market) {
        super(prop, market);
    }

    /**
     * Launches the URL for UK market.
     * Can be overridden to add UK-specific launch behavior.
     */
    @Override
    public void launchURL(String node) {
        LOGGER.info("Launching URL for UK market - Node: " + node);
        super.launchURL(node);
    }
}

