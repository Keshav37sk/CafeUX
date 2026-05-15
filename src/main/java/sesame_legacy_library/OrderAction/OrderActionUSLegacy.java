package sesame_legacy_library.OrderAction;

import java.util.Properties;

/**
 * US-specific legacy implementation of OrderActionBaseLegacy.
 */
public class OrderActionUSLegacy extends OrderActionBaseLegacy {

    public OrderActionUSLegacy(Properties prop, String market) {
        super(prop, market);
    }

    // Override methods here for US legacy-specific order behavior if needed.
}

