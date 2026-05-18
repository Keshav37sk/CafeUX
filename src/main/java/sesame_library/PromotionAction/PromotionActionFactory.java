package sesame_library.PromotionAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;

import java.util.Properties;

/**
 * Factory class for creating {@link PromotionActionBase} instances based on the market.
 * Routes to legacy or sesame components via {@link ComponentRegistry}.
 */
public class PromotionActionFactory {

    public static helperMethods.interfaces.IPromotionAction getInstance(Properties prop, String market) {
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.PROMOTION_ACTION, prop, market);
        }
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new PromotionActionUS(prop, market);
            case "UK" -> new PromotionActionUK(prop, market);
            default -> new PromotionActionBase(prop, market);
        };
    }
}

