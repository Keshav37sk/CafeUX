package wayStation;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link WaystationBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class WaystationUS extends WaystationBase {
    private static final Logger LOGGER = Logger.getLogger(WaystationUS.class);

    /**
     * Constructs a new {@code WaystationUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public WaystationUS(Properties prop) {
        super(prop);
    }
}