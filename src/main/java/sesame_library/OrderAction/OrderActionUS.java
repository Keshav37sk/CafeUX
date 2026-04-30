package sesame_library.OrderAction;

import org.testng.log4testng.Logger;

import java.util.Properties;

/**
 * US-specific implementation of {@link OrderActionBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class OrderActionUS extends OrderActionBase {
    private static final Logger LOGGER = Logger.getLogger(OrderActionUS.class);

    /**
     * Constructs a new {@code OrderActionUS} instance.
     *
     * @param prop   the {@link Properties} object containing configuration and locators
     * @param market
     */
    public OrderActionUS(Properties prop, String market) {
        super(prop, market);
    }
}


