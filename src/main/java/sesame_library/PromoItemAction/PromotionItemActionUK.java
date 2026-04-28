package sesame_library.PromoItemAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link PromotionItemActionBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class PromotionItemActionUK extends PromotionItemActionBase {
    private static final Logger LOGGER = Logger.getLogger(PromotionItemActionUK.class);

    /**
     * Constructs a new {@code PromotionItemActionUK} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public PromotionItemActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized PromotionItemActionUK for UK market");
    }

    // Override methods here for UK-specific promotion item behavior if needed
}
