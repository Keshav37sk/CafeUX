package sesame_library.KVSAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;

import java.util.Properties;

/**
 * Factory class for creating {@link KVSActionBase} instances based on the market.
 * Routes to legacy or sesame components via {@link ComponentRegistry}.
 */
public class KVSActionFactory {

    public static helperMethods.interfaces.IKVSAction getInstance(Properties prop, String market) {
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.KVS_ACTION, prop, market);
        }
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new KVSActionUS(prop, market);
            case "UK" -> new KVSActionUK(prop, market);
            default -> new KVSActionBase(prop, market);
        };
    }
}

