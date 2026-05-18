package sesame_legacy_library.PromotionAction;

import java.util.Properties;

public class PromotionActionFactoryLegacy {

    public static PromotionActionBaseLegacy getInstance(Properties prop, String market) {
        return new PromotionActionUSLegacy(prop, market);
    }
}

