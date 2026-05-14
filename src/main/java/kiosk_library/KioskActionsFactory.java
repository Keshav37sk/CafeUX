package kiosk_library;

import java.util.Properties;

/**
 * Factory class for creating KioskActionsBase instances.
 */
public class KioskActionsFactory {

    public static KioskActionsBase getInstance(Properties prop) {
        return new KioskActionsBase(prop);
    }
}
