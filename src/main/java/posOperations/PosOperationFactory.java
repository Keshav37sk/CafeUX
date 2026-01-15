package posOperations;

import java.util.Properties;

/**
 * Factory class for creating POSOperationsBase instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class PosOperationFactory {

    /**
     * Returns an instance of POSOperationsBase or its subclass based on the specified market.
     * @param prop   Properties object containing configuration and locators.
     * @param market The market identifier (e.g., "AU", "DE").
     * @return A POSOperationsBase instance for the given market.
     */
    public static POSOperationsBase getInstance(Properties prop, String market) {
        return switch (market) {
            case "AU" -> new POSOperationsAU(prop);
            case "DE" -> new POSOperationsDE(prop);
            case "UK" -> new POSOperationsUK(prop);
            case "CA" -> new POSOperationsCA(prop);
            default -> new POSOperationsBase(prop);
        };
    }
}