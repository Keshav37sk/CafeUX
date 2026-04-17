package sesame_legacy_library;

import sesame_library.POSActionsBase;

import java.util.Properties;

public class POSActionsFactoryLegacy {

    public static POSActionBaseLegacy getInstance(Properties prop, String market, String nodeName) {
        return new POSActionBaseLegacy(prop, market, nodeName);

    }
}
