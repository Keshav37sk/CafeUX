package sesame_library.KVSAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link KVSActionBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class KVSActionUS extends KVSActionBase {
    private static final Logger LOGGER = Logger.getLogger(KVSActionUS.class);

    /**
     * Constructs a new {@code KVSActionUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public KVSActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized KVSActionUS for US market");
    }

    // Override methods here for US-specific KVS behavior if needed
}
