package sesame_library.AutheticationPageAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link AuthenticationActionBase}.
 * Extends the base functionality and can override methods for US market-specific navigation behavior.
 */
public class AuthenticationActionUS extends AuthenticationActionBase {
    private static final Logger LOGGER = Logger.getLogger(AuthenticationActionUS.class);

    /**
     * Constructs a new {@code NavigationActionUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public AuthenticationActionUS(Properties prop) {
        super(prop);
        LOGGER.info("Initializing US Navigation Actions");
    }
}

