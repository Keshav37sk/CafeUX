package sesame_library.OrderAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;
import helperMethods.interfaces.IOrderAction;

import java.util.Properties;

/**
 * Factory class for creating {@link IOrderAction} instances based on the market.
 * Routes to legacy or sesame components based on the market identifier.
 */
public class OrderActionFactory {

    /**
     * Returns an instance of {@link IOrderAction} or its subclass based on the specified market.
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market the market identifier (e.g., "US", "UK", "US_LEGACY")
     * @return an {@link IOrderAction} instance for the given market
     */
    public static IOrderAction getInstance(Properties prop, String market) {
        // Route to legacy library via registry (no direct import needed)
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.ORDER_ACTION, prop, market);
        }

        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new OrderActionUS(prop, market);
            case "UK" -> new OrderActionUK(prop, market);
            default -> new OrderActionBase(prop, market);
        };
    }
}
