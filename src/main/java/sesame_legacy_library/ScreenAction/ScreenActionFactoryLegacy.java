package sesame_legacy_library.ScreenAction;

import java.util.Properties;

/**
 * Factory class for creating legacy ScreenActionBaseLegacy instances based on the market.
 */
public class ScreenActionFactoryLegacy {

    public static ScreenActionBaseLegacy getInstance(Properties prop, String market) {
        return new ScreenActionUSLegacy(prop, market);
    }
}

