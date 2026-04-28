package sesame_library.PromoItemAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link PromotionItemActionBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class PromotionItemActionUS extends PromotionItemActionBase {
    private static final Logger LOGGER = Logger.getLogger(PromotionItemActionUS.class);

    /**
     * Constructs a new {@code PromotionItemActionUS} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public PromotionItemActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized PromotionItemActionUS for US market");
    }

    // Override methods here for US-specific promotion item behavior if needed
}
