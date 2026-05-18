package sesame_library.MobileOrderAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;

import java.util.Properties;

/**
 * Factory class for creating {@link MobileOrderActionBase} instances based on the market.
 * Routes to legacy or sesame components via {@link ComponentRegistry}.
 */
public class MobileOrderActionFactory {

    public static helperMethods.interfaces.IMobileOrderAction getInstance(Properties prop, String market) {
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.MOBILE_ORDER_ACTION, prop, market);
        }
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new MobileOrderActionUS(prop, market);
            case "UK" -> new MobileOrderActionUK(prop, market);
            default -> new MobileOrderActionBase(prop, market);
        };
    }
}

