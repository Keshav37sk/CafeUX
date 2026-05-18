package sesame_library.OrderAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * UK-specific implementation of {@link OrderActionBase}.
 * Extends the base functionality and can override methods for UK market-specific behavior.
 */
public class OrderActionUK extends OrderActionBase {
    private static final Logger LOGGER = Logger.getLogger(OrderActionUK.class);

    /**
     * Constructs a new {@code OrderActionUK} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public OrderActionUK(Properties prop, String market) {
        super(prop, market);
    }

    /**
     * Selects a product for UK market.
     * Can be overridden to add UK-specific product selection behavior.
     */
    @Override
    public void productSelection(String productName) {
        LOGGER.info("Selecting product for UK market: " + productName);
        super.productSelection(productName);
    }
}


