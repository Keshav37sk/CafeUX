package sesame_library.PromotionAction;

import java.util.Properties;

/**
 * Factory class for creating {@link PromotionActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class PromotionActionFactory {

    /**
     * Returns an instance of {@link PromotionActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link PromotionActionBase} instance for the given market
     */
    public static PromotionActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new PromotionActionUS(prop, market);
            case "UK" -> new PromotionActionUK(prop, market);
            default -> new PromotionActionBase(prop, market);
        };
    }
}
