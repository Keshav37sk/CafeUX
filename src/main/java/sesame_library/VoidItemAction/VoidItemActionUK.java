package sesame_library.VoidItemAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link VoidItemActionBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class VoidItemActionUK extends VoidItemActionBase {
    private static final Logger LOGGER = Logger.getLogger(VoidItemActionUK.class);

    /**
     * Constructs a new {@code VoidItemActionUK} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public VoidItemActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized VoidItemActionUK for UK market");
    }

    // Override methods here for UK-specific void item behavior if needed
}

