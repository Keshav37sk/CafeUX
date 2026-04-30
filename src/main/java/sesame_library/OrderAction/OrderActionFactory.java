package sesame_library.OrderAction;

import java.util.Properties;

/**
 * Factory class for creating {@link OrderActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class OrderActionFactory {

    /**
     * Returns an instance of {@link OrderActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return an {@link OrderActionBase} instance for the given market
     */
    public static OrderActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new OrderActionUS(prop, market);
            case "UK" -> new OrderActionUK(prop, market);
            default -> new OrderActionBase(prop, market);
        };
    }
}


