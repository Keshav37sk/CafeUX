package sesame_legacy_library.OrderAction;

import helperMethods.ComponentRouter;
import java.util.Properties;

/**
 * Factory class for creating legacy OrderAction instances.
 * No dependency on sesame_library.
 */
public class OrderActionFactoryLegacy {

    public static OrderActionBaseLegacy getInstance(Properties prop, String market) {
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new OrderActionUSLegacy(prop, market);
            case "IRELAND", "IE" -> new OrderActionIrelandLegacy(prop, market);
            default -> new OrderActionBaseLegacy(prop, market);
        };
    }
}

