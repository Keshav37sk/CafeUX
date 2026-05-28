package sesame_legacy_library.MobileOrderAction;

import helperMethods.ComponentRouter;

import java.util.Properties;

public class MobileOrderActionFactoryLegacy {

    public static MobileOrderActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new MobileOrderActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new MobileOrderActionIrelandLegacy(prop, market);
            default -> new MobileOrderActionBaseLegacy(prop, market);
        };
    }
}
