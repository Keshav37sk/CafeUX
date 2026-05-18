package sesame_legacy_library.CustomizationAction;

import java.util.Properties;

public class CustomizationActionFactoryLegacy {

    public static CustomizationActionBaseLegacy getInstance(Properties prop, String market) {
        return new CustomizationActionUSLegacy(prop, market);
    }
}

