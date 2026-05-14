package sesame_library.ScreenAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;
import helperMethods.interfaces.IScreenAction;

import java.util.Properties;

/**
 * Factory class for creating {@link IScreenAction} instances based on the market.
 * Routes to legacy or sesame components via {@link ComponentRegistry}.
 */
public class ScreenActionFactory {

    public static IScreenAction getInstance(Properties prop, String market) {
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.SCREEN_ACTION, prop, market);
        }
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new ScreenActionUS(prop, market);
            case "UK" -> new ScreenActionUK(prop, market);
            default -> new ScreenActionBase(prop, market);
        };
    }
}

