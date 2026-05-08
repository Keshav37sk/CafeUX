package sesame_library.PaymentAction;

import java.util.Properties;

/**
 * Factory class for creating {@link PaymentActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class PaymentActionFactory {

    /**
     * Returns an instance of {@link PaymentActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return an {@link PaymentActionBase} instance for the given market
     */
    public static PaymentActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new PaymentActionUS(prop, market);
            case "UK" -> new PaymentActionUK(prop, market);
            default -> new PaymentActionBase(prop, market);
        };
    }
}


