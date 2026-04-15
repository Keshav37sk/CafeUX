package sesame_library.LaunchPageAction;

import java.util.Properties;

/**
 * Factory class for creating {@link PageLauncherBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class PageLauncherFactory {

    /**
     * Returns an instance of {@link PageLauncherBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link PageLauncherBase} instance for the given market
     */
    public static PageLauncherBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new PageLauncherUS(prop, market);
            case "UK" -> new PageLauncherUK(prop, market);
            default -> new PageLauncherBase(prop, market);
        };
    }

}
