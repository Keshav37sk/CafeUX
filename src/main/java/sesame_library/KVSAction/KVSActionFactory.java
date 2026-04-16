package sesame_library.KVSAction;

import java.util.Properties;


/**
 * Factory class for creating {@link KVSActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class KVSActionFactory {

    /**
     * Returns an instance of {@link KVSActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link KVSActionBase} instance for the given market
     */
    public static KVSActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new KVSActionUS(prop, market);
            case "UK" -> new KVSActionUK(prop, market);
            default -> new KVSActionBase(prop, market);
        };
    }
}
