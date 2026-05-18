package sesame_library.PaymentAction;

import helperMethods.ComponentRegistry;
import helperMethods.ComponentRouter;

import java.util.Properties;

/**
 * Factory class for creating {@link PaymentActionBase} instances based on the market.
 * Routes to legacy or sesame components via {@link ComponentRegistry}.
 */
public class PaymentActionFactory {

    public static helperMethods.interfaces.IPaymentAction getInstance(Properties prop, String market) {
        if (ComponentRouter.isLegacy(market)) {
            ComponentRegistry.ensureLegacyRegistered();
            return ComponentRegistry.getInstance("LEGACY", ComponentRegistry.PAYMENT_ACTION, prop, market);
        }
        String baseMarket = ComponentRouter.getBaseMarket(market);
        return switch (baseMarket) {
            case "US" -> new PaymentActionUS(prop, market);
            case "UK" -> new PaymentActionUK(prop, market);
            default -> new PaymentActionBase(prop, market);
        };
    }
}


