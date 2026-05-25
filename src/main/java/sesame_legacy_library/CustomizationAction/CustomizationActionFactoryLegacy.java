package sesame_legacy_library.CustomizationAction;

import helperMethods.ComponentRouter;

import java.util.Properties;

public class CustomizationActionFactoryLegacy {

    public static CustomizationActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new CustomizationActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new sesame_legacy_library.CustomizationAction.CustomizationActionIrelandLegacy(prop, market);
            default -> new CustomizationActionBaseLegacy(prop, market);
        };
    }
}

