package sesame_library.CustomizationAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;

import java.util.Properties;

/**
 * Factory class for creating {@link CustomizationActionBase} instances based on the market.
 * Routes to legacy or sesame components via {@link ComponentRegistry}.
 */
public class CustomizationActionFactory {

    public static helperMethods.interfaces.ICustomizationAction getInstance(Properties prop, String market) {
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.CUSTOMIZATION_ACTION, prop, market);
        }
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new CustomizationActionUS(prop, market);
            case "UK" -> new CustomizationActionUK(prop, market);
            default -> new CustomizationActionBase(prop, market);
        };
    }
}


