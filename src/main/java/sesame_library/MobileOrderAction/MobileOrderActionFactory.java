package sesame_library.MobileOrderAction;

import sesame_library.NavigationAction.NavigationActionBase;
import sesame_library.NavigationAction.NavigationActionUK;
import sesame_library.NavigationAction.NavigationActionUS;

import java.util.Properties;

/**
 * Factory class for creating {@link MobileOrderActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */

public class MobileOrderActionFactory {

    /**
     * Returns an instance of {@link MobileOrderActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link MobileOrderActionBase} instance for the given market
     */
    public static MobileOrderActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new MobileOrderActionUS(prop);
            case "UK" -> new MobileOrderActionUK(prop);
            default -> new MobileOrderActionBase(prop);
        };
    }
}
