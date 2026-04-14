package sesame_library.ScreenAction;

import java.util.Properties;

/**
 * Factory class for creating {@link ScreenActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class ScreenActionFactory {

    /**
     * Returns an instance of {@link ScreenActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link ScreenActionBase} instance for the given market
     */
    public static ScreenActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new ScreenActionUS(prop, market);
            case "UK" -> new ScreenActionUK(prop, market);
            default -> new ScreenActionBase(prop, market);
        };
    }
}

