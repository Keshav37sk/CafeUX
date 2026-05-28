package sesame_legacy_library.KVSAction;

import helperMethods.ComponentRouter;

import java.util.Properties;

public class KVSActionFactoryLegacy {

    public static KVSActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new KVSActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new KVSActionIrelandLegacy(prop, market);
            default -> new KVSActionBaseLegacy(prop, market);
        };
    }
}

