package sesame_library.NavigationAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;
import helperMethods.interfaces.INavigationAction;

import java.util.Properties;

/**
 * Factory class for creating {@link INavigationAction} instances based on the market.
 * Routes to legacy or sesame components via {@link ComponentRegistry}.
 */
public class NavigationActionFactory {

    public static INavigationAction getInstance(Properties prop, String market) {
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.NAVIGATION_ACTION, prop, market);
        }
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new NavigationActionUS(prop, market);
            case "UK" -> new NavigationActionUK(prop, market);
            default -> new NavigationActionBase(prop, market);
        };
    }
}
