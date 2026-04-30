package sesame_library.PromotionAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link PromotionActionBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class PromotionActionUS extends PromotionActionBase {
    private static final Logger LOGGER = Logger.getLogger(PromotionActionUS.class);

    /**
     * Constructs a new {@code PromotionActionUS} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public PromotionActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized PromotionActionUS for US market");
    }

    // Override methods here for US-specific promotion behavior if needed
}
