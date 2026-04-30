package sesame_library.PromotionAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link PromotionActionBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class PromotionActionUK extends PromotionActionBase {
    private static final Logger LOGGER = Logger.getLogger(PromotionActionUK.class);

    /**
     * Constructs a new {@code PromotionActionUK} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public PromotionActionUK(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initialized PromotionActionUK for UK market");
    }

    // Override methods here for UK-specific promotion behavior if needed
}
