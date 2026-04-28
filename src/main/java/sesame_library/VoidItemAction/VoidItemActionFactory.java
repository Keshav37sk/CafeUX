package sesame_library.VoidItemAction;

import java.util.Properties;

/**
 * Factory class for creating {@link VoidItemActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class VoidItemActionFactory {

    /**
     * Returns an instance of {@link VoidItemActionBase} or its subclass based on the specified market.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link VoidItemActionBase} instance for the given market
     */
    public static VoidItemActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new VoidItemActionUS(prop, market);
            case "UK" -> new VoidItemActionUK(prop, market);
            default -> new VoidItemActionBase(prop, market);
        };
    }
}

