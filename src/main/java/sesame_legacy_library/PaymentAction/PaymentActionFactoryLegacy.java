package sesame_legacy_library.PaymentAction;

import helperMethods.ComponentRouter;

import java.util.Properties;

public class PaymentActionFactoryLegacy {

    public static PaymentActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new PaymentActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new PaymentActionIrelandLegacy(prop, market);
            default -> new PaymentActionBaseLegacy(prop, market);
        };
    }
}

