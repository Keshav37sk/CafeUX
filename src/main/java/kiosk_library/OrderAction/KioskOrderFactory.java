package kiosk_library.OrderAction;

import java.util.Properties;

/**
 * Factory class for creating KioskOrderBase instances.
 */
public class KioskOrderFactory {

    public static KioskOrderBase getInstance(Properties prop) {
        return new KioskOrderBase(prop);
    }
}
