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
}


