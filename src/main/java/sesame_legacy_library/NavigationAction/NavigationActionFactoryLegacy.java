package sesame_legacy_library.NavigationAction;

import helperMethods.ComponentRouter;

import java.util.Properties;

public class NavigationActionFactoryLegacy {
    public static NavigationActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new NavigationActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new NavigationActionIrelandLegacy(prop, market);
            default -> new NavigationActionBaseLegacy(prop, market);
        };
    }
}
