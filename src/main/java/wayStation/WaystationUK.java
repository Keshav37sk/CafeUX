package wayStation;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link WaystationBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class WaystationUK extends WaystationBase {
    private static final Logger LOGGER = Logger.getLogger(WaystationUK.class);

    /**
     * Constructs a new {@code WaystationUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public WaystationUK(Properties prop) {
        super(prop);
    }

    /**
     * Logs in as a manager on the UK Waystation page.
     * Prints a message indicating the UK-specific implementation, then calls the base login logic.
     */
    @Override
    public void managerLogin() {
        System.out.println("in UK Child class");
        super.managerLogin();
    }
}