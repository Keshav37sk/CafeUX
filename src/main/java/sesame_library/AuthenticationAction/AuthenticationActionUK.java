package sesame_library.AuthenticationAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link AuthenticationActionBase}.
 * Extends the base functionality and can override methods for UK market-specific  behavior.
 */
public class AuthenticationActionUK extends AuthenticationActionBase {
    private static final Logger LOGGER = Logger.getLogger(AuthenticationActionUK.class);

    /**
     * Constructs a new {@code AuthenticationActionUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public AuthenticationActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing UK Authentication Actions");
    }
}

