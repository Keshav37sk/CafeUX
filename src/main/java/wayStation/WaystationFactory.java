package wayStation;

import java.util.Properties;

/**
 * Factory class for creating {@link WaystationBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class WaystationFactory {

    /**
     * Returns an instance of {@link WaystationBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link WaystationBase} instance for the given market
     */
    public static WaystationBase getInstance(Properties prop, String market) {
        return switch (market) {
            case "US" -> new WaystationUS(prop);
            case "UK" -> new WaystationUK(prop);
            default -> new WaystationBase(prop);
        };
    }
}