package sesame_library.AuthenticationAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link AuthenticationActionBase}.
 * Extends the base functionality and can override methods for US market-specific  behavior.
 */
public class AuthenticationActionUS extends AuthenticationActionBase {
    private static final Logger LOGGER = Logger.getLogger(AuthenticationActionUS.class);

    /**
     * Constructs a new {@code AuthenticationActionUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public AuthenticationActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing US Authentication Actions");
    }
}

