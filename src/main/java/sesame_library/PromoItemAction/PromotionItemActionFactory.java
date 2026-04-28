package sesame_library.PromoItemAction;

import java.util.Properties;

/**
 * Factory class for creating {@link PromotionItemActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class PromotionItemActionFactory {

    /**
     * Returns an instance of {@link PromotionItemActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link PromotionItemActionBase} instance for the given market
     */
    public static PromotionItemActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new PromotionItemActionUS(prop, market);
            case "UK" -> new PromotionItemActionUK(prop, market);
            default -> new PromotionItemActionBase(prop, market);
        };
    }
}
