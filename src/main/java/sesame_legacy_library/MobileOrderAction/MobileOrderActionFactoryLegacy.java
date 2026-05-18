package sesame_legacy_library.MobileOrderAction;

import java.util.Properties;

public class MobileOrderActionFactoryLegacy {

    public static MobileOrderActionBaseLegacy getInstance(Properties prop, String market) {
        return new MobileOrderActionUSLegacy(prop, market);
    }
}
