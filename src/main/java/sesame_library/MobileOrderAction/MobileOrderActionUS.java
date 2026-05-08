package sesame_library.MobileOrderAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

public class MobileOrderActionUS extends MobileOrderActionBase {
    /**
     * US-specific implementation of {@link MobileOrderActionBase}.
     * Extends the base functionality and can override methods for US market-specific navigation behavior.
     */
    private static final Logger LOGGER = Logger.getLogger(MobileOrderActionUS.class);
    /**
     * Constructs a new {@code MobileOrderActionUS} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public MobileOrderActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing US MobileOrder Actions");
    }
}

