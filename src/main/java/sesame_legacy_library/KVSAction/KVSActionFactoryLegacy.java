package sesame_legacy_library.KVSAction;

import java.util.Properties;

public class KVSActionFactoryLegacy {

    public static KVSActionBaseLegacy getInstance(Properties prop, String market) {
        return new KVSActionUSLegacy(prop, market);
    }
}

