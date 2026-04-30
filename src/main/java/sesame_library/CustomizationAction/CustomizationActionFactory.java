package sesame_library.CustomizationAction;

import java.util.Properties;

/**
 * Factory class for creating {@link CustomizationActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class CustomizationActionFactory {

    /**
     * Returns an instance of {@link CustomizationActionBase} or its subclass based on the specified market.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link CustomizationActionBase} instance for the given market
     */
    public static CustomizationActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new CustomizationActionUS(prop, market);
            case "UK" -> new CustomizationActionUK(prop, market);
            default -> new CustomizationActionBase(prop, market);
        };
    }
}

