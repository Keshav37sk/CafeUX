package sesame_legacy_library.ScreenAction;

import helperMethods.ComponentRouter;

import java.util.Properties;

/**
 * Factory class for creating legacy ScreenActionBaseLegacy instances based on the market.
 */
public class ScreenActionFactoryLegacy {

    public static ScreenActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new ScreenActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new sesame_legacy_library.ScreenAction.ScreenActionIrelandLegacy(prop, market);
            default -> new ScreenActionBaseLegacy(prop, market);
        };
    }
}

