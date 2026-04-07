package sesame_library.AutheticationPageAction;

import java.util.Properties;

/**
 * Factory class for creating {@link AuthenticationActionBase} instances based on the market.
 * Returns a market-specific implementation or the base implementation if the market is not recognized.
 */
public class AuthenticationActionFactory {

    /**
     * Returns an instance of {@link AuthenticationActionBase} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK")
     * @return a {@link AuthenticationActionBase} instance for the given market
     */
    public static AuthenticationActionBase getInstance(Properties prop, String market) {
        return switch (market.toUpperCase()) {
            case "US" -> new AuthenticationActionUS(prop);
            case "UK" -> new AuthenticationActionUK(prop);
            default -> new AuthenticationActionBase(prop);
        };
    }
}

