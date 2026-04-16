package sesame_library.KVSAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link KVSActionBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class KVSActionUK extends KVSActionBase {
    private static final Logger LOGGER = Logger.getLogger(KVSActionUK.class);

    /**
     * Constructs a new {@code KVSActionUK} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public KVSActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized KVSActionUK for UK market");
    }

    // Override methods here for UK-specific KVS behavior if needed
}
