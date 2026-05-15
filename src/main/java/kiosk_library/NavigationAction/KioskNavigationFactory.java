package kiosk_library.NavigationAction;

import java.util.Properties;

/**
 * Factory class for creating KioskNavigationBase instances.
 */
public class KioskNavigationFactory {

    public static KioskNavigationBase getInstance(Properties prop) {
        return new KioskNavigationBase(prop);
    }
}
