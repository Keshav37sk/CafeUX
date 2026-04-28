package sesame_library.VoidItemAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link VoidItemActionBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class VoidItemActionUS extends VoidItemActionBase {
    private static final Logger LOGGER = Logger.getLogger(VoidItemActionUS.class);

    /**
     * Constructs a new {@code VoidItemActionUS} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public VoidItemActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized VoidItemActionUS for US market");
    }

    // Override methods here for US-specific void item behavior if needed
}

