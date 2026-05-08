package sesame_library.NavigationAction;

import java.util.Properties;

/**
 * Factory class for creating {@link NavigationActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class NavigationActionFactory {

    /**
     * Returns an instance of {@link NavigationActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link NavigationActionBase} instance for the given market
     */
    public static NavigationActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new NavigationActionUS(prop, market);
            case "UK" -> new NavigationActionUK(prop, market);
            default -> new NavigationActionBase(prop, market);
        };
    }
}

