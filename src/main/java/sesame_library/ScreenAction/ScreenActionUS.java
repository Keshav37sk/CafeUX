package sesame_library.ScreenAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link ScreenActionBase}.
 * Extends the base functionality and can override methods for US market-specific Screen behavior.
 */
public class ScreenActionUS extends ScreenActionBase {
    private static final Logger LOGGER = Logger.getLogger(ScreenActionUS.class);

    /**
     * Constructs a new {@code ScreenActionUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public ScreenActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing US Screen Actions");
    }
}

