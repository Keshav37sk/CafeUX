package sesame_legacy_library.PaymentAction;

import java.util.Properties;

public class PaymentActionFactoryLegacy {

    public static PaymentActionBaseLegacy getInstance(Properties prop, String market) {
        return new PaymentActionUSLegacy(prop, market);
    }
}

