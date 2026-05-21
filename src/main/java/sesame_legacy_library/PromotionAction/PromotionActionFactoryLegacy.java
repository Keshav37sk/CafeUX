package sesame_legacy_library.PromotionAction;

import helperMethods.ComponentRouter;

import java.util.Properties;

public class PromotionActionFactoryLegacy {

    public static PromotionActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new PromotionActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new PromotionActionIrelandLegacy(prop, market);
            default -> new PromotionActionBaseLegacy(prop, market);
        };
    }
}

