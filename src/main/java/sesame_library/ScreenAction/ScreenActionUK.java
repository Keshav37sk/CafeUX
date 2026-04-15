package sesame_library.ScreenAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link ScreenActionBase}.
 * Extends the base functionality and can override methods for UK market-specific Screen behavior.
 */
public class ScreenActionUK extends ScreenActionBase {
    private static final Logger LOGGER = Logger.getLogger(ScreenActionUK.class);

    /**
     * Constructs a new {@code ScreenActionUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public ScreenActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing UK Screen Actions");
    }
}

