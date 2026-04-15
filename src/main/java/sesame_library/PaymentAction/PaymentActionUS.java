package sesame_library.PaymentAction;

import helperMethods.LoggerHelper;

import java.util.Properties;
import org.testng.log4testng.Logger;

/**
 * US-specific implementation of {@link PaymentActionBase}.
 * Extends the base functionality and can override methods for US market-specific behavior.
 */
public class PaymentActionUS extends PaymentActionBase {
    private static final Logger LOGGER = Logger.getLogger(PaymentActionUS.class);

    /**
     * Constructs a new {@code PaymentActionUS} instance.
     * @param prop the {@link Properties} object containing configuration and locators
     */
    public PaymentActionUS(Properties prop, String market) {
        super(prop, market);
        LOGGER.info("Initializing US Payment Actions");
    }

}
